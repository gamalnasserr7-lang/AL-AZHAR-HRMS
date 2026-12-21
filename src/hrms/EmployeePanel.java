package hrms;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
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

public class EmployeePanel extends JPanel {

    private final HRManager hrManager;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<Object> departmentFilterCombo;
    private final JComboBox<String> searchTypeCombo;
    private final JTextField searchField;
    private boolean updatingFilter = false;

    private ArrayList<Employee> displayedEmployees = new ArrayList<>();

    public EmployeePanel(HRManager hrManager, Runnable onDataChanged) {
        this.hrManager = hrManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_DARK);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Container: Row 1 (Heading + Filters/Search) + Row 2 (Actions)
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout(12, 8));
        headerRow.setOpaque(false);
        headerRow.add(UIStyle.createHeading("Employee Management"), BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterPanel.setOpaque(false);

        departmentFilterCombo = new JComboBox<>();
        departmentFilterCombo.setFont(UIStyle.FONT_BODY);
        departmentFilterCombo.setPreferredSize(new Dimension(190, 38));
        departmentFilterCombo.addActionListener(e -> {
            if (!updatingFilter) {
                applyFiltersAndSearch();
            }
        });

        searchTypeCombo = new JComboBox<>(new String[]{"By Name", "By ID"});
        searchTypeCombo.setFont(UIStyle.FONT_BODY);
        searchTypeCombo.setPreferredSize(new Dimension(100, 38));

        searchField = new JTextField(14);
        UIStyle.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(170, 38));
        searchField.addActionListener(e -> applyFiltersAndSearch());

        JButton searchBtn = UIStyle.createPrimaryButton("Search");
        JButton resetBtn = UIStyle.createSecondaryButton("Reset");

        searchBtn.addActionListener(e -> applyFiltersAndSearch());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            departmentFilterCombo.setSelectedIndex(0);
            refreshData();
        });

        filterPanel.add(UIStyle.createMutedLabel("Dept:"));
        filterPanel.add(departmentFilterCombo);
        filterPanel.add(searchTypeCombo);
        filterPanel.add(searchField);
        filterPanel.add(searchBtn);
        filterPanel.add(resetBtn);

        headerRow.add(filterPanel, BorderLayout.EAST);

        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsRow.setOpaque(false);

        JButton addBtn = UIStyle.createPrimaryButton("+ Add Employee");
        JButton updateBtn = UIStyle.createSecondaryButton("Update Info");
        JButton transferBtn = UIStyle.createGoldButton("Transfer Department");
        JButton viewBtn = UIStyle.createSuccessButton("View Full Details");
        JButton deleteBtn = UIStyle.createDangerButton("Delete");
        JButton refreshBtn = UIStyle.createSecondaryButton("Refresh");

        addBtn.addActionListener(e -> openAddEmployeeDialog());
        updateBtn.addActionListener(e -> openUpdateEmployeeDialog());
        transferBtn.addActionListener(e -> openTransferEmployeeDialog());
        viewBtn.addActionListener(e -> viewSelectedEmployeeDetails());
        deleteBtn.addActionListener(e -> deleteSelectedEmployee());
        refreshBtn.addActionListener(e -> refreshData());

        actionsRow.add(addBtn);
        actionsRow.add(updateBtn);
        actionsRow.add(transferBtn);
        actionsRow.add(viewBtn);
        actionsRow.add(deleteBtn);
        actionsRow.add(refreshBtn);

        topContainer.add(headerRow);
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(actionsRow);

        // Table inside dark rounded card
        String[] columns = {
            "Employee ID", "Full Name", "National ID", "Job Title", "Salary", "Department", "Company", "Manager"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        UIStyle.RoundedPanel tableCard = new UIStyle.RoundedPanel(16, UIStyle.CARD_BG);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UIStyle.CARD_BG);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        reloadDepartmentFilterCombo();
        applyFiltersAndSearch();
    }

    private void reloadDepartmentFilterCombo() {
        updatingFilter = true;
        Object previousSelection = departmentFilterCombo.getSelectedItem();
        departmentFilterCombo.removeAllItems();
        departmentFilterCombo.addItem("All Departments");

        for (Department d : hrManager.getAllDepartments()) {
            departmentFilterCombo.addItem(d);
        }

        if (previousSelection instanceof Department) {
            Department prevDept = (Department) previousSelection;
            for (int i = 1; i < departmentFilterCombo.getItemCount(); i++) {
                Department item = (Department) departmentFilterCombo.getItemAt(i);
                if (item.getDepartmentId().equalsIgnoreCase(prevDept.getDepartmentId())) {
                    departmentFilterCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        updatingFilter = false;
    }

    private void applyFiltersAndSearch() {
        String keyword = searchField.getText().trim();
        String mode = (String) searchTypeCombo.getSelectedItem();
        Object deptSelection = departmentFilterCombo.getSelectedItem();

        ArrayList<Employee> baseList;
        if (deptSelection instanceof Department) {
            Department selectedDept = (Department) deptSelection;
            baseList = hrManager.getEmployeesByDepartment(selectedDept.getDepartmentId());
        } else {
            baseList = hrManager.getAllEmployees();
        }

        ArrayList<Employee> filtered = new ArrayList<>();
        if (keyword.isEmpty()) {
            filtered = baseList;
        } else if ("By ID".equals(mode)) {
            Employee found = hrManager.findEmployeeById(keyword);
            if (found != null && baseList.contains(found)) {
                filtered.add(found);
            }
        } else {
            String lower = keyword.toLowerCase();
            for (Employee e : baseList) {
                if (e.getFullName().toLowerCase().contains(lower)) {
                    filtered.add(e);
                }
            }
        }

        populateTable(filtered);
    }

    private void populateTable(ArrayList<Employee> list) {
        tableModel.setRowCount(0);
        displayedEmployees = list;

        for (Employee e : displayedEmployees) {
            String deptName = (e.getDepartment() != null) ? e.getDepartment().getDepartmentName() : "-";
            String compName = (e.getDepartment() != null && e.getDepartment().getCompany() != null)
                    ? e.getDepartment().getCompany().getCompanyName() : "-";
            String mgrName = (e.getManager() != null) ? e.getManager().getFullName() : "None";

            tableModel.addRow(new Object[]{
                e.getEmployeeId(),
                e.getFullName(),
                e.getNationalId(),
                e.getJobTitle(),
                UIStyle.formatCurrency(e.getSalary()),
                deptName,
                compName,
                mgrName
            });
        }
    }

    private Employee getSelectedEmployee() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedEmployees.size()) {
            return null;
        }
        return displayedEmployees.get(row);
    }

    public void openAddEmployeeDialog() {
        ArrayList<Department> departments = hrManager.getAllDepartments();
        if (departments.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please create at least one department before adding an employee.",
                    "No Departments Found",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField idField = new JTextField(hrManager.generateNextEmployeeId());
        JTextField nameField = new JTextField();
        JTextField nationalIdField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField jobTitleField = new JTextField();
        JTextField salaryField = new JTextField("10000");
        JTextField hireDateField = new JTextField(LocalDate.now().toString());
        JComboBox<Department> deptCombo = new JComboBox<>(departments.toArray(new Department[0]));

        JComboBox<Object> managerCombo = new JComboBox<>();
        managerCombo.addItem("None");
        for (Employee existing : hrManager.getAllEmployees()) {
            managerCombo.addItem(existing);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.setPreferredSize(new Dimension(460, 340));
        form.add(new JLabel("Employee ID:"));
        form.add(idField);
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("National ID:"));
        form.add(nationalIdField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Job Title:"));
        form.add(jobTitleField);
        form.add(new JLabel("Salary (EGP):"));
        form.add(salaryField);
        form.add(new JLabel("Hire Date (YYYY-MM-DD):"));
        form.add(hireDateField);
        form.add(new JLabel("Department:"));
        form.add(deptCombo);
        form.add(new JLabel("Direct Manager (Optional):"));
        form.add(managerCombo);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New Employee",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double salary = Double.parseDouble(salaryField.getText().trim());
            Department selectedDept = (Department) deptCombo.getSelectedItem();

            Employee emp = new Employee(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    nationalIdField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    jobTitleField.getText().trim(),
                    salary,
                    hireDateField.getText().trim(),
                    selectedDept
            );

            Object selectedMgr = managerCombo.getSelectedItem();
            if (selectedMgr instanceof Employee) {
                emp.setManager((Employee) selectedMgr);
            }

            if (!hrManager.addEmployee(emp)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not add employee. Employee ID or National ID may already exist.",
                        "Duplicate Record",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Employee added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a valid numeric value.", "Invalid Salary", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUpdateEmployeeDialog() {
        Employee selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField(selected.getFullName());
        JTextField nationalIdField = new JTextField(selected.getNationalId());
        JTextField phoneField = new JTextField(selected.getPhone());
        JTextField emailField = new JTextField(selected.getEmail());
        JTextField jobTitleField = new JTextField(selected.getJobTitle());
        JTextField salaryField = new JTextField(String.valueOf(selected.getSalary()));
        JTextField hireDateField = new JTextField(selected.getHireDate());

        JComboBox<Object> managerCombo = new JComboBox<>();
        managerCombo.addItem("None");
        int selectedMgrIndex = 0;
        for (Employee other : hrManager.getAllEmployees()) {
            if (other != selected) {
                managerCombo.addItem(other);
                if (selected.getManager() == other) {
                    selectedMgrIndex = managerCombo.getItemCount() - 1;
                }
            }
        }
        managerCombo.setSelectedIndex(selectedMgrIndex);

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
        form.setPreferredSize(new Dimension(450, 285));
        form.add(new JLabel("Full Name:"));
        form.add(nameField);
        form.add(new JLabel("National ID:"));
        form.add(nationalIdField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Job Title:"));
        form.add(jobTitleField);
        form.add(new JLabel("Salary (EGP):"));
        form.add(salaryField);
        form.add(new JLabel("Hire Date:"));
        form.add(hireDateField);
        form.add(new JLabel("Direct Manager:"));
        form.add(managerCombo);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Employee (" + selected.getEmployeeId() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String oldName = selected.getFullName();
        String oldNat = selected.getNationalId();
        String oldPhone = selected.getPhone();
        String oldEmail = selected.getEmail();
        String oldJob = selected.getJobTitle();
        double oldSalary = selected.getSalary();
        String oldHire = selected.getHireDate();
        Employee oldMgr = selected.getManager();

        try {
            double newSalary = Double.parseDouble(salaryField.getText().trim());
            Object mgrObj = managerCombo.getSelectedItem();
            Employee newMgr = (mgrObj instanceof Employee) ? (Employee) mgrObj : null;

            hrManager.updateEmployee(
                    selected.getEmployeeId(),
                    nameField.getText().trim(),
                    nationalIdField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    jobTitleField.getText().trim(),
                    newSalary,
                    hireDateField.getText().trim(),
                    newMgr
            );

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Employee updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a valid number.", "Invalid Salary", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            selected.updateEmployeeInfo(oldName, oldNat, oldPhone, oldEmail, oldJob, oldSalary, oldHire);
            selected.setManager(oldMgr);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void openTransferEmployeeDialog() {
        Employee selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to transfer.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Department> targetDepts = new ArrayList<>();
        for (Department d : hrManager.getAllDepartments()) {
            if (d != selected.getDepartment()) {
                targetDepts.add(d);
            }
        }

        if (targetDepts.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no other departments available to transfer this employee to.",
                    "Transfer Unavailable",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JComboBox<Department> newDeptCombo = new JComboBox<>(targetDepts.toArray(new Department[0]));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(430, 95));
        form.add(new JLabel("Employee:"));
        form.add(new JLabel(selected.getFullName() + " (" + selected.getEmployeeId() + ")"));
        form.add(new JLabel("Current Department:"));
        form.add(new JLabel(selected.getDepartment() != null ? selected.getDepartment().getDepartmentName() : "-"));
        form.add(new JLabel("Transfer To Department:"));
        form.add(newDeptCombo);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Transfer Employee Between Departments",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Department destination = (Department) newDeptCombo.getSelectedItem();
        if (destination != null && hrManager.transferEmployee(selected.getEmployeeId(), destination.getDepartmentId())) {
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(
                    this,
                    selected.getFullName() + " has been transferred to " + destination.getDepartmentName() + ".",
                    "Transfer Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(this, "Transfer failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewSelectedEmployeeDetails() {
        Employee selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Project> assignedProjects = hrManager.getProjectsByEmployee(selected.getEmployeeId());
        StringBuilder sb = new StringBuilder();
        sb.append(selected.displayEmployeeInfo()).append("\n");
        sb.append("\n================ ASSIGNED PROJECTS ================\n");
        if (assignedProjects.isEmpty()) {
            sb.append("• Not currently assigned to any project.\n");
        } else {
            for (Project p : assignedProjects) {
                sb.append("• ").append(p.getProjectId())
                        .append(" | ").append(p.getProjectName())
                        .append(" [").append(p.getStatus()).append("]")
                        .append(" — Deadline: ").append(p.getDeadline())
                        .append("\n");
            }
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(UIStyle.FONT_BODY);
        area.setBackground(UIStyle.WHITE);
        area.setForeground(UIStyle.TEXT_DARK);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(500, 340));

        JOptionPane.showMessageDialog(
                this, scroll,
                "Employee Profile — " + selected.getFullName(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void deleteSelectedEmployee() {
        Employee selected = getSelectedEmployee();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete employee \"" + selected.getFullName() + "\" (" + selected.getEmployeeId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (hrManager.deleteEmployee(selected.getEmployeeId())) {
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Employee deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void notifyChange() {
        refreshData();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
