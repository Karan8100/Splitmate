package src.splitwise.dao;

import src.splitwise.DatabaseConnection;
import src.splitwise.entities.User;

import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {
    // 1. CREATE: Insert a new user into MySQL
    public void saveUser(User user) {
        String query = "INSERT INTO users (id, name, email) VALUES (?, ?, ?)";
         
        Connection conn = DatabaseConnection.getConnection();

        try (
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, user.getId());
            pstmt.setString(2, user.getName());
            pstmt.setString(3, user.getEmail());

            pstmt.executeUpdate();
            System.out.println("✅ User permanently saved to database: " + user.getName());

        } catch (SQLException e) {
            System.err.println("❌ Error saving user: " + e.getMessage());
        }

        }

    // 2. READ: Fetch a user from MySQL by their ID
    public User getUserById(String id) {
        String query = "SELECT * FROM users WHERE id = ?";
        User user = null;

        Connection conn = DatabaseConnection.getConnection();

        try (
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String dbId = rs.getString("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                
                // Reconstruct the User using Constructor 2
                user = new User(dbId, name, email);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error fetching user: " + e.getMessage());
        }
        
        return user;
    }

    public List<User> getAllUsers(){
        List<User> users = new ArrayList<>();
        String Query = "SELECT * from users";

        Connection conn = DatabaseConnection.getConnection();

        try(PreparedStatement pst = conn.prepareStatement(Query)){

            ResultSet rs = pst.executeQuery();

            while(rs.next()){
                users.add(new User(
                    rs.getString("id"), 
                    rs.getString("name"), 
                    rs.getString("email")
                ));
            }

        } catch(SQLException e){
            System.err.println("something went wrong"+e.getMessage());
        }


        return users;
    }

    public void deleteUser(String userId){
        String query = "DELETE FROM users WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, userId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ User successfully deleted from the system.");
            } else {
                System.out.println("⚠️ User not found.");
            }
        } catch (SQLException e) {
            System.err.println("❌ Cannot delete user! They are part of existing groups or expenses. Settle all debts first.");
        }
    }

}


