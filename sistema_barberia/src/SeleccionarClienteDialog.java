package views;

import dao.ClienteDAO;
import models.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SeleccionarClienteDialog extends JDialog {

    private final ClienteDAO clienteDAO;
    private JTable tabla;
    private JTextField txtBuscar;

    private Cliente clienteSeleccionado;

    public SeleccionarClienteDialog(Frame owner) {
        super(owner, "Seleccionar cliente", true);
        this.clienteDAO = new ClienteDAO();
        initComponents();
        cargarTabla(clienteDAO.listarTodos());
    }

    public Cliente getClienteSeleccionado() {
        return clienteSeleccionado;
    }

    private void initComponents() {
        setSize(700, 400);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        // --------- PARTE SUPERIOR: BUSCADOR ----------
        JPanel panelTop = new JPanel(new BorderLayout());
        txtBuscar = new JTextField();
        JButton btnBuscar = new JButton("Buscar");

        btnBuscar.addActionListener(e -> buscar());

        panelTop.add(new JLabel("Buscar por nombre/apellido: "), BorderLayout.WEST);
        panelTop.add(txtBuscar, BorderLayout.CENTER);
        panelTop.add(btnBuscar, BorderLayout.EAST);

        add(panelTop, BorderLayout.NORTH);

        // --------- TABLA DE CLIENTES ----------
        tabla = new JTable();
        tabla.setModel(new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Apellido", "Teléfono", "Email"}, 0
        ));
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        // --------- BOTONES INFERIORES ----------
        JPanel panelBottom = new JPanel();
        JButton btnNuevo = new JButton("Nuevo cliente");
        JButton btnSeleccionar = new JButton("Seleccionar");
        JButton btnCancelar = new JButton("Cancelar");

        btnNuevo.addActionListener(e -> nuevoCliente());
        btnSeleccionar.addActionListener(e -> seleccionarCliente());
        btnCancelar.addActionListener(e -> {
            clienteSeleccionado = null;
            dispose();
        });

        panelBottom.add(btnNuevo);
        panelBottom.add(btnSeleccionar);
        panelBottom.add(btnCancelar);

        add(panelBottom, BorderLayout.SOUTH);
    }

    private void cargarTabla(List<Cliente> lista) {
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);
        for (Cliente c : lista) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getApellido(),   // si no usas apellido, puedes quitar esta columna
                    c.getTelefono(),
                    c.getEmail()
            });
        }
    }

    private void buscar() {
        String texto = txtBuscar.getText().trim();
        List<Cliente> lista = clienteDAO.buscarPorNombre(texto);
        cargarTabla(lista);
    }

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

        // Recargar lista completa (o podrías recargar la búsqueda)
        cargarTabla(clienteDAO.listarTodos());
    }

    private void seleccionarCliente() {
        int row = tabla.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }
        int id = (int) tabla.getValueAt(row, 0);
        clienteSeleccionado = clienteDAO.buscarPorId(id);
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar el cliente.");
            return;
        }
        dispose();
    }
}
