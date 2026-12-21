package hrms;

import java.io.Serializable;

public class Employee implements Serializable {

    private static final long serialVersionUID = 1L;

    private String employeeId;
    private String fullName;
    private String nationalId;
    private String phone;
    private String email;
    private String jobTitle;
    private double salary;
    private String hireDate;
    private Department department;
    private Employee manager; // Optional reverse/self reference to direct manager

    public Employee(String employeeId, String fullName, String nationalId,
                    String phone, String email, String jobTitle,
                    double salary, String hireDate, Department department) {
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty.");
        }
        if (department == null) {
            throw new IllegalArgumentException("Employee must belong to a valid department.");
        }

        this.employeeId = employeeId.trim();
        updateEmployeeInfo(fullName, nationalId, phone, email, jobTitle, salary, hireDate);
        this.department = department;
    }

    // Getters
    public String getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public double getSalary() {
        return salary;
    }

    public String getHireDate() {
        return hireDate;
    }

    public Department getDepartment() {
        return department;
    }

    public Employee getManager() {
        return manager;
    }

    // Setters with validation
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public void setNationalId(String nationalId) {
        if (nationalId == null || nationalId.trim().isEmpty()) {
            throw new IllegalArgumentException("National ID cannot be empty.");
        }
        this.nationalId = nationalId.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty.");
        }
        this.phone = phone.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        this.email = email.trim();
    }

    public void setJobTitle(String jobTitle) {
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Job title cannot be empty.");
        }
        this.jobTitle = jobTitle.trim();
    }

    public void setSalary(double salary) {
        if (salary < 0 || !Double.isFinite(salary)) {
            throw new IllegalArgumentException("Salary must be a non-negative number.");
        }
        this.salary = salary;
    }

    public void setHireDate(String hireDate) {
        if (hireDate == null || hireDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Hire date cannot be empty.");
        }
        this.hireDate = hireDate.trim();
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public void setManager(Employee manager) {
        if (manager == this) {
            throw new IllegalArgumentException("An employee cannot be their own manager.");
        }
        this.manager = manager;
    }

    public void updateEmployeeInfo(String fullName, String nationalId, String phone,
                                   String email, String jobTitle, double salary, String hireDate) {
        setFullName(fullName);
        setNationalId(nationalId);
        setPhone(phone);
        setEmail(email);
        setJobTitle(jobTitle);
        setSalary(salary);
        setHireDate(hireDate);
    }

    public String displayEmployeeInfo() {
        String deptName = (department != null) ? department.getDepartmentName() : "Unassigned";
        String compName = (department != null && department.getCompany() != null)
                ? department.getCompany().getCompanyName() : "Unassigned";
        String mgrName = (manager != null) ? manager.getFullName() + " (" + manager.getEmployeeId() + ")" : "None";

        StringBuilder sb = new StringBuilder();
        sb.append("Employee ID: ").append(employeeId).append("\n");
        sb.append("Full Name: ").append(fullName).append("\n");
        sb.append("National ID: ").append(nationalId).append("\n");
        sb.append("Job Title: ").append(jobTitle).append("\n");
        sb.append("Salary: ").append(String.format("%,.2f EGP", salary)).append("\n");
        sb.append("Hire Date: ").append(hireDate).append("\n");
        sb.append("Phone: ").append(phone).append("\n");
        sb.append("Email: ").append(email).append("\n");
        sb.append("Department: ").append(deptName).append("\n");
        sb.append("Company: ").append(compName).append("\n");
        sb.append("Direct Manager: ").append(mgrName);
        return sb.toString();
    }

    @Override
    public String toString() {
        return employeeId + " - " + fullName;
    }
}
