package capa_Presentacion.login_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginVista extends JFrame {
    private PanelFondo panelFondo;
    private JTextField txtCorreo;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    public LoginVista() {
        // 1. Configuración básica de la ventana
        setTitle("Gestión Estudiantil - Iniciar Sesión");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setResizable(false);

        // 2. Inicializar el panel de fondo personalizado
        panelFondo = new PanelFondo();
        // Usamos GridBagLayout que es excelente para centrar componentes por código
        panelFondo.setLayout(new GridBagLayout());
        setContentPane(panelFondo);

        // 3. Crear el contenedor del formulario (un recuadro semi-transparente)
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(255, 255, 255, 220)); // Blanco con transparencia
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // 4. Crear los componentes del Login
        JLabel lblTitulo = new JLabel("BIENVENIDO");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblCorreo = new JLabel("Correo Electrónico:");
        lblCorreo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblCorreo.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtCorreo = new JTextField(15);
        txtCorreo.setMaximumSize(new Dimension(280, 35));
        txtCorreo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPassword = new JLabel("Contraseña:");
        lblPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        lblPassword.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtPassword = new JPasswordField(15);
        txtPassword.setMaximumSize(new Dimension(280, 35));
        txtPassword.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnIngresar = new JButton("Ingresar");
        btnIngresar.setFont(new Font("Arial", Font.BOLD, 14));
        btnIngresar.setBackground(new Color(33, 150, 243)); // Azul profesional
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setMaximumSize(new Dimension(280, 40));
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 5. Armar la estructura dentro del recuadro (con espacios intermedios)
        formPanel.add(lblTitulo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        formPanel.add(lblCorreo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(txtCorreo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(lblPassword);
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(txtPassword);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        formPanel.add(btnIngresar);

        // 6. Colocar el recuadro del formulario justo en el centro del fondo
        panelFondo.add(formPanel);

        // 7. Evento del botón Ingresar
        btnIngresar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accionLogin();
            }
        });

        setVisible(true);
    }

    private void accionLogin() {
        String correo = txtCorreo.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (correo.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Mensaje temporal para verificar que captura bien los datos
        JOptionPane.showMessageDialog(this, "Intentando conectar la lógica para: " + correo, "Cargando...", JOptionPane.INFORMATION_MESSAGE);

        // TODO: Aquí se llama a LoginService cuando se cree
    }

    public static void main(String[] args) {
        // Ejecutar de forma segura en el hilo de Swing
        SwingUtilities.invokeLater(() -> new LoginVista());
    }
}