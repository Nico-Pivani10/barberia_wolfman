package dao;

import database.ConnectionFactory;
import models.ServicioRealizado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioRealizadoDAO {

    public void insertar(ServicioRealizado s) {
        String sql = "INSERT INTO servicios_realizados " +
                "(fecha, hora, cliente_id, barbero_id, servicio_id, valor_cobrado, estado, observaciones) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, s.getFecha());
            stmt.setTime(2, s.getHora());
            stmt.setInt(3, s.getClienteId());
            stmt.setInt(4, s.getBarberoId());
            stmt.setInt(5, s.getServicioId());
            stmt.setDouble(6, s.getValorCobrado());
            stmt.setString(7, s.getEstado());
            stmt.setString(8, s.getObservaciones());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 🔹 Listar servicios por fecha (para la pantalla de resumen diario)
    public List<ServicioRealizado> listarPorFecha(Date fecha) {
        String sql = "SELECT sr.*, cli.nombre AS nombre_cliente, b.nombre AS nombre_barbero, s.nombre AS nombre_servicio " +
                     "FROM servicios_realizados sr " +
                     "JOIN clientes cli ON sr.cliente_id = cli.id " +
                     "JOIN barberos b ON sr.barbero_id = b.id " +
                     "JOIN servicios s ON sr.servicio_id = s.id " +
                     "WHERE sr.fecha = ? ORDER BY sr.hora";
        List<ServicioRealizado> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, fecha);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ServicioRealizado sr = mapear(rs);
                    lista.add(sr);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // 🔹 NUEVO: listar historial por cliente (todas las fechas)
    public List<ServicioRealizado> listarPorCliente(int clienteId) {
        String sql = "SELECT sr.*, cli.nombre AS nombre_cliente, b.nombre AS nombre_barbero, s.nombre AS nombre_servicio " +
                     "FROM servicios_realizados sr " +
                     "JOIN clientes cli ON sr.cliente_id = cli.id " +
                     "JOIN barberos b ON sr.barbero_id = b.id " +
                     "JOIN servicios s ON sr.servicio_id = s.id " +
                     "WHERE sr.cliente_id = ? " +
                     "ORDER BY sr.fecha DESC, sr.hora DESC";

        List<ServicioRealizado> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clienteId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ServicioRealizado sr = mapear(rs);
                    lista.add(sr);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Método auxiliar para no repetir código
    private ServicioRealizado mapear(ResultSet rs) throws SQLException {
        ServicioRealizado sr = new ServicioRealizado();
        sr.setId(rs.getInt("id"));
        sr.setFecha(rs.getDate("fecha"));
        sr.setHora(rs.getTime("hora"));
        sr.setClienteId(rs.getInt("cliente_id"));
        sr.setBarberoId(rs.getInt("barbero_id"));
        sr.setServicioId(rs.getInt("servicio_id"));
        sr.setValorCobrado(rs.getDouble("valor_cobrado"));
        sr.setEstado(rs.getString("estado"));
        sr.setObservaciones(rs.getString("observaciones"));
        sr.setNombreCliente(rs.getString("nombre_cliente"));
        sr.setNombreBarbero(rs.getString("nombre_barbero"));
        sr.setNombreServicio(rs.getString("nombre_servicio"));
        return sr;
    }
}
