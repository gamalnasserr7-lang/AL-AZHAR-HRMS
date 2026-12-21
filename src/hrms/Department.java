package hrms;

import java.io.Serializable;
import java.util.ArrayList;

public class Department implements Serializable {

    private static final long serialVersionUID = 1L;

    private String departmentId;
    private String departmentName;
    private String description;
    private Company company;
    private ArrayList<Employee> employees;
    private ArrayList<Project> projects;

    public Department(String departmentId, String departmentName, String description, Company company) {
        if (departmentId == null || departmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Department ID cannot be empty.");
        }
        if (company == null) {
            throw new IllegalArgumentException("Department must belong to a valid company.");
        }
        setDepartmentName(departmentName);
        setDescription(description);

        this.departmentId = departmentId.trim();
        this.company = company;
        this.employees = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    // Getters
    public String getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getDescription() {
        return description;
    }

    public Company getCompany() {
        return company;
    }

    public ArrayList<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    public int getEmployeeCount() {
        return employees.size();
    }

    public double getTotalPayroll() {
        double total = 0.0;
        for (Employee emp : employees) {
            total += emp.getSalary();
        }
        return total;
    }

    public ArrayList<Project> getProjects() {
        return new ArrayList<>(projects);
    }

    public int getProjectCount() {
        return projects.size();
    }

    public double getTotalProjectBudget() {
        double total = 0.0;
        for (Project p : projects) {
            total += p.getBudget();
        }
        return total;
    }

    // Setters
    public void setDepartmentName(String departmentName) {
        if (departmentName == null || departmentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be empty.");
        }
        this.departmentName = departmentName.trim();
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    // Bidirectional relationship: Department (1) -> (*) Employee
    public boolean addEmployee(Employee employee) {
        if (employee == null) {
            return false;
        }
        for (Employee existing : employees) {
            if (existing.getEmployeeId().equalsIgnoreCase(employee.getEmployeeId())) {
                return false;
            }
        }
        employees.add(employee);
        if (employee.getDepartment() != this) {
            employee.setDepartment(this);
        }
        return true;
    }

    public boolean removeEmployee(Employee employee) {
        if (employee == null) {
            return false;
        }
        boolean removed = employees.remove(employee);
        if (removed && employee.getDepartment() == this) {
            employee.setDepartment(null);
        }
        return removed;
    }

    // Bidirectional relationship: Department (1) -> (*) Project
    public boolean addProject(Project project) {
        if (project == null) {
            return false;
        }
        for (Project existing : projects) {
            if (existing.getProjectId().equalsIgnoreCase(project.getProjectId())) {
                return false;
            }
        }
        projects.add(project);
        if (project.getDepartment() != this) {
            project.setDepartment(this);
        }
        return true;
    }

    public boolean removeProject(Project project) {
        if (project == null) {
            return false;
        }
        boolean removed = projects.remove(project);
        if (removed && project.getDepartment() == this) {
            project.setDepartment(null);
        }
        return removed;
    }

    public String displayDepartmentInfo() {
        String companyName = (company != null) ? company.getCompanyName() : "Unassigned";
        StringBuilder sb = new StringBuilder();
        sb.append("Department ID: ").append(departmentId).append("\n");
        sb.append("Department Name: ").append(departmentName).append("\n");
        sb.append("Description: ").append(description.isEmpty() ? "-" : description).append("\n");
        sb.append("Company: ").append(companyName).append("\n");
        sb.append("Employees Count: ").append(employees.size()).append("\n");
        sb.append("Department Payroll: ").append(String.format("%,.2f EGP", getTotalPayroll())).append("\n");
        sb.append("Projects Count: ").append(projects.size()).append("\n");
        sb.append("Projects Budget: ").append(String.format("%,.2f EGP", getTotalProjectBudget()));
        return sb.toString();
    }

    @Override
    public String toString() {
        return departmentId + " - " + departmentName;
    }
}
