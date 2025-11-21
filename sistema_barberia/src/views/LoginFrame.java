package views;

import dao.BarberoDAO;
import models.Barbero;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private BarberoDAO barberoDAO;

    public LoginFrame() {
        super("Login - Barbería Wolfman");
        barberoDAO = new BarberoDAO();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // -------------------------------
        // PANEL DE LA IMAGEN (ARRIBA)
        // -------------------------------
        JPanel panelImagen = new JPanel();
        panelImagen.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        try {
            // Ruta como la tenías antes
            ImageIcon icon = new ImageIcon("img/imagen1.png");
            Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            JLabel lblImagen = new JLabel(new ImageIcon(img));
            panelImagen.add(lblImagen);
        } catch (Exception e) {
            JLabel lblError = new JLabel("Imagen no encontrada");
            lblError.setForeground(Color.RED);
            panelImagen.add(lblError);
        }

        add(panelImagen, BorderLayout.NORTH);

        // -------------------------------
        // PANEL CENTRAL: CAMPOS DE LOGIN
        // -------------------------------
        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Usuario
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelCentro.add(new JLabel("Usuario:"), gbc);

        gbc.gridx = 1;
        txtUsuario = new JTextField(15);  // más chico
        panelCentro.add(txtUsuario, gbc);

        // Contraseña
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelCentro.add(new JLabel("Contraseña:"), gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(15); // más chico
        panelCentro.add(txtPassword, gbc);

        add(panelCentro, BorderLayout.CENTER);

        // -------------------------------
        // PANEL DE BOTONES (ABAJO)
        // -------------------------------
        JPanel panelBotones = new JPanel();
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnEntrar = crearBotonAzul("Entrar");
        JButton btnSalir = crearBotonRojo("Salir");

        btnEntrar.addActionListener(e -> hacerLogin());
        btnSalir.addActionListener(e -> System.exit(0));

        panelBotones.add(btnEntrar);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.SOUTH);

        pack(); // ajusta al contenido
        setLocationRelativeTo(null); // centrar
    }

    // ----------------------------------------------------
    // BOTÓN AZUL FRANCIA
    // ----------------------------------------------------
    private JButton crearBotonAzul(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(0, 51, 160));  // Azul Francia
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return btn;
    }

    // ----------------------------------------------------
    // BOTÓN ROJO
    // ----------------------------------------------------
    private JButton crearBotonRojo(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(214, 0, 0)); // Rojo fuerte
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return btn;
    }

    // ----------------------------------------------------
    // LÓGICA DE LOGIN
    // ----------------------------------------------------
    private void hacerLogin() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contraseña.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Barbero b = barberoDAO.autenticar(user, pass);
        if (b != null) {
            JOptionPane.showMessageDialog(this, "Bienvenido, " + b.getNombre());
            MainFrame main = new MainFrame(b);
            main.setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.",
                    "Login fallido", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
