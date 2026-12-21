package hrms;

import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class MainDashboard extends JFrame {

    private final HRManager hrManager;
    private final Runnable onLogout;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private final Map<String, UIStyle.RoundedButton> navButtons = new LinkedHashMap<>();
    private final Map<String, UIStyle.IconType> navIcons = new LinkedHashMap<>();

    private CompanyPanel companyPanel;
    private DepartmentPanel departmentPanel;
    private EmployeePanel employeePanel;
    private ProjectPanel projectPanel;
    private FinancePanel financePanel;

    private JLabel topAdminNameLabel;
    private JLabel bannerWelcomeLabel;
    private JLabel companiesCountLabel;
    private JLabel departmentsCountLabel;
    private JLabel employeesCountLabel;
    private JLabel activeProjectsCountLabel;
    private JLabel payrollSummaryLabel;

    private DefaultTableModel activeProjectsModel;
    private DepartmentDonutChart donutChart;
    private PayrollAreaChart payrollChart;
    private JTextArea reportArea;

    public MainDashboard(HRManager hrManager, Runnable onLogout) {
        this.hrManager = hrManager;
        this.onLogout = onLogout;

        setTitle("AL-AZHAR - Company Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        refreshAll();
        UIStyle.maximizeFrame(this);
        setVisible(true);
    }

    private void createUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_DARK);

        // ==================== LEFT SIDEBAR ====================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(242, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIStyle.BORDER_COLOR));

        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        logoWrap.setOpaque(false);
        logoWrap.setMaximumSize(new Dimension(242, 82));
        logoWrap.add(UIStyle.createLogoHeader(false));
        sidebar.add(logoWrap);

        sidebar.add(Box.createVerticalStrut(8));
        addNavItem(sidebar, "Dashboard", UIStyle.IconType.HOME, "DASHBOARD", true);
        addNavItem(sidebar, "Companies", UIStyle.IconType.BUILDING, "COMPANIES", false);
        addNavItem(sidebar, "Departments", UIStyle.IconType.SITEMAP, "DEPARTMENTS", false);
        addNavItem(sidebar, "Employees", UIStyle.IconType.USERS, "EMPLOYEES", false);
        addNavItem(sidebar, "Projects", UIStyle.IconType.BRIEFCASE, "PROJECTS", false);
        addNavItem(sidebar, "Finance & Payroll", UIStyle.IconType.WALLET, "FINANCE", false);
        addNavItem(sidebar, "Reports", UIStyle.IconType.CHART, "REPORTS", false);
        addNavItem(sidebar, "Settings", UIStyle.IconType.GEAR, "SETTINGS", false);

        sidebar.add(Box.createVerticalGlue());

        UIStyle.RoundedButton logoutBtn = new UIStyle.RoundedButton(
                "Logout", UIStyle.SIDEBAR_BG, new Color(56, 20, 32), UIStyle.DANGER, null, 10
        );
        logoutBtn.setIcon(new UIStyle.VectorIcon(UIStyle.IconType.LOGOUT, 17, UIStyle.DANGER));
        logoutBtn.setIconTextGap(12);
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setBorder(new EmptyBorder(10, 16, 10, 14));
        logoutBtn.setMaximumSize(new Dimension(212, 42));
        logoutBtn.setPreferredSize(new Dimension(212, 42));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            DataManager.saveData(hrManager);
            dispose();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));

        // ==================== TOP HEADER BAR ====================
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIStyle.SIDEBAR_BG);
        topBar.setPreferredSize(new Dimension(0, 58));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyle.BORDER_COLOR),
                new EmptyBorder(0, 22, 0, 24)
        ));

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 16));
        leftTitle.setOpaque(false);
        leftTitle.add(new JLabel(new UIStyle.VectorIcon(UIStyle.IconType.MENU, 18, UIStyle.TEXT_MUTED)));
        JLabel topTitle = new JLabel("Enterprise Company Management");
        topTitle.setFont(UIStyle.FONT_SUBHEADING);
        topTitle.setForeground(UIStyle.TEXT_WHITE);
        leftTitle.add(topTitle);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 11));
        rightInfo.setOpaque(false);
        rightInfo.add(new JLabel(new UIStyle.VectorIcon(UIStyle.IconType.BELL, 18, UIStyle.TEXT_MUTED)));
        rightInfo.add(UIStyle.createIconBadge(UIStyle.IconType.USER, 34, 17, new Color(34, 62, 112), UIStyle.TEXT_WHITE, true));

        JPanel adminBox = new JPanel();
        adminBox.setLayout(new BoxLayout(adminBox, BoxLayout.Y_AXIS));
        adminBox.setOpaque(false);

        topAdminNameLabel = new JLabel(hrManager.getAdminUsername());
        topAdminNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        topAdminNameLabel.setForeground(UIStyle.TEXT_WHITE);

        JLabel roleLbl = new JLabel("Managing Director");
        roleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        roleLbl.setForeground(UIStyle.GOLD);

        adminBox.add(topAdminNameLabel);
        adminBox.add(roleLbl);
        rightInfo.add(adminBox);

        topBar.add(leftTitle, BorderLayout.WEST);
        topBar.add(rightInfo, BorderLayout.EAST);

        // ==================== MAIN CONTENT PAGES ====================
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BG_DARK);

        companyPanel = new CompanyPanel(hrManager, this::refreshAll);
        departmentPanel = new DepartmentPanel(hrManager, this::refreshAll);
        employeePanel = new EmployeePanel(hrManager, this::refreshAll);
        projectPanel = new ProjectPanel(hrManager, this::refreshAll);
        financePanel = new FinancePanel(hrManager, this::refreshAll);

        contentPanel.add(createOverviewPanel(), "DASHBOARD");
        contentPanel.add(companyPanel, "COMPANIES");
        contentPanel.add(departmentPanel, "DEPARTMENTS");
        contentPanel.add(employeePanel, "EMPLOYEES");
        contentPanel.add(projectPanel, "PROJECTS");
        contentPanel.add(financePanel, "FINANCE");
        contentPanel.add(createReportsPanel(), "REPORTS");
        contentPanel.add(createSettingsPanel(), "SETTINGS");

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UIStyle.BG_DARK);
        rightContainer.add(topBar, BorderLayout.NORTH);
        rightContainer.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addNavItem(JPanel sidebar, String label, UIStyle.IconType iconType, String pageKey, boolean active) {
        UIStyle.RoundedButton btn = UIStyle.createNavButton(label, iconType, active);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> switchPage(pageKey));

        navButtons.put(pageKey, btn);
        navIcons.put(pageKey, iconType);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(5));
    }

    private void switchPage(String pageKey) {
        for (Map.Entry<String, UIStyle.RoundedButton> entry : navButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(pageKey);
            UIStyle.setNavActive(entry.getValue(), navIcons.get(entry.getKey()), isActive);
        }
        refreshAll();
        cardLayout.show(contentPanel, pageKey);
    }

    private JPanel createOverviewPanel() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(UIStyle.BG_DARK);
        wrapper.setBorder(new EmptyBorder(20, 24, 24, 24));

        // 1. Panoramic Night Skyline Banner
        UIStyle.SkylineBannerPanel banner = new UIStyle.SkylineBannerPanel();
        banner.setLayout(new BorderLayout());
        banner.setBorder(new EmptyBorder(20, 26, 20, 26));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        banner.setPreferredSize(new Dimension(1000, 108));

        JPanel leftText = new JPanel();
        leftText.setLayout(new BoxLayout(leftText, BoxLayout.Y_AXIS));
        leftText.setOpaque(false);

        bannerWelcomeLabel = new JLabel("Welcome Back, " + hrManager.getAdminUsername());
        bannerWelcomeLabel.setFont(UIStyle.FONT_TITLE);
        bannerWelcomeLabel.setForeground(UIStyle.TEXT_WHITE);

        JLabel subText = new JLabel("Enterprise Company Management  •  Real-Time Overview");
        subText.setFont(UIStyle.FONT_BODY);
        subText.setForeground(new Color(200, 218, 245));

        leftText.add(bannerWelcomeLabel);
        leftText.add(Box.createVerticalStrut(4));
        leftText.add(subText);

        UIStyle.RoundedPanel datePill = new UIStyle.RoundedPanel(
                12, new Color(14, 28, 56, 210), new Color(10, 22, 46, 215), new Color(62, 92, 146, 170)
        );
        datePill.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 9));
        datePill.add(new JLabel(new UIStyle.VectorIcon(UIStyle.IconType.CALENDAR, 17, UIStyle.CYAN_GLOW)));
        JLabel dateLbl = new JLabel(UIStyle.formatDateTime(LocalDateTime.now()));
        dateLbl.setFont(UIStyle.FONT_SMALL);
        dateLbl.setForeground(UIStyle.TEXT_WHITE);
        datePill.add(dateLbl);

        JPanel dateWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 14));
        dateWrap.setOpaque(false);
        dateWrap.add(datePill);

        banner.add(leftText, BorderLayout.WEST);
        banner.add(dateWrap, BorderLayout.EAST);

        // 2. 4 Glass KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        kpiRow.setPreferredSize(new Dimension(1000, 92));

        companiesCountLabel = new JLabel("0");
        departmentsCountLabel = new JLabel("0");
        employeesCountLabel = new JLabel("0");
        activeProjectsCountLabel = new JLabel("0");

        kpiRow.add(createKpiCard("Total Companies", companiesCountLabel, UIStyle.IconType.BUILDING, UIStyle.PRIMARY));
        kpiRow.add(createKpiCard("Total Departments", departmentsCountLabel, UIStyle.IconType.SITEMAP, UIStyle.PURPLE));
        kpiRow.add(createKpiCard("Total Employees", employeesCountLabel, UIStyle.IconType.USERS, UIStyle.GOLD));
        kpiRow.add(createKpiCard("Active Projects", activeProjectsCountLabel, UIStyle.IconType.BRIEFCASE, UIStyle.SUCCESS));

        // 3. Middle Charts Row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        chartsRow.setPreferredSize(new Dimension(1000, 240));

        donutChart = new DepartmentDonutChart();
        payrollChart = new PayrollAreaChart();

        payrollSummaryLabel = new JLabel("Total Payroll: 0.00 EGP  |  Avg: 0.00 EGP");
        payrollSummaryLabel.setFont(UIStyle.FONT_SMALL);
        payrollSummaryLabel.setForeground(UIStyle.GOLD);

        chartsRow.add(wrapChartCard("Department Budgets & Staff", null, donutChart));
        chartsRow.add(wrapChartCard("Company Payroll & Finance", payrollSummaryLabel, payrollChart));

        // 4. Bottom Row: Active Projects Table + Quick Actions
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomRow.setOpaque(false);
        bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        bottomRow.setPreferredSize(new Dimension(1000, 250));

        bottomRow.add(createActiveProjectsCard());
        bottomRow.add(createQuickActionsCard());

        wrapper.add(banner);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(kpiRow);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(chartsRow);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(bottomRow);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UIStyle.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(UIStyle.BG_DARK);
        container.add(scroll, BorderLayout.CENTER);
        return container;
    }

    private JPanel createKpiCard(String title, JLabel valLabel, UIStyle.IconType iconType, Color accent) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(
                14,
                new Color(18, 34, 66, 232),
                new Color(12, 24, 50, 238),
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 145)
        );
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(UIStyle.createIconBadge(
                iconType, 44, 21,
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45),
                accent, false
        ));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIStyle.FONT_SMALL);
        titleLbl.setForeground(UIStyle.TEXT_MUTED);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(UIStyle.TEXT_WHITE);

        textCol.add(Box.createVerticalGlue());
        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(valLabel);
        textCol.add(Box.createVerticalGlue());

        card.add(badgeWrap, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapChartCard(String title, JComponent rightHeader, JComponent body) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIStyle.FONT_SUBHEADING);
        titleLbl.setForeground(UIStyle.TEXT_WHITE);
        head.add(titleLbl, BorderLayout.WEST);

        if (rightHeader != null) {
            head.add(rightHeader, BorderLayout.EAST);
        }

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel createActiveProjectsCard() {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel titleLbl = new JLabel("Active Projects & Staff");
        titleLbl.setFont(UIStyle.FONT_SUBHEADING);
        titleLbl.setForeground(UIStyle.TEXT_WHITE);

        JButton viewAll = new JButton("View All →");
        viewAll.setFont(UIStyle.FONT_SMALL);
        viewAll.setForeground(UIStyle.CYAN_GLOW);
        viewAll.setContentAreaFilled(false);
        viewAll.setBorderPainted(false);
        viewAll.setFocusPainted(false);
        viewAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> switchPage("PROJECTS"));

        top.add(titleLbl, BorderLayout.WEST);
        top.add(viewAll, BorderLayout.EAST);

        activeProjectsModel = new DefaultTableModel(
                new String[]{"ID", "Project Name", "Department", "Team Size", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tbl = new JTable(activeProjectsModel);
        UIStyle.styleTable(tbl);
        tbl.setRowHeight(32);

        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIStyle.CARD_BG);

        card.add(top, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel createQuickActionsCard() {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setOpaque(false);
        head.add(new JLabel(new UIStyle.VectorIcon(UIStyle.IconType.BOLT, 16, UIStyle.CYAN_GLOW)));
        JLabel titleLbl = new JLabel("Quick Actions");
        titleLbl.setFont(UIStyle.FONT_SUBHEADING);
        titleLbl.setForeground(UIStyle.TEXT_WHITE);
        head.add(titleLbl);

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 12));
        grid.setOpaque(false);

        UIStyle.ActionTileButton addComp = new UIStyle.ActionTileButton(UIStyle.IconType.BUILDING, "Add Company", UIStyle.CYAN_GLOW, false);
        addComp.addActionListener(e -> {
            switchPage("COMPANIES");
            companyPanel.openAddCompanyDialog();
        });

        UIStyle.ActionTileButton addDept = new UIStyle.ActionTileButton(UIStyle.IconType.SITEMAP, "Add Dept", UIStyle.PURPLE, false);
        addDept.addActionListener(e -> {
            switchPage("DEPARTMENTS");
            departmentPanel.openAddDepartmentDialog();
        });

        UIStyle.ActionTileButton addEmp = new UIStyle.ActionTileButton(UIStyle.IconType.ADD_USER, "Add Employee", UIStyle.SUCCESS, false);
        addEmp.addActionListener(e -> {
            switchPage("EMPLOYEES");
            employeePanel.openAddEmployeeDialog();
        });

        UIStyle.ActionTileButton newProj = new UIStyle.ActionTileButton(UIStyle.IconType.BRIEFCASE, "New Project", UIStyle.GOLD, false);
        newProj.addActionListener(e -> {
            switchPage("PROJECTS");
            projectPanel.openAddProjectDialog();
        });

        UIStyle.ActionTileButton transfer = new UIStyle.ActionTileButton(UIStyle.IconType.ARROWS, "Transfer Staff", UIStyle.CYAN_GLOW, true);
        transfer.addActionListener(e -> openQuickTransferDialog());

        UIStyle.ActionTileButton reports = new UIStyle.ActionTileButton(UIStyle.IconType.DOCUMENT, "Reports", new Color(210, 224, 246), false);
        reports.addActionListener(e -> switchPage("REPORTS"));

        grid.add(addComp);
        grid.add(addDept);
        grid.add(addEmp);
        grid.add(newProj);
        grid.add(transfer);
        grid.add(reports);

        card.add(head, BorderLayout.NORTH);
        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private void openQuickTransferDialog() {
        ArrayList<Employee> employees = hrManager.getAllEmployees();
        ArrayList<Department> departments = hrManager.getAllDepartments();
        if (employees.isEmpty() || departments.size() < 2) {
            JOptionPane.showMessageDialog(
                    this,
                    "You need at least 1 employee and 2 departments to perform a transfer.",
                    "Transfer Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JComboBox<Employee> empCombo = new JComboBox<>(employees.toArray(new Employee[0]));
        JComboBox<Department> deptCombo = new JComboBox<>(departments.toArray(new Department[0]));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(430, 80));
        form.add(new JLabel("Select Employee:"));
        form.add(empCombo);
        form.add(new JLabel("Destination Department:"));
        form.add(deptCombo);

        if (JOptionPane.showConfirmDialog(this, form, "Quick Transfer Employee",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        Employee emp = (Employee) empCombo.getSelectedItem();
        Department dest = (Department) deptCombo.getSelectedItem();
        if (emp == null || dest == null) {
            return;
        }
        if (emp.getDepartment() == dest) {
            JOptionPane.showMessageDialog(this, "Employee is already in " + dest.getDepartmentName() + ".", "No Change", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (hrManager.transferEmployee(emp.getEmployeeId(), dest.getDepartmentId())) {
            DataManager.saveData(hrManager);
            refreshAll();
            JOptionPane.showMessageDialog(
                    this,
                    emp.getFullName() + " transferred to " + dest.getDepartmentName() + " successfully.",
                    "Transfer Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ==================== REPORTS PAGE ====================
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UIStyle.BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UIStyle.createHeading("Executive Company Reports"), BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        UIStyle.RoundedButton regenBtn = UIStyle.createSecondaryButton("Regenerate Report");
        regenBtn.addActionListener(e -> updateReportText());

        UIStyle.RoundedButton exportBtn = UIStyle.createPrimaryButton("Export to .txt File");
        exportBtn.addActionListener(e -> exportReportToFile());

        btns.add(regenBtn);
        btns.add(exportBtn);
        top.add(btns, BorderLayout.EAST);

        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        reportArea.setBackground(UIStyle.CARD_BG);
        reportArea.setForeground(UIStyle.TEXT_WHITE);
        reportArea.setCaretColor(UIStyle.TEXT_WHITE);

        JScrollPane sp = new JScrollPane(reportArea);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIStyle.CARD_BG);
        card.add(sp, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private void exportReportToFile() {
        updateReportText();
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Executive Report");
        chooser.setSelectedFile(new File("AL_AZHAR_Report.txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        try (FileWriter fw = new FileWriter(target)) {
            fw.write(reportArea.getText());
            JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully to:\n" + target.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==================== SETTINGS PAGE ====================
    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(UIStyle.BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        panel.add(UIStyle.createHeading("Executive Settings & Persistence"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        // Card 1: Update Admin Username & Password
        UIStyle.RoundedPanel credCard = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        credCard.setLayout(new BoxLayout(credCard, BoxLayout.Y_AXIS));
        credCard.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel cTitle = new JLabel("Update Admin Credentials");
        cTitle.setFont(UIStyle.FONT_SUBHEADING);
        cTitle.setForeground(UIStyle.TEXT_WHITE);
        cTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField userField = new JTextField(hrManager.getAdminUsername());
        UIStyle.styleTextField(userField);
        userField.setMaximumSize(new Dimension(380, 40));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField newPassField = new JPasswordField();
        UIStyle.styleTextField(newPassField);
        newPassField.setMaximumSize(new Dimension(380, 40));
        newPassField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPasswordField confirmPassField = new JPasswordField();
        UIStyle.styleTextField(confirmPassField);
        confirmPassField.setMaximumSize(new Dimension(380, 40));
        confirmPassField.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIStyle.RoundedButton updateCredBtn = UIStyle.createPrimaryButton("Save New Credentials");
        updateCredBtn.setMaximumSize(new Dimension(220, 42));
        updateCredBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateCredBtn.addActionListener(e -> {
            String newUser = userField.getText().trim();
            char[] p1 = newPassField.getPassword();
            char[] p2 = confirmPassField.getPassword();

            if (!Arrays.equals(p1, p2)) {
                Arrays.fill(p1, '\0');
                Arrays.fill(p2, '\0');
                JOptionPane.showMessageDialog(this, "Passwords do not match.", "Mismatch", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean ok = hrManager.updateAdminCredentials(newUser, p1);
            Arrays.fill(p1, '\0');
            Arrays.fill(p2, '\0');
            newPassField.setText("");
            confirmPassField.setText("");

            if (ok) {
                DataManager.saveData(hrManager);
                refreshAll();
                JOptionPane.showMessageDialog(this, "Admin credentials updated and saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Username cannot be empty and password must be at least 4 characters.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        credCard.add(cTitle);
        credCard.add(Box.createVerticalStrut(16));
        credCard.add(UIStyle.createFieldLabel("Admin Username"));
        credCard.add(Box.createVerticalStrut(6));
        credCard.add(userField);
        credCard.add(Box.createVerticalStrut(12));
        credCard.add(UIStyle.createFieldLabel("New Password (Min 4 Characters)"));
        credCard.add(Box.createVerticalStrut(6));
        credCard.add(newPassField);
        credCard.add(Box.createVerticalStrut(12));
        credCard.add(UIStyle.createFieldLabel("Confirm New Password"));
        credCard.add(Box.createVerticalStrut(6));
        credCard.add(confirmPassField);
        credCard.add(Box.createVerticalStrut(20));
        credCard.add(updateCredBtn);

        // Card 2: Serialization Storage Info
        UIStyle.RoundedPanel dataCard = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        dataCard.setLayout(new BoxLayout(dataCard, BoxLayout.Y_AXIS));
        dataCard.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel dTitle = new JLabel("Data Persistence (Java Serialization)");
        dTitle.setFont(UIStyle.FONT_SUBHEADING);
        dTitle.setForeground(UIStyle.TEXT_WHITE);
        dTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel fileInfo = new JLabel("<html><body style='width:340px;color:#98A8C2;'>"
                + "All Companies, Departments, Employees, Managers, and Projects are serialized automatically into:<br><br>"
                + "<b style='color:#EBB94E;'>" + DataManager.getDataFilePath() + "</b></body></html>");
        fileInfo.setFont(UIStyle.FONT_BODY);
        fileInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIStyle.RoundedButton saveNowBtn = UIStyle.createSuccessButton("Save Snapshot Now");
        saveNowBtn.setMaximumSize(new Dimension(240, 42));
        saveNowBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveNowBtn.addActionListener(e -> {
            if (DataManager.saveData(hrManager)) {
                JOptionPane.showMessageDialog(this, "Company data saved successfully to company_data.ser.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save company data.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dataCard.add(dTitle);
        dataCard.add(Box.createVerticalStrut(16));
        dataCard.add(fileInfo);
        dataCard.add(Box.createVerticalStrut(24));
        dataCard.add(saveNowBtn);

        grid.add(credCard);
        grid.add(dataCard);

        JPanel topAlign = new JPanel(new BorderLayout());
        topAlign.setOpaque(false);
        topAlign.add(grid, BorderLayout.NORTH);

        panel.add(topAlign, BorderLayout.CENTER);
        return panel;
    }

    // ==================== REFRESH ALL VIEWS ====================
    public void refreshAll() {
        topAdminNameLabel.setText(hrManager.getAdminUsername());
        bannerWelcomeLabel.setText("Welcome Back, " + hrManager.getAdminUsername());

        companiesCountLabel.setText(String.valueOf(hrManager.getTotalCompanies()));
        departmentsCountLabel.setText(String.valueOf(hrManager.getTotalDepartments()));
        employeesCountLabel.setText(String.valueOf(hrManager.getTotalEmployees()));
        activeProjectsCountLabel.setText(String.valueOf(hrManager.getActiveProjectsCount()));

        payrollSummaryLabel.setText(
                "Payroll: " + UIStyle.formatCurrency(hrManager.getTotalPayroll())
                + "  |  Avg: " + UIStyle.formatCurrency(hrManager.getAverageSalary())
        );

        activeProjectsModel.setRowCount(0);
        for (Project p : hrManager.getAllProjects()) {
            String deptName = (p.getDepartment() != null) ? p.getDepartment().getDepartmentName() : "-";
            activeProjectsModel.addRow(new Object[]{
                p.getProjectId(),
                p.getProjectName(),
                deptName,
                p.getTeamSize(),
                p.getStatus()
            });
        }

        donutChart.repaint();
        payrollChart.repaint();
        companyPanel.refreshData();
        departmentPanel.refreshData();
        employeePanel.refreshData();
        projectPanel.refreshData();
        financePanel.refreshData();
        updateReportText();
    }

    private void updateReportText() {
        if (reportArea == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("===================================================================\n");
        sb.append("             AL-AZHAR - ENTERPRISE EXECUTIVE REPORT                \n");
        sb.append("===================================================================\n");
        sb.append("Generated By      : ").append(hrManager.getAdminUsername()).append("\n");
        sb.append("Generated At      : ").append(UIStyle.formatDateTime(LocalDateTime.now())).append("\n\n");

        sb.append("--- ORGANIZATION SUMMARY ---\n");
        sb.append("Total Companies   : ").append(hrManager.getTotalCompanies()).append("\n");
        sb.append("Total Departments : ").append(hrManager.getTotalDepartments()).append("\n");
        sb.append("Total Employees   : ").append(hrManager.getTotalEmployees()).append("\n");
        sb.append("Total Projects    : ").append(hrManager.getTotalProjects())
                .append("  (Active: ").append(hrManager.getActiveProjectsCount()).append(")\n\n");

        sb.append("--- FINANCIAL SUMMARY ---\n");
        sb.append("Monthly Payroll   : ").append(UIStyle.formatCurrency(hrManager.getTotalPayroll())).append("\n");
        sb.append("Average Salary    : ").append(UIStyle.formatCurrency(hrManager.getAverageSalary())).append("\n");
        sb.append("Annual Payroll    : ").append(UIStyle.formatCurrency(hrManager.getTotalPayroll() * 12.0)).append("\n");
        sb.append("Projects Budgets  : ").append(UIStyle.formatCurrency(hrManager.getTotalProjectBudget())).append("\n\n");

        sb.append("--- EMPLOYEES & BUDGETS PER DEPARTMENT ---\n");
        for (Department d : hrManager.getAllDepartments()) {
            String compName = (d.getCompany() != null) ? d.getCompany().getCompanyName() : "-";
            sb.append(String.format("• %-8s | %-22s (%s) | Staff: %2d | Projects: %2d | Payroll: %s\n",
                    d.getDepartmentId(),
                    d.getDepartmentName(),
                    compName,
                    d.getEmployeeCount(),
                    d.getProjectCount(),
                    UIStyle.formatCurrency(d.getTotalPayroll())));
        }
        sb.append("===================================================================\n");

        reportArea.setText(sb.toString());
        reportArea.setCaretPosition(0);
    }

    // ==================== CUSTOM DONUT CHART ====================
    private class DepartmentDonutChart extends JPanel {
        private final Color[] palette = {
            UIStyle.PRIMARY, UIStyle.SUCCESS, UIStyle.GOLD, UIStyle.PURPLE, UIStyle.CYAN_GLOW, new Color(244, 114, 182)
        };

        DepartmentDonutChart() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            ArrayList<Department> depts = hrManager.getAllDepartments();
            int totalStaff = hrManager.getTotalEmployees();

            int size = Math.min(getHeight() - 18, 148);
            int x = 18;
            int y = (getHeight() - size) / 2;

            if (depts.isEmpty() || totalStaff == 0) {
                g2.setColor(UIStyle.BORDER_COLOR);
                g2.setStroke(new BasicStroke(20f));
                g2.drawOval(x + 10, y + 10, size - 20, size - 20);
            } else {
                int startAngle = 90;
                g2.setStroke(new BasicStroke(22f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < depts.size(); i++) {
                    int count = depts.get(i).getEmployeeCount();
                    if (count <= 0) {
                        continue;
                    }
                    int arc = (i == depts.size() - 1)
                            ? (90 - 360 - startAngle)
                            : -(int) Math.round((count * 360.0) / totalStaff);
                    g2.setColor(palette[i % palette.length]);
                    g2.drawArc(x + 11, y + 11, size - 22, size - 22, startAngle, arc);
                    startAngle += arc;
                }
            }

            g2.setColor(UIStyle.TEXT_WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            String centerVal = totalStaff + " Staff";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(centerVal, x + (size - fm.stringWidth(centerVal)) / 2, y + size / 2 + 5);

            int lx = x + size + 26;
            int ly = y + 22;
            int maxShow = Math.min(depts.size(), 5);
            for (int i = 0; i < maxShow; i++) {
                Department d = depts.get(i);
                g2.setColor(palette[i % palette.length]);
                g2.fillRoundRect(lx, ly - 10, 11, 11, 4, 4);

                g2.setColor(UIStyle.TEXT_WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String name = d.getDepartmentName();
                if (name.length() > 20) {
                    name = name.substring(0, 18) + "..";
                }
                g2.drawString(name + " (" + d.getEmployeeCount() + ")", lx + 18, ly);

                g2.setColor(UIStyle.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString("Budget: " + UIStyle.formatCurrency(d.getTotalProjectBudget()), lx + 18, ly + 14);
                ly += 30;
            }

            g2.dispose();
        }
    }

    // ==================== CUSTOM GLOWING AREA CHART ====================
    private class PayrollAreaChart extends JPanel {
        PayrollAreaChart() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            ArrayList<Department> depts = hrManager.getAllDepartments();
            int padL = 42;
            int padR = 24;
            int padT = 18;
            int padB = 32;
            int chartW = Math.max(60, getWidth() - padL - padR);
            int chartH = Math.max(60, getHeight() - padT - padB);
            int baseY = padT + chartH;

            g2.setColor(new Color(46, 72, 118, 90));
            g2.setStroke(new BasicStroke(1f));
            for (int i = 0; i <= 4; i++) {
                int gy = padT + (chartH * i) / 4;
                g2.drawLine(padL, gy, padL + chartW, gy);
            }

            if (depts.isEmpty()) {
                g2.setColor(UIStyle.TEXT_MUTED);
                g2.drawString("No department payroll data yet.", padL + 20, padT + chartH / 2);
                g2.dispose();
                return;
            }

            int n = Math.min(depts.size(), 6);
            double[] values = new double[n];
            String[] labels = new String[n];
            double maxVal = 1.0;

            for (int i = 0; i < n; i++) {
                Department d = depts.get(i);
                values[i] = d.getTotalPayroll();
                if (values[i] > maxVal) {
                    maxVal = values[i];
                }
                String lbl = d.getDepartmentName();
                labels[i] = lbl.length() > 11 ? lbl.substring(0, 10) + "." : lbl;
            }

            int[] px = new int[n];
            int[] py = new int[n];
            for (int i = 0; i < n; i++) {
                px[i] = padL + (n == 1 ? chartW / 2 : (chartW * i) / (n - 1));
                py[i] = baseY - (int) ((values[i] / maxVal) * (chartH - 14));
            }

            if (n >= 2) {
                Path2D area = new Path2D.Double();
                area.moveTo(px[0], baseY);
                for (int i = 0; i < n; i++) {
                    area.lineTo(px[i], py[i]);
                }
                area.lineTo(px[n - 1], baseY);
                area.closePath();

                g2.setPaint(new GradientPaint(
                        0, padT, new Color(40, 168, 255, 115),
                        0, baseY, new Color(24, 119, 242, 8)
                ));
                g2.fill(area);

                g2.setColor(UIStyle.CYAN_GLOW);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < n - 1; i++) {
                    g2.drawLine(px[i], py[i], px[i + 1], py[i + 1]);
                }
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < n; i++) {
                g2.setColor(UIStyle.TEXT_WHITE);
                g2.fillOval(px[i] - 4, py[i] - 4, 8, 8);
                g2.setColor(UIStyle.CYAN_GLOW);
                g2.drawOval(px[i] - 5, py[i] - 5, 10, 10);

                g2.setColor(UIStyle.TEXT_MUTED);
                g2.drawString(labels[i], px[i] - fm.stringWidth(labels[i]) / 2, baseY + 18);
            }

            g2.dispose();
        }
    }
}
