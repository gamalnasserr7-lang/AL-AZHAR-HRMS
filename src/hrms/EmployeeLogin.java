package hrms;

import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class EmployeeLogin extends JFrame {

    private static final String PREF_EMP_ID = "alazhar_employee_id";

    private final HRManager hrManager;
    private final Consumer<Employee> onLoginSuccess;
    private final Runnable onBack;
    private final Preferences prefs = Preferences.userNodeForPackage(EmployeeLogin.class);

    private UIStyle.IconTextField employeeIdField;
    private UIStyle.IconPasswordField nationalIdField;
    private JCheckBox rememberMeBox;

    public EmployeeLogin(HRManager hrManager, Consumer<Employee> onLoginSuccess, Runnable onBack) {
        this.hrManager = hrManager;
        this.onLoginSuccess = onLoginSuccess;
        this.onBack = onBack;

        setTitle("AL-AZHAR - Employee Staff Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        createUI();
        loadRememberedEmployeeId();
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
                UIStyle.IconType.USERS, 56, 26, new Color(24, 72, 148, 210), UIStyle.CYAN_GLOW, true
        );
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("Employee Staff Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(UIStyle.TEXT_WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("AL-AZHAR — Sign in to your self-service portal");
        subtitle.setFont(UIStyle.FONT_SMALL);
        subtitle.setForeground(UIStyle.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        employeeIdField = new UIStyle.IconTextField(UIStyle.IconType.USER, "Employee ID (e.g., EMP-002)");
        employeeIdField.setAlignmentX(Component.CENTER_ALIGNMENT);

        nationalIdField = new UIStyle.IconPasswordField("National ID");
        nationalIdField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel optionsRow = new JPanel(new BorderLayout());
        optionsRow.setOpaque(false);
        optionsRow.setMaximumSize(new Dimension(360, 28));
        optionsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        rememberMeBox = new JCheckBox("Remember me");
        rememberMeBox.setFont(UIStyle.FONT_SMALL);
        rememberMeBox.setForeground(UIStyle.TEXT_WHITE);
        rememberMeBox.setOpaque(false);
        rememberMeBox.setFocusPainted(false);

        JButton helpBtn = new JButton("<html><u>Need help?</u></html>");
        helpBtn.setFont(UIStyle.FONT_SMALL);
        helpBtn.setForeground(UIStyle.CYAN_GLOW);
        helpBtn.setContentAreaFilled(false);
        helpBtn.setBorderPainted(false);
        helpBtn.setFocusPainted(false);
        helpBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        helpBtn.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Sign in using your Employee ID (e.g. EMP-001 or EMP-002)\nand your registered National ID.\n"
                + "Contact HR Administration if you need assistance.",
                "Staff Portal Help",
                JOptionPane.INFORMATION_MESSAGE
        ));

        optionsRow.add(rememberMeBox, BorderLayout.WEST);
        optionsRow.add(helpBtn, BorderLayout.EAST);

        UIStyle.RoundedButton loginButton = UIStyle.createPrimaryButton("Login to Staff Portal   →");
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
        card.add(employeeIdField);
        card.add(Box.createVerticalStrut(16));
        card.add(nationalIdField);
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

    private void loadRememberedEmployeeId() {
        String saved = prefs.get(PREF_EMP_ID, "");
        if (!saved.isEmpty()) {
            employeeIdField.setText(saved);
            rememberMeBox.setSelected(true);
        }
    }

    private void performLogin() {
        if (hrManager.getAllEmployees().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No employees are registered yet. Please log in as Admin to add employees first.",
                    "No Employees Found",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String empId = employeeIdField.getText().trim();
        char[] natChars = nationalIdField.getPassword();
        String natId = new String(natChars).trim();
        Arrays.fill(natChars, '\0');

        if (empId.isEmpty() || natId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter both Employee ID and National ID.",
                    "Missing Credentials",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Employee found = hrManager.findEmployeeById(empId);
        if (found != null && found.getNationalId().equals(natId)) {
            if (rememberMeBox.isSelected()) {
                prefs.put(PREF_EMP_ID, found.getEmployeeId());
            } else {
                prefs.remove(PREF_EMP_ID);
            }
            dispose();
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(found);
            }
        } else {
            nationalIdField.setText("");
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Employee ID or National ID.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
