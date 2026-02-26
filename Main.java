import java.sql.*;
import java.util.Scanner;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Main {

    static String url = "jdbc:mysql://localhost:3306/fitness_app?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    static String user = "root";
    static String dbPassword = "Vaarthi_19";   // <-- change this

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== FITNESS APP =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    register(sc);
                    break;
                case 2:
                    login(sc);
                    break;
                case 3:
                    System.out.println("Exiting...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= REGISTER =================
    public static void register(Scanner sc) {

        try (Connection con = DriverManager.getConnection(url, user, dbPassword)) {

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            // Check duplicate username
            String checkQuery = "SELECT * FROM users WHERE username = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                System.out.println("Username already exists!");
                return;
            }

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            // Hash password
            String hashedPassword = hashPassword(password);

            System.out.print("Enter age: ");
            int age = sc.nextInt();

            System.out.print("Enter weight: ");
            double weight = sc.nextDouble();
            sc.nextLine();

            System.out.print("Enter fitness goal: ");
            String goal = sc.nextLine();

            String insertQuery = "INSERT INTO users (username, password, age, weight, fitness_goal) VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(insertQuery);
            ps.setString(1, username);
            ps.setString(2, hashedPassword);
            ps.setInt(3, age);
            ps.setDouble(4, weight);
            ps.setString(5, goal);

            ps.executeUpdate();

            System.out.println("Registration Successful!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LOGIN =================
    public static void login(Scanner sc) {

        try (Connection con = DriverManager.getConnection(url, user, dbPassword)) {

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            String query = "SELECT * FROM users WHERE username = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedHash = rs.getString("password");

                if (hashPassword(password).equals(storedHash)) {
                    System.out.println("\nLogin Successful!");
                    System.out.println("Welcome " + rs.getString("username"));
                    System.out.println("Age: " + rs.getInt("age"));
                    System.out.println("Weight: " + rs.getDouble("weight"));
                    System.out.println("Goal: " + rs.getString("fitness_goal"));
                } else {
                    System.out.println("Invalid Credentials!");
                }

            } else {
                System.out.println("Invalid Credentials!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= HASH FUNCTION =================
    public static String hashPassword(String password) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();

            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}