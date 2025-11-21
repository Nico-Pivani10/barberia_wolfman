package views;

import dao.ClienteDAO;
import models.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClientesFrame extends JDialog {

    private ClienteDAO clienteDAO;
    private JTable tabla;
    private JTextField txtBuscar;

    public ClientesFrame(Frame owner, boolean modal) {
        super(owner, "Gestión de Clientes", modal);
        clienteDAO = new ClienteDAO();
        initComponents();
        cargarTablaTodos();
    }

    private void initComponents() {
        setSize(800, 400);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        // --------- PARTE SUPERIOR: BUSCADOR ----------
        JPanel panelTop = new JPanel(new BorderLayout());
        txtBuscar = new JTextField();
        JButton btnBuscar = new JButton("Buscar");
        JButton btnRefrescar = new JButton("Refrescar");

        btnBuscar.addActionListener(e -> buscar());
        btnRefrescar.addActionListener(e -> cargarTablaTodos());

        JPanel panelBuscar = new JPanel(new BorderLayout());
        panelBuscar.add(new JLabel("Buscar (nombre/apellido): "), BorderLayout.WEST);
        panelBuscar.add(txtBuscar, BorderLayout.CENTER);

        JPanel panelBtnsTop = new JPanel();
        panelBtnsTop.add(btnBuscar);
        panelBtnsTop.add(btnRefrescar);

        panelTop.add(panelBuscar, BorderLayout.CENTER);
        panelTop.add(panelBtnsTop, BorderLayout.EAST);

        add(panelTop, BorderLayout.NORTH);

        // --------- TABLA DE CLIENTES ----------
        tabla = new JTable();
        tabla.setModel(new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Apellido", "Teléfono", "Email"},
                0
        ));
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        // --------- BOTONES INFERIORES ----------
        JPanel panelBottom = new JPanel();
        JButton btnNuevo = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnHistorial = new JButton("Historial de Servicios");

        btnNuevo.addActionListener(e -> nuevoCliente());
        btnEditar.addActionListener(e -> editarCliente());
        btnEliminar.addActionListener(e -> eliminarCliente());
        btnHistorial.addActionListener(e -> verHistorial());

        panelBottom.add(btnNuevo);
        panelBottom.add(btnEditar);
        panelBottom.add(btnEliminar);
        panelBottom.add(btnHistorial);

        add(panelBottom, BorderLayout.SOUTH);
    }

    // ---------- LÓGICA DE CARGA Y BÚSQUEDA ----------

    private void cargarTablaTodos() {
        List<Cliente> lista = clienteDAO.listarTodos();
        cargarTabla(lista);
    }

    private void buscar() {
        String texto = txtBuscar.getText().trim();
        // Puedes seguir usando buscarPorNombre, o adaptar a nombre/apellido en tu DAO
        List<Cliente> lista = clienteDAO.buscarPorNombre(texto);
        cargarTabla(lista);
    }

    private void cargarTabla(List<Cliente> lista) {
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);
        for (Cliente c : lista) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getApellido(),   // <- nuevo campo
                    c.getTelefono(),
                    c.getEmail()
            });
        }
    }

    private Cliente getClienteSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return null;
        }
        int id = (int) tabla.getValueAt(row, 0);
        return clienteDAO.buscarPorId(id);
    }

    // ---------- CRUD DE CLIENTE ----------

    private void nuevoCliente() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre:");
        if (nombre == null || nombre.trim().isEmpty()) return;

        String apellido = JOptionPane.showInputDialog(this, "Apellido:");
        if (apellido == null || apellido.trim().isEmpty()) return;

        String tel = JOptionPane.showInputDialog(this, "Teléfono:");
        String email = JOptionPane.showInputDialog(this, "Email:");
        String obs = JOptionPane.showInputDialog(this, "Observaciones:");

        Cliente c = new Cliente();
        c.setNombre(nombre.trim());
        c.setApellido(apellido.trim());
        c.setTelefono(tel);
        c.setEmail(email);
        c.setObservaciones(obs);
        clienteDAO.insertar(c);
        cargarTablaTodos();
    }

    private void editarCliente() {
        Cliente c = getClienteSeleccionado();
        if (c == null) return;

        String nombre = JOptionPane.showInputDialog(this, "Nombre:", c.getNombre());
        if (nombre == null || nombre.trim().isEmpty()) return;

        String apellido = JOptionPane.showInputDialog(this, "Apellido:", c.getApellido());
        if (apellido == null || apellido.trim().isEmpty()) return;

        String tel = JOptionPane.showInputDialog(this, "Teléfono:", c.getTelefono());
        String email = JOptionPane.showInputDialog(this, "Email:", c.getEmail());
        String obs = JOptionPane.showInputDialog(this, "Observaciones:", c.getObservaciones());

        c.setNombre(nombre.trim());
        c.setApellido(apellido.trim());
        c.setTelefono(tel);
        c.setEmail(email);
        c.setObservaciones(obs);
        clienteDAO.actualizar(c);
        cargarTablaTodos();
    }

    private void eliminarCliente() {
        Cliente c = getClienteSeleccionado();
        if (c == null) return;

        int resp = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar cliente " + c.getNombre() + " " + c.getApellido() + "?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION
        );
        if (resp == JOptionPane.YES_OPTION) {
            clienteDAO.eliminar(c.getId());
            cargarTablaTodos();
        }
    }

    // ---------- HISTORIAL DE SERVICIOS DEL CLIENTE ----------

    private void verHistorial() {
        Cliente c = getClienteSeleccionado();
        if (c == null) return;

        HistorialServiciosClienteFrame hist =
                new HistorialServiciosClienteFrame((Frame) getOwner(), c);
        hist.setVisible(true);
    }
}
