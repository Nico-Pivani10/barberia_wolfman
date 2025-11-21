package dao;

import database.ConnectionFactory;
import models.Cita;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public List<Cita> listarPorFecha(Date fecha) {
        String sql = "SELECT c.*, cli.nombre AS nombre_cliente " +
                     "FROM citas c JOIN clientes cli ON c.cliente_id = cli.id " +
                     "WHERE c.fecha = ? ORDER BY c.hora";
        List<Cita> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, fecha);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cita c = new Cita();
                    c.setId(rs.getInt("id"));
                    c.setFecha(rs.getDate("fecha"));
                    c.setHora(rs.getTime("hora"));
                    c.setClienteId(rs.getInt("cliente_id"));
                    c.setBarberoId(rs.getInt("barbero_id"));
                    c.setEstado(rs.getString("estado"));
                    c.setObservaciones(rs.getString("observaciones"));
                    c.setNombreCliente(rs.getString("nombre_cliente"));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public void guardar(Cita c) {
        String sql = "INSERT INTO citas (fecha, hora, cliente_id, barbero_id, estado, observaciones) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, c.getFecha());
            stmt.setTime(2, c.getHora());
            stmt.setInt(3, c.getClienteId());
            stmt.setInt(4, c.getBarberoId());
            stmt.setString(5, c.getEstado());
            stmt.setString(6, c.getObservaciones());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void actualizarEstado(int id, String estado) {
        String sql = "UPDATE citas SET estado=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, estado);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
