package capa_Presentacion.docente_GUI;

import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import java.awt.*;

public class DocenteVista extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContenedor;
    private Usuarios docenteActual; // Mantenemos en memoria quién inició sesión

    public DocenteVista(Usuarios usuarioLogueado) {
        this.docenteActual = usuarioLogueado;

        // 1. Configuración de la ventana principal
        setTitle("Portal Docente - " + docenteActual.getNombre() + " " + docenteActual.getApellido());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // =====================================================================
        // 2. SIDEBAR (MENÚ LATERAL)
        // =====================================================================
        JPanel panelLateral = new JPanel();
        panelLateral.setBackground(new Color(44, 62, 80)); // Azul oscuro elegante
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setPreferredSize(new Dimension(250, 0));

        // Cabecera del perfil en el menú
        JLabel lblIcono = new JLabel("₫");
        lblIcono.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblIcono.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel lblNombre = new JLabel(docenteActual.getNombre());
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRol = new JLabel("Perfil Académico");
        lblRol.setForeground(new Color(189, 195, 199));
        lblRol.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRol.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        // Botones de navegación
        JButton btnMisCursos = crearBotonMenu(" Mis Cursos Asignados");
        JButton btnCalificaciones = crearBotonMenu(" Registrar Calificaciones");
        JButton btnSalir = crearBotonMenu(" Cerrar Sesión");

        panelLateral.add(lblIcono);
        panelLateral.add(lblNombre);
        panelLateral.add(lblRol);
        panelLateral.add(btnMisCursos);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 5)));
        panelLateral.add(btnCalificaciones);
        panelLateral.add(Box.createVerticalGlue()); // Empuja el botón salir al fondo
        panelLateral.add(btnSalir);

        // =====================================================================
        // 3. CONTENEDOR CENTRAL (CARDLAYOUT)
        // =====================================================================
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        // Instanciamos los paneles principales.
        // El PanelMisCursosDocente ya tiene la lógica interna para mostrar
        // el mensaje de vacío si no hay materias.
        PanelMisCursosDocente panelCursos = new PanelMisCursosDocente(docenteActual);
        PanelNotasDocente panelNotas = new PanelNotasDocente(docenteActual);

        // Añadimos las tarjetas al contenedor con identificadores únicos
        panelContenedor.add(panelCursos, "Cursos");
        panelContenedor.add(panelNotas, "Notas");

        // =====================================================================
        // 4. EVENTOS DE LOS BOTONES
        // =====================================================================
        btnMisCursos.addActionListener(e -> cardLayout.show(panelContenedor, "Cursos"));
        btnCalificaciones.addActionListener(e -> cardLayout.show(panelContenedor, "Notas"));

        btnSalir.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que desea cerrar sesión?", "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
            if (confirmacion == JOptionPane.YES_OPTION) {
                // Volver al Login
                new capa_Presentacion.login_GUI.LoginVista().setVisible(true);
                this.dispose();
            }
        });

        // Ensamblar la ventana
        add(panelLateral, BorderLayout.WEST);
        add(panelContenedor, BorderLayout.CENTER);
    }

    /**
     * Méto-do auxiliar para unificar el diseño de los botones del menú lateral
     */
    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setBackground(new Color(44, 62, 80));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Efecto Hover (cambia de color al pasar el mouse)
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(52, 73, 94));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(44, 62, 80));
            }
        });
        return btn;
    }
}