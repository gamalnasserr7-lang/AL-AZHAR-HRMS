package hrms;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CompanyPanel extends JPanel {

    private final HRManager hrManager;
    private final Runnable onDataChanged;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<Company> displayedCompanies = new ArrayList<>();

    public CompanyPanel(HRManager hrManager, Runnable onDataChanged) {
        this.hrManager = hrManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 16));
        setBackground(UIStyle.BG_DARK);
        setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top Bar: Title + Action Buttons
        JPanel topBar = new JPanel(new BorderLayout(12, 12));
        topBar.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        titleBox.add(UIStyle.createHeading("Company Management"));
        titleBox.add(UIStyle.createMutedLabel("Manage registered companies, view departments, projects, and statistics"));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        buttonsPanel.setOpaque(false);

        JButton addBtn = UIStyle.createPrimaryButton("+ Add Company");
        JButton updateBtn = UIStyle.createSecondaryButton("Update");
        JButton viewBtn = UIStyle.createSuccessButton("View Info & Departments");
        JButton deleteBtn = UIStyle.createDangerButton("Delete");
        JButton refreshBtn = UIStyle.createSecondaryButton("Refresh");

        addBtn.addActionListener(e -> openAddCompanyDialog());
        updateBtn.addActionListener(e -> openUpdateCompanyDialog());
        viewBtn.addActionListener(e -> viewSelectedCompanyDetails());
        deleteBtn.addActionListener(e -> deleteSelectedCompany());
        refreshBtn.addActionListener(e -> refreshData());

        buttonsPanel.add(addBtn);
        buttonsPanel.add(updateBtn);
        buttonsPanel.add(viewBtn);
        buttonsPanel.add(deleteBtn);
        buttonsPanel.add(refreshBtn);

        topBar.add(titleBox, BorderLayout.WEST);
        topBar.add(buttonsPanel, BorderLayout.EAST);

        // Table inside dark rounded card
        String[] columns = {
            "Company ID", "Company Name", "Address", "Phone", "Email", "Departments", "Employees", "Projects"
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

        add(topBar, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        displayedCompanies = hrManager.getAllCompanies();

        for (Company c : displayedCompanies) {
            int totalProjects = 0;
            for (Department d : c.getDepartments()) {
                totalProjects += d.getProjectCount();
            }
            tableModel.addRow(new Object[]{
                c.getCompanyId(),
                c.getCompanyName(),
                c.getAddress(),
                c.getPhone(),
                c.getEmail(),
                c.getDepartmentCount(),
                c.getTotalEmployeeCount(),
                totalProjects
            });
        }
    }

    private Company getSelectedCompany() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedCompanies.size()) {
            return null;
        }
        return displayedCompanies.get(row);
    }

    public void openAddCompanyDialog() {
        JTextField idField = new JTextField(hrManager.generateNextCompanyId());
        JTextField nameField = new JTextField();
        JTextField addressField = new JTextField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(420, 195));
        form.add(new JLabel("Company ID:"));
        form.add(idField);
        form.add(new JLabel("Company Name:"));
        form.add(nameField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Add New Company",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Company company = new Company(
                    idField.getText().trim(),
                    nameField.getText().trim(),
                    addressField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim()
            );

            if (!hrManager.addCompany(company)) {
                JOptionPane.showMessageDialog(
                        this,
                        "A company with ID \"" + company.getCompanyId() + "\" already exists.",
                        "Duplicate Company ID",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(
                    this,
                    "Company added successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUpdateCompanyDialog() {
        Company selected = getSelectedCompany();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a company from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField nameField = new JTextField(selected.getCompanyName());
        JTextField addressField = new JTextField(selected.getAddress());
        JTextField phoneField = new JTextField(selected.getPhone());
        JTextField emailField = new JTextField(selected.getEmail());

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setPreferredSize(new Dimension(420, 165));
        form.add(new JLabel("Company Name:"));
        form.add(nameField);
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Email:"));
        form.add(emailField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Update Company (" + selected.getCompanyId() + ")",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String oldName = selected.getCompanyName();
        String oldAddress = selected.getAddress();
        String oldPhone = selected.getPhone();
        String oldEmail = selected.getEmail();

        try {
            hrManager.updateCompany(
                    selected.getCompanyId(),
                    nameField.getText().trim(),
                    addressField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim()
            );
            DataManager.saveData(hrManager);
            notifyChange();
            JOptionPane.showMessageDialog(this, "Company information updated successfully.", "Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            selected.setCompanyName(oldName);
            selected.setAddress(oldAddress);
            selected.setPhone(oldPhone);
            selected.setEmail(oldEmail);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewSelectedCompanyDetails() {
        Company selected = getSelectedCompany();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a company to view its details.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double companyPayroll = 0.0;
        double companyBudgets = 0.0;
        int projectCount = 0;
        ArrayList<Department> depts = selected.getDepartments();
        for (Department d : depts) {
            companyPayroll += d.getTotalPayroll();
            companyBudgets += d.getTotalProjectBudget();
            projectCount += d.getProjectCount();
        }

        StringBuilder sb = new StringBuilder();
        sb.append(selected.displayCompanyInfo()).append("\n");
        sb.append("Total Projects: ").append(projectCount).append("\n");
        sb.append("Total Company Payroll: ").append(UIStyle.formatCurrency(companyPayroll)).append("\n");
        sb.append("Total Projects Budget: ").append(UIStyle.formatCurrency(companyBudgets)).append("\n");
        sb.append("\n================ DEPARTMENTS ================\n");

        if (depts.isEmpty()) {
            sb.append("No departments registered in this company yet.\n");
        } else {
            for (Department d : depts) {
                sb.append("• ").append(d.getDepartmentId())
                        .append(" | ").append(d.getDepartmentName())
                        .append("  —  Staff: ").append(d.getEmployeeCount())
                        .append("  |  Projects: ").append(d.getProjectCount())
                        .append("  |  Payroll: ").append(UIStyle.formatCurrency(d.getTotalPayroll()))
                        .append("\n");
            }
        }

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(UIStyle.FONT_BODY);
        area.setBackground(UIStyle.WHITE);
        area.setForeground(UIStyle.TEXT_DARK);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(560, 340));

        JOptionPane.showMessageDialog(
                this, scroll,
                "Company Overview — " + selected.getCompanyName(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void deleteSelectedCompany() {
        Company selected = getSelectedCompany();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a company to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete company \"" + selected.getCompanyName() + "\" (" + selected.getCompanyId() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (!hrManager.deleteCompany(selected.getCompanyId())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Cannot delete this company because it still contains " + selected.getDepartmentCount() + " department(s).\n"
                    + "Please delete all its departments first.",
                    "Delete Blocked",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        DataManager.saveData(hrManager);
        notifyChange();
        JOptionPane.showMessageDialog(this, "Company deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
    }

    private void notifyChange() {
        refreshData();
        if (onDataChanged != null) {
            onDataChanged.run();
        }
    }
}
