package hrms;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    private static HRManager hrManager;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            hrManager = DataManager.loadOrInitialize();
            showLoginSelection();
        });
    }

    public static void showLoginSelection() {
        new LoginSelection(
                Main::showAdminLogin,
                Main::showEmployeeLogin
        );
    }

    public static void showAdminLogin() {
        new AdminLogin(
                hrManager,
                Main::showMainDashboard,
                Main::showLoginSelection
        );
    }

    public static void showEmployeeLogin() {
        new EmployeeLogin(
                hrManager,
                Main::showEmployeePortal,
                Main::showLoginSelection
        );
    }

    public static void showMainDashboard() {
        new MainDashboard(
                hrManager,
                Main::showLoginSelection
        );
    }

    public static void showEmployeePortal(Employee employee) {
        new EmployeePortal(
                hrManager,
                employee,
                Main::showLoginSelection
        );
    }
}
