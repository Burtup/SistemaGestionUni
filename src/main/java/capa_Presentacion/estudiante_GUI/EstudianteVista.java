package capa_Presentacion.estudiante_GUI;

import capa_Datos.entidades.Estudiantes;
import capa_Datos.entidades.Usuarios;
import capa_Logica.servicios.EstudianteService;
import capa_Datos.repositorios.EstudiantesDAO;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class EstudianteVista extends JFrame {

    // ─── Paleta coherente con el resto del sistema ────────────────────────
    private static final Color C_SIDEBAR_BG      = new Color(0x1E3A5F);
    private static final Color C_SIDEBAR_HOVER   = new Color(0x2D4F77);
    private static final Color C_SIDEBAR_ACTIVE  = new Color(0x2563EB);
    private static final Color C_ACCENT          = new Color(0x2563EB);
    private static final Color C_ACCENT_SOFT     = new Color(0x60A5FA);
    private static final Color C_BG_MAIN         = new Color(0xF0F4F8);
    private static final Color C_TEXT_WHITE      = Color.WHITE;
    private static final Color C_TEXT_MUTED      = new Color(0x93C5FD);
    private static final Color C_BORDER_SIDEBAR  = new Color(0x2D4F77);
    private static final Color C_AVATAR_BG       = new Color(0x2563EB);

    // ─── Fuentes ──────────────────────────────────────────────────────────
    private static final Font FONT_NOMBRE  = new Font("Segoe UI", Font.BOLD,  16);
    private static final Font FONT_SUB     = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_NAV     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_NAV_B   = new Font("Segoe UI", Font.BOLD,  13);

    // ─── Componentes funcionales (mismos nombres que el original) ─────────
    private CardLayout cardLayout;
    private JPanel     panelContenedor;
    private Usuarios   usuarioActual;
    private Estudiantes perfilEstudiante;
    private EstudiantesDAO estudiantesDAO = new EstudiantesDAO();

    // Referencia a botones de nav para marcar activo
    private JButton btnActivo = null;

    // ══════════════════════════════════════════════════════════════════════
    public EstudianteVista(Usuarios usuarioLogueado) {
        this.usuarioActual    = usuarioLogueado;
        this.perfilEstudiante = estudiantesDAO.buscarPorIdUsuario(usuarioActual.getIdUsuario());

        setTitle("Portal Estudiantil · " +
                 usuarioActual.getNombre() + " " + usuarioActual.getApellido());
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(C_BG_MAIN);

        add(crearSidebar(), BorderLayout.WEST);
        add(crearContenedor(), BorderLayout.CENTER);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ══════════════════════════════════════════════════════════════════════

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Línea decorativa derecha
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(C_BORDER_SIDEBAR);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setBackground(C_SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // ── Logo / marca ──────────────────────────────────────────────────
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(22, 16, 22, 16));
        logoPanel.setMaximumSize(new Dimension(230, 70));

        JLabel icono = new JLabel("🎓");
        icono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JPanel textoLogo = new JPanel();
        textoLogo.setLayout(new BoxLayout(textoLogo, BoxLayout.Y_AXIS));
        textoLogo.setOpaque(false);

        JLabel lblApp = new JLabel("Portal Estudiantil");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblApp.setForeground(C_TEXT_WHITE);

        JLabel lblSub2 = new JLabel("Plataforma Académica");
        lblSub2.setFont(FONT_SUB);
        lblSub2.setForeground(C_TEXT_MUTED);

        textoLogo.add(lblApp);
        textoLogo.add(lblSub2);
        logoPanel.add(icono);
        logoPanel.add(textoLogo);

        sidebar.add(logoPanel);

        // ── Divisor ───────────────────────────────────────────────────────
        sidebar.add(crearDivisor());

        // ── Tarjeta de perfil ─────────────────────────────────────────────
        sidebar.add(crearTarjetaPerfil());
        sidebar.add(crearDivisor());
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        // ── Etiqueta de sección ───────────────────────────────────────────
        JLabel lblSeccion = new JLabel("  NAVEGACIÓN");
        lblSeccion.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblSeccion.setForeground(new Color(0x4B7DAE));
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSeccion.setBorder(BorderFactory.createEmptyBorder(0, 16, 6, 0));
        lblSeccion.setMaximumSize(new Dimension(230, 24));
        sidebar.add(lblSeccion);

        // ── Botones de navegación ─────────────────────────────────────────
        JButton btnMaterias = crearBotonNav("📖", "Mis Materias");
        JButton btnNotas    = crearBotonNav("📊", "Mis Calificaciones");

        sidebar.add(btnMaterias);
        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        sidebar.add(btnNotas);

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(crearDivisor());

        JButton btnSalir = crearBotonNav("🚪", "Cerrar Sesión");
        sidebar.add(btnSalir);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        // ── Eventos (sin cambios funcionales) ────────────────────────────
        btnMaterias.addActionListener(e -> {
            cardLayout.show(panelContenedor, "Materias");
            marcarActivo(btnMaterias);
        });
        btnNotas.addActionListener(e -> {
            cardLayout.show(panelContenedor, "Notas");
            marcarActivo(btnNotas);
        });
        btnSalir.addActionListener(e -> {
            int confirmacion = JOptionPane.showConfirmDialog(
                this, "¿Seguro que desea cerrar sesión?",
                "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
            if (confirmacion == JOptionPane.YES_OPTION) {
                new capa_Presentacion.login_GUI.LoginVista().setVisible(true);
                this.dispose();
            }
        });

        // Seleccionar "Materias" por defecto
        marcarActivo(btnMaterias);

        return sidebar;
    }

    private JPanel crearTarjetaPerfil() {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setOpaque(false);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        tarjeta.setMaximumSize(new Dimension(230, 110));

        // Avatar circular con inicial
        String inicial = (usuarioActual.getNombre() != null && !usuarioActual.getNombre().isEmpty())
                ? String.valueOf(usuarioActual.getNombre().charAt(0)).toUpperCase() : "E";

        JLabel avatar = new JLabel(inicial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_AVATAR_BG);
                g2.fillOval(0, 0, getWidth(), getHeight());
                // Borde sutil
                g2.setColor(C_ACCENT_SOFT);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(1, 1, getWidth() - 2, getHeight() - 2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 20));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(false);
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatar.setPreferredSize(new Dimension(48, 48));
        avatar.setMaximumSize(new Dimension(48, 48));
        avatar.setMinimumSize(new Dimension(48, 48));

        JLabel lblNombre = new JLabel(usuarioActual.getNombre() + " " + usuarioActual.getApellido());
        lblNombre.setFont(FONT_NOMBRE);
        lblNombre.setForeground(C_TEXT_WHITE);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        String textoSemestre = (perfilEstudiante != null)
                ? "Semestre " + perfilEstudiante.getSemestre()
                : "Perfil no asignado";
        JLabel lblSemestre = new JLabel(textoSemestre);
        lblSemestre.setFont(FONT_SUB);
        lblSemestre.setForeground(C_TEXT_MUTED);
        lblSemestre.setAlignmentX(Component.CENTER_ALIGNMENT);

        tarjeta.add(avatar);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 8)));
        tarjeta.add(lblNombre);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 3)));
        tarjeta.add(lblSemestre);

        return tarjeta;
    }

    // ── Botón de navegación con ícono y efecto hover/activo ───────────────
    private JButton crearBotonNav(String icono, String texto) {
        JButton btn = new JButton() {
            private boolean hov = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hov = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean activo = (this == btnActivo);
                if (activo) {
                    g2.setColor(C_SIDEBAR_ACTIVE);
                    g2.fill(new RoundRectangle2D.Float(8, 2, getWidth() - 16, getHeight() - 4, 8, 8));
                } else if (hov) {
                    g2.setColor(C_SIDEBAR_HOVER);
                    g2.fill(new RoundRectangle2D.Float(8, 2, getWidth() - 16, getHeight() - 4, 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        JLabel icoLabel  = new JLabel(icono);
        icoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JLabel txtLabel  = new JLabel(texto);
        txtLabel.setFont(FONT_NAV);
        txtLabel.setForeground(C_TEXT_WHITE);
        btn.add(icoLabel);
        btn.add(txtLabel);

        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        return btn;
    }

    private void marcarActivo(JButton btn) {
        btnActivo = btn;
        // Forzar repintado de todos los botones del sidebar
        if (getContentPane().getComponentCount() > 0) {
            repaint();
        }
    }

    private JSeparator crearDivisor() {
        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER_SIDEBAR);
        sep.setBackground(C_BORDER_SIDEBAR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CONTENEDOR CENTRAL — sin cambios funcionales
    // ══════════════════════════════════════════════════════════════════════

    private JPanel crearContenedor() {
        cardLayout      = new CardLayout();
        panelContenedor = new JPanel(cardLayout);
        panelContenedor.setBackground(C_BG_MAIN);

        if (perfilEstudiante != null) {
            panelContenedor.add(
                new PanelMisMateriasEstudiante(perfilEstudiante.getIdEstudiante()), "Materias");
            panelContenedor.add(
                new PanelNotasEstudiante(perfilEstudiante.getIdEstudiante()), "Notas");
        } else {
            JPanel panelError = new JPanel(new BorderLayout());
            panelError.setBackground(C_BG_MAIN);
            JLabel lblErr = new JLabel(
                "Error: No existe un perfil de estudiante para este usuario.",
                SwingConstants.CENTER);
            lblErr.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lblErr.setForeground(new Color(0x475569));
            panelError.add(lblErr, BorderLayout.CENTER);
            panelContenedor.add(panelError, "Error");
        }

        return panelContenedor;
    }
}