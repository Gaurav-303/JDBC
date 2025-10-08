package employee_management_system;

import java.sql.*;
import java.util.Scanner;

public class EmployeeManagementApp {
    // change these to match your DB
    private static final String URL = "jdbc:mysql://localhost:3306/ems";
    private static final String USER = "root";
    private static final String PASS = "9521275990";

    public static void main(String[] args) {
        try {
            // optional for older drivers; modern drivers auto-register
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC driver not found. Add connector jar to classpath.");
        }

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Employee Management ---");
            System.out.println("1. List employees by department name");
            System.out.println("2. Insert new employee");
            System.out.println("3. Update salary by emp_id");
            System.out.println("4. Delete employee by emp_id");
            System.out.println("5. Exit");
            System.out.print("Choose: ");
            int choice = Integer.parseInt(sc.nextLine().trim());

            try {
                switch (choice) {
                    case 1 -> listEmployeesByDepartment(sc);
                    case 2 -> insertEmployee(sc);
                    case 3 -> updateSalary(sc);
                    case 4 -> deleteEmployee(sc);
                    case 5 -> {
                        System.out.println("Bye!");
                        sc.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static void listEmployeesByDepartment(Scanner sc) throws SQLException {
        System.out.print("Enter department name: ");
        String deptName = sc.nextLine().trim();

        String sql = "SELECT e.emp_id, e.name, e.designation, e.salary, d.dept_name " +
                "FROM Employee e JOIN Department d ON e.dept_id = d.dept_id " +
                "WHERE d.dept_name = ?";
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, deptName);
            try (ResultSet rs = pst.executeQuery()) {
                boolean any = false;
                System.out.printf("%-6s %-15s %-20s %-10s %-10s%n", "ID", "Name", "Designation", "Salary", "Dept");
                while (rs.next()) {
                    any = true;
                    System.out.printf("%-6d %-15s %-20s %-10.2f %-10s%n",
                            rs.getInt("emp_id"),
                            rs.getString("name"),
                            rs.getString("designation"),
                            rs.getDouble("salary"),
                            rs.getString("dept_name"));
                }
                if (!any) System.out.println("No employees found in department: " + deptName);
            }
        }
    }

    private static void insertEmployee(Scanner sc) throws SQLException {
        // Show departments to help user choose
        String showDept = "SELECT dept_id, dept_name FROM Department";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(showDept)) {
            System.out.println("Departments:");
            while (rs.next()) {
                System.out.printf("%d - %s%n", rs.getInt("dept_id"), rs.getString("dept_name"));
            }
        }

        System.out.print("Enter emp_id (int): ");
        int empId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Enter name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter designation: ");
        String desig = sc.nextLine().trim();
        System.out.print("Enter salary (number): ");
        double salary = Double.parseDouble(sc.nextLine().trim());
        System.out.print("Enter dept_id (int): ");
        int deptId = Integer.parseInt(sc.nextLine().trim());

        String insertSql = "INSERT INTO Employee (emp_id, name, designation, salary, dept_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(insertSql)) {
            pst.setInt(1, empId);
            pst.setString(2, name);
            pst.setString(3, desig);
            pst.setDouble(4, salary);
            pst.setInt(5, deptId);
            int affected = pst.executeUpdate();
            System.out.println("Inserted rows: " + affected);
        }
    }

    private static void updateSalary(Scanner sc) throws SQLException {
        System.out.print("Enter emp_id to update: ");
        int empId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Enter new salary: ");
        double newSalary = Double.parseDouble(sc.nextLine().trim());

        String updateSql = "UPDATE Employee SET salary = ? WHERE emp_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(updateSql)) {
            pst.setDouble(1, newSalary);
            pst.setInt(2, empId);
            int updated = pst.executeUpdate();
            System.out.println("Updated rows: " + updated);
        }
    }

    private static void deleteEmployee(Scanner sc) throws SQLException {
        System.out.print("Enter emp_id to delete: ");
        int empId = Integer.parseInt(sc.nextLine().trim());

        String deleteSql = "DELETE FROM Employee WHERE emp_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(deleteSql)) {
            pst.setInt(1, empId);
            int deleted = pst.executeUpdate();
            System.out.println("Deleted rows: " + deleted);
        }
    }
}

