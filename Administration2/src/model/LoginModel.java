package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginModel {
    
    public static class LoginResult {
        public String role;
        public int userId;
        
        public LoginResult(String role, int userId) {
            this.role = role;
            this.userId = userId;
        }
    }

    public LoginResult validateLogin(String email, String password) {
        String query = """
            SELECT r.nom_role, u.id_utilisateur 
            FROM utilisateurs u
            JOIN roles r ON u.id_role = r.id_role
            WHERE u.email = ? AND u.mot_de_passe = ?
        """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String role = rs.getString("nom_role");
                int userId = rs.getInt("id_utilisateur");
                return new LoginResult(role, userId);
            } else {
                return null;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}