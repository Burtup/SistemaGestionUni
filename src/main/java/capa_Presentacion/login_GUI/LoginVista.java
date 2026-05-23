package capa_Presentacion.login_GUI;

import capa_Logica.servicios.LoginService;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

public class LoginVista extends JFrame {
    private PanelFondo panelFondo;
    private JTextField txtCorreo;
    private JPasswordField txtPassword;
    private JButton btnIngresar;

    // Inyectamos el servicio de autenticación conectado a la BD
    private final LoginService loginService = new LoginService();

    public LoginVista() {
        // 1. Configuración básica de la ventana
        setTitle("Gestión Estudiantil - Iniciar Sesión");
        setSize(450, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centrar en pantalla
        setResizable(false);

        // 2. Inicializar el panel de fondo personalizado
        panelFondo = new PanelFondo();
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

        // MEJORA: Escuchar la tecla ENTER en el campo de contraseña para agilizar el login
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    accionLogin();
                }
            }
        });

        setVisible(true);
    }

    private void accionLogin() {
        String correo = txtCorreo.getText().trim();
        String password = new String(txtPassword.getPassword());

        // 1. Validar campos vacíos en el cliente para no pegarle a la BD en vano
        if (correo.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Ejecutar la autenticación lógica y hash-check
        Usuarios usuarioLogueado = loginService.autenticar(correo, password);

        if (usuarioLogueado != null) {
            // 3. Recuperar los roles asignados desde la tabla intermedia
            List<Integer> roles = loginService.obtenerRolesUsuario(usuarioLogueado.getIdUsuario());

            if (roles == null || roles.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El usuario no cuenta con roles activos asignados.\nComuníquese con el administrador.", "Error de Permisos", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 4. Enrutamiento inteligente por prioridades de rol
            // 4. Enrutamiento inteligente por prioridades de rol
            if (roles.contains(1)) { // ID 1 = Administrador
                JOptionPane.showMessageDialog(this, "¡Bienvenido al Panel de Control!\n" + usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellido(), "Acceso Concedido", JOptionPane.INFORMATION_MESSAGE);

                // Armamos el String que nos pide tu constructor de AdminVista
                String nombreCompletoAdmin = usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellido();

                // CAMBIO AQUÍ: Le pasamos la variable con el texto requerido
                capa_Presentacion.admin_GUI.AdminVista adminVista = new capa_Presentacion.admin_GUI.AdminVista(nombreCompletoAdmin);
                adminVista.setVisible(true);

                this.dispose(); // Destruimos de memoria el Login
            }
            else if (roles.contains(2)) { // ID 2 = Docente
                JOptionPane.showMessageDialog(this,
                        "Estimado(a) Profesor(a) " + usuarioLogueado.getNombre() + " " + usuarioLogueado.getApellido() + ".\n\n" +
                                "El Módulo Académico del Docente se encuentra actualmente en fase de desarrollo.\n" +
                                "Pronto podrá gestionar asignaturas y registrar notas en este espacio.",
                        "Portal en Construcción", JOptionPane.INFORMATION_MESSAGE);
            }
            else if (roles.contains(3)) { // ID 3 = Estudiante
                JOptionPane.showMessageDialog(this,
                        "Hola, " + usuarioLogueado.getNombre() + ".\n\n" +
                                "El Portal Estudiantil se encuentra en mantenimiento y desarrollo de interfaces.\n" +
                                "Pronto podrá matricular y revisar sus calificaciones.",
                        "Portal en Construcción", JOptionPane.INFORMATION_MESSAGE);
            }

        } else {
            // Mensaje de seguridad estándar (No detalla si falló usuario o clave para mitigar ataques de enumeración)
            JOptionPane.showMessageDialog(this, "Correo electrónico o contraseña incorrectos.\nO la cuenta se encuentra suspendida.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }

    public static void main(String[] args) {
        // Ejecutar de forma segura en el hilo de despacho de eventos de Swing
        SwingUtilities.invokeLater(() -> new LoginVista());
    }
}