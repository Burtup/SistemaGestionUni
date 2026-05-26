package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Usuarios;
import capa_Datos.entidades.Roles;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

public class DialogoDetalleUsuario extends JDialog {

    // ─── Paleta (coherente con DialogoDetalleMateria) ─────────────────────
    private static final Color C_BG_MAIN      = new Color(0xF0F4F8);
    private static final Color C_BG_CARD      = Color.WHITE;
    private static final Color C_SIDEBAR      = new Color(0x1E3A5F);
    private static final Color C_ACCENT       = new Color(0x2563EB);
    private static final Color C_ACCENT_HOVER = new Color(0x1D4ED8);
    private static final Color C_DANGER       = new Color(0xDC2626);
    private static final Color C_DANGER_HOVER = new Color(0xB91C1C);
    private static final Color C_TEXT_DARK    = new Color(0x0F172A);
    private static final Color C_TEXT_MID     = new Color(0x475569);
    private static final Color C_TEXT_LIGHT   = new Color(0x94A3B8);
    private static final Color C_BORDER       = new Color(0xE2E8F0);
    private static final Color C_INPUT_BG     = new Color(0xF8FAFC);

    // Roles — colores semánticos de badge
    private static final Color C_BADGE_ADMIN_BG     = new Color(0xEFF6FF);
    private static final Color C_BADGE_ADMIN_FG     = new Color(0x1D4ED8);
    private static final Color C_BADGE_DOCENTE_BG   = new Color(0xF0FDF4);
    private static final Color C_BADGE_DOCENTE_FG   = new Color(0x15803D);
    private static final Color C_BADGE_ESTUD_BG     = new Color(0xFFF7ED);
    private static final Color C_BADGE_ESTUD_FG     = new Color(0xC2410C);

    // ─── Fuentes ──────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  15);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD,  11);

    // ─── Componentes funcionales (mismos nombres que el original) ─────────
    private JTextField txtNombre, txtApellido, txtCorreo;
    private JCheckBox  chkAdmin, chkDocente, chkEstudiante;
    private JButton    btnGuardar, btnCancelar;

    private AdministradorService adminService = new AdministradorService();
    private Usuarios usuario;

    // ══════════════════════════════════════════════════════════════════════
    public DialogoDetalleUsuario(Window padre, int idUsuario) {
        super(padre, "Detalles del Usuario", Dialog.ModalityType.APPLICATION_MODAL);
        this.usuario = adminService.buscarUsuarioPorId(idUsuario);

        setSize(440, 520);
        setMinimumSize(new Dimension(400, 480));
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        setResizable(false);
        getContentPane().setBackground(C_BG_MAIN);

        add(crearHeader(),   BorderLayout.NORTH);
        add(crearCuerpo(),   BorderLayout.CENTER);
        add(crearFooter(),   BorderLayout.SOUTH);

        marcarRolesActuales();

        // Listeners — sin cambios funcionales
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> procesarGuardado());
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SECCIONES DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Avatar circular con inicial
        String inicial = (usuario != null && usuario.getNombre() != null && !usuario.getNombre().isEmpty())
                ? String.valueOf(usuario.getNombre().charAt(0)).toUpperCase() : "U";

        JLabel avatar = new JLabel(inicial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(44, 44));

        // Nombre + subtítulo
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

        String nombreCompleto = (usuario != null)
                ? usuario.getNombre() + " " + usuario.getApellido() : "Usuario";
        JLabel lblNombre = new JLabel(nombreCompleto);
        lblNombre.setFont(FONT_TITLE);
        lblNombre.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Edición de cuenta y roles");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(new Color(0x93C5FD));

        info.add(lblNombre);
        info.add(Box.createRigidArea(new Dimension(0, 2)));
        info.add(lblSub);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(avatar);
        left.add(info);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(C_BG_CARD);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(22, 24, 10, 24));

        // ─ Datos personales ───────────────────────────────────────────────
        cuerpo.add(crearSectionLabel("DATOS PERSONALES"));
        cuerpo.add(Box.createRigidArea(new Dimension(0, 10)));

        txtNombre   = crearCampo(usuario != null ? usuario.getNombre()   : "");
        txtApellido = crearCampo(usuario != null ? usuario.getApellido() : "");
        txtCorreo   = crearCampo(usuario != null ? usuario.getCorreo()   : "");

        cuerpo.add(crearFilaFormulario("Nombre",               txtNombre));
        cuerpo.add(Box.createRigidArea(new Dimension(0, 10)));
        cuerpo.add(crearFilaFormulario("Apellido",             txtApellido));
        cuerpo.add(Box.createRigidArea(new Dimension(0, 10)));
        cuerpo.add(crearFilaFormulario("Correo Institucional", txtCorreo));

        // Separador
        cuerpo.add(Box.createRigidArea(new Dimension(0, 20)));
        cuerpo.add(crearDivider());
        cuerpo.add(Box.createRigidArea(new Dimension(0, 16)));

        // ─ Roles ──────────────────────────────────────────────────────────
        cuerpo.add(crearSectionLabel("ROLES ASIGNADOS"));
        cuerpo.add(Box.createRigidArea(new Dimension(0, 10)));
        cuerpo.add(crearPanelRoles());

        cuerpo.add(Box.createVerticalGlue());
        return cuerpo;
    }

    private JPanel crearPanelRoles() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        chkAdmin      = crearCheckboxRol("Administrador", C_BADGE_ADMIN_BG,   C_BADGE_ADMIN_FG);
        chkDocente    = crearCheckboxRol("Docente",       C_BADGE_DOCENTE_BG, C_BADGE_DOCENTE_FG);
        chkEstudiante = crearCheckboxRol("Estudiante",    C_BADGE_ESTUD_BG,   C_BADGE_ESTUD_FG);

        panel.add(chkAdmin);
        panel.add(chkDocente);
        panel.add(chkEstudiante);
        return panel;
    }

    private JPanel crearFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(C_BG_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            BorderFactory.createEmptyBorder(14, 24, 14, 24)
        ));

        JLabel hint = new JLabel("ID: " + (usuario != null ? usuario.getIdUsuario() : "—"));
        hint.setFont(FONT_SMALL);
        hint.setForeground(C_TEXT_LIGHT);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        btnCancelar = crearBoton("Cancelar",       C_TEXT_MID,  new Color(0x334155), true);
        btnGuardar  = crearBoton("Guardar Cambios", C_ACCENT,   C_ACCENT_HOVER,      false);

        botones.add(btnCancelar);
        botones.add(btnGuardar);

        footer.add(hint,    BorderLayout.WEST);
        footer.add(botones, BorderLayout.EAST);
        return footer;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HELPERS DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JLabel crearSectionLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(C_TEXT_LIGHT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JSeparator crearDivider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    private JPanel crearFilaFormulario(String labelText, JTextField campo) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(C_TEXT_DARK);

        row.add(lbl,   BorderLayout.NORTH);
        row.add(campo, BorderLayout.CENTER);
        return row;
    }

    private JTextField crearCampo(String valor) {
        JTextField tf = new JTextField(valor) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_INPUT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setFont(FONT_BODY);
        tf.setForeground(C_TEXT_DARK);
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(C_BORDER, 1, 8),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(C_ACCENT, 2, 8),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(C_BORDER, 1, 8),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
            }
        });
        return tf;
    }

    /**
     * Checkbox con aspecto de badge/pill coloreado.
     * El estado seleccionado/deseleccionado usa el mismo color de fondo
     * pero cambia opacidad para dar feedback visual.
     */
    private JCheckBox crearCheckboxRol(String texto, Color bgColor, Color fgColor) {
        JCheckBox chk = new JCheckBox(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isSelected() ? bgColor : new Color(0xF1F5F9);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                if (isSelected()) {
                    g2.setColor(fgColor);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f,
                            getWidth() - 1.5f, getHeight() - 1.5f, 20, 20));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chk.setFont(new Font("Segoe UI", Font.BOLD, 11));
        chk.setForeground(fgColor);
        chk.setOpaque(false);
        chk.setContentAreaFilled(false);
        chk.setBorderPainted(false);
        chk.setFocusPainted(false);
        chk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chk.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        chk.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {}
            public int getIconWidth()  { return 0; }
            public int getIconHeight() { return 0; }
        });
        chk.setSelectedIcon(chk.getIcon());
        chk.addItemListener(e -> chk.repaint());
        return chk;
    }

    private JButton crearBoton(String texto, Color bg, Color hover, boolean outline) {
        JButton btn = new JButton(texto) {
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
                if (outline) {
                    g2.setColor(hov ? new Color(0xF1F5F9) : Color.WHITE);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                    g2.setColor(C_BORDER);
                    g2.setStroke(new BasicStroke(1));
                    g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth()-1, getHeight()-1, 8, 8));
                } else {
                    g2.setColor(hov ? hover : bg);
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_LABEL);
        btn.setForeground(outline ? C_TEXT_DARK : Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  LÓGICA DE NEGOCIO — sin cambios respecto al original
    // ══════════════════════════════════════════════════════════════════════

    private void marcarRolesActuales() {
        List<Roles> asignados = adminService.obtenerRolesDeUsuario(usuario.getIdUsuario());
        for (Roles r : asignados) {
            if (r.getId_Rol() == 1) chkAdmin.setSelected(true);
            if (r.getId_Rol() == 2) chkDocente.setSelected(true);
            if (r.getId_Rol() == 3) chkEstudiante.setSelected(true);
        }
    }

    private void procesarGuardado() {
        usuario.setNombre(txtNombre.getText().trim());
        usuario.setApellido(txtApellido.getText().trim());
        usuario.setCorreo(txtCorreo.getText().trim());

        if (!usuario.getCorreo().contains("@universidad.edu.co")) {
            JOptionPane.showMessageDialog(this,
                "El correo debe ser institucional.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean exito = adminService.actualizarUsuario(usuario);
        if (exito) {
            sincronizarRol(1, chkAdmin.isSelected());
            sincronizarRol(2, chkDocente.isSelected());
            sincronizarRol(3, chkEstudiante.isSelected());

            JOptionPane.showMessageDialog(this, "Usuario modificado correctamente.");
            dispose();
        }
    }

    private void sincronizarRol(int idRol, boolean seleccionado) {
        if (seleccionado) {
            adminService.asignarRolAUsuario(usuario.getIdUsuario(), idRol);
        } else {
            adminService.removerRolDeUsuario(usuario.getIdUsuario(), idRol);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CLASE INTERNA: borde redondeado (idéntica a la de DetalleMateria)
    // ══════════════════════════════════════════════════════════════════════
    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int   thickness, radius;

        RoundedBorder(Color color, int thickness, int radius) {
            this.color = color; this.thickness = thickness; this.radius = radius;
        }
        @Override public void paintBorder(Component c, Graphics g,
                                          int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Float(x + thickness / 2f, y + thickness / 2f,
                    w - thickness, h - thickness, radius, radius));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) {
            int i = thickness + 2; return new Insets(i, i, i, i);
        }
        @Override public boolean isBorderOpaque() { return false; }
    }
}