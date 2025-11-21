package views;

import dao.ServicioRealizadoDAO;
import models.Cliente;
import models.ServicioRealizado;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistorialServiciosClienteFrame extends JDialog {

    private Cliente cliente;
    private ServicioRealizadoDAO servicioRealizadoDAO;
    private JTable tabla;

    public HistorialServiciosClienteFrame(Frame owner, Cliente cliente) {
        super(owner, "Historial de Servicios - " + cliente.getNombre(), true);
        this.cliente = cliente;
        this.servicioRealizadoDAO = new ServicioRealizadoDAO();
        initComponents();
        cargarHistorial();
    }

    private void initComponents() {
        setSize(800, 400);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("Historial de servicios del cliente: " + cliente.getNombre(),
                SwingConstants.CENTER);
        lblTitulo.setFont(lblTitulo.getFont().deriveFont(Font.BOLD, 16f));
        add(lblTitulo, BorderLayout.NORTH);

        tabla = new JTable();
        tabla.setModel(new DefaultTableModel(
                new Object[]{"Fecha", "Hora", "Servicio", "Valor", "Barbero", "Observaciones"}, 0
        ));
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        JPanel panelBottom = new JPanel();
        panelBottom.add(btnCerrar);
        add(panelBottom, BorderLayout.SOUTH);
    }

    private void cargarHistorial() {
        List<ServicioRealizado> lista = servicioRealizadoDAO.listarPorCliente(cliente.getId());
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);

        for (ServicioRealizado sr : lista) {
            model.addRow(new Object[]{
                    sr.getFecha().toString(),
                    sr.getHora().toString(),
                    sr.getNombreServicio(),
                    sr.getValorCobrado(),
                    sr.getNombreBarbero(),
                    sr.getObservaciones()
            });
        }

        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Este cliente aún no tiene servicios registrados.",
                    "Sin historial", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
