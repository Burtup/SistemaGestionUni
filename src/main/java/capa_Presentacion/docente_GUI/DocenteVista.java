package capa_Presentacion.docente_GUI;

import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class DocenteVista extends JFrame {
    private CardLayout cardLayout;
    private JPanel panelContenedor;
    private Usuarios docenteActual;

    // ── Paleta institucional (coherente con DialogoAsentarNotas) ─────────────
    private static final Color AZUL_SIDEBAR    = new Color(0x1558A0);
    private static final Color AZUL_SIDEBAR_HV = new Color(0x1A6FA8);
    private static final Color AZUL_ACTIVO     = new Color(0x1E80C0);
    private static final Color AZUL_TOP_BAR    = new Color(0x0F4A8A);
    private static final Color BLANCO          = Color.WHITE;
    private static final Color GRIS_FONDO      = new Color(0xF4F7FC);
    private static final Color GRIS_BORDE      = new Color(0xDDE3EE);
    private static final Color TEXTO_CLARO     = new Color(0xCDD8EE);
    private static final Color TEXTO_MUTED_SB  = new Color(0x8AAFD4);

    // Botón actualmente seleccionado
    private JButton btnActivo = null;

    public DocenteVista(Usuarios usuarioLogueado) {
        this.docenteActual = usuarioLogueado;

        setTitle("Portal Docente — " + docenteActual.getNombre() + " " + docenteActual.getApellido());
        setSize(1080, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(GRIS_FONDO);

        // ── 1. Top Bar ────────────────────────────────────────────────────────
        JPanel topBar = crearTopBar();
        add(topBar, BorderLayout.NORTH);

        // ── 2. Sidebar ────────────────────────────────────────────────────────
        JPanel sidebar = crearSidebar();
        add(sidebar, BorderLayout.WEST);

        // ── 3. Contenedor central ─────────────────────────────────────────────
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);
        panelContenedor.setBackground(GRIS_FONDO);

        PanelMisCursosDocente panelCursos = new PanelMisCursosDocente(docenteActual);
        PanelNotasDocente     panelNotas  = new PanelNotasDocente(docenteActual);

        panelContenedor.add(panelCursos, "Cursos");
        panelContenedor.add(panelNotas,  "Notas");

        add(panelContenedor, BorderLayout.CENTER);

        // ── Eventos de navegación (se conectan desde crearSidebar via campos) ─
        // (ver crearSidebar — los botones ya tienen listeners asignados)
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  TOP BAR
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel crearTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(AZUL_TOP_BAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        bar.setOpaque(false);

        // Logo / título del sistema
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.setOpaque(false);

        JLabel logoPunto = new JLabel("●");
        logoPunto.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        logoPunto.setForeground(new Color(0x5AB4F0));

        JLabel lblSistema = new JLabel("  Plataforma de Gestión Estudiantil");
        lblSistema.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSistema.setForeground(BLANCO);

        izquierda.add(logoPunto);
        izquierda.add(lblSistema);

        // Perfil de usuario (derecha)
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);

        // Círculo avatar con iniciales
        JLabel avatar = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x5AB4F0));
                g2.fillOval(0, 0, 30, 30);
                g2.setColor(BLANCO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                String iniciales = iniciales(docenteActual.getNombre(), docenteActual.getApellido());
                int x = (30 - fm.stringWidth(iniciales)) / 2;
                int y = (30 + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(iniciales, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(30, 30));

        JLabel lblDocente = new JLabel("Docente: " + docenteActual.getNombre() + " " + docenteActual.getApellido());
        lblDocente.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDocente.setForeground(TEXTO_CLARO);

        derecha.add(lblDocente);
        derecha.add(avatar);

        bar.add(izquierda, BorderLayout.WEST);
        bar.add(derecha,   BorderLayout.EAST);

        // Centrar verticalmente
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(bar);
        return wrapper;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  SIDEBAR
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(AZUL_SIDEBAR);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(230, 0));

        // ── Perfil del docente ────────────────────────────────────────────────
        JPanel perfilPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        perfilPanel.setOpaque(false);
        perfilPanel.setLayout(new BoxLayout(perfilPanel, BoxLayout.Y_AXIS));
        perfilPanel.setMaximumSize(new Dimension(230, 130));
        perfilPanel.setBorder(BorderFactory.createEmptyBorder(22, 0, 18, 0));

        // Avatar grande
        JLabel avatarGrande = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Anillo exterior
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fillOval(1, 1, 52, 52);
                // Círculo relleno
                g2.setColor(new Color(0x3A9BD5));
                g2.fillOval(4, 4, 46, 46);
                // Iniciales
                g2.setColor(BLANCO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String ini = iniciales(docenteActual.getNombre(), docenteActual.getApellido());
                int x = (54 - fm.stringWidth(ini)) / 2;
                int y = (54 + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(ini, x, y);
                g2.dispose();
            }
        };
        avatarGrande.setPreferredSize(new Dimension(54, 54));
        avatarGrande.setMaximumSize(new Dimension(54, 54));
        avatarGrande.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblNombre = new JLabel(docenteActual.getNombre() + " " + docenteActual.getApellido());
        lblNombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNombre.setForeground(BLANCO);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNombre.setBorder(BorderFactory.createEmptyBorder(8, 10, 2, 10));

        JLabel lblRol = new JLabel("Docente");
        lblRol.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRol.setForeground(TEXTO_MUTED_SB);
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);

        perfilPanel.add(avatarGrande);
        perfilPanel.add(lblNombre);
        perfilPanel.add(lblRol);

        // ── Separador ────────────────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 25));
        sep.setMaximumSize(new Dimension(210, 1));

        // ── Etiqueta de sección ───────────────────────────────────────────────
        JLabel lblSeccion = new JLabel("MENÚ PRINCIPAL");
        lblSeccion.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblSeccion.setForeground(TEXTO_MUTED_SB);
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSeccion.setBorder(BorderFactory.createEmptyBorder(14, 18, 6, 0));
        lblSeccion.setMaximumSize(new Dimension(230, 28));

        // ── Botones de navegación ─────────────────────────────────────────────
        JButton btnMisCursos      = crearBotonSidebar("Mis Cursos Asignados", "\uD83D\uDCDA");
        JButton btnCalificaciones = crearBotonSidebar("Registrar Calificaciones", "\uD83D\uDCDD");

        // Marcar el primero como activo por defecto
        marcarActivo(btnMisCursos);

        btnMisCursos.addActionListener(e -> {
            cardLayout.show(panelContenedor, "Cursos");
            marcarActivo(btnMisCursos);
        });
        btnCalificaciones.addActionListener(e -> {
            cardLayout.show(panelContenedor, "Notas");
            marcarActivo(btnCalificaciones);
        });

        // ── Espaciador + Cerrar sesión ────────────────────────────────────────
        JButton btnSalir = crearBotonSidebar("Cerrar Sesión", "\uD83D\uDD12");
        btnSalir.addActionListener(e -> {
            int conf = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea cerrar sesión?", "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                new capa_Presentacion.login_GUI.LoginVista().setVisible(true);
                dispose();
            }
        });

        sidebar.add(perfilPanel);
        sidebar.add(sep);
        sidebar.add(lblSeccion);
        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        sidebar.add(btnMisCursos);
        sidebar.add(Box.createRigidArea(new Dimension(0, 2)));
        sidebar.add(btnCalificaciones);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(crearSepFondo());
        sidebar.add(btnSalir);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));

        return sidebar;
    }

    private JButton crearBotonSidebar(String texto, String emoji) {
        JButton btn = new JButton() {
            private boolean hovered = false;
            private boolean activo  = false;

            {
                // Guardamos referencia para poder consultar estado desde paintComponent
                putClientProperty("activo", false);
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean esActivo = Boolean.TRUE.equals(getClientProperty("activo"));

                if (esActivo) {
                    // Barra lateral indicadora
                    g2.setColor(new Color(0x5AB4F0));
                    g2.fillRoundRect(0, 4, 4, getHeight() - 8, 4, 4);
                    // Fondo activo
                    g2.setColor(new Color(255, 255, 255, 22));
                    g2.fillRoundRect(6, 2, getWidth() - 10, getHeight() - 4, 8, 8);
                } else if (hovered) {
                    g2.setColor(new Color(255, 255, 255, 12));
                    g2.fillRoundRect(6, 2, getWidth() - 10, getHeight() - 4, 8, 8);
                }

                // Emoji
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                g2.setColor(esActivo ? new Color(0x9DD4F5) : new Color(255, 255, 255, 140));
                g2.drawString(emoji, 20, getHeight() / 2 + 5);

                // Texto
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                g2.setColor(esActivo ? BLANCO : new Color(255, 255, 255, 180));
                if (esActivo) g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
                g2.drawString(texto, 44, getHeight() / 2 + 5);

                g2.dispose();
            }
        };

        btn.setPreferredSize(new Dimension(230, 42));
        btn.setMaximumSize(new Dimension(230, 42));
        btn.setMinimumSize(new Dimension(230, 42));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void marcarActivo(JButton btn) {
        if (btnActivo != null) {
            btnActivo.putClientProperty("activo", false);
            btnActivo.repaint();
        }
        btn.putClientProperty("activo", true);
        btn.repaint();
        btnActivo = btn;
    }

    private JSeparator crearSepFondo() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(255, 255, 255, 18));
        s.setMaximumSize(new Dimension(210, 1));
        return s;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UTILIDADES
    // ─────────────────────────────────────────────────────────────────────────

    private String iniciales(String nombre, String apellido) {
        String n = (nombre  != null && !nombre.isEmpty())  ? String.valueOf(nombre.charAt(0))  : "";
        String a = (apellido != null && !apellido.isEmpty()) ? String.valueOf(apellido.charAt(0)) : "";
        return (n + a).toUpperCase();
    }
}