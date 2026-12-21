package hrms;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DepartmentPanel extends JPanel {

    private final HRManager hrManager;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private ArrayList<Department> displayedDepartments = new ArrayList<>();

    public DepartmentPanel(HRManager hrManager, Runnable onDataChanged) {
        this.hrManager = hrManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Header + Search + Actions
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.add(UIStyle.createHeading("Department Management"), BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBox.setOpaque(false);

        JLabel searchLbl = UIStyle.createMutedLabel("Search (ID or Name):");
        searchField = new JTextField(18);
        UIStyle.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(210, 36));
        searchField.addActionListener(e -> performSearch());

        JButton searchBtn = UIStyle.createPrimaryButton("Search");
        JButton clearBtn = UIStyle.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> performSearch());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });

        searchBox.add(searchLbl);
        searchBox.add(searchField);
        searchBox.add(searchBtn);
        searchBox.add(clearBtn);
        headerRow.add(searchBox, BorderLayout.EAST);

        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsRow.setOpaque(false);

        JButton addBtn = UIStyle.createPrimaryButton("+ Add Department");
        JButton updateBtn = UIStyle.createSecondaryButton("Update Department");
        JButton viewEmpsBtn = UIStyle.createSuccessButton("View Department Employees");
        JButton deleteBtn = UIStyle.createDangerButton("Delete Department");
        JButton refreshBtn = UIStyle.createSecondaryButton("Refresh");

        addBtn.addActionListener(e -> openAddDepartmentDialog());
        updateBtn.addActionListener(e -> openUpdateDepartmentDialog());
        viewEmpsBtn.addActionListener(e -> viewDepartmentEmployees());
        deleteBtn.addActionListener(e -> deleteSelectedDepartment());
        refreshBtn.addActionListener(e -> refreshData());

        actionsRow.add(addBtn);
        actionsRow.add(updateBtn);
        actionsRow.add(viewEmpsBtn);
        actionsRow.add(deleteBtn);
        actionsRow.add(refreshBtn);

        topContainer.add(headerRow);
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(actionsRow);

        // Table
        String[] columns = {
            "Department ID", "Department Name", "Company", "Description", "Employees Count", "Department Payroll"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        JPanel tableCard = UIStyle.createWhiteCard();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER, 1));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            populateTable(hrManager.getAllDepartments());
        } else {
            populateTable(hrManager.searchDepartmentsByName(keyword));
        }
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        ArrayList<Department> results = hrManager.searchDepartmentsByName(keyword);
        populateTable(results);
        if (results.isEmpty() && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No departments found matching \"" + keyword + "\".",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void populateTable(ArrayList<Department> list) {
        tableModel.setRowCount(0);
        displayedDepartments = list;

        for (Department d : displayedDepartments) {
            String companyName = (d.getCompany() != null) ? d.getCompany().getCompanyName() : "Unassigned";
            tableModel.addRow(new Object[]{
                d.getDepartmentId(),
                d.getDepartmentName(),
                companyName,
                d.getDescription().isEmpty() ? "-" : d.getDescription(),
                d.getEmployeeCount(),
                UIStyle.formatCurrency(d.getTotalPayroll())
            });
        }
    }

    private Department getSelectedDepartment() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedDepartments.size()) {
            return null;
        }
        return displayedDepartments.get(row);
    }

    public void openAddDepartmentDialog() {
        ArrayList<Company> companies = hrManager.getAllCompanies();
        if (companies.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please add at least one company before creating a department.",
                    "No Companies Found",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JComboBox<Company> companyCombo = new JComboBox<>(companies.toArray(new Company[0]));
        JTextField idField = new JTextField(hrManager.generateNextDepartmentId());
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(430, 165));
        form.add(new JLabel("Company:"));
        form.add(companyCombo);
        form.add(new JLabel("Department ID:"));
        form.add(idField);
        form.add(new JLabel("Department Name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New Department",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Company selectedCompany = (Company) companyCombo.getSelectedItem();
            Department dept = new Department(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    descField.getText().trim(),
                    selectedCompany
            );

            if (!hrManager.addDepartment(dept)) {
                JOptionPane.showMessageDialog(
                        this,
                        "A department with ID \"" + dept.getDepartmentId() + "\" already exists.",
                        "Duplicate Department ID",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Department added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUpdateDepartmentDialog() {
        Department selected = getSelectedDepartment();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a department to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField(selected.getDepartmentName());
        JTextField descField = new JTextField(selected.getDescription());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(410, 100));
        form.add(new JLabel("Department Name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Department (" + selected.getDepartmentId() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            hrManager.updateDepartment(
                    selected.getDepartmentId(),
                    nameField.getText().trim(),
                    descField.getText().trim()
            );
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Department updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewDepartmentEmployees() {
        Department selected = getSelectedDepartment();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a department first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Employee> emps = selected.getEmployees();
        StringBuilder sb = new StringBuilder();
        sb.append(selected.displayDepartmentInfo()).append("\n");
        sb.append("\n================ EMPLOYEES IN DEPARTMENT ================\n");

        if (emps.isEmpty()) {
            sb.append("No employees are currently assigned to this department.\n");
        } else {
            for (Employee e : emps) {
                sb.append("• ").append(e.getEmployeeId())
                        .append(" | ").append(e.getFullName())
                        .append(" — ").append(e.getJobTitle())
                        .append(" (").append(UIStyle.formatCurrency(e.getSalary())).append(")\n");
            }
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(UIStyle.FONT_BODY);
        area.setBackground(UIStyle.WHITE);
        area.setForeground(UIStyle.TEXT_DARK);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(540, 320));

        JOptionPane.showMessageDialog(
                this, scroll,
                "Department Details — " + selected.getDepartmentName(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void deleteSelectedDepartment() {
        Department selected = getSelectedDepartment();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a department to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete department \"" + selected.getDepartmentName() + "\" (" + selected.getDepartmentId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (!hrManager.deleteDepartment(selected.getDepartmentId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete this department because it still has " + selected.getEmployeeCount() + " employee(s).\n"
                    + "Please transfer or delete its employees first.",
                    "Delete Blocked",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        DataManager.saveData(hrManager);
        notifyChange();
        JOptionPane.showMessageDialog(this, "Department deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
    }

    private void notifyChange() {
        refreshData();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
