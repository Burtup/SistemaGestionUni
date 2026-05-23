package capa_Presentacion.admin_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AdminVista extends JFrame {

    // El CardLayout permite cambiar entre paneles modulares
    private CardLayout gestorTarjetas;
    private JPanel panelContenidoCentral;

    public AdminVista(String nombreAdmin) {
        setTitle("Plataforma de Gestión Estudiantil - Modo Administrador");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. CREAR EL HEADER (Top Bar)
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(230, 235, 245)); // Tono azul/gris claro
        panelHeader.setPreferredSize(new Dimension(0, 60));
        panelHeader.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblLogoTitulo = new JLabel("Plataforma de Gestión Estudiantil");
        lblLogoTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel lblInfoUsuario = new JLabel("Administrador: " + nombreAdmin + " 👤");
        lblInfoUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        panelHeader.add(lblLogoTitulo, BorderLayout.WEST);
        panelHeader.add(lblInfoUsuario, BorderLayout.EAST);

        // 2. CREAR EL MENÚ LATERAL (Sidebar)
        JPanel panelSidebar = new JPanel();
        panelSidebar.setLayout(new BoxLayout(panelSidebar, BoxLayout.Y_AXIS));
        panelSidebar.setBackground(new Color(240, 244, 250)); // Mismo color del mockup
        panelSidebar.setPreferredSize(new Dimension(220, 0));
        panelSidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Botones del menú
        String[] opcionesMenu = {
                "Gestión de Usuarios",
                "Gestión de Estudiantes",
                "Gestión de Docentes",
                "Materias y Cursos",
                "Reportes Globales",
                "Configuración"
        };

        // 3. CONFIGURAR EL CONTENEDOR CENTRAL MODULAR (CardLayout)
        gestorTarjetas = new CardLayout();
        panelContenidoCentral = new JPanel(gestorTarjetas);

        // Instanciamos módulos ---
        PanelUsuarios moduloUsuarios = new PanelUsuarios();
        PanelEstudiantes moduloEstudiantes = new PanelEstudiantes();
        PanelDocentes moduloDocentes = new PanelDocentes();
        PanelMaterias moduloMaterias = new PanelMaterias();

        // Panel de relleno para los 2 botones sin programar TODO
        JPanel moduloVacio = new JPanel();
        moduloVacio.setBackground(Color.WHITE);
        moduloVacio.add(new JLabel("Módulo en construcción..."));

        // Añadimos las cartas al mazo con un identificador de texto como el del menú (manual=?)
        panelContenidoCentral.add(moduloUsuarios, "Gestión de Usuarios");
        panelContenidoCentral.add(moduloEstudiantes, "Gestión de Estudiantes");
        panelContenidoCentral.add(moduloDocentes, "Gestión de Docentes");
        panelContenidoCentral.add(moduloMaterias, "Materias y Cursos");
        panelContenidoCentral.add(moduloVacio, "Reportes Globales");  //NI
        panelContenidoCentral.add(moduloVacio, "Configuración");     //NI
        // ----------------------------------------------------------------------------

        // Generar los botones del menú y programar su acción
        for (String tituloBoton : opcionesMenu) {
            JButton btnMenu = new JButton(tituloBoton);
            btnMenu.setMaximumSize(new Dimension(200, 40));
            btnMenu.setHorizontalAlignment(SwingConstants.LEFT);
            btnMenu.setBackground(new Color(240, 244, 250));
            btnMenu.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
            btnMenu.setFocusPainted(false);
            btnMenu.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            // Cuando se presione, el CardLayout muestra el panel correspondiente
            btnMenu.addActionListener((ActionEvent e) -> {
                gestorTarjetas.show(panelContenidoCentral, tituloBoton);
            });

            panelSidebar.add(btnMenu);
            panelSidebar.add(Box.createRigidArea(new Dimension(0, 5))); // Espacio entre botones
        }

        // 4. ENSAMBLAR LA VENTANA
        add(panelHeader, BorderLayout.NORTH);
        add(panelSidebar, BorderLayout.WEST);
        add(panelContenidoCentral, BorderLayout.CENTER);

        // Mostrar itulo por defecto al arrancar
        gestorTarjetas.show(panelContenidoCentral, "Gestión de Estudiantes");
    }

    //main para probar esta ventana
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AdminVista ventanaAdmin = new AdminVista("NOMBRE_ADMIN");
            ventanaAdmin.setVisible(true);
        });
    }
}