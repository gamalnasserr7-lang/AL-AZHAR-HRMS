package hrms;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FinancePanel extends JPanel {

    private final HRManager hrManager;
    private final Runnable onDataChanged;

    private final JLabel totalPayrollValue;
    private final JLabel avgSalaryValue;
    private final JLabel totalBudgetValue;
    private final JLabel combinedCostValue;

    private final DefaultTableModel deptFinanceModel;
    private final DefaultTableModel empPayrollModel;
    private final JTable empTable;
    private ArrayList<Employee> displayedEmployees = new ArrayList<>();

    public FinancePanel(HRManager hrManager, Runnable onDataChanged) {
        this.hrManager = hrManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_DARK);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Header + Finance Actions
        JPanel topBar = new JPanel(new BorderLayout(12, 8));
        topBar.setOpaque(false);
        topBar.add(UIStyle.createHeading("Finance & Payroll Management"), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton adjustBtn = UIStyle.createPrimaryButton("Adjust Employee Salary");
        JButton raiseBtn = UIStyle.createGoldButton("Apply Department Raise (%)");
        JButton refreshBtn = UIStyle.createSecondaryButton("Refresh");

        adjustBtn.addActionListener(e -> openAdjustSalaryDialog());
        raiseBtn.addActionListener(e -> openDepartmentRaiseDialog());
        refreshBtn.addActionListener(e -> refreshData());

        actions.add(adjustBtn);
        actions.add(raiseBtn);
        actions.add(refreshBtn);
        topBar.add(actions, BorderLayout.EAST);

        // Main Body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        // 4 Financial KPI Cards
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        kpiRow.setPreferredSize(new Dimension(1000, 96));

        totalPayrollValue = new JLabel("0.00 EGP");
        avgSalaryValue = new JLabel("0.00 EGP");
        totalBudgetValue = new JLabel("0.00 EGP");
        combinedCostValue = new JLabel("0.00 EGP");

        kpiRow.add(createFinanceKpi("Monthly Payroll", totalPayrollValue, UIStyle.IconType.WALLET, UIStyle.SUCCESS));
        kpiRow.add(createFinanceKpi("Average Salary", avgSalaryValue, UIStyle.IconType.USERS, UIStyle.CYAN_GLOW));
        kpiRow.add(createFinanceKpi("Projects Budgets", totalBudgetValue, UIStyle.IconType.BRIEFCASE, UIStyle.GOLD));
        kpiRow.add(createFinanceKpi("Annual Payroll Est.", combinedCostValue, UIStyle.IconType.CHART, UIStyle.PURPLE));

        // Two Tables Split
        JPanel tablesGrid = new JPanel(new GridLayout(2, 1, 0, 16));
        tablesGrid.setOpaque(false);

        // Table 1: Department Budgets & Payroll
        deptFinanceModel = new DefaultTableModel(
                new String[]{"Dept ID", "Department", "Company", "Staff Count", "Monthly Payroll", "Projects", "Projects Budget"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable deptTable = new JTable(deptFinanceModel);
        UIStyle.styleTable(deptTable);

        // Table 2: Individual Employee Payroll
        empPayrollModel = new DefaultTableModel(
                new String[]{"Employee ID", "Full Name", "Job Title", "Department", "Monthly Salary", "Annual Salary"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        empTable = new JTable(empPayrollModel);
        UIStyle.styleTable(empTable);

        tablesGrid.add(wrapTableInCard("Department Payroll & Project Budgets", deptTable));
        tablesGrid.add(wrapTableInCard("Employee Payroll Directory (Select a row to adjust salary)", empTable));

        body.add(kpiRow);
        body.add(Box.createVerticalStrut(16));
        body.add(tablesGrid);

        add(topBar, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createFinanceKpi(String title, JLabel valLbl, UIStyle.IconType iconType, Color accent) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(
                14,
                new Color(18, 34, 66, 232),
                new Color(12, 24, 50, 238),
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 145)
        );
        card.setLayout(new BorderLayout(12, 0));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(UIStyle.createIconBadge(
                iconType, 42, 20,
                new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 42),
                accent, false
        ));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UIStyle.FONT_SMALL);
        titleLbl.setForeground(UIStyle.TEXT_MUTED);

        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 19));
        valLbl.setForeground(UIStyle.TEXT_WHITE);

        textCol.add(Box.createVerticalGlue());
        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(4));
        textCol.add(valLbl);
        textCol.add(Box.createVerticalGlue());

        card.add(badgeWrap, BorderLayout.WEST);
        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapTableInCard(String title, JTable table) {
        UIStyle.RoundedPanel card = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 12, 16));

        JLabel lbl = new JLabel(title);
        lbl.setFont(UIStyle.FONT_SUBHEADING);
        lbl.setForeground(UIStyle.TEXT_WHITE);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(UIStyle.CARD_BG);

        card.add(lbl, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        double monthlyPayroll = hrManager.getTotalPayroll();
        totalPayrollValue.setText(UIStyle.formatCurrency(monthlyPayroll));
        avgSalaryValue.setText(UIStyle.formatCurrency(hrManager.getAverageSalary()));
        totalBudgetValue.setText(UIStyle.formatCurrency(hrManager.getTotalProjectBudget()));
        combinedCostValue.setText(UIStyle.formatCurrency(monthlyPayroll * 12.0));

        deptFinanceModel.setRowCount(0);
        for (Department d : hrManager.getAllDepartments()) {
            String compName = (d.getCompany() != null) ? d.getCompany().getCompanyName() : "-";
            deptFinanceModel.addRow(new Object[]{
                d.getDepartmentId(),
                d.getDepartmentName(),
                compName,
                d.getEmployeeCount(),
                UIStyle.formatCurrency(d.getTotalPayroll()),
                d.getProjectCount(),
                UIStyle.formatCurrency(d.getTotalProjectBudget())
            });
        }

        empPayrollModel.setRowCount(0);
        displayedEmployees = hrManager.getAllEmployees();
        for (Employee e : displayedEmployees) {
            String deptName = (e.getDepartment() != null) ? e.getDepartment().getDepartmentName() : "-";
            empPayrollModel.addRow(new Object[]{
                e.getEmployeeId(),
                e.getFullName(),
                e.getJobTitle(),
                deptName,
                UIStyle.formatCurrency(e.getSalary()),
                UIStyle.formatCurrency(e.getSalary() * 12.0)
            });
        }
    }

    private void openAdjustSalaryDialog() {
        int row = empTable.getSelectedRow();
        if (row < 0 || row >= displayedEmployees.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an employee from the Employee Payroll table first.",
                    "No Employee Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Employee selected = displayedEmployees.get(row);
        JTextField salaryField = new JTextField(String.valueOf(selected.getSalary()));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(400, 95));
        form.add(new JLabel("Employee:"));
        form.add(new JLabel(selected.getFullName() + " (" + selected.getEmployeeId() + ")"));
        form.add(new JLabel("Current Salary:"));
        form.add(new JLabel(UIStyle.formatCurrency(selected.getSalary())));
        form.add(new JLabel("New Monthly Salary (EGP):"));
        form.add(salaryField);

        if (JOptionPane.showConfirmDialog(this, form, "Adjust Employee Salary",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double newSalary = Double.parseDouble(salaryField.getText().trim());
            hrManager.adjustEmployeeSalary(selected.getEmployeeId(), newSalary);
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(
                    this,
                    "Salary updated to " + UIStyle.formatCurrency(newSalary) + ".",
                    "Salary Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric salary.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDepartmentRaiseDialog() {
        ArrayList<Department> departments = hrManager.getAllDepartments();
        if (departments.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No departments found.", "Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<Department> deptCombo = new JComboBox<>(departments.toArray(new Department[0]));
        JTextField pctField = new JTextField("10");

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(420, 80));
        form.add(new JLabel("Select Department:"));
        form.add(deptCombo);
        form.add(new JLabel("Raise Percentage (%):"));
        form.add(pctField);

        if (JOptionPane.showConfirmDialog(this, form, "Apply Department Salary Raise",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Department selectedDept = (Department) deptCombo.getSelectedItem();
            double pct = Double.parseDouble(pctField.getText().trim());
            int count = hrManager.applyDepartmentRaise(selectedDept.getDepartmentId(), pct);

            if (count == 0) {
                JOptionPane.showMessageDialog(this, "This department has no employees to raise.", "No Employees", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(
                    this,
                    "Applied a " + pct + "% raise to " + count + " employee(s) in " + selectedDept.getDepartmentName() + ".",
                    "Raise Applied",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid percentage number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void notifyChange() {
        refreshData();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
