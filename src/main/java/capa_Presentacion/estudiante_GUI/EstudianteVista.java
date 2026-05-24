package capa_Presentacion.estudiante_GUI;

import capa_Datos.entidades.Estudiantes;
import capa_Datos.entidades.Usuarios;
import capa_Logica.servicios.EstudianteService;
import capa_Datos.repositorios.EstudiantesDAO;

import javax.swing.*;
import java.awt.*;

public class EstudianteVista extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContenedor;
    private Usuarios usuarioActual;
    private Estudiantes perfilEstudiante;
    private EstudiantesDAO estudiantesDAO = new EstudiantesDAO();

    public EstudianteVista(Usuarios usuarioLogueado) {
        this.usuarioActual = usuarioLogueado;
        this.perfilEstudiante = estudiantesDAO.buscarPorIdUsuario(usuarioActual.getIdUsuario());

        setTitle("Portal Estudiantil - " + usuarioActual.getNombre() + " " + usuarioActual.getApellido());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Menu Lateral
        JPanel panelLateral = new JPanel();
        panelLateral.setBackground(new Color(44, 62, 80));
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setPreferredSize(new Dimension(250, 0));

        JLabel lblNombre = new JLabel(usuarioActual.getNombre());
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNombre.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));

        String textoSemestre = (perfilEstudiante != null) ? "Semestre: " + perfilEstudiante.getSemestre() : "Perfil no asignado";
        JLabel lblSemestre = new JLabel(textoSemestre);
        lblSemestre.setForeground(new Color(189, 195, 199));
        lblSemestre.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSemestre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSemestre.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JButton btnMaterias = crearBotonMenu("Mis Materias");
        JButton btnNotas = crearBotonMenu("Mis Calificaciones");
        JButton btnSalir = crearBotonMenu("Cerrar Sesion");

        panelLateral.add(lblNombre);
        panelLateral.add(lblSemestre);
        panelLateral.add(btnMaterias);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 5)));
        panelLateral.add(btnNotas);
        panelLateral.add(Box.createVerticalGlue());
        panelLateral.add(btnSalir);

        // Contenedor Central
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);

        // Instanciar Paneles
        if (perfilEstudiante != null) {
            panelContenedor.add(new PanelMisMateriasEstudiante(perfilEstudiante.getIdEstudiante()), "Materias");
            panelContenedor.add(new PanelNotasEstudiante(perfilEstudiante.getIdEstudiante()), "Notas");
        } else {
            JPanel panelError = new JPanel();
            panelError.add(new JLabel("Error: No existe un perfil de estudiante para este usuario."));
            panelContenedor.add(panelError, "Error");
        }

        // Eventos
        btnMaterias.addActionListener(e -> cardLayout.show(panelContenedor, "Materias"));
        btnNotas.addActionListener(e -> cardLayout.show(panelContenedor, "Notas"));

        btnSalir.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que desea cerrar sesion?", "Cerrar Sesion", JOptionPane.YES_NO_OPTION);
            if (confirmacion == JOptionPane.YES_OPTION) {
                new capa_Presentacion.login_GUI.LoginVista().setVisible(true);
                this.dispose();
            }
        });

        add(panelLateral, BorderLayout.WEST);
        add(panelContenedor, BorderLayout.CENTER);
    }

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

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(52, 73, 94)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(44, 62, 80)); }
        });
        return btn;
    }
}