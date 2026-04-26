package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.WindowConstants;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String SECTION_DASHBOARD = "dashboard";
    public static final String SECTION_ATTENDANCE = "attendance";
    public static final String SECTION_PLANNER = "planner";
    public static final String SECTION_SYLLABUS = "syllabus";

    private final JToggleButton dashboardButton;
    private final JToggleButton attendanceButton;
    private final JToggleButton plannerButton;
    private final JToggleButton syllabusButton;
    private final JButton saveButton;
    private final JLabel sectionTitleLabel;
    private final JLabel sectionSubtitleLabel;
    private final JPanel contentPanel;
    private final CardLayout cardLayout;

    private final DashboardPanel dashboardPanel;
    private final AttendancePanel attendancePanel;
    private final PlannerPanel plannerPanel;
    private final SyllabusPanel syllabusPanel;

    public MainFrame() {
        super("BunkSafeNavigator");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1320, 840);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);

        dashboardPanel = new DashboardPanel();
        attendancePanel = new AttendancePanel();
        plannerPanel = new PlannerPanel();
        syllabusPanel = new SyllabusPanel();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(ThemeUtil.BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeUtil.PANEL);
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        sidebar.setPreferredSize(new Dimension(240, 0));

        JLabel brandLabel = UiFactory.createTitleLabel("BunkSafeNavigator");
        brandLabel.setFont(brandLabel.getFont().deriveFont(20f));
        JLabel subtitleLabel = UiFactory.createSubtitleLabel("Swing MVC desktop suite");

        dashboardButton = new JToggleButton("Dashboard");
        attendanceButton = new JToggleButton("Attendance");
        plannerButton = new JToggleButton("Planner");
        syllabusButton = new JToggleButton("Syllabus");
        saveButton = new JButton("Save Data");

        UiFactory.styleSidebarButton(dashboardButton);
        UiFactory.styleSidebarButton(attendanceButton);
        UiFactory.styleSidebarButton(plannerButton);
        UiFactory.styleSidebarButton(syllabusButton);
        UiFactory.stylePrimaryButton(saveButton);

        ButtonGroup navigationGroup = new ButtonGroup();
        navigationGroup.add(dashboardButton);
        navigationGroup.add(attendanceButton);
        navigationGroup.add(plannerButton);
        navigationGroup.add(syllabusButton);
        dashboardButton.setSelected(true);

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(subtitleLabel);
        sidebar.add(Box.createVerticalStrut(26));
        sidebar.add(dashboardButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(attendanceButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(plannerButton);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(syllabusButton);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(saveButton);

        JPanel header = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        sectionTitleLabel = UiFactory.createTitleLabel("Dashboard");
        sectionSubtitleLabel = UiFactory.createSubtitleLabel("Track performance, risk, and upcoming work.");
        header.add(sectionTitleLabel, BorderLayout.NORTH);
        header.add(sectionSubtitleLabel, BorderLayout.CENTER);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);
        contentPanel.add(dashboardPanel, SECTION_DASHBOARD);
        contentPanel.add(attendancePanel, SECTION_ATTENDANCE);
        contentPanel.add(plannerPanel, SECTION_PLANNER);
        contentPanel.add(syllabusPanel, SECTION_SYLLABUS);

        JPanel body = UiFactory.createPagePanel(new BorderLayout(16, 16));
        body.add(header, BorderLayout.NORTH);
        body.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    public void bindController(final AppController controller) {
        dashboardButton.addActionListener(e -> controller.onNavigateDashboard());
        attendanceButton.addActionListener(e -> controller.onNavigateAttendance());
        plannerButton.addActionListener(e -> controller.onNavigatePlanner());
        syllabusButton.addActionListener(e -> controller.onNavigateSyllabus());
        saveButton.addActionListener(e -> controller.onSaveRequested());

        attendancePanel.bindController(controller);
        plannerPanel.bindController(controller);
        syllabusPanel.bindController(controller);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.onWindowClosing();
            }
        });
    }

    public void showSection(String section) {
        cardLayout.show(contentPanel, section);
        if (SECTION_DASHBOARD.equals(section)) {
            dashboardButton.setSelected(true);
            sectionTitleLabel.setText("Dashboard");
            sectionSubtitleLabel.setText("Track performance, risk, and upcoming work.");
        } else if (SECTION_ATTENDANCE.equals(section)) {
            attendanceButton.setSelected(true);
            sectionTitleLabel.setText("Attendance");
            sectionSubtitleLabel.setText("Manage subjects, predictions, and safe bunk limits.");
        } else if (SECTION_PLANNER.equals(section)) {
            plannerButton.setSelected(true);
            sectionTitleLabel.setText("Planner");
            sectionSubtitleLabel.setText("Capture tasks and prioritize work across subjects.");
        } else if (SECTION_SYLLABUS.equals(section)) {
            syllabusButton.setSelected(true);
            sectionTitleLabel.setText("Syllabus");
            sectionSubtitleLabel.setText("Explore the syllabus tree, graph dependencies, and search topics.");
        }
    }

    public DashboardPanel getDashboardPanel() {
        return dashboardPanel;
    }

    public AttendancePanel getAttendancePanel() {
        return attendancePanel;
    }

    public PlannerPanel getPlannerPanel() {
        return plannerPanel;
    }

    public SyllabusPanel getSyllabusPanel() {
        return syllabusPanel;
    }
}
