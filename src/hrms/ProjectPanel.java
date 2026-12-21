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

public class ProjectPanel extends JPanel {

    private final HRManager hrManager;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private ArrayList<Project> displayedProjects = new ArrayList<>();

    public ProjectPanel(HRManager hrManager, Runnable onDataChanged) {
        this.hrManager = hrManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_DARK);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Header + Search + Actions
        JPanel topContainer = new JPanel();
        topContainer.setLayout(new BoxLayout(topContainer, BoxLayout.Y_AXIS));
        topContainer.setOpaque(false);

        JPanel headerRow = new JPanel(new BorderLayout(12, 8));
        headerRow.setOpaque(false);
        headerRow.add(UIStyle.createHeading("Projects Management"), BorderLayout.WEST);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBox.setOpaque(false);

        searchField = new JTextField(18);
        UIStyle.styleTextField(searchField);
        searchField.setPreferredSize(new Dimension(210, 38));
        searchField.addActionListener(e -> performSearch());

        JButton searchBtn = UIStyle.createPrimaryButton("Search");
        JButton clearBtn = UIStyle.createSecondaryButton("Show All");
        searchBtn.addActionListener(e -> performSearch());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refreshData();
        });

        searchBox.add(UIStyle.createMutedLabel("Search (ID / Name / Status):"));
        searchBox.add(searchField);
        searchBox.add(searchBtn);
        searchBox.add(clearBtn);
        headerRow.add(searchBox, BorderLayout.EAST);

        JPanel actionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionsRow.setOpaque(false);

        JButton addBtn = UIStyle.createPrimaryButton("+ New Project");
        JButton updateBtn = UIStyle.createSecondaryButton("Update Project");
        JButton assignBtn = UIStyle.createGoldButton("Assign Employee");
        JButton removeEmpBtn = UIStyle.createSecondaryButton("Remove Member");
        JButton viewBtn = UIStyle.createSuccessButton("View Details & Team");
        JButton deleteBtn = UIStyle.createDangerButton("Delete");

        addBtn.addActionListener(e -> openAddProjectDialog());
        updateBtn.addActionListener(e -> openUpdateProjectDialog());
        assignBtn.addActionListener(e -> openAssignEmployeeDialog());
        removeEmpBtn.addActionListener(e -> openRemoveEmployeeDialog());
        viewBtn.addActionListener(e -> viewSelectedProjectDetails());
        deleteBtn.addActionListener(e -> deleteSelectedProject());

        actionsRow.add(addBtn);
        actionsRow.add(updateBtn);
        actionsRow.add(assignBtn);
        actionsRow.add(removeEmpBtn);
        actionsRow.add(viewBtn);
        actionsRow.add(deleteBtn);

        topContainer.add(headerRow);
        topContainer.add(Box.createVerticalStrut(12));
        topContainer.add(actionsRow);

        // Table inside dark card
        String[] columns = {
            "Project ID", "Project Name", "Department", "Status", "Budget", "Team Size", "Deadline"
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
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            populateTable(hrManager.getAllProjects());
        } else {
            populateTable(hrManager.searchProjects(keyword));
        }
    }

    private void performSearch() {
        String keyword = searchField.getText().trim();
        ArrayList<Project> results = hrManager.searchProjects(keyword);
        populateTable(results);
        if (results.isEmpty() && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No projects found matching \"" + keyword + "\".",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void populateTable(ArrayList<Project> list) {
        tableModel.setRowCount(0);
        displayedProjects = list;

        for (Project p : displayedProjects) {
            String deptName = (p.getDepartment() != null) ? p.getDepartment().getDepartmentName() : "Unassigned";
            tableModel.addRow(new Object[]{
                p.getProjectId(),
                p.getProjectName(),
                deptName,
                p.getStatus(),
                UIStyle.formatCurrency(p.getBudget()),
                p.getTeamSize(),
                p.getDeadline()
            });
        }
    }

    private Project getSelectedProject() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedProjects.size()) {
            return null;
        }
        return displayedProjects.get(row);
    }

    public void openAddProjectDialog() {
        ArrayList<Department> departments = hrManager.getAllDepartments();
        if (departments.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please create at least one department before adding a project.",
                    "No Departments",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JTextField idField = new JTextField(hrManager.generateNextProjectId());
        JTextField nameField = new JTextField();
        JTextField descField = new JTextField();
        JTextField budgetField = new JTextField("100000");
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Active", "Review", "Completed", "On Hold"});
        JTextField deadlineField = new JTextField("2027-06-30");
        JComboBox<Department> deptCombo = new JComboBox<>(departments.toArray(new Department[0]));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(450, 240));
        form.add(new JLabel("Project ID:"));
        form.add(idField);
        form.add(new JLabel("Project Name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Budget (EGP):"));
        form.add(budgetField);
        form.add(new JLabel("Status:"));
        form.add(statusCombo);
        form.add(new JLabel("Deadline (YYYY-MM-DD):"));
        form.add(deadlineField);
        form.add(new JLabel("Department:"));
        form.add(deptCombo);

        int option = JOptionPane.showConfirmDialog(
                this, form, "Create New Project",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double budget = Double.parseDouble(budgetField.getText().trim());
            Department dept = (Department) deptCombo.getSelectedItem();
            String status = (String) statusCombo.getSelectedItem();

            Project project = new Project(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    descField.getText().trim(),
                    budget,
                    status,
                    deadlineField.getText().trim(),
                    dept
            );

            if (!hrManager.addProject(project)) {
                JOptionPane.showMessageDialog(
                        this,
                        "A project with ID \"" + project.getProjectId() + "\" already exists.",
                        "Duplicate Project ID",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Project created successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Budget must be a valid numeric value.", "Invalid Budget", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUpdateProjectDialog() {
        Project selected = getSelectedProject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a project from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField(selected.getProjectName());
        JTextField descField = new JTextField(selected.getDescription());
        JTextField budgetField = new JTextField(String.valueOf(selected.getBudget()));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Active", "Review", "Completed", "On Hold"});
        statusCombo.setSelectedItem(selected.getStatus());
        JTextField deadlineField = new JTextField(selected.getDeadline());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(440, 185));
        form.add(new JLabel("Project Name:"));
        form.add(nameField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Budget (EGP):"));
        form.add(budgetField);
        form.add(new JLabel("Status:"));
        form.add(statusCombo);
        form.add(new JLabel("Deadline:"));
        form.add(deadlineField);

        int option = JOptionPane.showConfirmDialog(
                this, form, "Update Project (" + selected.getProjectId() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double budget = Double.parseDouble(budgetField.getText().trim());
            hrManager.updateProject(
                    selected.getProjectId(),
                    nameField.getText().trim(),
                    descField.getText().trim(),
                    budget,
                    (String) statusCombo.getSelectedItem(),
                    deadlineField.getText().trim()
            );
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Project updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Budget must be a valid number.", "Invalid Budget", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAssignEmployeeDialog() {
        Project selected = getSelectedProject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a project first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Employee> available = new ArrayList<>();
        for (Employee e : hrManager.getAllEmployees()) {
            if (!selected.hasEmployee(e)) {
                available.add(e);
            }
        }

        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "All registered employees are already assigned to this project (or no employees exist).",
                    "No Available Employees",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        JComboBox<Employee> empCombo = new JComboBox<>(available.toArray(new Employee[0]));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(420, 75));
        form.add(new JLabel("Project:"));
        form.add(new JLabel(selected.getProjectName()));
        form.add(new JLabel("Select Employee:"));
        form.add(empCombo);

        if (JOptionPane.showConfirmDialog(this, form, "Assign Employee to Project",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        Employee chosen = (Employee) empCombo.getSelectedItem();
        if (chosen != null && hrManager.assignEmployeeToProject(selected.getProjectId(), chosen.getEmployeeId())) {
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(
                    this,
                    chosen.getFullName() + " assigned to " + selected.getProjectName() + ".",
                    "Assigned",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void openRemoveEmployeeDialog() {
        Project selected = getSelectedProject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a project first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ArrayList<Employee> members = selected.getAssignedEmployees();
        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This project currently has no assigned employees.", "Empty Team", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JComboBox<Employee> empCombo = new JComboBox<>(members.toArray(new Employee[0]));
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(420, 75));
        form.add(new JLabel("Project:"));
        form.add(new JLabel(selected.getProjectName()));
        form.add(new JLabel("Remove Member:"));
        form.add(empCombo);

        if (JOptionPane.showConfirmDialog(this, form, "Remove Project Member",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        Employee chosen = (Employee) empCombo.getSelectedItem();
        if (chosen != null && hrManager.removeEmployeeFromProject(selected.getProjectId(), chosen.getEmployeeId())) {
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Employee removed from project team.", "Removed", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewSelectedProjectDetails() {
        Project selected = getSelectedProject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a project to view details.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextArea area = new JTextArea(selected.displayProjectInfo());
        area.setEditable(false);
        area.setFont(UIStyle.FONT_BODY);
        area.setBackground(UIStyle.WHITE);
        area.setForeground(UIStyle.TEXT_DARK);
        area.setBorder(new EmptyBorder(12, 14, 12, 14));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(500, 320));

        JOptionPane.showMessageDialog(
                this, scroll,
                "Project Profile — " + selected.getProjectName(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void deleteSelectedProject() {
        Project selected = getSelectedProject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a project to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete project \"" + selected.getProjectName() + "\" (" + selected.getProjectId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (hrManager.deleteProject(selected.getProjectId())) {
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Project deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void notifyChange() {
        refreshData();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
