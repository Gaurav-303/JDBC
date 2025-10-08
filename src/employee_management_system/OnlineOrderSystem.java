package employee_management_system;

import java.sql.*;
import java.util.Scanner;

public class OnlineOrderSystem {

    private static final String URL = "jdbc:mysql://localhost:3306/OnlineOrderSystem";
    private static final String USER = "root";
    private static final String PASS = "9521275990";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            Scanner sc = new Scanner(System.in);
            System.out.println("1. Insert New Order");
            System.out.println("2. View Order History");
            System.out.println("3. Show Top 3 Customers");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    insertOrderWithTransaction(conn);
                    break;
                case 2:
                    System.out.print("Enter Customer ID: ");
                    int custId = sc.nextInt();
                    viewOrderHistory(conn, custId);
                    break;
                case 3:
                    showTopCustomers(conn);
                    break;
                default:
                    System.out.println("Invalid Choice");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //  Insert order and update last_order_date atomically
    private static void insertOrderWithTransaction(Connection conn) throws SQLException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Customer ID: ");
        int custId = sc.nextInt();
        System.out.print("Enter Order Amount: ");
        double amount = sc.nextDouble();

        String insertOrder = "INSERT INTO Orders (cust_id, order_date, amount) VALUES (?, CURDATE(), ?)";
        String updateCustomer = "UPDATE Customer SET last_order_date = CURDATE() WHERE cust_id = ?";

        conn.setAutoCommit(false); // start transaction

        try (PreparedStatement ps1 = conn.prepareStatement(insertOrder);
             PreparedStatement ps2 = conn.prepareStatement(updateCustomer)) {

            ps1.setInt(1, custId);
            ps1.setDouble(2, amount);
            ps1.executeUpdate();

            ps2.setInt(1, custId);
            ps2.executeUpdate();

            conn.commit(); // commit both
            System.out.println("Order inserted and customer updated successfully!");
        } catch (SQLException e) {
            conn.rollback(); // rollback on error
            System.out.println("Transaction failed! Rolled back.");
            e.printStackTrace();
        } finally {
            conn.setAutoCommit(true);
        }
    }

    //  Fetch order history
    private static void viewOrderHistory(Connection conn, int custId) throws SQLException {
        String sql = "SELECT * FROM Orders WHERE cust_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, custId);
            ResultSet rs = ps.executeQuery();
            System.out.println("Order History for Customer ID: " + custId);
            while (rs.next()) {
                System.out.printf("OrderID: %d | Date: %s | Amount: %.2f%n",
                        rs.getInt("order_id"),
                        rs.getDate("order_date"),
                        rs.getDouble("amount"));
            }
        }
    }

    // Show top 3 customers by total purchase
    private static void showTopCustomers(Connection conn) throws SQLException {
        String sql = """
                SELECT c.cust_id, c.cust_name, SUM(o.amount) AS total
                FROM Customer c
                JOIN Orders o ON c.cust_id = o.cust_id
                GROUP BY c.cust_id, c.cust_name
                ORDER BY total DESC
                LIMIT 3
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            System.out.println("Top 3 Customers by Total Purchase:");
            while (rs.next()) {
                System.out.printf("ID: %d | Name: %s | Total: %.2f%n",
                        rs.getInt("cust_id"),
                        rs.getString("cust_name"),
                        rs.getDouble("total"));
            }
        }
    }
}

