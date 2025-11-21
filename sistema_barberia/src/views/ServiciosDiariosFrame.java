package views;

import dao.ServicioDAO;
import dao.ServicioRealizadoDAO;
import dao.ClienteDAO;
import models.Barbero;
import models.Servicio;
import models.ServicioRealizado;
import models.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ServiciosDiariosFrame extends JDialog {

    private Barbero barbero;
    private ServicioDAO servicioDAO;
    private ServicioRealizadoDAO servicioRealizadoDAO;
    private ClienteDAO clienteDAO;

    private JTextField txtFecha;
    private JTextField txtCliente;
    private JComboBox<Servicio> comboServicio;
    private JTextField txtValor;
    private JTextField txtObs;
    private JTable tabla;

    private Cliente clienteSeleccionado;

    public ServiciosDiariosFrame(Frame owner, Barbero barbero) {
        super(owner, "Servicios Realizados en el Día", true);
        this.barbero = barbero;
        this.servicioDAO = new ServicioDAO();
        this.servicioRealizadoDAO = new ServicioRealizadoDAO();
        this.clienteDAO = new ClienteDAO();
        initComponents();
        cargarServicios();
        cargarTabla(LocalDate.now());
    }

    private void initComponents() {
        setSize(800, 500);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());

        // ▶ Panel superior con 3 filas
        JPanel panelTop = new JPanel(new GridLayout(3, 1));

        // Fila 1: fecha
        JPanel fila1 = new JPanel();
        fila1.add(new JLabel("Fecha (YYYY-MM-DD):"));
        txtFecha = new JTextField(LocalDate.now().toString(), 10);
        JButton btnCargar = new JButton("Cargar Día");
        btnCargar.addActionListener(e -> {
            try {
                LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
                cargarTabla(fecha);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Fecha inválida.");
            }
        });
        fila1.add(txtFecha);
        fila1.add(btnCargar);

        // Fila 2: cliente + buscar + servicio
        JPanel fila2 = new JPanel();
        fila2.add(new JLabel("Cliente:"));
        txtCliente = new JTextField(12);
        txtCliente.setEditable(false);
        fila2.add(txtCliente);

        JButton btnBuscarCliente = new JButton("Buscar cliente");
        btnBuscarCliente.addActionListener(e -> {
            Cliente c = buscarClientePorNombre();
            if (c != null) {
                clienteSeleccionado = c;
                txtCliente.setText(c.getNombre());
            }
        });
        fila2.add(btnBuscarCliente);

        fila2.add(new JLabel("Servicio:"));
        comboServicio = new JComboBox<>();
        fila2.add(comboServicio);

        // Fila 3: valor + obs + botón registrar
        JPanel fila3 = new JPanel();
        fila3.add(new JLabel("Valor cobrado:"));
        txtValor = new JTextField(6);
        fila3.add(txtValor);

        fila3.add(new JLabel("Obs:"));
        txtObs = new JTextField(15);
        fila3.add(txtObs);

        JButton btnAgregar = new JButton("Registrar Servicio");
        btnAgregar.addActionListener(e -> agregarServicio());
        fila3.add(btnAgregar);

        panelTop.add(fila1);
        panelTop.add(fila2);
        panelTop.add(fila3);

        add(panelTop, BorderLayout.NORTH);

        // Tabla de resumen
        tabla = new JTable();
        tabla.setModel(new DefaultTableModel(
                new Object[]{"Hora", "Cliente", "Servicio", "Valor", "Barbero"}, 0
        ));
        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);
    }

    private void cargarServicios() {
        List<Servicio> lista = servicioDAO.listarTodos();
        DefaultComboBoxModel<Servicio> model = new DefaultComboBoxModel<>();
        for (Servicio s : lista) {
            model.addElement(s);
        }
        comboServicio.setModel(model);
    }

    private void cargarTabla(LocalDate fecha) {
        List<ServicioRealizado> lista = servicioRealizadoDAO.listarPorFecha(Date.valueOf(fecha));
        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        model.setRowCount(0);
        for (ServicioRealizado sr : lista) {
            model.addRow(new Object[]{
                    sr.getHora().toString(),
                    sr.getNombreCliente(),
                    sr.getNombreServicio(),
                    sr.getValorCobrado(),
                    sr.getNombreBarbero()
            });
        }
    }

    private void agregarServicio() {
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente con el botón 'Buscar cliente'.");
            return;
        }

        Servicio servicio = (Servicio) comboServicio.getSelectedItem();
        if (servicio == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un servicio.");
            return;
        }

        double valor;
        try {
            String val = txtValor.getText().trim();
            if (val.isEmpty()) {
                valor = servicio.getPrecioBase();
            } else {
                valor = Double.parseDouble(val);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor inválido.");
            return;
        }

        String obs = txtObs.getText().trim();
        LocalDate fecha = LocalDate.parse(txtFecha.getText().trim());
        LocalTime hora = LocalTime.now();

        ServicioRealizado sr = new ServicioRealizado();
        sr.setFecha(Date.valueOf(fecha));
        sr.setHora(Time.valueOf(hora));
        sr.setClienteId(clienteSeleccionado.getId());
        sr.setBarberoId(barbero.getId());
        sr.setServicioId(servicio.getId());
        sr.setValorCobrado(valor);
        sr.setEstado("REALIZADO");
        sr.setObservaciones(obs);

        servicioRealizadoDAO.insertar(sr);
        cargarTabla(fecha);
        JOptionPane.showMessageDialog(this, "Servicio registrado.");

        // limpiar campos de valor y obs
        txtValor.setText("");
        txtObs.setText("");
    }

    private Cliente buscarClientePorNombre() {
        JDialog dialog = new JDialog(this, "Buscar Cliente", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel panelBuscar = new JPanel(new BorderLayout());
        JTextField txtBuscar = new JTextField();
        JButton btnBuscar = new JButton("Buscar");
        panelBuscar.add(new JLabel("Nombre: "), BorderLayout.WEST);
        panelBuscar.add(txtBuscar, BorderLayout.CENTER);
        panelBuscar.add(btnBuscar, BorderLayout.EAST);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "Teléfono", "Email"}, 0
        );
        JTable tablaClientes = new JTable(model);
        JScrollPane scroll = new JScrollPane(tablaClientes);

        JPanel panelBottom = new JPanel();
        JButton btnSeleccionar = new JButton("Seleccionar");
        JButton btnCancelar = new JButton("Cancelar");
        panelBottom.add(btnSeleccionar);
        panelBottom.add(btnCancelar);

        dialog.add(panelBuscar, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(panelBottom, BorderLayout.SOUTH);

        Runnable accionBuscar = () -> {
            String texto = txtBuscar.getText().trim();
            List<Cliente> lista = texto.isEmpty()
                    ? clienteDAO.listarTodos()
                    : clienteDAO.buscarPorNombre(texto);

            model.setRowCount(0);
            for (Cliente c : lista) {
                model.addRow(new Object[]{
                        c.getId(), c.getNombre(), c.getTelefono(), c.getEmail()
                });
            }
        };

        btnBuscar.addActionListener(e -> accionBuscar.run());

        final Cliente[] seleccionado = {null};

        btnSeleccionar.addActionListener(e -> {
            int row = tablaClientes.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(dialog, "Seleccione un cliente.");
                return;
            }
            int id = (int) tablaClientes.getValueAt(row, 0);
            seleccionado[0] = clienteDAO.buscarPorId(id);
            dialog.dispose();
        });

        btnCancelar.addActionListener(e -> {
            seleccionado[0] = null;
            dialog.dispose();
        });

        accionBuscar.run();
        dialog.setVisible(true);
        return seleccionado[0];
    }
}
