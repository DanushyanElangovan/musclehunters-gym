package com.musclehunters.gym.ui.panels;

import com.musclehunters.gym.dao.AttendanceDao;
import com.musclehunters.gym.dao.DashboardDao;
import com.musclehunters.gym.dao.PaymentDao;
import com.musclehunters.gym.model.Attendance;
import com.musclehunters.gym.model.Member;
import com.musclehunters.gym.ui.BarChart;
import com.musclehunters.gym.ui.HBar;
import com.musclehunters.gym.ui.Page;
import com.musclehunters.gym.ui.Ui;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** First screen: membership health, revenue and floor activity at a glance. */
public class DashboardPanel extends JPanel implements Page {

    private final DashboardDao dashboardDao = new DashboardDao();
    private final PaymentDao paymentDao = new PaymentDao();
    private final AttendanceDao attendanceDao = new AttendanceDao();

    private final JPanel statRow = new JPanel(new GridLayout(1, 4, 14, 0));
    private final BarChart chart = new BarChart();
    private final JLabel revenueTotal = Ui.label("", 13, Font.BOLD, Ui.TEXT);
    private final JPanel planMix = new JPanel();
    private final JPanel renewals = new JPanel();
    private final DefaultTableModel liveModel = Ui.model("Member", "Code", "Check in", "Check out");
    private final JTable liveTable = new JTable(liveModel);

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(4, 4, 4, 4));

        statRow.setOpaque(false);
        add(statRow, BorderLayout.NORTH);
        add(middle(), BorderLayout.CENTER);
        add(bottom(), BorderLayout.SOUTH);
    }

    private JPanel middle() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);

        JPanel revenue = Ui.card(new BorderLayout(0, 6));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.sectionTitle("Revenue — last 6 months"), BorderLayout.WEST);
        head.add(revenueTotal, BorderLayout.EAST);
        revenue.add(head, BorderLayout.NORTH);
        chart.setPreferredSize(new Dimension(0, 210));
        revenue.add(chart, BorderLayout.CENTER);
        row.add(revenue);
        row.add(mix());
        return row;
    }

    private JPanel mix() {
        JPanel card = Ui.card(new BorderLayout(0, 14));
        card.add(Ui.sectionTitle("Plan mix"), BorderLayout.NORTH);
        planMix.setOpaque(false);
        planMix.setLayout(new BoxLayout(planMix, BoxLayout.Y_AXIS));
        card.add(planMix, BorderLayout.CENTER);
        return card;
    }

    private JPanel bottom() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 282));

        JPanel renewalsCard = Ui.card(new BorderLayout(0, 12));
        renewalsCard.add(Ui.sectionTitle("Renewals due this week"), BorderLayout.NORTH);
        renewals.setOpaque(false);
        renewals.setLayout(new BoxLayout(renewals, BoxLayout.Y_AXIS));
        renewalsCard.add(renewals, BorderLayout.CENTER);
        row.add(renewalsCard);

        JPanel live = Ui.card(new BorderLayout(0, 10));
        live.add(Ui.sectionTitle("Live at the gym"), BorderLayout.NORTH);
        Ui.styleTable(liveTable);
        liveTable.setRowHeight(36);
        int[] widths = {150, 90, 90, 90};
        for (int i = 0; i < widths.length; i++) {
            liveTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        live.add(Ui.scroll(liveTable), BorderLayout.CENTER);
        row.add(live);
        return row;
    }

    @Override
    public void onShow() {
        try {
            DashboardDao.Stats stats = dashboardDao.stats();
            buildStats(stats);

            Map<String, Double> revenue = paymentDao.revenueByMonth(6);
            chart.setData(revenue);
            List<Double> values = new ArrayList<>(revenue.values());
            double thisMonth = values.isEmpty() ? 0 : values.get(values.size() - 1);
            revenueTotal.setText(Ui.moneyShort(thisMonth) + " this month");

            buildPlanMix();
            buildRenewals();
            buildLive();
        } catch (RuntimeException e) {
            Ui.error(this, e.getMessage());
        }
    }

    private void buildStats(DashboardDao.Stats stats) {
        statRow.removeAll();
        statRow.add(Ui.statCard("Total members", String.valueOf(stats.totalMembers()),
                stats.activeMembers() + " active · " + stats.expiredMembers() + " expired", Ui.ACCENT));
        statRow.add(Ui.statCard("Revenue this month", Ui.moneyShort(stats.revenueThisMonth()),
                "From " + monthName() + " payments", Ui.SUCCESS));
        statRow.add(Ui.statCard("Check-ins today", String.valueOf(stats.visitsToday()),
                stats.insideNow() + " members inside now", Ui.WARN));
        statRow.add(Ui.statCard("Expiring in 7 days", String.valueOf(stats.expiringSoon()),
                stats.activeTrainers() + " active trainers", Ui.DANGER));
        statRow.revalidate();
        statRow.repaint();
    }

    private String monthName() {
        String month = java.time.LocalDate.now().getMonth().name().toLowerCase();
        return month.substring(0, 1).toUpperCase() + month.substring(1);
    }

    private void buildPlanMix() {
        planMix.removeAll();
        Map<String, Integer> plans = dashboardDao.planDistribution();
        int max = plans.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (Map.Entry<String, Integer> entry : plans.entrySet()) {
            planMix.add(planRow(entry.getKey(), entry.getValue(), max));
            planMix.add(Box.createVerticalStrut(12));
        }
        if (plans.isEmpty()) {
            planMix.add(Ui.muted("No plans configured yet."));
        }
        planMix.revalidate();
        planMix.repaint();
    }

    private JPanel planRow(String name, int count, int max) {
        JPanel wrap = new JPanel(new BorderLayout(0, 7));
        wrap.setOpaque(false);
        JPanel labels = new JPanel(new BorderLayout());
        labels.setOpaque(false);
        labels.add(Ui.label(name, 12, Font.PLAIN, Ui.TEXT), BorderLayout.WEST);
        labels.add(Ui.label(String.valueOf(count), 12, Font.BOLD, Ui.MUTED), BorderLayout.EAST);
        HBar bar = new HBar(max == 0 ? 0 : (double) count / max, Ui.ACCENT);
        bar.setPreferredSize(new Dimension(0, 8));
        wrap.add(labels, BorderLayout.NORTH);
        wrap.add(bar, BorderLayout.CENTER);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return wrap;
    }

    private void buildRenewals() {
        renewals.removeAll();
        List<Member> due = dashboardDao.expiringSoon(7, 5);
        if (due.isEmpty()) {
            renewals.add(Ui.muted("Nothing due in the next 7 days."));
        }
        for (Member member : due) {
            renewals.add(renewalRow(member));
            renewals.add(Box.createVerticalStrut(10));
        }
        renewals.revalidate();
        renewals.repaint();
    }

    private JPanel renewalRow(Member member) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel avatar = Ui.label(member.initials(), 11, Font.BOLD, Ui.ACCENT);
        avatar.setOpaque(true);
        avatar.setBackground(Ui.ACCENT_SOFT);
        avatar.setBorder(new EmptyBorder(8, 9, 8, 9));

        JPanel names = new JPanel();
        names.setOpaque(false);
        names.setLayout(new BoxLayout(names, BoxLayout.Y_AXIS));
        names.add(Ui.label(member.fullName(), 12, Font.BOLD, Ui.TEXT));
        names.add(Ui.label(member.code() + " · " + (member.planName() == null ? "No plan" : member.planName()),
                10, Font.PLAIN, Ui.MUTED));

        long days = member.daysLeft();
        JLabel left = Ui.label(days == 0 ? "today" : days + " days",
                11, Font.BOLD, days <= 1 ? Ui.DANGER : Ui.WARN);

        row.add(avatar, BorderLayout.WEST);
        row.add(names, BorderLayout.CENTER);
        row.add(left, BorderLayout.EAST);
        return row;
    }

    private void buildLive() {
        liveModel.setRowCount(0);
        for (Attendance visit : attendanceDao.recent(6)) {
            liveModel.addRow(new Object[]{
                    visit.memberName(),
                    visit.memberCode(),
                    Ui.time(visit.checkIn()),
                    visit.stillInside() ? "In gym" : Ui.time(visit.checkOut())});
        }
        if (liveModel.getRowCount() == 0) {
            liveModel.addRow(new Object[]{"No visits recorded yet", "", "", ""});
        }
    }
}
