package hrms;

import java.io.Serializable;
import java.util.ArrayList;

public class Project implements Serializable {

    private static final long serialVersionUID = 1L;

    private String projectId;
    private String projectName;
    private String description;
    private double budget;
    private String status; // Active, Review, Completed, On Hold
    private String deadline;
    private Department department;
    private ArrayList<Employee> assignedEmployees;

    public Project(String projectId, String projectName, String description,
                   double budget, String status, String deadline, Department department) {
        if (projectId == null || projectId.trim().isEmpty()) {
            throw new IllegalArgumentException("Project ID cannot be empty.");
        }
        if (department == null) {
            throw new IllegalArgumentException("Project must belong to a valid department.");
        }
        setProjectName(projectName);
        setDescription(description);
        setBudget(budget);
        setStatus(status);
        setDeadline(deadline);

        this.projectId = projectId.trim();
        this.department = department;
        this.assignedEmployees = new ArrayList<>();
    }

    // Getters
    public String getProjectId() {
        return projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public String getDescription() {
        return description;
    }

    public double getBudget() {
        return budget;
    }

    public String getStatus() {
        return status;
    }

    public String getDeadline() {
        return deadline;
    }

    public Department getDepartment() {
        return department;
    }

    public ArrayList<Employee> getAssignedEmployees() {
        return new ArrayList<>(assignedEmployees);
    }

    public int getTeamSize() {
        return assignedEmployees.size();
    }

    // Setters with validation
    public void setProjectName(String projectName) {
        if (projectName == null || projectName.trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be empty.");
        }
        this.projectName = projectName.trim();
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public void setBudget(double budget) {
        if (budget < 0 || !Double.isFinite(budget)) {
            throw new IllegalArgumentException("Project budget must be a non-negative number.");
        }
        this.budget = budget;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Project status cannot be empty.");
        }
        this.status = status.trim();
    }

    public void setDeadline(String deadline) {
        if (deadline == null || deadline.trim().isEmpty()) {
            throw new IllegalArgumentException("Project deadline cannot be empty.");
        }
        this.deadline = deadline.trim();
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    // Team assignment methods
    public boolean assignEmployee(Employee employee) {
        if (employee == null) {
            return false;
        }
        for (Employee existing : assignedEmployees) {
            if (existing.getEmployeeId().equalsIgnoreCase(employee.getEmployeeId())) {
                return false;
            }
        }
        assignedEmployees.add(employee);
        return true;
    }

    public boolean removeEmployee(Employee employee) {
        if (employee == null) {
            return false;
        }
        return assignedEmployees.remove(employee);
    }

    public boolean hasEmployee(Employee employee) {
        if (employee == null) {
            return false;
        }
        for (Employee existing : assignedEmployees) {
            if (existing.getEmployeeId().equalsIgnoreCase(employee.getEmployeeId())) {
                return true;
            }
        }
        return false;
    }

    public String displayProjectInfo() {
        String deptName = (department != null) ? department.getDepartmentName() : "Unassigned";
        String compName = (department != null && department.getCompany() != null)
                ? department.getCompany().getCompanyName() : "Unassigned";

        StringBuilder sb = new StringBuilder();
        sb.append("Project ID: ").append(projectId).append("\n");
        sb.append("Project Name: ").append(projectName).append("\n");
        sb.append("Department: ").append(deptName).append("\n");
        sb.append("Company: ").append(compName).append("\n");
        sb.append("Status: ").append(status).append("\n");
        sb.append("Deadline: ").append(deadline).append("\n");
        sb.append("Budget: ").append(String.format("%,.2f EGP", budget)).append("\n");
        sb.append("Description: ").append(description.isEmpty() ? "-" : description).append("\n");
        sb.append("\nAssigned Team (").append(assignedEmployees.size()).append("):\n");

        if (assignedEmployees.isEmpty()) {
            sb.append("• No employees assigned yet.\n");
        } else {
            for (Employee e : assignedEmployees) {
                sb.append("• ").append(e.getEmployeeId())
                        .append(" - ").append(e.getFullName())
                        .append(" (").append(e.getJobTitle()).append(")\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return projectId + " - " + projectName;
    }
}
