package hrms;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class EmployeePortal extends JFrame {

    private final HRManager hrManager;
    private final Employee employee;
    private final Runnable onLogout;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private final Map<String, UIStyle.RoundedButton> navButtons = new LinkedHashMap<>();
    private final Map<String, UIStyle.IconType> navIcons = new LinkedHashMap<>();

    private boolean salaryHidden = false;
    private JLabel heroSalaryLabel;
    private JLabel salaryPageMonthlyLabel;
    private JLabel salaryPageAnnualLabel;
    private JLabel salaryPageDeptAvgLabel;

    private JLabel profPhoneVal;
    private JLabel profEmailVal;
    private JPanel hierarchyPanel;
    private JPanel assignedProjectsPanel;

    private DefaultTableModel projectsTableModel;
    private DefaultTableModel teamTableModel;

    public EmployeePortal(HRManager hrManager, Employee employee, Runnable onLogout) {
        this.hrManager = hrManager;
        this.employee = employee;
        this.onLogout = onLogout;

        setTitle("AL-AZHAR - Employee Staff Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        refreshAll();
        UIStyle.maximizeFrame(this);
        setVisible(true);
    }

    private void createUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIStyle.BG_DARK);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIStyle.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIStyle.BORDER_COLOR));

        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 20));
        logoWrap.setOpaque(false);
        logoWrap.setMaximumSize(new Dimension(240, 82));
        logoWrap.add(UIStyle.createLogoHeader(false));
        sidebar.add(logoWrap);

        sidebar.add(Box.createVerticalStrut(8));
        addNavItem(sidebar, "My Portal", UIStyle.IconType.HOME, "PORTAL", true);
        addNavItem(sidebar, "My Profile", UIStyle.IconType.USER, "PROFILE", false);
        addNavItem(sidebar, "My Projects", UIStyle.IconType.BRIEFCASE, "PROJECTS", false);
        addNavItem(sidebar, "My Team", UIStyle.IconType.USERS, "TEAM", false);
        addNavItem(sidebar, "Salary & Payroll", UIStyle.IconType.WALLET, "SALARY", false);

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
        JLabel topTitle = new JLabel("Employee Staff Portal");
        topTitle.setFont(UIStyle.FONT_SUBHEADING);
        topTitle.setForeground(UIStyle.TEXT_WHITE);
        leftTitle.add(topTitle);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 11));
        rightInfo.setOpaque(false);
        rightInfo.add(new JLabel(new UIStyle.VectorIcon(UIStyle.IconType.BELL, 18, UIStyle.TEXT_MUTED)));
        rightInfo.add(UIStyle.createIconBadge(UIStyle.IconType.USER, 34, 17, new Color(34, 62, 112), UIStyle.TEXT_WHITE, true));

        String deptName = (employee.getDepartment() != null) ? employee.getDepartment().getDepartmentName() : "Unassigned";
        JPanel userBox = new JPanel();
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setOpaque(false);

        JLabel nameLbl = new JLabel(employee.getFullName());
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLbl.setForeground(UIStyle.TEXT_WHITE);

        JLabel subLbl = new JLabel(employee.getJobTitle() + "  •  " + deptName);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(UIStyle.TEXT_MUTED);

        userBox.add(nameLbl);
        userBox.add(subLbl);
        rightInfo.add(userBox);

        topBar.add(leftTitle, BorderLayout.WEST);
        topBar.add(rightInfo, BorderLayout.EAST);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UIStyle.BG_DARK);

        contentPanel.add(createPortalOverview(), "PORTAL");
        contentPanel.add(createProfilePage(), "PROFILE");
        contentPanel.add(createProjectsPage(), "PROJECTS");
        contentPanel.add(createTeamPage(), "TEAM");
        contentPanel.add(createSalaryPage(), "SALARY");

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
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void switchPage(String pageKey) {
        for (Map.Entry<String, UIStyle.RoundedButton> entry : navButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(pageKey);
            UIStyle.setNavActive(entry.getValue(), navIcons.get(entry.getKey()), isActive);
        }
        refreshAll();
        cardLayout.show(contentPanel, pageKey);
    }

    private JPanel createPortalOverview() {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(UIStyle.BG_DARK);
        wrapper.setBorder(new EmptyBorder(20, 24, 24, 24));

        UIStyle.SkylineBannerPanel banner = new UIStyle.SkylineBannerPanel();
        banner.setLayout(new BorderLayout());
        banner.setBorder(new EmptyBorder(20, 26, 20, 26));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        banner.setPreferredSize(new Dimension(1000, 108));

        JPanel leftText = new JPanel();
        leftText.setLayout(new BoxLayout(leftText, BoxLayout.Y_AXIS));
        leftText.setOpaque(false);

        JLabel welcomeLbl = new JLabel("Welcome Back, " + employee.getFullName() + " — " + employee.getJobTitle());
        welcomeLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLbl.setForeground(UIStyle.TEXT_WHITE);

        JLabel portalSub = new JLabel("Employee Staff Portal  •  ID: " + employee.getEmployeeId());
        portalSub.setFont(UIStyle.FONT_BODY);
        portalSub.setForeground(new Color(200, 218, 245));

        leftText.add(welcomeLbl);
        leftText.add(Box.createVerticalStrut(4));
        leftText.add(portalSub);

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

        UIStyle.RoundedPanel heroCard = new UIStyle.RoundedPanel(
                16, new Color(22, 42, 78, 232), new Color(14, 28, 56, 238), new Color(64, 114, 192, 180)
        );
        heroCard.setLayout(new BorderLayout());
        heroCard.setBorder(new EmptyBorder(18, 24, 18, 24));
        heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        heroCard.setPreferredSize(new Dimension(1000, 102));

        String deptName = (employee.getDepartment() != null) ? employee.getDepartment().getDepartmentName() : "Unassigned";
        String compName = (employee.getDepartment() != null && employee.getDepartment().getCompany() != null)
                ? employee.getDepartment().getCompany().getCompanyName() : "Unassigned";

        JPanel leftHero = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        leftHero.setOpaque(false);
        leftHero.add(UIStyle.createIconBadge(UIStyle.IconType.BUILDING, 46, 22, new Color(34, 88, 178, 125), UIStyle.CYAN_GLOW, false));

        JPanel leftHeroText = new JPanel();
        leftHeroText.setLayout(new BoxLayout(leftHeroText, BoxLayout.Y_AXIS));
        leftHeroText.setOpaque(false);

        JLabel deptLabel = new JLabel("Department");
        deptLabel.setFont(UIStyle.FONT_SMALL);
        deptLabel.setForeground(UIStyle.TEXT_MUTED);

        JLabel deptValue = new JLabel(deptName + "  •  " + compName);
        deptValue.setFont(new Font("Segoe UI", Font.BOLD, 17));
        deptValue.setForeground(UIStyle.TEXT_WHITE);

        leftHeroText.add(deptLabel);
        leftHeroText.add(Box.createVerticalStrut(4));
        leftHeroText.add(deptValue);
        leftHero.add(leftHeroText);

        JPanel rightHero = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 4));
        rightHero.setOpaque(false);

        JPanel salBox = new JPanel();
        salBox.setLayout(new BoxLayout(salBox, BoxLayout.Y_AXIS));
        salBox.setOpaque(false);

        JLabel salTitle = new JLabel("Monthly Salary");
        salTitle.setFont(UIStyle.FONT_SMALL);
        salTitle.setForeground(UIStyle.TEXT_MUTED);
        salTitle.setAlignmentX(Component.RIGHT_ALIGNMENT);

        heroSalaryLabel = new JLabel(UIStyle.formatCurrency(employee.getSalary()));
        heroSalaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heroSalaryLabel.setForeground(UIStyle.GOLD);
        heroSalaryLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);

        salBox.add(salTitle);
        salBox.add(Box.createVerticalStrut(2));
        salBox.add(heroSalaryLabel);

        UIStyle.RoundedButton eyeBtn = new UIStyle.RoundedButton(
                "", new Color(24, 44, 82), new Color(36, 66, 118), UIStyle.TEXT_WHITE, UIStyle.BORDER_COLOR, 20
        );
        eyeBtn.setIcon(new UIStyle.VectorIcon(UIStyle.IconType.EYE, 18, UIStyle.TEXT_WHITE));
        eyeBtn.setPreferredSize(new Dimension(42, 42));
        eyeBtn.setBorder(new EmptyBorder(0, 0, 0, 0));
        eyeBtn.addActionListener(e -> {
            salaryHidden = !salaryHidden;
            eyeBtn.setIcon(new UIStyle.VectorIcon(salaryHidden ? UIStyle.IconType.EYE_OFF : UIStyle.IconType.EYE, 18, UIStyle.TEXT_WHITE));
            updateSalaryLabels();
        });

        rightHero.add(salBox);
        rightHero.add(eyeBtn);

        heroCard.add(leftHero, BorderLayout.WEST);
        heroCard.add(rightHero, BorderLayout.EAST);

        JPanel actionsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        actionsRow.setOpaque(false);
        actionsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        actionsRow.setPreferredSize(new Dimension(1000, 96));

        UIStyle.ActionTileButton profTile = new UIStyle.ActionTileButton(UIStyle.IconType.USER, "My Profile", UIStyle.CYAN_GLOW, false);
        profTile.addActionListener(e -> switchPage("PROFILE"));

        UIStyle.ActionTileButton projTile = new UIStyle.ActionTileButton(UIStyle.IconType.BRIEFCASE, "My Projects", UIStyle.GOLD, false);
        projTile.addActionListener(e -> switchPage("PROJECTS"));

        UIStyle.ActionTileButton teamTile = new UIStyle.ActionTileButton(UIStyle.IconType.USERS, "My Team", UIStyle.SUCCESS, false);
        teamTile.addActionListener(e -> switchPage("TEAM"));

        UIStyle.ActionTileButton editTile = new UIStyle.ActionTileButton(UIStyle.IconType.GEAR, "Update Contact Info", UIStyle.PURPLE, false);
        editTile.addActionListener(e -> openEditContactDialog());

        actionsRow.add(profTile);
        actionsRow.add(projTile);
        actionsRow.add(teamTile);
        actionsRow.add(editTile);

        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomGrid.setOpaque(false);
        bottomGrid.setPreferredSize(new Dimension(1000, 260));

        hierarchyPanel = new JPanel();
        hierarchyPanel.setLayout(new BoxLayout(hierarchyPanel, BoxLayout.Y_AXIS));
        hierarchyPanel.setOpaque(false);

        assignedProjectsPanel = new JPanel();
        assignedProjectsPanel.setLayout(new BoxLayout(assignedProjectsPanel, BoxLayout.Y_AXIS));
        assignedProjectsPanel.setOpaque(false);

        bottomGrid.add(wrapSectionCard("Direct Manager & Hierarchy", hierarchyPanel, null));
        bottomGrid.add(wrapSectionCard("Assigned Projects & Team", assignedProjectsPanel, () -> switchPage("PROJECTS")));

        wrapper.add(banner);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(heroCard);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(actionsRow);
        wrapper.add(Box.createVerticalStrut(16));
        wrapper.add(bottomGrid);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(UIStyle.BG_DARK);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(UIStyle.BG_DARK);
        container.add(scroll, BorderLayout.CENTER);
        return container;
    }

    private JPanel wrapSectionCard(String title, JPanel listContainer, Runnable viewAllAction) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIStyle.FONT_SUBHEADING);
        titleLbl.setForeground(UIStyle.TEXT_WHITE);
        top.add(titleLbl, BorderLayout.WEST);

        if (viewAllAction != null) {
            JButton viewAll = new JButton("View All →");
            viewAll.setFont(UIStyle.FONT_SMALL);
            viewAll.setForeground(UIStyle.CYAN_GLOW);
            viewAll.setContentAreaFilled(false);
            viewAll.setBorderPainted(false);
            viewAll.setFocusPainted(false);
            viewAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
            viewAll.addActionListener(e -> viewAllAction.run());
            top.add(viewAll, BorderLayout.EAST);
        }

        JScrollPane sp = new JScrollPane(listContainer);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);

        card.add(top, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel createProfilePage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UIStyle.BG_DARK);
        page.setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UIStyle.createHeading("My Profile"), BorderLayout.WEST);

        UIStyle.RoundedButton editBtn = UIStyle.createPrimaryButton("Update Contact Info");
        editBtn.addActionListener(e -> openEditContactDialog());
        top.add(editBtn, BorderLayout.EAST);

        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(18, UIStyle.CARD_BG);
        card.setLayout(new GridLayout(9, 2, 16, 14));
        card.setBorder(new EmptyBorder(26, 30, 26, 30));
        card.setPreferredSize(new Dimension(640, 410));

        String deptName = (employee.getDepartment() != null) ? employee.getDepartment().getDepartmentName() : "-";
        String compName = (employee.getDepartment() != null && employee.getDepartment().getCompany() != null)
                ? employee.getDepartment().getCompany().getCompanyName() : "-";
        String mgrName = (employee.getManager() != null)
                ? employee.getManager().getFullName() + " (" + employee.getManager().getEmployeeId() + ")" : "None";

        profPhoneVal = createProfileValue(employee.getPhone());
        profEmailVal = createProfileValue(employee.getEmail());

        card.add(UIStyle.createMutedLabel("Employee ID"));
        card.add(createProfileValue(employee.getEmployeeId()));
        card.add(UIStyle.createMutedLabel("Full Name"));
        card.add(createProfileValue(employee.getFullName()));
        card.add(UIStyle.createMutedLabel("National ID"));
        card.add(createProfileValue(employee.getNationalId()));
        card.add(UIStyle.createMutedLabel("Job Title"));
        card.add(createProfileValue(employee.getJobTitle()));
        card.add(UIStyle.createMutedLabel("Department"));
        card.add(createProfileValue(deptName));
        card.add(UIStyle.createMutedLabel("Company"));
        card.add(createProfileValue(compName));
        card.add(UIStyle.createMutedLabel("Direct Manager"));
        card.add(createProfileValue(mgrName));
        card.add(UIStyle.createMutedLabel("Phone Number"));
        card.add(profPhoneVal);
        card.add(UIStyle.createMutedLabel("Email Address"));
        card.add(profEmailVal);

        JPanel align = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        align.setOpaque(false);
        align.add(card);

        page.add(top, BorderLayout.NORTH);
        page.add(align, BorderLayout.CENTER);
        return page;
    }

    private JLabel createProfileValue(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIStyle.FONT_BOLD);
        lbl.setForeground(UIStyle.TEXT_WHITE);
        return lbl;
    }

    private JPanel createProjectsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UIStyle.BG_DARK);
        page.setBorder(new EmptyBorder(24, 24, 24, 24));

        page.add(UIStyle.createHeading("My Assigned Projects"), BorderLayout.NORTH);

        projectsTableModel = new DefaultTableModel(
                new String[]{"Project ID", "Project Name", "Department", "Status", "Team Size", "Deadline"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tbl = new JTable(projectsTableModel);
        UIStyle.styleTable(tbl);

        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIStyle.CARD_BG);
        card.add(sp, BorderLayout.CENTER);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createTeamPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UIStyle.BG_DARK);
        page.setBorder(new EmptyBorder(24, 24, 24, 24));

        String deptName = (employee.getDepartment() != null) ? employee.getDepartment().getDepartmentName() : "Department";
        page.add(UIStyle.createHeading("My Team — " + deptName), BorderLayout.NORTH);

        teamTableModel = new DefaultTableModel(
                new String[]{"Employee ID", "Full Name", "Job Title", "Email", "Phone", "Direct Manager"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tbl = new JTable(teamTableModel);
        UIStyle.styleTable(tbl);

        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIStyle.CARD_BG);
        card.add(sp, BorderLayout.CENTER);

        page.add(card, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSalaryPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UIStyle.BG_DARK);
        page.setBorder(new EmptyBorder(24, 26, 24, 26));

        page.add(UIStyle.createHeading("Salary & Payroll Summary"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(900, 120));

        salaryPageMonthlyLabel = new JLabel("-");
        salaryPageAnnualLabel = new JLabel("-");
        salaryPageDeptAvgLabel = new JLabel("-");

        cards.add(createSalaryCard("Monthly Salary", salaryPageMonthlyLabel, UIStyle.GOLD));
        cards.add(createSalaryCard("Annual Gross Salary", salaryPageAnnualLabel, UIStyle.SUCCESS));
        cards.add(createSalaryCard("Department Avg. Salary", salaryPageDeptAvgLabel, UIStyle.CYAN_GLOW));

        JPanel topWrap = new JPanel(new BorderLayout(0, 18));
        topWrap.setOpaque(false);
        topWrap.add(cards, BorderLayout.NORTH);

        UIStyle.RoundedPanel noteCard = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        noteCard.setLayout(new GridLayout(3, 2, 12, 12));
        noteCard.setBorder(new EmptyBorder(22, 24, 22, 24));
        noteCard.setPreferredSize(new Dimension(600, 140));

        noteCard.add(UIStyle.createMutedLabel("Hire Date"));
        noteCard.add(createProfileValue(employee.getHireDate()));
        noteCard.add(UIStyle.createMutedLabel("Job Title"));
        noteCard.add(createProfileValue(employee.getJobTitle()));
        noteCard.add(UIStyle.createMutedLabel("Payment Schedule"));
        noteCard.add(createProfileValue("Monthly Payroll Cycle"));

        JPanel align = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        align.setOpaque(false);
        align.add(noteCard);
        topWrap.add(align, BorderLayout.CENTER);

        page.add(topWrap, BorderLayout.CENTER);
        return page;
    }

    private JPanel createSalaryCard(String title, JLabel valLabel, Color accent) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(
                14, UIStyle.CARD_BG, UIStyle.CARD_LIGHT,
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 150)
        );
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(20, 22, 20, 22));

        JLabel tLbl = new JLabel(title);
        tLbl.setFont(UIStyle.FONT_BODY);
        tLbl.setForeground(UIStyle.TEXT_MUTED);

        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLabel.setForeground(accent);

        card.add(tLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(valLabel);
        return card;
    }

    private void openEditContactDialog() {
        JTextField phoneField = new JTextField(employee.getPhone());
        JTextField emailField = new JTextField(employee.getEmail());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(400, 90));
        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);
        form.add(new JLabel("Email Address:"));
        form.add(emailField);

        if (JOptionPane.showConfirmDialog(this, form, "Update Contact Information",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        String oldPhone = employee.getPhone();
        String oldEmail = employee.getEmail();

        try {
            employee.setPhone(phoneField.getText().trim());
            employee.setEmail(emailField.getText().trim());
            DataManager.saveData(hrManager);
            refreshAll();
            JOptionPane.showMessageDialog(this, "Contact information updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            employee.setPhone(oldPhone);
            employee.setEmail(oldEmail);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSalaryLabels() {
        if (salaryHidden) {
            heroSalaryLabel.setText("•••••• EGP");
            salaryPageMonthlyLabel.setText("•••••• EGP");
            salaryPageAnnualLabel.setText("•••••• EGP");
        } else {
            heroSalaryLabel.setText(UIStyle.formatCurrency(employee.getSalary()));
            salaryPageMonthlyLabel.setText(UIStyle.formatCurrency(employee.getSalary()));
            salaryPageAnnualLabel.setText(UIStyle.formatCurrency(employee.getSalary() * 12.0));
        }

        double deptAvg = 0.0;
        if (employee.getDepartment() != null && employee.getDepartment().getEmployeeCount() > 0) {
            deptAvg = employee.getDepartment().getTotalPayroll() / employee.getDepartment().getEmployeeCount();
        }
        salaryPageDeptAvgLabel.setText(UIStyle.formatCurrency(deptAvg));
    }

    public void refreshAll() {
        updateSalaryLabels();
        profPhoneVal.setText(employee.getPhone());
        profEmailVal.setText(employee.getEmail());

        hierarchyPanel.removeAll();
        Employee mgr = employee.getManager();
        if (mgr != null) {
            hierarchyPanel.add(createHierarchyRow("Reporting To (Direct Manager)",
                    mgr.getFullName() + "  (" + mgr.getEmployeeId() + ")",
                    mgr.getJobTitle() + "  •  " + mgr.getEmail(), UIStyle.GOLD));
        } else {
            hierarchyPanel.add(createHierarchyRow("Reporting To",
                    "Executive Leadership / Top-Level",
                    "No direct manager assigned", UIStyle.TEXT_MUTED));
        }
        hierarchyPanel.add(Box.createVerticalStrut(10));

        int reportsCount = 0;
        for (Employee other : hrManager.getAllEmployees()) {
            if (other.getManager() == employee) {
                reportsCount++;
                hierarchyPanel.add(createHierarchyRow("Direct Report",
                        other.getFullName() + "  (" + other.getEmployeeId() + ")",
                        other.getJobTitle(), UIStyle.CYAN_GLOW));
                hierarchyPanel.add(Box.createVerticalStrut(8));
            }
        }
        if (reportsCount == 0) {
            JLabel noneLbl = UIStyle.createMutedLabel("Direct Reports: None");
            noneLbl.setBorder(new EmptyBorder(4, 4, 0, 0));
            hierarchyPanel.add(noneLbl);
        }
        hierarchyPanel.revalidate();
        hierarchyPanel.repaint();

        ArrayList<Project> myProjects = hrManager.getProjectsByEmployee(employee.getEmployeeId());
        assignedProjectsPanel.removeAll();
        projectsTableModel.setRowCount(0);

        if (myProjects.isEmpty()) {
            assignedProjectsPanel.add(UIStyle.createMutedLabel("You are not assigned to any projects yet."));
        } else {
            for (Project p : myProjects) {
                String dName = (p.getDepartment() != null) ? p.getDepartment().getDepartmentName() : "-";
                projectsTableModel.addRow(new Object[]{
                    p.getProjectId(), p.getProjectName(), dName, p.getStatus(), p.getTeamSize(), p.getDeadline()
                });

                UIStyle.RoundedPanel row = new UIStyle.RoundedPanel(12, UIStyle.CARD_LIGHT);
                row.setLayout(new BorderLayout(10, 0));
                row.setBorder(new EmptyBorder(10, 14, 10, 14));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                JPanel left = new JPanel();
                left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
                left.setOpaque(false);

                JLabel pName = new JLabel(p.getProjectName() + "  (" + p.getProjectId() + ")");
                pName.setFont(UIStyle.FONT_BOLD);
                pName.setForeground(UIStyle.TEXT_WHITE);

                JLabel pSub = new JLabel("Team: " + p.getTeamSize() + " members  •  Due: " + p.getDeadline());
                pSub.setFont(UIStyle.FONT_SMALL);
                pSub.setForeground(UIStyle.TEXT_MUTED);

                left.add(pName);
                left.add(pSub);

                JLabel statusLbl = new JLabel(p.getStatus());
                statusLbl.setFont(UIStyle.FONT_BOLD);
                statusLbl.setForeground("Active".equalsIgnoreCase(p.getStatus()) ? UIStyle.SUCCESS : UIStyle.GOLD);

                row.add(left, BorderLayout.WEST);
                row.add(statusLbl, BorderLayout.EAST);

                assignedProjectsPanel.add(row);
                assignedProjectsPanel.add(Box.createVerticalStrut(10));
            }
        }
        assignedProjectsPanel.revalidate();
        assignedProjectsPanel.repaint();

        teamTableModel.setRowCount(0);
        if (employee.getDepartment() != null) {
            for (Employee peer : employee.getDepartment().getEmployees()) {
                String peerMgr = (peer.getManager() != null) ? peer.getManager().getFullName() : "None";
                teamTableModel.addRow(new Object[]{
                    peer.getEmployeeId(),
                    peer.getFullName(),
                    peer.getJobTitle(),
                    peer.getEmail(),
                    peer.getPhone(),
                    peerMgr
                });
            }
        }
    }

    private JPanel createHierarchyRow(String tag, String mainText, String subText, Color accent) {
        UIStyle.RoundedPanel row = new UIStyle.RoundedPanel(12, UIStyle.CARD_LIGHT);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(UIStyle.createIconBadge(
                UIStyle.IconType.USER, 36, 18,
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 42),
                accent, true
        ));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel tagLbl = new JLabel(tag);
        tagLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tagLbl.setForeground(accent);

        JLabel nameLbl = new JLabel(mainText);
        nameLbl.setFont(UIStyle.FONT_BOLD);
        nameLbl.setForeground(UIStyle.TEXT_WHITE);

        JLabel subLbl = new JLabel(subText);
        subLbl.setFont(UIStyle.FONT_SMALL);
        subLbl.setForeground(UIStyle.TEXT_MUTED);

        textCol.add(tagLbl);
        textCol.add(nameLbl);
        textCol.add(subLbl);

        row.add(badgeWrap, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);
        return row;
    }
}
