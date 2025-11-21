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
        super("Login - Barbería");
        barberoDAO = new BarberoDAO();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 340);  // Aumento para que entre la imagen
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // -------------------------------
        // PANEL DE LA IMAGEN
        // -------------------------------
        JPanel panelImagen = new JPanel();
        panelImagen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
             ImageIcon icon = new ImageIcon("img/imagen1.png");
            // Redimensionar si la imagen es muy grande
            Image img = icon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            JLabel lblImagen = new JLabel(new ImageIcon(img));
            panelImagen.add(lblImagen);
        } catch (Exception e) {
            JLabel lblError = new JLabel("Imagen no encontrada");
            lblError.setForeground(Color.RED);
            panelImagen.add(lblError);
        }

        add(panelImagen, BorderLayout.NORTH);

        // -------------------------------
        // CAMPOS DE TEXTO
        // -------------------------------
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 8, 8));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelCampos.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCampos.add(txtUsuario);

        panelCampos.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panelCampos.add(txtPassword);

        add(panelCampos, BorderLayout.CENTER);

        // -------------------------------
        // BOTONES
        // -------------------------------
        JPanel panelBotones = new JPanel();
        JButton btnEntrar = new JButton("Entrar");
        JButton btnSalir = new JButton("Salir");

        btnEntrar.addActionListener(e -> hacerLogin());
        btnSalir.addActionListener(e -> System.exit(0));

        panelBotones.add(btnEntrar);
        panelBotones.add(btnSalir);

        add(panelBotones, BorderLayout.SOUTH);
    }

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
