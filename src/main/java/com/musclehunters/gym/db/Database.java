package com.musclehunters.gym.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Owns the SQLite connection and schema.
 *
 * <p>The database file lives in {@code ./data/musclehunters.db} by default and can be
 * pointed elsewhere with {@code -Dgym.db=/path/to/file.db}. The schema is created on
 * first launch and seeded with demo data so the app is presentable immediately.</p>
 */
public final class Database {

    public static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static String url;
    private static boolean ready;

    private Database() {
    }

    public static synchronized void init() {
        if (ready) {
            return;
        }
        try {
            Path file = Paths.get(System.getProperty("gym.db", "data/musclehunters.db")).toAbsolutePath();
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            url = "jdbc:sqlite:" + file;
            Class.forName("org.sqlite.JDBC");
            try (Connection c = connect()) {
                try (Statement s = c.createStatement()) {
                    s.execute("PRAGMA foreign_keys = ON");
                    s.execute("PRAGMA journal_mode = WAL");
                }
                createSchema(c);
                seed(c);
            }
            ready = true;
        } catch (Exception e) {
            throw new IllegalStateException("Could not open the gym database: " + e.getMessage(), e);
        }
    }

    public static Connection connect() throws SQLException {
        if (url == null) {
            Path file = Paths.get(System.getProperty("gym.db", "data/musclehunters.db")).toAbsolutePath();
            try {
                if (file.getParent() != null) {
                    Files.createDirectories(file.getParent());
                }
            } catch (Exception ignored) {
                // the driver will report a clearer error when connecting
            }
            url = "jdbc:sqlite:" + file;
        }
        Connection c = DriverManager.getConnection(url);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
            s.execute("PRAGMA busy_timeout = 5000");
        }
        return c;
    }

    private static void createSchema(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS plans (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        duration_days INTEGER NOT NULL,
                        price REAL NOT NULL,
                        description TEXT
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS members (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        member_code TEXT NOT NULL UNIQUE,
                        first_name TEXT NOT NULL,
                        last_name TEXT NOT NULL,
                        nic TEXT,
                        gender TEXT,
                        phone TEXT,
                        email TEXT,
                        dob TEXT,
                        plan_id INTEGER REFERENCES plans(id),
                        join_date TEXT NOT NULL,
                        expiry_date TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'ACTIVE',
                        notes TEXT
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS payments (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        invoice_no TEXT NOT NULL,
                        member_id INTEGER NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                        plan_id INTEGER REFERENCES plans(id),
                        amount REAL NOT NULL,
                        paid_on TEXT NOT NULL,
                        method TEXT,
                        note TEXT
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS attendance (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        member_id INTEGER NOT NULL REFERENCES members(id) ON DELETE CASCADE,
                        check_in TEXT NOT NULL,
                        check_out TEXT
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS trainers (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        full_name TEXT NOT NULL,
                        specialty TEXT,
                        phone TEXT,
                        email TEXT,
                        salary REAL DEFAULT 0,
                        joined_on TEXT,
                        status TEXT NOT NULL DEFAULT 'ACTIVE'
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS equipment (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        category TEXT,
                        quantity INTEGER NOT NULL DEFAULT 1,
                        condition TEXT,
                        purchased_on TEXT
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        display_name TEXT NOT NULL,
                        role TEXT NOT NULL,
                        salt TEXT NOT NULL,
                        password_hash TEXT NOT NULL
                    )""");
            s.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS settings (
                        key TEXT PRIMARY KEY,
                        value TEXT
                    )""");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_attendance_checkin ON attendance(check_in)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_payments_paid_on ON payments(paid_on)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_members_expiry ON members(expiry_date)");
        }
    }

    /** Seeds demo data only for tables that are still empty. */
    private static void seed(Connection c) throws SQLException {
        LocalDate today = LocalDate.now();
        boolean freshPlans = count(c, "plans") == 0;
        boolean freshMembers = freshPlans && count(c, "members") == 0;
        c.setAutoCommit(false);
        try {
            if (count(c, "settings") == 0) {
                seedSettings(c);
            }
            if (freshPlans) {
                seedPlans(c);
            }
            if (count(c, "users") == 0) {
                seedUser(c);
            }
            if (freshMembers) {
                seedMembers(c, today);
                seedPayments(c, today);
                seedAttendance(c, today);
            }
            if (count(c, "trainers") == 0) {
                seedTrainers(c, today);
            }
            if (count(c, "equipment") == 0) {
                seedEquipment(c, today);
            }
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        }
    }

    private static void seedSettings(Connection c) throws SQLException {
        put(c, "gym.name", "MUSCLEHUNTERS GYM");
        put(c, "gym.branch", "Colombo · Main Branch");
        put(c, "gym.address", "128 Galle Road, Colombo 03");
        put(c, "gym.phone", "+94 77 214 8890");
        put(c, "gym.email", "frontdesk@musclehunters.lk");
        put(c, "gym.currency", "Rs.");
        put(c, "gym.tagline", "Train Hard. Hunt Results.");
    }

    private static void seedPlans(Connection c) throws SQLException {
        String sql = "INSERT INTO plans(name, duration_days, price, description) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Object[][] rows = {
                    {"Monthly", 30, 4500.0, "Full floor access for one month"},
                    {"Quarterly", 90, 12000.0, "Three months, saves Rs. 1,500"},
                    {"Half Yearly", 180, 21000.0, "Six months of training"},
                    {"Annual", 365, 38000.0, "Best value — 12 months + free assessment"},
                    {"Student Monthly", 30, 3500.0, "Valid student ID required"},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setInt(2, (Integer) r[1]);
                ps.setDouble(3, (Double) r[2]);
                ps.setString(4, (String) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedUser(Connection c) throws SQLException {
        String salt = Passwords.newSalt();
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO users(username, display_name, role, salt, password_hash) VALUES (?,?,?,?,?)")) {
            ps.setString(1, "admin");
            ps.setString(2, "Danush Perera");
            ps.setString(3, "Front Desk Manager");
            ps.setString(4, salt);
            ps.setString(5, Passwords.hash("muscle123", salt));
            ps.executeUpdate();
        }
    }

    private static void seedMembers(Connection c, LocalDate today) throws SQLException {
        String sql = """
                INSERT INTO members(member_code, first_name, last_name, nic, gender, phone, email,
                                    dob, plan_id, join_date, expiry_date, status, notes)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            // name, nic, gender, phone, email, dob, plan(1-5), startedDaysAgo, expiryOffsetDays
            Object[][] rows = {
                    {"Kasun", "Perera", "199823401122", "Male", "0771234567", "kasun.perera@gmail.com", "1998-05-14", 1, 12, 18, "ACTIVE", "Prefers evening sessions"},
                    {"Nimal", "Fernando", "198512300987", "Male", "0712223344", "nimal.f@gmail.com", "1985-12-30", 4, 200, 165, "ACTIVE", ""},
                    {"Ishara", "Silva", "200145600233", "Female", "0765556677", "ishara.silva@gmail.com", "2001-02-09", 2, 40, 50, "ACTIVE", "Personal training client"},
                    {"Ruwan", "Jayasinghe", "199234509911", "Male", "0778889900", "ruwan.j@yahoo.com", "1992-08-21", 1, 35, -5, "ACTIVE", ""},
                    {"Tharindu", "Bandara", "199911223344", "Male", "0703334455", "tharindu.b@gmail.com", "1999-11-02", 3, 100, 80, "ACTIVE", "Powerlifting"},
                    {"Dilani", "Wickramasinghe", "199745600789", "Female", "0779990011", "dilani.w@gmail.com", "1997-04-17", 1, 8, 22, "ACTIVE", ""},
                    {"Mohamed", "Rizwan", "198934501233", "Male", "0751112233", "rizwan.m@gmail.com", "1989-09-09", 2, 60, 30, "ACTIVE", ""},
                    {"Sachini", "Herath", "200233445566", "Female", "0714445566", "sachini.h@gmail.com", "2002-06-25", 5, 20, 10, "ACTIVE", "Student — University of Colombo"},
                    {"Chamika", "Gunawardena", "199623451188", "Male", "0776667788", "chamika.g@gmail.com", "1996-01-30", 4, 300, 65, "ACTIVE", ""},
                    {"Udara", "Senanayake", "199512349900", "Male", "0708887766", "udara.s@gmail.com", "1995-07-11", 1, 45, -15, "ACTIVE", "Follow up on renewal"},
                    {"Piumi", "Rathnayake", "199845612377", "Female", "0772345678", "piumi.r@gmail.com", "1998-03-05", 3, 120, 60, "ACTIVE", ""},
                    {"Sanjeewa", "Kumarasiri", "198823401456", "Male", "0713456789", "sanjeewa.k@gmail.com", "1988-10-19", 1, 70, 6, "ACTIVE", "Frequent morning visitor"},
                    {"Hashini", "Dissanayake", "200056789012", "Female", "0764567890", "hashini.d@gmail.com", "2000-12-12", 2, 15, 75, "ACTIVE", ""},
                    {"Asanka", "Wijesuriya", "199234506677", "Male", "0775678901", "asanka.w@gmail.com", "1992-05-28", 1, 90, -30, "ACTIVE", ""},
                    {"Nadeesha", "Fernando", "199667788990", "Female", "0706789012", "nadeesha.f@gmail.com", "1996-09-14", 4, 150, 210, "ACTIVE", ""},
                    {"Lahiru", "Amarasinghe", "199889900112", "Male", "0777890123", "lahiru.a@gmail.com", "1998-02-20", 1, 25, 5, "FROZEN", "Travelling — frozen for 2 weeks"},
                    {"Kavindu", "Mendis", "200112233445", "Male", "0718901234", "kavindu.m@gmail.com", "2001-08-08", 5, 10, 20, "ACTIVE", "Boxing + weights"},
                    {"Anjali", "Weerasinghe", "199556677889", "Female", "0769012345", "anjali.w@gmail.com", "1995-11-23", 3, 55, 125, "ACTIVE", ""},
                    {"Dinesh", "Rajapaksa", "198723456611", "Male", "0770123456", "dinesh.r@gmail.com", "1987-04-02", 4, 400, 330, "ACTIVE", "Senior member"},
                    {"Sewwandi", "Peiris", "200245678899", "Female", "0701234567", "sewwandi.p@gmail.com", "2002-01-16", 1, 3, 27, "ACTIVE", "New joiner"},
            };
            int i = 0;
            for (Object[] r : rows) {
                String code = String.format("MH-%04d", 1001 + i++);
                LocalDate join = today.minusDays((Integer) r[8]);
                LocalDate expiry = today.plusDays((Integer) r[9]);
                ps.setString(1, code);
                ps.setString(2, (String) r[0]);
                ps.setString(3, (String) r[1]);
                ps.setString(4, (String) r[2]);
                ps.setString(5, (String) r[3]);
                ps.setString(6, (String) r[4]);
                ps.setString(7, (String) r[5]);
                ps.setString(8, (String) r[6]);
                ps.setInt(9, (Integer) r[7]);
                ps.setString(10, join.format(DATE));
                ps.setString(11, expiry.format(DATE));
                ps.setString(12, (String) r[10]);
                ps.setString(13, (String) r[11]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedPayments(Connection c, LocalDate today) throws SQLException {
        String memberSql = """
                SELECT m.id, m.plan_id, m.join_date, p.price FROM members m
                JOIN plans p ON p.id = m.plan_id ORDER BY m.id""";
        String insert = """
                INSERT INTO payments(invoice_no, member_id, plan_id, amount, paid_on, method, note)
                VALUES (?,?,?,?,?,?,?)""";
        int seq = 1001;
        try (PreparedStatement read = c.prepareStatement(memberSql);
             ResultSet rs = read.executeQuery();
             PreparedStatement ps = c.prepareStatement(insert)) {
            String[] methods = {"Cash", "Card", "Online Transfer"};
            int n = 0;
            while (rs.next()) {
                int memberId = rs.getInt("id");
                int planId = rs.getInt("plan_id");
                double price = rs.getDouble("price");
                LocalDate join = LocalDate.parse(rs.getString("join_date"), DATE);
                // current cycle payment
                ps.setString(1, "INV-" + join.getYear() + String.format("%02d", join.getMonthValue()) + "-" + (seq++));
                ps.setInt(2, memberId);
                ps.setInt(3, planId);
                ps.setDouble(4, price);
                ps.setString(5, join.toString());
                ps.setString(6, methods[n % methods.length]);
                ps.setString(7, "Membership fee");
                ps.addBatch();
                // an earlier renewal payment for long-standing members
                if (n % 3 == 0) {
                    LocalDate earlier = join.minusMonths(1).plusDays(2);
                    if (earlier.isBefore(today)) {
                        ps.setString(1, "INV-" + earlier.getYear() + String.format("%02d", earlier.getMonthValue()) + "-" + (seq++));
                        ps.setInt(2, memberId);
                        ps.setInt(3, planId);
                        ps.setDouble(4, price);
                        ps.setString(5, earlier.toString());
                        ps.setString(6, "Cash");
                        ps.setString(7, "Renewal");
                        ps.addBatch();
                    }
                }
                n++;
            }
            ps.executeBatch();
        }
    }

    private static void seedAttendance(Connection c, LocalDate today) throws SQLException {
        String members = "SELECT id FROM members WHERE status = 'ACTIVE' ORDER BY id";
        String insert = "INSERT INTO attendance(member_id, check_in, check_out) VALUES (?,?,?)";
        try (PreparedStatement read = c.prepareStatement(members);
             ResultSet rs = read.executeQuery();
             PreparedStatement ps = c.prepareStatement(insert)) {
            int index = 0;
            while (rs.next()) {
                int id = rs.getInt("id");
                int visits = 3 + (index % 4);
                for (int v = 0; v < visits; v++) {
                    int daysAgo = (index + v * 3) % 12;
                    LocalDate day = today.minusDays(daysAgo);
                    LocalDateTime in = day.atTime(6 + (index % 3) * 5, 30 + (index * 7) % 30);
                    boolean open = daysAgo == 0 && v == 0;
                    LocalDateTime out = open ? null : in.plusMinutes(60 + (index % 4) * 15);
                    ps.setInt(1, id);
                    ps.setString(2, in.format(DATE_TIME));
                    ps.setString(3, out == null ? null : out.format(DATE_TIME));
                    ps.addBatch();
                }
                index++;
            }
            ps.executeBatch();
        }
    }

    private static void seedTrainers(Connection c, LocalDate today) throws SQLException {
        String sql = "INSERT INTO trainers(full_name, specialty, phone, email, salary, joined_on, status) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Object[][] rows = {
                    {"Suresh Dias", "Strength & Conditioning", "0771230987", "suresh@musclehunters.lk", 95000.0, 420, "ACTIVE"},
                    {"Amaya Karunaratne", "Yoga & Mobility", "0712345670", "amaya@musclehunters.lk", 82000.0, 300, "ACTIVE"},
                    {"Rizwan Ahmed", "Boxing & HIIT", "0763456781", "rizwan.a@musclehunters.lk", 88000.0, 220, "ACTIVE"},
                    {"Tharaka Silva", "Nutrition Coaching", "0704567892", "tharaka@musclehunters.lk", 76000.0, 180, "ACTIVE"},
                    {"Malsha Perera", "CrossFit", "0775678903", "malsha@musclehunters.lk", 79000.0, 90, "INACTIVE"},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setDouble(5, (Double) r[4]);
                ps.setString(6, today.minusDays((Integer) r[5]).format(DATE));
                ps.setString(7, (String) r[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedEquipment(Connection c, LocalDate today) throws SQLException {
        String sql = "INSERT INTO equipment(name, category, quantity, condition, purchased_on) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            Object[][] rows = {
                    {"Power Rack", "Strength", 4, "Good", 700},
                    {"Olympic Barbell", "Strength", 10, "Good", 700},
                    {"Treadmill", "Cardio", 6, "Service Due", 900},
                    {"Rowing Machine", "Cardio", 3, "Good", 500},
                    {"Dumbbell Set (2.5–50kg)", "Free Weights", 2, "Good", 800},
                    {"Cable Crossover", "Strength", 2, "Needs Repair", 1100},
                    {"Assault Bike", "Cardio", 4, "Good", 260},
                    {"Leg Press", "Strength", 2, "Good", 600},
                    {"Kettlebell Set", "Functional", 12, "Good", 350},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setInt(3, (Integer) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, today.minusDays((Integer) r[4]).format(DATE));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void put(Connection c, String key, String value) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO settings(key, value) VALUES (?,?) ON CONFLICT(key) DO UPDATE SET value = excluded.value")) {
            ps.setString(1, key);
            ps.setString(2, value);
            ps.executeUpdate();
        }
    }

    private static int count(Connection c, String table) throws SQLException {
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
