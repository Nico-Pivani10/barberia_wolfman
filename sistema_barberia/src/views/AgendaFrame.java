package views;

import dao.CitaDAO;
import models.Barbero;
import models.Cita;
import models.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AgendaFrame extends JDialog {

    private Barbero barbero;
    private CitaDAO citaDAO;
    private JTable tabla;
    private JTextField txtFecha;

    public AgendaFrame(Frame owner, Barbero barbero) {
        super(owner, "Agenda de Citas", true);
        this.barbero = barbero;
        this.citaDAO = new CitaDAO();
        initComponents();
        cargarAgenda(LocalDate.now());
    }

    private void initComponents() {
        setSize(600, 500);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        JPanel panelTop = new JPanel();
        panelTop.add(new JLabel("Fecha (YYYY-MM-DD):"));
        txtFecha = new JTextField(LocalDate.now().toString(), 10);
        JButton btnCargar = new JButton("Cargar");
        btnCargar.addActionListener(e -> {
            try {
                LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
                cargarAgenda(fecha);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Fecha inválida.");
            }
        });
        panelTop.add(txtFecha);
        panelTop.add(btnCargar);
        add(panelTop, BorderLayout.NORTH);

        tabla = new JTable();
        tabla.setModel(new DefaultTableModel(new Object[]{"Hora", "Cliente", "Estado"}, 0));
        tabla.setDefaultRenderer(Object.class, new EstadoCellRenderer());
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        JPanel panelBottom = new JPanel();
        JButton btnAsignar = new JButton("Asignar Cliente");
        JButton btnRealizada = new JButton("Marcar Realizada");
        JButton btnNoVino = new JButton("Marcar No Vino");

        btnAsignar.addActionListener(e -> asignarCliente());
        btnRealizada.addActionListener(e -> cambiarEstado("REALIZADA"));
        btnNoVino.addActionListener(e -> cambiarEstado("NO_VINO"));

        panelBottom.add(btnAsignar);
        panelBottom.add(btnRealizada);
        panelBottom.add(btnNoVino);

        add(panelBottom, BorderLayout.SOUTH);
    }

    private void cargarAgenda(LocalDate fecha) {
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);

        // Crear filas para cada hora
        for (int h = 0; h < 24; h++) {
            String horaStr = String.format("%02d:00", h);
            model.addRow(new Object[]{horaStr, "", "LIBRE"});
        }

        List<Cita> citas = citaDAO.listarPorFecha(Date.valueOf(fecha));
        for (Cita c : citas) {
            int hour = c.getHora().toLocalTime().getHour();
            for (int row = 0; row < model.getRowCount(); row++) {
                String horaTabla = (String) model.getValueAt(row, 0);
                if (horaTabla.startsWith(String.format("%02d", hour))) {
                    model.setValueAt(c.getNombreCliente(), row, 1);
                    model.setValueAt(c.getEstado(), row, 2);
                    break;
                }
            }
        }
    }

    private void asignarCliente() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una hora en la tabla.");
            return;
        }

        // Abrir ventana para seleccionar cliente existente o crear uno nuevo
        SeleccionarClienteDialog dialog =
                new SeleccionarClienteDialog((Frame) getOwner());
        dialog.setVisible(true);

        Cliente cliente = dialog.getClienteSeleccionado();
        if (cliente == null) {
            // Usuario canceló o no seleccionó nada
            return;
        }

        String horaStr = (String) tabla.getValueAt(row, 0); // "HH:00"
        // Construimos "HH:00:00"
        LocalTime hora = LocalTime.parse(horaStr + ":00".substring(0, 3));
        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());

        Cita c = new Cita();
        c.setFecha(Date.valueOf(fecha));
        c.setHora(Time.valueOf(hora));
        c.setClienteId(cliente.getId());
        c.setBarberoId(barbero.getId());
        c.setEstado("PROGRAMADA");
        c.setObservaciones(null);
        citaDAO.guardar(c);

        // Mostrar en la tabla el nombre del cliente
        String nombreCompleto = cliente.getNombre();
        if (cliente.getApellido() != null && !cliente.getApellido().isEmpty()) {
            nombreCompleto += " " + cliente.getApellido();
        }

        tabla.setValueAt(nombreCompleto, row, 1);
        tabla.setValueAt("PROGRAMADA", row, 2);
    }

    private void cambiarEstado(String nuevoEstado) {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una cita.");
            return;
        }
        String horaStr = (String) tabla.getValueAt(row, 0);
        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());

        // buscar cita correspondiente para actualizar estado
        List<Cita> citas = citaDAO.listarPorFecha(Date.valueOf(fecha));
        for (Cita c : citas) {
            if (c.getHora().toLocalTime().getHour() == Integer.parseInt(horaStr.substring(0, 2))) {
                citaDAO.actualizarEstado(c.getId(), nuevoEstado);
                break;
            }
        }
        tabla.setValueAt(nuevoEstado, row, 2);
    }

    private static class EstadoCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                      boolean isSelected, boolean hasFocus,
                                                      int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String estado = (String) table.getValueAt(row, 2);

            if ("REALIZADA".equalsIgnoreCase(estado)) {
                comp.setBackground(Color.GREEN.brighter());
            } else if ("NO_VINO".equalsIgnoreCase(estado)) {
                comp.setBackground(Color.PINK);
            } else if ("PROGRAMADA".equalsIgnoreCase(estado)) {
                comp.setBackground(Color.YELLOW);
            } else {
                comp.setBackground(Color.WHITE);
            }

            if (isSelected) {
                comp.setBackground(comp.getBackground().darker());
            }

            return comp;
        }
    }
}
