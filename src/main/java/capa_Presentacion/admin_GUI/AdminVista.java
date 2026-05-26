package capa_Presentacion.admin_GUI;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class AdminVista extends JFrame {

    // ── Paleta de colores ──────────────────────────────────────────────────────
    private static final Color C_BG_PAGE      = new Color(245, 247, 250);
    private static final Color C_BG_SURFACE   = new Color(255, 255, 255);
    private static final Color C_BG_SIDEBAR   = new Color(255, 255, 255);
    private static final Color C_BORDER       = new Color(226, 232, 240);
    private static final Color C_BLUE         = new Color(24,  95, 165);
    private static final Color C_BLUE_LIGHT   = new Color(230, 241, 251);
    private static final Color C_TEXT_PRIMARY = new Color(15,  23,  42);
    private static final Color C_TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color C_TOPBAR       = new Color(255, 255, 255);

    // ── Fuentes ────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  15);
    private static final Font FONT_NAV    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_NAV_A  = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 12);

    private CardLayout gestorTarjetas;
    private JPanel panelContenidoCentral;
    private JButton btnActivo;

    public AdminVista(String nombreAdmin) {
        setTitle("Plataforma de Gestión Estudiantil - Modo Administrador");
        setSize(1150, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(C_BG_PAGE);
        setLayout(new BorderLayout());

        // ── 1. TOPBAR ──────────────────────────────────────────────────────────
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(C_TOPBAR);
        topbar.setPreferredSize(new Dimension(0, 54));
        topbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));

        JPanel topLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        topLeft.setOpaque(false);
        JLabel lblTitulo = new JLabel("Plataforma de Gestión Estudiantil");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRIMARY);
        topLeft.add(lblTitulo);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        topRight.setOpaque(false);

        // Avatar circular con iniciales
        String iniciales = obtenerIniciales(nombreAdmin);
        JLabel avatar = new JLabel(iniciales, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BLUE_LIGHT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(C_BLUE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(iniciales)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(iniciales, x, y);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setOpaque(false);

        JLabel lblAdmin = new JLabel("Administrador: " + nombreAdmin);
        lblAdmin.setFont(FONT_SMALL);
        lblAdmin.setForeground(C_TEXT_MUTED);

        topRight.add(avatar);
        topRight.add(lblAdmin);

        topbar.add(topLeft,  BorderLayout.WEST);
        topbar.add(topRight, BorderLayout.EAST);
        // Centrado vertical
        topLeft.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 0));
        topRight.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 8));

        // ── 2. SIDEBAR ─────────────────────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, C_BORDER));

        sidebar.add(Box.createRigidArea(new Dimension(0, 16)));

        // ── 3. CARDLAYOUT CENTRAL ─────────────────────────────────────────────
        gestorTarjetas = new CardLayout();
        panelContenidoCentral = new JPanel(gestorTarjetas);
        panelContenidoCentral.setBackground(C_BG_PAGE);

        // Instanciar módulos (tus clases originales, sin tocar)
        PanelUsuarios    moduloUsuarios    = new PanelUsuarios();
        PanelEstudiantes moduloEstudiantes = new PanelEstudiantes();
        PanelDocentes    moduloDocentes    = new PanelDocentes();
        PanelMaterias    moduloMaterias    = new PanelMaterias();

        JPanel moduloVacio = crearModuloVacio();
        JPanel moduloVacio2 = crearModuloVacio();

        panelContenidoCentral.add(moduloUsuarios,    "Gestión de Usuarios");
        panelContenidoCentral.add(moduloEstudiantes, "Gestión de Estudiantes");
        panelContenidoCentral.add(moduloDocentes,    "Gestión de Docentes");
        panelContenidoCentral.add(moduloMaterias,    "Materias y Cursos");
        panelContenidoCentral.add(moduloVacio,       "Reportes Globales");
        panelContenidoCentral.add(moduloVacio2,      "Configuración");

        // ── Ítems del sidebar ─────────────────────────────────────────────────
        String[][] items = {
            { "Gestión de Usuarios",    "" },
            { "Gestión de Estudiantes", "" },
            { "Gestión de Docentes",    "" },
            { "Materias y Cursos",      "" },
            { "Reportes Globales",      "" },
            { "Configuración",          "" }
        };

        for (String[] item : items) {
            JButton btn = crearBotonNav(item[0], item[1]);
            btn.addActionListener(e -> {
                gestorTarjetas.show(panelContenidoCentral, item[0]);
                activarBoton(btn);
            });
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 2)));

            // Activar "Gestión de Estudiantes" por defecto
            if (item[0].equals("Gestión de Estudiantes")) {
                btnActivo = btn;
            }
        }

        sidebar.add(Box.createVerticalGlue());

        // ── 4. ENSAMBLAR ───────────────────────────────────────────────────────
        add(topbar,                 BorderLayout.NORTH);
        add(sidebar,                BorderLayout.WEST);
        add(panelContenidoCentral,  BorderLayout.CENTER);

        // Activar vista inicial
        gestorTarjetas.show(panelContenidoCentral, "Gestión de Estudiantes");
        activarBoton(btnActivo);
    }

    // ── Botón de navegación estilizado ─────────────────────────────────────────
    private JButton crearBotonNav(String texto, String emoji) {
        JButton btn = new JButton(emoji + "  " + texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground().equals(C_BLUE_LIGHT)) {
                    g2.setColor(C_BLUE_LIGHT);
                    g2.fill(new RoundRectangle2D.Float(4, 2, getWidth()-8, getHeight()-4, 8, 8));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(245, 247, 250));
                    g2.fill(new RoundRectangle2D.Float(4, 2, getWidth()-8, getHeight()-4, 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(198, 38));
        btn.setPreferredSize(new Dimension(198, 38));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(C_BG_SIDEBAR);
        btn.setForeground(C_TEXT_MUTED);
        btn.setFont(FONT_NAV);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.repaint(); }
            @Override public void mouseExited(MouseEvent e)  { btn.repaint(); }
        });

        return btn;
    }

    // ── Activa visualmente el botón seleccionado ───────────────────────────────
    private void activarBoton(JButton btn) {
        if (btnActivo != null) {
            btnActivo.setBackground(C_BG_SIDEBAR);
            btnActivo.setForeground(C_TEXT_MUTED);
            btnActivo.setFont(FONT_NAV);
        }
        btnActivo = btn;
        btn.setBackground(C_BLUE_LIGHT);
        btn.setForeground(C_BLUE);
        btn.setFont(FONT_NAV_A);
        btn.repaint();
    }

    // ── Panel placeholder para módulos sin implementar ─────────────────────────
    private JPanel crearModuloVacio() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_BG_PAGE);
        JLabel lbl = new JLabel("Módulo en construcción...");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lbl.setForeground(C_TEXT_MUTED);
        p.add(lbl);
        return p;
    }

    // ── Obtiene iniciales del nombre (máx 2 letras) ───────────────────────────
    private String obtenerIniciales(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 0 || nombre.isBlank()) return "?";
        if (partes.length == 1) return String.valueOf(partes[0].charAt(0)).toUpperCase();
        return (String.valueOf(partes[0].charAt(0)) + String.valueOf(partes[partes.length-1].charAt(0))).toUpperCase();
    }

    // ── Main para probar ───────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Activa look nativo para bordes y scroll más limpios
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            AdminVista ventana = new AdminVista("Claudia Morales");
            ventana.setVisible(true);
        });
    }
}