# MuscleHunters Gym Management System

A desktop gym management application built for **MUSCLEHUNTERS GYM**, Colombo. It replaces
spreadsheets and paper registers with one place for member records, membership renewals,
front-desk check-in, payments and staff/equipment tracking.

The project is a ground-up rebuild of a Java Swing + JDBC gym management system, redesigned
around a modern dark interface, an embedded database that needs no setup, and a tested data layer.

![Dashboard](docs/screenshot-dashboard.png)

## Features

- **Staff sign-in** — accounts stored with salted PBKDF2-SHA256 password hashes, never plain text.
- **Dashboard** — membership health KPIs, six-month revenue chart, plan mix, upcoming renewals and live check-ins.
- **Members** — searchable directory, add/edit members, automatic expiry from plan duration, freeze/activate,
  renewal that extends from the current expiry and records the payment in one step, CSV export.
- **Attendance** — check in by membership number or name, open/close visits, duration per visit, register for any date.
- **Payments** — invoice numbering (`INV-YYYYMM-nnnn`), plan-defaulted amounts, monthly/year-to-date/all-time revenue, CSV export.
- **Membership plans** — create and edit packages; a package cannot be deleted while members are on it.
- **Trainers** — coaching staff records, specialties, payroll total.
- **Equipment** — inventory with quantity and maintenance condition.
- **Fitness tools** — BMI, BMR (Mifflin–St Jeor), TDEE and fat-loss/maintenance/muscle-gain calorie targets.
- **Gym settings** — gym profile (name, branch, currency, tagline) that rebrands the whole app, plus password change.

## Tech stack

| Layer | Choice |
| --- | --- |
| Language | Java 17 |
| UI | Swing, custom-painted components (no UI framework) |
| Database | SQLite via JDBC (`org.xerial:sqlite-jdbc`) |
| Build | Maven, shaded runnable JAR |

## Running it

Requires JDK 17+ and Maven.

```bash
mvn clean package
java -jar target/musclehunters-gym.jar
```

The SQLite database is created automatically at `data/musclehunters.db` on first launch and
seeded with demo members, plans, payments, attendance, trainers and equipment. Use a different
file with `-Dgym.db=/path/to/gym.db`.

**Demo login:** `admin` / `muscle123`

## Screens

| Members | Sign in |
| --- | --- |
| ![Members](docs/screenshot-members.png) | ![Login](docs/screenshot-login.png) |

## Design notes

- **Layered structure** — `model` records, `dao` data access (one class per aggregate, all SQL in
  prepared statements), `db` schema/seed/password hashing, `ui` screens and design system.
- **No SQL injection** — every query uses bound parameters, including the search filters.
- **Schema** — `plans`, `members`, `payments`, `attendance`, `trainers`, `equipment`, `users`, `settings`,
  with foreign keys from members/payments/attendance and indexes on expiry and payment dates.
- **Membership status is derived**, not stored: `ACTIVE`, `EXPIRING` (≤ 7 days), `EXPIRED`, `FROZEN`.
- **UI system** — a single `Ui` class owns the palette, typography, rounded cards, table renderers and
  status pills, so screens stay consistent and layout code stays short.
- **Money and dates** are formatted centrally, and the currency symbol comes from gym settings.

## Project layout

```
src/main/java/com/musclehunters/gym
├── Main.java              application entry point
├── db/                    connection, schema, demo seed, PBKDF2 hashing
├── model/                 Plan, Member, Payment, Attendance, Trainer, Equipment
├── dao/                   PlanDao, MemberDao, PaymentDao, AttendanceDao, TrainerDao,
│                          EquipmentDao, UserDao, SettingsDao, DashboardDao
├── ui/                    Ui design system, MainFrame, LoginFrame, BarChart, HBar, Page
│   ├── panels/            Dashboard, Members, Attendance, Payments, Trainers, Equipment,
│   │                      Tools, Settings
│   └── dialogs/           member, renewal, payment, plan, trainer, equipment forms
└── util/                  CsvExporter
```

## Possible next steps

- Receipt printing / PDF invoices for members.
- Photo capture on member profiles.
- Role-based access (manager vs. front desk) with an audit log.
