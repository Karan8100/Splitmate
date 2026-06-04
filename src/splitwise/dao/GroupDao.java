package src.splitwise.dao;
import src.splitwise.DatabaseConnection;
import src.splitwise.entities.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.util.List;
import java.util.ArrayList;


public class GroupDao {
    // 1. CREATE a new Group
    public void createGroup(Group group) {
        String query = "INSERT INTO user_groups (id, name) VALUES (?, ?)";
        
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, group.getId());
            pstmt.setString(2, group.getName());

            pstmt.executeUpdate();
            System.out.println("✅ Group created: " + group.getName());

        } catch (SQLException e) {
            System.err.println("❌ Error creating group: " + e.getMessage());
        }
    }

    // 2. LINK a User to a Group (Many-to-Many Mapping)
    public void addMemberToGroup(String groupId, String userId) {
        String query = "INSERT INTO group_members (group_id, user_id) VALUES (?, ?)";
        
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, groupId);
            pstmt.setString(2, userId);

            pstmt.executeUpdate();
            System.out.println("✅ User linked to Group successfully!");

        } catch (SQLException e) {
            System.err.println("❌ Error linking user to group: " + e.getMessage());
        }
    }

    public List<Group> getAllGroups(){
        String query = "SELECT * FROM user_groups";
        List<Group> groups = new ArrayList<>();

        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            java.sql.ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                
                // Reconstruct the Group using Constructor 2
                Group group = new Group(id, name);
                groups.add(group);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error fetching groups: " + e.getMessage());
        }

        return groups;
    }

    public void removeMemberFromGroup(String groupId, String userId){
        String query = "DELETE FROM group_members WHERE group_id = ? AND user_id = ?";
        
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, groupId);
            pstmt.setString(2, userId);

            int rowsAffected = pstmt.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("✅ User removed from Group successfully!");
            } else {
                System.out.println("⚠️ No matching user-group link found to remove.");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error removing user from group: " + e.getMessage());
        }
    }

    public void deleteGroup(String groupId){
        String query = "DELETE FROM user_groups WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, groupId);

            int rowsAffected = pstmt.executeUpdate();
            if(rowsAffected > 0){
                System.out.println("✅ Group deleted successfully!");
            } else {
                System.out.println("⚠️ No matching group found to delete.");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting group: " + e.getMessage());
        }
    }
}
