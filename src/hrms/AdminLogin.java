package hrms;

import java.awt.*;
import java.util.Arrays;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class AdminLogin extends JFrame {

    private static final String PREF_ADMIN_USER = "alazhar_admin_user";

    private final HRManager hrManager;
    private final Runnable onLoginSuccess;
    private final Runnable onBack;
    private final Preferences prefs = Preferences.userNodeForPackage(AdminLogin.class);

    private UIStyle.IconTextField usernameField;
    private UIStyle.IconPasswordField passwordField;
    private JCheckBox rememberMeBox;

    public AdminLogin(HRManager hrManager, Runnable onLoginSuccess, Runnable onBack) {
        this.hrManager = hrManager;
        this.onLoginSuccess = onLoginSuccess;
        this.onBack = onBack;

        setTitle("AL-AZHAR - Executive Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        loadRememberedUsername();
        UIStyle.maximizeFrame(this);
        setVisible(true);
    }

    private void createUI() {
        JPanel outerStack = new JPanel();
        outerStack.setOpaque(false);
        outerStack.setLayout(new BoxLayout(outerStack, BoxLayout.Y_AXIS));

        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(
                22, new Color(18, 34, 66, 232), new Color(11, 22, 46, 238), new Color(56, 92, 148, 175)
        );
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(26, 38, 34, 38));
        card.setPreferredSize(new Dimension(436, 430));
        card.setMaximumSize(new Dimension(436, 430));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel badge = UIStyle.createIconBadge(
                UIStyle.IconType.SHIELD, 56, 26, new Color(24, 72, 148, 210), UIStyle.CYAN_GLOW, true
        );
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Executive Admin Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(UIStyle.TEXT_WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("AL-AZHAR — Sign in to management panel");
        subtitle.setFont(UIStyle.FONT_SMALL);
        subtitle.setForeground(UIStyle.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        usernameField = new UIStyle.IconTextField(UIStyle.IconType.USER, "Admin Username");
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        passwordField = new UIStyle.IconPasswordField("Password");
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(360, 28));
        optionsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        rememberMeBox = new JCheckBox("Remember me");
        rememberMeBox.setFont(UIStyle.FONT_SMALL);
        rememberMeBox.setForeground(UIStyle.TEXT_WHITE);
        rememberMeBox.setOpaque(false);
        rememberMeBox.setFocusPainted(false);

        JButton forgotBtn = new JButton("<html><u>Forgot password?</u></html>");
        forgotBtn.setFont(UIStyle.FONT_SMALL);
        forgotBtn.setForeground(UIStyle.CYAN_GLOW);
        forgotBtn.setContentAreaFilled(false);
        forgotBtn.setBorderPainted(false);
        forgotBtn.setFocusPainted(false);
        forgotBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotBtn.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Current Admin Username: " + hrManager.getAdminUsername()
                + "\nDefault Password (if unchanged): 1234\nYou can update credentials anytime inside Settings.",
                "Admin Access Info",
                JOptionPane.INFORMATION_MESSAGE
        ));

        optionsRow.add(rememberMeBox, BorderLayout.WEST);
        optionsRow.add(forgotBtn, BorderLayout.EAST);

        UIStyle.RoundedButton loginButton = UIStyle.createPrimaryButton("Login to Dashboard   →");
        loginButton.setMaximumSize(new Dimension(360, 48));
        loginButton.setPreferredSize(new Dimension(360, 48));
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> performLogin());

        card.add(badge);
        card.add(Box.createVerticalStrut(12));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(16));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(14));
        card.add(optionsRow);
        card.add(Box.createVerticalStrut(24));
        card.add(loginButton);

        JButton backButton = new JButton("←  Back to Login Options");
        backButton.setFont(UIStyle.FONT_BODY);
        backButton.setForeground(new Color(210, 224, 245));
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> {
            dispose();
            if (onBack != null) {
                onBack.run();
            }
        });

        outerStack.add(card);
        outerStack.add(Box.createVerticalStrut(18));
        outerStack.add(backButton);

        setContentPane(new UIStyle.AuthBackgroundPanel(outerStack));
        getRootPane().setDefaultButton(loginButton);
    }

    private void loadRememberedUsername() {
        String saved = prefs.get(PREF_ADMIN_USER, "");
        if (!saved.isEmpty()) {
            usernameField.setText(saved);
            rememberMeBox.setSelected(true);
        }
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            Arrays.fill(password, '\0');
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both username and password.",
                    "Missing Credentials",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        boolean valid = hrManager.authenticateAdmin(username, password);
        Arrays.fill(password, '\0');

        if (valid) {
            if (rememberMeBox.isSelected()) {
                prefs.put(PREF_ADMIN_USER, username);
            } else {
                prefs.remove(PREF_ADMIN_USER);
            }
            dispose();
            if (onLoginSuccess != null) {
                onLoginSuccess.run();
            }
        } else {
            passwordField.setText("");
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid admin username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
