package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Materias;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Estudiantes;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

/**
 * DialogoDetalleMateria — Versión rediseñada con interfaz moderna.
 * Misma lógica y funcionalidades del original; solo cambios visuales/UI.
 */
public class DialogoDetalleMateria extends JDialog {

    // ─── Paleta de colores (inspirada en el mockup: azul slate + blancos) ───
    private static final Color C_BG_MAIN      = new Color(0xF0F4F8);  // fondo general
    private static final Color C_BG_CARD      = Color.WHITE;
    private static final Color C_SIDEBAR      = new Color(0x1E3A5F);  // azul oscuro del mockup
    private static final Color C_ACCENT       = new Color(0x2563EB);  // azul primario
    private static final Color C_ACCENT_HOVER = new Color(0x1D4ED8);
    private static final Color C_DANGER       = new Color(0xDC2626);
    private static final Color C_SUCCESS      = new Color(0x16A34A);
    private static final Color C_TEXT_DARK    = new Color(0x0F172A);
    private static final Color C_TEXT_MID     = new Color(0x475569);
    private static final Color C_TEXT_LIGHT   = new Color(0x94A3B8);
    private static final Color C_BORDER       = new Color(0xE2E8F0);
    private static final Color C_INPUT_BG     = new Color(0xF8FAFC);
    private static final Color C_TABLE_HEADER = new Color(0xF1F5F9);
    private static final Color C_TABLE_STRIPE = new Color(0xFAFBFD);
    private static final Color C_BADGE_ACTIVE = new Color(0xDCFCE7);
    private static final Color C_BADGE_ACTIVE_TEXT = new Color(0x15803D);

    // ─── Fuentes ───────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,   15);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,   12);
    private static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN,  12);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN,  11);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD,   11);

    // ─── Componentes funcionales (sin cambios de nombre respecto al original)
    private JTextField txtNombre, txtCodigo, txtCreditos;
    private JTextArea  txtDescripcion;
    private DefaultTableModel modeloAlumnos, modeloPrerrequisitos;
    private JComboBox<String> comboMateriasDisponibles;
    private JLabel lblProfesor;
    private JButton btnGuardar, btnAgregarPrerrequisito, btnRemoverPrerrequisito;

    private AdministradorService adminService = new AdministradorService();
    private Materias materia;

    // ══════════════════════════════════════════════════════════════════════
    public DialogoDetalleMateria(Window padre, int idMateria) {
        super(padre, "Configuración y Detalles de Asignatura",
              Dialog.ModalityType.APPLICATION_MODAL);

        this.materia = adminService.buscarMateriaPorId(idMateria);

        setSize(820, 620);
        setMinimumSize(new Dimension(700, 540));
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getRootPane().setBorder(null);
        getContentPane().setBackground(C_BG_MAIN);

        // ── Barra superior (header del dialog) ───────────────────────────
        add(crearHeader(), BorderLayout.NORTH);

        // ── Cuerpo principal ─────────────────────────────────────────────
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                           crearPanelIzquierdo(),
                                           crearPanelDerecho());
        split.setDividerLocation(290);
        split.setDividerSize(1);
        split.setBorder(null);
        split.setBackground(C_BORDER);
        add(split, BorderLayout.CENTER);

        // ── Footer ───────────────────────────────────────────────────────
        add(crearFooter(), BorderLayout.SOUTH);

        // ── Listeners (sin cambios funcionales) ──────────────────────────
        btnGuardar.addActionListener(e -> actualizarDatosMateria());
        btnAgregarPrerrequisito.addActionListener(e -> agregarPrerrequisitoFlujo());
        // tablaPrereq se pasa internamente; se obtiene del modelo derecho
        btnRemoverPrerrequisito.addActionListener(e -> {
            // La tabla se referencia mediante campo interno; ver crearPanelDerecho()
            removerPrerrequisitoFlujoInterno();
        });

        // Carga de datos
        cargarAlumnos();
        cargarPrerrequisitos();
        cargarComboMaterias();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SECCIONES DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // Ícono + título
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel iconoMateria = new JLabel("◉");
        iconoMateria.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 18));
        iconoMateria.setForeground(new Color(0x60A5FA));

        JLabel titulo = new JLabel("Configuración de Asignatura");
        titulo.setFont(FONT_TITLE);
        titulo.setForeground(Color.WHITE);

        left.add(iconoMateria);
        left.add(titulo);

        // Subtítulo con nombre de la materia actual
        JLabel sub = new JLabel("Editando: " + (materia != null ? materia.getNombre() : "—"));
        sub.setFont(FONT_SMALL);
        sub.setForeground(new Color(0x93C5FD));

        header.add(left, BorderLayout.WEST);
        header.add(sub,  BorderLayout.EAST);

        return header;
    }

    // ─── Panel Izquierdo: formulario de edición ───────────────────────────
    private JPanel crearPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(C_BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 16));

        panel.add(crearSectionLabel("DATOS DE LA ASIGNATURA"));
        panel.add(Box.createRigidArea(new Dimension(0, 12)));

        txtCodigo      = crearCampoTexto(materia != null ? materia.getCodigo() : "");
        txtNombre      = crearCampoTexto(materia != null ? materia.getNombre() : "");
        txtCreditos    = crearCampoTexto(materia != null ? String.valueOf(materia.getCreditos()) : "");
        txtDescripcion = new JTextArea(materia != null ? materia.getDescripcion() : "");
        estilizarTextArea(txtDescripcion);

        panel.add(crearFormRow("Código", txtCodigo));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(crearFormRow("Nombre de la Asignatura", txtNombre));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(crearFormRow("Créditos", txtCreditos));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        JPanel descPanel = new JPanel(new BorderLayout(0, 4));
        descPanel.setOpaque(false);
        descPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel descLabel = new JLabel("Descripción");
        descLabel.setFont(FONT_LABEL);
        descLabel.setForeground(C_TEXT_DARK);
        JScrollPane descScroll = new JScrollPane(txtDescripcion);
        descScroll.setBorder(new LineBorder(C_BORDER, 1, true));
        descScroll.setPreferredSize(new Dimension(0, 90));
        descPanel.add(descLabel,  BorderLayout.NORTH);
        descPanel.add(descScroll, BorderLayout.CENTER);
        descPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        panel.add(descPanel);

        panel.add(Box.createVerticalGlue());

        // Info badge docente asignado
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(crearSectionLabel("DOCENTE"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        lblProfesor = new JLabel("Sin docente asignado");
        lblProfesor.setFont(FONT_BODY);
        lblProfesor.setForeground(C_TEXT_MID);
        lblProfesor.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (materia != null) {
            List<Profesores> profes = adminService.obtenerProfesoresDeMateria(materia.getIdMateria());
            if (!profes.isEmpty()) {
                lblProfesor.setText("ID Profesor " + profes.get(0).getIdProfesor());
                lblProfesor.setForeground(C_ACCENT);
            }
        }
        panel.add(lblProfesor);

        return panel;
    }

    // ─── Panel Derecho: tablas ────────────────────────────────────────────
    private JTable tablaPrereqRef; // referencia para el listener de remover

    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(C_BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 16, 20, 20));

        // ─ Tabla Alumnos ─────────────────────────────────────────────────
        panel.add(crearSectionLabel("ESTUDIANTES INSCRITOS ACTIVOS"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        modeloAlumnos = new DefaultTableModel(new String[]{"ID Estudiante", "Código"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaAlumnos = crearTabla(modeloAlumnos);
        JScrollPane scrollAlumnos = estilizarScroll(new JScrollPane(tablaAlumnos));
        scrollAlumnos.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollAlumnos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        scrollAlumnos.setPreferredSize(new Dimension(0, 160));
        panel.add(scrollAlumnos);

        panel.add(Box.createRigidArea(new Dimension(0, 18)));

        // ─ Tabla Prerrequisitos ──────────────────────────────────────────
        panel.add(crearSectionLabel("PRERREQUISITOS ACADÉMICOS"));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        modeloPrerrequisitos = new DefaultTableModel(new String[]{"ID", "Nombre del Requisito"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPrereqRef = crearTabla(modeloPrerrequisitos);
        JScrollPane scrollPrereq = estilizarScroll(new JScrollPane(tablaPrereqRef));
        scrollPrereq.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPrereq.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        scrollPrereq.setPreferredSize(new Dimension(0, 130));
        panel.add(scrollPrereq);

        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        // ─ Controles prerrequisitos ──────────────────────────────────────
        JPanel controlsPrereq = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controlsPrereq.setOpaque(false);
        controlsPrereq.setAlignmentX(Component.LEFT_ALIGNMENT);

        comboMateriasDisponibles = crearCombo();
        btnAgregarPrerrequisito  = crearBoton("+ Asignar", C_ACCENT, C_ACCENT_HOVER);
        btnRemoverPrerrequisito  = crearBoton("− Quitar",  C_DANGER, new Color(0xB91C1C));

        controlsPrereq.add(comboMateriasDisponibles);
        controlsPrereq.add(btnAgregarPrerrequisito);
        controlsPrereq.add(btnRemoverPrerrequisito);
        panel.add(controlsPrereq);

        panel.add(Box.createVerticalGlue());

        return panel;
    }

    // ─── Footer ──────────────────────────────────────────────────────────
    private JPanel crearFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(C_BG_CARD);
        footer.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, C_BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        JLabel hint = new JLabel("Los cambios se aplicarán a partir del próximo ciclo académico.");
        hint.setFont(FONT_SMALL);
        hint.setForeground(C_TEXT_LIGHT);

        btnGuardar = crearBoton("Actualizar Asignatura", C_ACCENT, C_ACCENT_HOVER);

        footer.add(hint,       BorderLayout.WEST);
        footer.add(btnGuardar, BorderLayout.EAST);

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

    private JPanel crearFormRow(String labelText, JTextField campo) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(C_TEXT_DARK);

        row.add(lbl,   BorderLayout.NORTH);
        row.add(campo, BorderLayout.CENTER);
        return row;
    }

    private JTextField crearCampoTexto(String valor) {
        JTextField tf = new JTextField(valor) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_INPUT_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                super.paintComponent(g);
                g2.dispose();
            }
        };
        tf.setFont(FONT_BODY);
        tf.setForeground(C_TEXT_DARK);
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(C_BORDER, 1, 8),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Focus highlight
        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(C_ACCENT, 2, 8),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
            public void focusLost(FocusEvent e) {
                tf.setBorder(BorderFactory.createCompoundBorder(
                    new RoundedBorder(C_BORDER, 1, 8),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            }
        });
        return tf;
    }

    private void estilizarTextArea(JTextArea ta) {
        ta.setFont(FONT_BODY);
        ta.setForeground(C_TEXT_DARK);
        ta.setBackground(C_INPUT_BG);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    private JTable crearTabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : C_TABLE_STRIPE);
                }
                return c;
            }
        };
        tabla.setFont(FONT_BODY);
        tabla.setForeground(C_TEXT_DARK);
        tabla.setRowHeight(32);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(C_BORDER);
        tabla.setSelectionBackground(new Color(0xDBEAFE));
        tabla.setSelectionForeground(C_TEXT_DARK);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);

        // Header
        JTableHeader header = tabla.getTableHeader();
        header.setFont(FONT_SECTION);
        header.setBackground(C_TABLE_HEADER);
        header.setForeground(C_TEXT_MID);
        header.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        return tabla;
    }

    private JScrollPane estilizarScroll(JScrollPane sp) {
        sp.setBorder(new LineBorder(C_BORDER, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBackground(Color.WHITE);
        return sp;
    }

    private JButton crearBoton(String texto, Color bg, Color hover) {
        JButton btn = new JButton(texto) {
            private boolean hovering = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovering = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hovering = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovering ? hover : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_LABEL);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setFocusPainted(false);
        return btn;
    }

    private JComboBox<String> crearCombo() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(FONT_BODY);
        cb.setBackground(C_INPUT_BG);
        cb.setForeground(C_TEXT_DARK);
        cb.setBorder(new RoundedBorder(C_BORDER, 1, 8));
        cb.setPreferredSize(new Dimension(220, 32));
        return cb;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  LÓGICA DE NEGOCIO (sin cambios respecto al original)
    // ══════════════════════════════════════════════════════════════════════

    private void cargarAlumnos() {
        modeloAlumnos.setRowCount(0);
        List<Estudiantes> lista =
            adminService.obtenerEstudiantesInscritosEnMateria(materia.getIdMateria());
        for (Estudiantes est : lista) {
            modeloAlumnos.addRow(
                new Object[]{est.getIdEstudiante(), est.getCodigoEstudiantil()});
        }
    }

    private void cargarPrerrequisitos() {
        modeloPrerrequisitos.setRowCount(0);
        List<Materias> lista =
            adminService.obtenerPrerrequisitosDeMateria(materia.getIdMateria());
        for (Materias m : lista) {
            modeloPrerrequisitos.addRow(new Object[]{m.getIdMateria(), m.getNombre()});
        }
    }

    private void cargarComboMaterias() {
        comboMateriasDisponibles.removeAllItems();
        List<Materias> todas = adminService.listarMaterias();
        for (Materias m : todas) {
            if (m.getIdMateria() != materia.getIdMateria()) {
                comboMateriasDisponibles.addItem(m.getIdMateria() + " - " + m.getNombre());
            }
        }
    }

    private void agregarPrerrequisitoFlujo() {
        String item = (String) comboMateriasDisponibles.getSelectedItem();
        if (item == null) return;
        int idReq = Integer.parseInt(item.split(" - ")[0]);

        boolean exito = adminService.establecerPrerrequisito(materia.getIdMateria(), idReq);
        if (exito) {
            cargarPrerrequisitos();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo asignar el prerrequisito.");
        }
    }

    /** Versión interna que usa la referencia de tabla guardada en el campo. */
    private void removerPrerrequisitoFlujoInterno() {
        int fila = tablaPrereqRef.getSelectedRow();
        if (fila == -1) return;
        int idReq = (int) modeloPrerrequisitos.getValueAt(fila, 0);
        adminService.eliminarPrerrequisito(materia.getIdMateria(), idReq);
        cargarPrerrequisitos();
    }

    /** Mantiene la firma original por compatibilidad si se llama externamente. */
    private void removerPrerrequisitoFlujo(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return;
        int idReq = (int) modeloPrerrequisitos.getValueAt(fila, 0);
        adminService.eliminarPrerrequisito(materia.getIdMateria(), idReq);
        cargarPrerrequisitos();
    }

    private void actualizarDatosMateria() {
        try {
            materia.setCodigo(txtCodigo.getText().trim());
            materia.setNombre(txtNombre.getText().trim());
            materia.setCreditos(Integer.parseInt(txtCreditos.getText().trim()));
            materia.setDescripcion(txtDescripcion.getText().trim());

            if (adminService.actualizarMateria(materia)) {
                JOptionPane.showMessageDialog(this, "Materia modificada con éxito.");
                dispose();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this, "Créditos debe ser un entero.",
                "Formato inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  CLASE INTERNA: borde redondeado personalizado
    // ══════════════════════════════════════════════════════════════════════
    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int   thickness;
        private final int   radius;

        RoundedBorder(Color color, int thickness, int radius) {
            this.color     = color;
            this.thickness = thickness;
            this.radius    = radius;
        }

        @Override public void paintBorder(Component c, Graphics g,
                                          int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Float(
                x + thickness / 2f,
                y + thickness / 2f,
                width  - thickness,
                height - thickness,
                radius, radius));
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) {
            int i = thickness + 2;
            return new Insets(i, i, i, i);
        }

        @Override public boolean isBorderOpaque() { return false; }
    }
}