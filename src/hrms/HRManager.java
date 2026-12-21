package hrms;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;

public class HRManager implements Serializable {

    private static final long serialVersionUID = 1L;

    private final ArrayList<Company> companies;
    private final ArrayList<Department> departments;
    private final ArrayList<Employee> employees;
    private final ArrayList<Project> projects;

    // Default admin credentials (modifiable from Settings and persisted in company_data.ser)
    private String adminUsername = "gamal";
    private String adminPassword = "1234";

    public HRManager() {
        this.companies = new ArrayList<>();
        this.departments = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    // ==================== ADMIN AUTHENTICATION ====================

    public String getAdminUsername() {
        return adminUsername;
    }

    public boolean authenticateAdmin(String username, char[] password) {
        if (username == null || password == null) {
            return false;
        }
        if (!adminUsername.equalsIgnoreCase(username.trim())) {
            return false;
        }
        char[] expected = adminPassword.toCharArray();
        boolean match = Arrays.equals(password, expected);
        Arrays.fill(expected, '\0');
        return match;
    }

    public boolean updateAdminCredentials(String newUsername, char[] newPassword) {
        if (newUsername == null || newUsername.trim().isEmpty()) {
            return false;
        }
        if (newPassword == null || newPassword.length < 4) {
            return false;
        }
        this.adminUsername = newUsername.trim();
        this.adminPassword = new String(newPassword);
        return true;
    }

    // ==================== COMPANY OPERATIONS ====================

    public boolean addCompany(Company company) {
        if (company == null || findCompanyById(company.getCompanyId()) != null) {
            return false;
        }
        companies.add(company);
        return true;
    }

    public Company findCompanyById(String companyId) {
        if (companyId == null) {
            return null;
        }
        for (Company c : companies) {
            if (c.getCompanyId().equalsIgnoreCase(companyId.trim())) {
                return c;
            }
        }
        return null;
    }

    public boolean updateCompany(String companyId, String name, String address, String phone, String email) {
        Company c = findCompanyById(companyId);
        if (c == null) {
            return false;
        }
        c.setCompanyName(name);
        c.setAddress(address);
        c.setPhone(phone);
        c.setEmail(email);
        return true;
    }

    public boolean deleteCompany(String companyId) {
        Company c = findCompanyById(companyId);
        if (c == null || c.getDepartmentCount() > 0) {
            return false;
        }
        return companies.remove(c);
    }

    public ArrayList<Company> getAllCompanies() {
        return new ArrayList<>(companies);
    }

    // ==================== DEPARTMENT OPERATIONS ====================

    public boolean addDepartment(Department department) {
        if (department == null || department.getCompany() == null) {
            return false;
        }
        if (findDepartmentById(department.getDepartmentId()) != null) {
            return false;
        }
        Company owner = findCompanyById(department.getCompany().getCompanyId());
        if (owner == null) {
            return false;
        }
        owner.addDepartment(department);
        departments.add(department);
        return true;
    }

    public Department findDepartmentById(String departmentId) {
        if (departmentId == null) {
            return null;
        }
        for (Department d : departments) {
            if (d.getDepartmentId().equalsIgnoreCase(departmentId.trim())) {
                return d;
            }
        }
        return null;
    }

    public ArrayList<Department> searchDepartmentsByName(String keyword) {
        ArrayList<Department> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllDepartments();
        }
        String q = keyword.trim().toLowerCase();
        for (Department d : departments) {
            if (d.getDepartmentName().toLowerCase().contains(q)
                    || d.getDepartmentId().toLowerCase().contains(q)) {
                result.add(d);
            }
        }
        return result;
    }

    public boolean updateDepartment(String departmentId, String newName, String newDescription) {
        Department d = findDepartmentById(departmentId);
        if (d == null) {
            return false;
        }
        d.setDepartmentName(newName);
        d.setDescription(newDescription);
        return true;
    }

    public boolean deleteDepartment(String departmentId) {
        Department d = findDepartmentById(departmentId);
        // Prevent deleting a department that still has employees or projects
        if (d == null || d.getEmployeeCount() > 0 || d.getProjectCount() > 0) {
            return false;
        }
        if (d.getCompany() != null) {
            d.getCompany().removeDepartment(d);
        }
        return departments.remove(d);
    }

    public ArrayList<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }

    public ArrayList<Department> getDepartmentsByCompany(String companyId) {
        Company c = findCompanyById(companyId);
        if (c == null) {
            return new ArrayList<>();
        }
        return c.getDepartments();
    }

    // ==================== EMPLOYEE OPERATIONS ====================

    public boolean addEmployee(Employee employee) {
        if (employee == null || employee.getDepartment() == null) {
            return false;
        }
        if (findEmployeeById(employee.getEmployeeId()) != null) {
            return false;
        }
        if (findEmployeeByNationalId(employee.getNationalId()) != null) {
            return false;
        }
        Department dept = findDepartmentById(employee.getDepartment().getDepartmentId());
        if (dept == null) {
            return false;
        }
        dept.addEmployee(employee);
        employees.add(employee);
        return true;
    }

    public Employee findEmployeeById(String employeeId) {
        if (employeeId == null) {
            return null;
        }
        for (Employee e : employees) {
            if (e.getEmployeeId().equalsIgnoreCase(employeeId.trim())) {
                return e;
            }
        }
        return null;
    }

    public Employee findEmployeeByNationalId(String nationalId) {
        if (nationalId == null) {
            return null;
        }
        for (Employee e : employees) {
            if (e.getNationalId().equalsIgnoreCase(nationalId.trim())) {
                return e;
            }
        }
        return null;
    }

    public ArrayList<Employee> searchEmployeesByName(String keyword) {
        ArrayList<Employee> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllEmployees();
        }
        String q = keyword.trim().toLowerCase();
        for (Employee e : employees) {
            if (e.getFullName().toLowerCase().contains(q)
                    || e.getEmployeeId().toLowerCase().contains(q)) {
                result.add(e);
            }
        }
        return result;
    }

    public boolean updateEmployee(String employeeId, String fullName, String nationalId,
                                  String phone, String email, String jobTitle,
                                  double salary, String hireDate, Employee manager) {
        Employee emp = findEmployeeById(employeeId);
        if (emp == null) {
            return false;
        }
        Employee existingNat = findEmployeeByNationalId(nationalId);
        if (existingNat != null && existingNat != emp) {
            throw new IllegalArgumentException("Another employee already has this National ID.");
        }
        emp.updateEmployeeInfo(fullName, nationalId, phone, email, jobTitle, salary, hireDate);
        emp.setManager(manager);
        return true;
    }

    public boolean deleteEmployee(String employeeId) {
        Employee emp = findEmployeeById(employeeId);
        if (emp == null) {
            return false;
        }
        // Clear manager reference from subordinates
        for (Employee other : employees) {
            if (other.getManager() == emp) {
                other.setManager(null);
            }
        }
        // Remove employee from any assigned projects
        for (Project p : projects) {
            p.removeEmployee(emp);
        }
        if (emp.getDepartment() != null) {
            emp.getDepartment().removeEmployee(emp);
        }
        return employees.remove(emp);
    }

    public boolean transferEmployee(String employeeId, String newDepartmentId) {
        Employee emp = findEmployeeById(employeeId);
        Department newDept = findDepartmentById(newDepartmentId);

        if (emp == null || newDept == null) {
            return false;
        }
        Department oldDept = emp.getDepartment();
        if (oldDept == newDept) {
            return false;
        }

        if (oldDept != null) {
            oldDept.removeEmployee(emp);
        }
        newDept.addEmployee(emp);
        emp.setDepartment(newDept);
        return true;
    }

    public ArrayList<Employee> getAllEmployees() {
        return new ArrayList<>(employees);
    }

    public ArrayList<Employee> getEmployeesByDepartment(String departmentId) {
        Department d = findDepartmentById(departmentId);
        if (d == null) {
            return new ArrayList<>();
        }
        return d.getEmployees();
    }

    // ==================== PROJECT OPERATIONS ====================

    public boolean addProject(Project project) {
        if (project == null || project.getDepartment() == null) {
            return false;
        }
        if (findProjectById(project.getProjectId()) != null) {
            return false;
        }
        Department dept = findDepartmentById(project.getDepartment().getDepartmentId());
        if (dept == null) {
            return false;
        }
        dept.addProject(project);
        projects.add(project);
        return true;
    }

    public Project findProjectById(String projectId) {
        if (projectId == null) {
            return null;
        }
        for (Project p : projects) {
            if (p.getProjectId().equalsIgnoreCase(projectId.trim())) {
                return p;
            }
        }
        return null;
    }

    public ArrayList<Project> searchProjects(String keyword) {
        ArrayList<Project> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProjects();
        }
        String q = keyword.trim().toLowerCase();
        for (Project p : projects) {
            if (p.getProjectName().toLowerCase().contains(q)
                    || p.getProjectId().toLowerCase().contains(q)
                    || p.getStatus().toLowerCase().contains(q)) {
                result.add(p);
            }
        }
        return result;
    }

    public boolean updateProject(String projectId, String name, String description,
                                 double budget, String status, String deadline) {
        Project p = findProjectById(projectId);
        if (p == null) {
            return false;
        }
        p.setProjectName(name);
        p.setDescription(description);
        p.setBudget(budget);
        p.setStatus(status);
        p.setDeadline(deadline);
        return true;
    }

    public boolean deleteProject(String projectId) {
        Project p = findProjectById(projectId);
        if (p == null) {
            return false;
        }
        if (p.getDepartment() != null) {
            p.getDepartment().removeProject(p);
        }
        return projects.remove(p);
    }

    public boolean assignEmployeeToProject(String projectId, String employeeId) {
        Project p = findProjectById(projectId);
        Employee e = findEmployeeById(employeeId);
        if (p == null || e == null) {
            return false;
        }
        return p.assignEmployee(e);
    }

    public boolean removeEmployeeFromProject(String projectId, String employeeId) {
        Project p = findProjectById(projectId);
        Employee e = findEmployeeById(employeeId);
        if (p == null || e == null) {
            return false;
        }
        return p.removeEmployee(e);
    }

    public ArrayList<Project> getAllProjects() {
        return new ArrayList<>(projects);
    }

    public ArrayList<Project> getProjectsByDepartment(String departmentId) {
        Department d = findDepartmentById(departmentId);
        if (d == null) {
            return new ArrayList<>();
        }
        return d.getProjects();
    }

    public ArrayList<Project> getProjectsByEmployee(String employeeId) {
        Employee e = findEmployeeById(employeeId);
        ArrayList<Project> result = new ArrayList<>();
        if (e == null) {
            return result;
        }
        for (Project p : projects) {
            if (p.hasEmployee(e)) {
                result.add(p);
            }
        }
        return result;
    }

    // ==================== FINANCE & PAYROLL OPERATIONS ====================

    public boolean adjustEmployeeSalary(String employeeId, double newSalary) {
        Employee emp = findEmployeeById(employeeId);
        if (emp == null) {
            return false;
        }
        emp.setSalary(newSalary);
        return true;
    }

    public int applyDepartmentRaise(String departmentId, double percentage) {
        if (percentage <= 0 || percentage > 100) {
            throw new IllegalArgumentException("Raise percentage must be between 0.1% and 100%.");
        }
        Department dept = findDepartmentById(departmentId);
        if (dept == null) {
            return 0;
        }
        int updated = 0;
        for (Employee e : dept.getEmployees()) {
            double updatedSalary = Math.round(e.getSalary() * (1.0 + percentage / 100.0) * 100.0) / 100.0;
            e.setSalary(updatedSalary);
            updated++;
        }
        return updated;
    }

    // ==================== DYNAMIC STATISTICS ====================

    public int getTotalCompanies() {
        return companies.size();
    }

    public int getTotalDepartments() {
        return departments.size();
    }

    public int getTotalEmployees() {
        return employees.size();
    }

    public int getTotalProjects() {
        return projects.size();
    }

    public int getActiveProjectsCount() {
        int count = 0;
        for (Project p : projects) {
            if ("Active".equalsIgnoreCase(p.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public double getTotalPayroll() {
        double total = 0.0;
        for (Employee e : employees) {
            total += e.getSalary();
        }
        return total;
    }

    public double getAverageSalary() {
        if (employees.isEmpty()) {
            return 0.0;
        }
        return getTotalPayroll() / employees.size();
    }

    public double getTotalProjectBudget() {
        double total = 0.0;
        for (Project p : projects) {
            total += p.getBudget();
        }
        return total;
    }

    // ==================== ID GENERATORS ====================

    public String generateNextCompanyId() {
        int num = companies.size() + 1;
        while (findCompanyById(String.format("COMP-%03d", num)) != null) {
            num++;
        }
        return String.format("COMP-%03d", num);
    }

    public String generateNextDepartmentId() {
        int num = departments.size() + 1;
        while (findDepartmentById(String.format("DEPT-%03d", num)) != null) {
            num++;
        }
        return String.format("DEPT-%03d", num);
    }

    public String generateNextEmployeeId() {
        int num = employees.size() + 1;
        while (findEmployeeById(String.format("EMP-%03d", num)) != null) {
            num++;
        }
        return String.format("EMP-%03d", num);
    }

    public String generateNextProjectId() {
        int num = projects.size() + 1;
        while (findProjectById(String.format("PRJ-%03d", num)) != null) {
            num++;
        }
        return String.format("PRJ-%03d", num);
    }
}
