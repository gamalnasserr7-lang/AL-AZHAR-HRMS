package hrms;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginSelection extends JFrame {

    private final Runnable onAdminSelected;
    private final Runnable onEmployeeSelected;

    public LoginSelection(Runnable onAdminSelected, Runnable onEmployeeSelected) {
        this.onAdminSelected = onAdminSelected;
        this.onEmployeeSelected = onEmployeeSelected;

        setTitle("AL-AZHAR - Enterprise Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        UIStyle.maximizeFrame(this);
        setVisible(true);
    }

    private void createUI() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setPreferredSize(new Dimension(430, 400));

        JLabel welcome = new JLabel("Welcome to");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcome.setForeground(UIStyle.TEXT_WHITE);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("AL-AZHAR");
        title.setFont(new Font("Segoe UI", Font.BOLD, 38));
        title.setForeground(UIStyle.GOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("AL-AZHAR — Enterprise Management System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(UIStyle.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        UIStyle.PortalButton adminButton = new UIStyle.PortalButton(
                UIStyle.IconType.SHIELD, "Login as Admin", "(Executive Management)", true
        );
        adminButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminButton.addActionListener(e -> {
            dispose();
            if (onAdminSelected != null) {
                onAdminSelected.run();
            }
        });

        UIStyle.PortalButton employeeButton = new UIStyle.PortalButton(
                UIStyle.IconType.USER, "Login as Employee", "(Staff Portal)", false
        );
        employeeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        employeeButton.addActionListener(e -> {
            dispose();
            if (onEmployeeSelected != null) {
                onEmployeeSelected.run();
            }
        });

        JLabel footer = new JLabel("Al-Azhar Enterprise Access  •  Version 2.0");
        footer.setFont(UIStyle.FONT_SMALL);
        footer.setForeground(UIStyle.TEXT_MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(welcome);
        content.add(Box.createVerticalStrut(4));
        content.add(title);
        content.add(Box.createVerticalStrut(8));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(40));
        content.add(adminButton);
        content.add(Box.createVerticalStrut(18));
        content.add(employeeButton);
        content.add(Box.createVerticalStrut(32));
        content.add(footer);

        setContentPane(new UIStyle.AuthBackgroundPanel(content));
    }
}
