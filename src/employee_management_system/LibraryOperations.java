package employee_management_system;

import java.sql.*;
import java.util.Scanner;

public class LibraryOperations {

    static Scanner sc = new Scanner(System.in);

    public static void issueBook() throws Exception {
        Connection con = DBConnection.getConnection();
        System.out.print("Enter Student ID: ");
        int sid = sc.nextInt();
        System.out.print("Enter Book ID: ");
        int bid = sc.nextInt();

        // Check availability
        PreparedStatement ps1 = con.prepareStatement("SELECT available_copies FROM Book WHERE book_id = ?");
        ps1.setInt(1, bid);
        ResultSet rs = ps1.executeQuery();
        if (rs.next() && rs.getInt(1) > 0) {
            // Issue book
            PreparedStatement ps2 = con.prepareStatement(
                    "INSERT INTO Issue(student_id, book_id, issue_date) VALUES (?, ?, CURDATE())");
            ps2.setInt(1, sid);
            ps2.setInt(2, bid);
            ps2.executeUpdate();

            // Update available copies
            PreparedStatement ps3 = con.prepareStatement(
                    "UPDATE Book SET available_copies = available_copies - 1 WHERE book_id = ?");
            ps3.setInt(1, bid);
            ps3.executeUpdate();

            System.out.println("Book issued successfully!");
        } else {
            System.out.println("Book not available!");
        }
        con.close();
    }

    public static void returnBook() throws Exception {
        Connection con = DBConnection.getConnection();
        System.out.print("Enter Issue ID: ");
        int iid = sc.nextInt();

        // Get book_id from Issue table
        PreparedStatement ps1 = con.prepareStatement("SELECT book_id FROM Issue WHERE issue_id = ?");
        ps1.setInt(1, iid);
        ResultSet rs = ps1.executeQuery();

        if (rs.next()) {
            int bid = rs.getInt("book_id");

            // Update return date
            PreparedStatement ps2 = con.prepareStatement("UPDATE Issue SET return_date = CURDATE() WHERE issue_id = ?");
            ps2.setInt(1, iid);
            ps2.executeUpdate();

            // Increase available copies
            PreparedStatement ps3 = con.prepareStatement(
                    "UPDATE Book SET available_copies = available_copies + 1 WHERE book_id = ?");
            ps3.setInt(1, bid);
            ps3.executeUpdate();

            System.out.println("Book returned successfully!");
        } else {
            System.out.println("Invalid Issue ID!");
        }
        con.close();
    }

    public static void searchBook() throws Exception {
        Connection con = DBConnection.getConnection();
        System.out.print("Enter keyword (title/author): ");
        sc.nextLine();
        String keyword = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM Book WHERE title LIKE ? OR author LIKE ?");
        ps.setString(1, "%" + keyword + "%");
        ps.setString(2, "%" + keyword + "%");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            System.out.println("Book ID: " + rs.getInt("book_id") +
                    ", Title: " + rs.getString("title") +
                    ", Author: " + rs.getString("author") +
                    ", Available: " + rs.getInt("available_copies"));
        }
        con.close();
    }

    public static void studentReport() throws Exception {
        Connection con = DBConnection.getConnection();
        System.out.print("Enter Student ID: ");
        int sid = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
                "SELECT i.issue_id, b.title, i.issue_date, i.return_date " +
                        "FROM Issue i JOIN Book b ON i.book_id = b.book_id " +
                        "WHERE i.student_id = ?");
        ps.setInt(1, sid);
        ResultSet rs = ps.executeQuery();

        System.out.println("Issue ID | Title | Issue Date | Return Date");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " | " + rs.getString(2) +
                    " | " + rs.getDate(3) + " | " + rs.getDate(4));
        }
        con.close();
    }

    public static void main(String[] args) throws Exception {
        while (true) {
            System.out.println("\n--- Library Menu ---");
            System.out.println("1. Issue Book");
            System.out.println("2. Return Book");
            System.out.println("3. Search Book");
            System.out.println("4. Student Report");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> issueBook();
                case 2 -> returnBook();
                case 3 -> searchBook();
                case 4 -> studentReport();
                case 5 -> { System.exit(0); }
                default -> System.out.println("Invalid choice!");
            }
        }
    }
}

