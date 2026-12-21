package hrms;

import java.io.Serializable;
import java.util.ArrayList;

public class Company implements Serializable {

    private static final long serialVersionUID = 1L;

    private String companyId;
    private String companyName;
    private String address;
    private String phone;
    private String email;
    private ArrayList<Department> departments;

    public Company(String companyId, String companyName, String address, String phone, String email) {
        if (companyId == null || companyId.trim().isEmpty()) {
            throw new IllegalArgumentException("Company ID cannot be empty.");
        }
        setCompanyName(companyName);
        setAddress(address);
        setPhone(phone);
        setEmail(email);

        this.companyId = companyId.trim();
        this.departments = new ArrayList<>();
    }

    // Getters
    public String getCompanyId() {
        return companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public ArrayList<Department> getDepartments() {
        return new ArrayList<>(departments);
    }

    public int getDepartmentCount() {
        return departments.size();
    }

    public int getTotalEmployeeCount() {
        int total = 0;
        for (Department d : departments) {
            total += d.getEmployeeCount();
        }
        return total;
    }

    // Setters with validation
    public void setCompanyName(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Company name cannot be empty.");
        }
        this.companyName = companyName.trim();
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Company address cannot be empty.");
        }
        this.address = address.trim();
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Company phone cannot be empty.");
        }
        this.phone = phone.trim();
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Please enter a valid company email.");
        }
        this.email = email.trim();
    }

    // Bidirectional relationship management: Company (1) -> (*) Department
    public boolean addDepartment(Department department) {
        if (department == null) {
            return false;
        }
        for (Department existing : departments) {
            if (existing.getDepartmentId().equalsIgnoreCase(department.getDepartmentId())) {
                return false;
            }
        }
        departments.add(department);
        if (department.getCompany() != this) {
            department.setCompany(this);
        }
        return true;
    }

    public boolean removeDepartment(Department department) {
        if (department == null) {
            return false;
        }
        boolean removed = departments.remove(department);
        if (removed && department.getCompany() == this) {
            department.setCompany(null);
        }
        return removed;
    }

    public String displayCompanyInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Company ID: ").append(companyId).append("\n");
        sb.append("Company Name: ").append(companyName).append("\n");
        sb.append("Address: ").append(address).append("\n");
        sb.append("Phone: ").append(phone).append("\n");
        sb.append("Email: ").append(email).append("\n");
        sb.append("Departments Count: ").append(departments.size()).append("\n");
        sb.append("Total Employees: ").append(getTotalEmployeeCount());
        return sb.toString();
    }

    @Override
    public String toString() {
        return companyId + " - " + companyName;
    }
}
