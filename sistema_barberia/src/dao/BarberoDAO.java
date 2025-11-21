package dao;

import database.ConnectionFactory;
import models.Barbero;

import java.sql.*;

public class BarberoDAO {

    public Barbero autenticar(String user, String pass) {
        String sql = "SELECT id, nombre, usuario FROM barberos WHERE usuario = ? AND password = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user);
            stmt.setString(2, pass);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Barbero b = new Barbero();
                b.setId(rs.getInt("id"));
                b.setNombre(rs.getString("nombre"));
                b.setUsuario(rs.getString("usuario"));
                return b;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}
