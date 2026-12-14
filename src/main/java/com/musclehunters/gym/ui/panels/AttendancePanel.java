package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.AttendanceDao;
import com.musclehunters.gym.dao.MemberDao;
import com.musclehunters.gym.model.Attendance;
import com.musclehunters.gym.model.Member;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/** Check members in and out, and review the register for any day. */
public class AttendancePanel extends JPanel implements Page {

    private final AttendanceDao attendanceDao = new AttendanceDao();
    private final MemberDao memberDao = new MemberDao();

    private final JTextField codeField = Ui.field();
    private final JTextField dateField = Ui.field(LocalDate.now().toString());
    private final JLabel message = Ui.label(" ", 12, Font.PLAIN, Ui.MUTED);
    private final JLabel insideCount = Ui.label("0", 30, Font.BOLD, Ui.TEXT);
    private final JLabel visitCount = Ui.muted("");
    private final DefaultTableModel model = Ui.model("Member", "Code", "Check in", "Check out", "Duration");
    private final JTable table = new JTable(model);
    private final List<Attendance> visitsOnScreen = new java.util.ArrayList<>();

    public AttendancePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));
        add(checkInCard(), BorderLayout.NORTH);
        add(registerCard(), BorderLayout.CENTER);
    }

    private JPanel checkInCard() {
        JPanel card = Ui.card(new BorderLayout(20, 0));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel title = Ui.sectionTitle("Front-desk check-in");
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel hint = Ui.muted("Enter the membership number (MH-1001) or the member's name.");
        hint.setAlignmentX(LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(4, 0, 14, 0));

        JPanel input = new JPanel();
        input.setOpaque(false);
        input.setLayout(new BoxLayout(input, BoxLayout.X_AXIS));
        codeField.setPreferredSize(new Dimension(280, 40));
        codeField.setMaximumSize(new Dimension(340, 40));
        input.add(codeField);
        input.add(Box.createHorizontalStrut(10));
        input.add(Ui.primary("Check in", this::checkIn));
        input.add(Box.createHorizontalStrut(16));
        input.add(message);
        input.setAlignmentX(LEFT_ALIGNMENT);
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        left.add(title);
        left.add(hint);
        left.add(input);

        JPanel inside = new JPanel();
        inside.setOpaque(false);
        inside.setLayout(new BoxLayout(inside, BoxLayout.Y_AXIS));
        JLabel caption = Ui.label("INSIDE NOW", 10, Font.BOLD, Ui.MUTED);
        caption.setAlignmentX(RIGHT_ALIGNMENT);
        insideCount.setForeground(Ui.SUCCESS);
        insideCount.setAlignmentX(RIGHT_ALIGNMENT);
        inside.add(caption);
        inside.add(insideCount);

        card.add(left, BorderLayout.CENTER);
        card.add(inside, BorderLayout.EAST);

        codeField.addActionListener(e -> checkIn());
        return card;
    }

    private JPanel registerCard() {
        JPanel card = Ui.card(new BorderLayout(0, 12));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));
        JLabel title = Ui.sectionTitle("Attendance register");
        title.setBorder(new EmptyBorder(0, 0, 0, 14));
        left.add(title);
        left.add(visitCount);
        head.add(left, BorderLayout.WEST);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        dateField.setPreferredSize(new Dimension(130, 36));
        dateField.setMaximumSize(new Dimension(130, 36));
        actions.add(dateField);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.secondary("Load", this::reload));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.secondary("Today", () -> {
            dateField.setText(LocalDate.now().toString());
            reload();
        }));
        actions.add(Box.createHorizontalStrut(8));
        actions.add(Ui.primary("Check out selected", this::checkOutSelected));
        head.add(actions, BorderLayout.EAST);

        Ui.styleTable(table);
        table.setRowHeight(40);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    checkOutSelected();
                }
            }
        });

        card.add(head, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void onShow() {
        codeField.requestFocusInWindow();
        reload();
    }

    private void reload() {
        try {
            LocalDate date;
            try {
                date = LocalDate.parse(dateField.getText().trim());
            } catch (DateTimeParseException e) {
                date = LocalDate.now();
                dateField.setText(date.toString());
            }
            List<Attendance> visits = attendanceDao.findByDate(date);
            visitsOnScreen.clear();
            visitsOnScreen.addAll(visits);
            model.setRowCount(0);
            for (Attendance visit : visits) {
                model.addRow(new Object[]{
                        visit.memberName(),
                        visit.memberCode(),
                        Ui.time(visit.checkIn()),
                        visit.stillInside() ? "In gym" : Ui.time(visit.checkOut()),
                        duration(visit)});
            }
            visitCount.setText(visits.size() + " visits on " + Ui.date(date));
            insideCount.setText(String.valueOf(attendanceDao.countInside()));
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private static String duration(Attendance visit) {
        if (visit.checkOut() == null) {
            return "—";
        }
        long minutes = Duration.between(visit.checkIn(), visit.checkOut()).toMinutes();
        return minutes / 60 + "h " + minutes % 60 + "m";
    }

    private void checkIn() {
        String query = codeField.getText().trim();
        if (query.isEmpty()) {
            show("Enter a membership number or name.", Ui.DANGER);
            return;
        }
        try {
            Optional<Member> byCode = memberDao.findByCode(query);
            Member member = byCode.orElse(null);
            if (member == null) {
                List<Member> matches = memberDao.findAll(query);
                matches.removeIf(m -> m.displayStatus().equals("EXPIRED"));
                if (matches.size() == 1) {
                    member = matches.get(0);
                } else if (matches.isEmpty()) {
                    show("No member found for \"" + query + "\".", Ui.DANGER);
                    return;
                } else {
                    show(matches.size() + " members match — enter the membership number.", Ui.WARN);
                    return;
                }
            }
            if (member.frozen()) {
                show(member.fullName() + "'s membership is frozen.", Ui.DANGER);
                return;
            }
            if (member.expired() && !Ui.confirm(this,
                    member.fullName() + "'s membership expired on " + Ui.date(member.expiryDate())
                            + ". Check in anyway?")) {
                return;
            }
            boolean added = attendanceDao.checkIn(member.id());
            if (added) {
                show(member.fullName() + " checked in.", Ui.SUCCESS);
                codeField.setText("");
                reload();
            } else {
                show(member.fullName() + " is already checked in.", Ui.WARN);
            }
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void checkOutSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Select a visit in the register to check the member out.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= visitsOnScreen.size()) {
            return;
        }
        Attendance visit = visitsOnScreen.get(modelRow);
        if (!visit.stillInside()) {
            Ui.info(this, "That visit is already closed.");
            return;
        }
        try {
            attendanceDao.checkOut(visit.id());
            reload();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void show(String text, java.awt.Color color) {
        message.setText(text);
        message.setForeground(color);
    }
}
