package views;

import models.Barbero;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private Barbero barberoLogueado;

    public MainFrame(Barbero barberoLogueado) {
        super("Sistema Barbería Masculina");
        this.barberoLogueado = barberoLogueado;
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("Sistema de Gestión - Barbería", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel lblBarbero = new JLabel("Barbero logueado: " + barberoLogueado.getNombre());
        lblBarbero.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.add(lblTitulo, BorderLayout.CENTER);
        panelTop.add(lblBarbero, BorderLayout.SOUTH);

        JPanel panelBotones = new JPanel();
        JButton btnClientes = new JButton("Buscar / Gestionar Clientes");
        JButton btnAgenda = new JButton("Agendar Clientes en Horarios");
        JButton btnServiciosDia = new JButton("Servicios Realizados en el Día");
        JButton btnSalir = new JButton("Salir");

        btnClientes.addActionListener(e -> new ClientesFrame(this, true).setVisible(true));
        btnAgenda.addActionListener(e -> new AgendaFrame(this, barberoLogueado).setVisible(true));
        btnServiciosDia.addActionListener(e -> new ServiciosDiariosFrame(this, barberoLogueado).setVisible(true));
        btnSalir.addActionListener(e -> System.exit(0));

        panelBotones.add(btnClientes);
        panelBotones.add(btnAgenda);
        panelBotones.add(btnServiciosDia);
        panelBotones.add(btnSalir);

        add(panelTop, BorderLayout.NORTH);
        add(panelBotones, BorderLayout.CENTER);
    }
}
