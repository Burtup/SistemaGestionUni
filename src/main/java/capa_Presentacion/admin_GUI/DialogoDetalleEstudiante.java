package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Estudiantes;
import capa_Datos.entidades.Materias;
import capa_Datos.entidades.HistorialAcademico;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class DialogoDetalleEstudiante extends JDialog {

    // ── Paleta ────────────────────────────────────────────────────────────────
    private static final Color C_BG_PAGE      = new Color(245, 247, 250);
    private static final Color C_BG_SURFACE   = new Color(255, 255, 255);
    private static final Color C_BORDER       = new Color(226, 232, 240);
    private static final Color C_BLUE         = new Color(24,  95, 165);
    private static final Color C_BLUE_LIGHT   = new Color(230, 241, 251);
    private static final Color C_GREEN        = new Color(22, 101,  52);
    private static final Color C_GREEN_LIGHT  = new Color(220, 252, 231);
    private static final Color C_RED          = new Color(153,  27,  27);
    private static final Color C_RED_LIGHT    = new Color(254, 226, 226);
    private static final Color C_AMBER        = new Color(120,  80,   5);
    private static final Color C_AMBER_LIGHT  = new Color(254, 243, 199);
    private static final Color C_TEXT_PRIMARY = new Color(15,  23,  42);
    private static final Color C_TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color C_HEADER_BG    = new Color(248, 250, 252);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  15);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_VALUE   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_HEADER  = new Font("Segoe UI", Font.BOLD,  11);
    private static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  13);

    // ── Componentes (igual que antes) ─────────────────────────────────────────
    private JTextField txtCodigo, txtSemestre, txtPromedio;
    private DefaultTableModel modeloCursando, modeloHistorial;
    private AdministradorService adminService = new AdministradorService();
    private Estudiantes estudiante;

    public DialogoDetalleEstudiante(Window padre, int idEstudiante) {
        super(padre, "Ficha académica del estudiante", Dialog.ModalityType.APPLICATION_MODAL);
        this.estudiante = adminService.buscarEstudiantePorId(idEstudiante);

        setSize(780, 640);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(C_BG_PAGE);

        // ── Panel principal con padding ───────────────────────────────────────
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);
        main.setBorder(BorderFactory.createEmptyBorder(20, 24, 0, 24));

        // ── Título ────────────────────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("Ficha académica del estudiante");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRIMARY);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        // ── Tarjeta de matrícula ───────────────────────────────────────────────
        JPanel cardPerfil = crearCard();
        cardPerfil.setLayout(new BorderLayout(0, 12));
        cardPerfil.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel lblSeccionPerfil = new JLabel("Información de matrícula");
        lblSeccionPerfil.setFont(FONT_SECTION);
        lblSeccionPerfil.setForeground(C_TEXT_MUTED);

        JPanel gridPerfil = new JPanel(new GridLayout(2, 3, 16, 8));
        gridPerfil.setOpaque(false);

        txtCodigo   = crearCampo(estudiante.getCodigoEstudiantil(), true);
        txtSemestre = crearCampo(String.valueOf(estudiante.getSemestre()), true);
        txtPromedio = crearCampo(String.valueOf(estudiante.getPromedioGeneral()), false);

        gridPerfil.add(etiqueta("Código universitario"));
        gridPerfil.add(etiqueta("Semestre de ubicación"));
        gridPerfil.add(etiqueta("Promedio ponderado"));
        gridPerfil.add(txtCodigo);
        gridPerfil.add(txtSemestre);
        gridPerfil.add(txtPromedio);

        cardPerfil.add(lblSeccionPerfil, BorderLayout.NORTH);
        cardPerfil.add(gridPerfil,       BorderLayout.CENTER);

        // ── Panel de tablas ────────────────────────────────────────────────────
        JPanel panelTablas = new JPanel(new GridLayout(2, 1, 0, 12));
        panelTablas.setOpaque(false);

        // Tabla 1: Materias activas
        modeloCursando = new DefaultTableModel(new String[]{"ID Materia", "Nombre de la asignatura"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JPanel cardCursando = crearCardTabla(
            "Materias inscritas en el periodo vigente",
            modeloCursando,
            new int[]{80, 0},
            null
        );

        // Tabla 2: Historial
        modeloHistorial = new DefaultTableModel(new String[]{"ID Registro", "ID Materia", "Nota final", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JPanel cardHistorial = crearCardTabla(
            "Sábana de notas histórica (semestres anteriores)",
            modeloHistorial,
            new int[]{90, 90, 90, 100},
            3  // columna de estado con badge
        );

        panelTablas.add(cardCursando);
        panelTablas.add(cardHistorial);

        // ── Botonera ──────────────────────────────────────────────────────────
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        panelSur.setBackground(C_BG_SURFACE);
        panelSur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(FONT_LABEL);
        btnCerrar.setForeground(C_TEXT_MUTED);
        btnCerrar.setBackground(C_BG_SURFACE);
        btnCerrar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnGuardar = new JButton("Actualizar registro académico") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()  ? new Color(12, 68, 124)
                          : getModel().isRollover() ? new Color(20, 80, 140) : C_BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnGuardar.setFont(FONT_BTN);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setContentAreaFilled(false);
        btnGuardar.setBorderPainted(false);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btnGuardar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panelSur.add(btnCerrar);
        panelSur.add(btnGuardar);

        // ── Ensamblar ─────────────────────────────────────────────────────────
        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);
        norte.add(lblTitulo,  BorderLayout.NORTH);
        norte.add(cardPerfil, BorderLayout.CENTER);

        main.add(norte,       BorderLayout.NORTH);
        main.add(panelTablas, BorderLayout.CENTER);

        add(main,     BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);

        // ── Lógica original intacta ───────────────────────────────────────────
        cargarMateriasActivas();
        cargarHistorialNivelacion();

        btnCerrar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> actualizarDatosEstudiante());
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JPanel crearCard() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(C_BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    private JPanel crearCardTabla(String titulo, DefaultTableModel modelo, int[] anchos, Integer colEstado) {
        JTable tabla = new JTable(modelo) {
            private int hover = -1;
            {
                addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                        int f = rowAtPoint(e.getPoint());
                        if (f != hover) { hover = f; repaint(); }
                    }
                });
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = -1; repaint(); }
                });
            }
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(C_BLUE_LIGHT); c.setForeground(C_BLUE);
                } else if (row == hover) {
                    c.setBackground(new Color(248, 250, 252)); c.setForeground(C_TEXT_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? C_BG_SURFACE : new Color(252, 253, 254));
                    c.setForeground(col == 0 ? C_TEXT_MUTED : C_TEXT_PRIMARY);
                }
                return c;
            }
        };

        tabla.setFont(FONT_TABLE);
        tabla.setRowHeight(34);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(C_BORDER);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(C_BLUE_LIGHT);
        tabla.setSelectionForeground(C_BLUE);
        tabla.setFocusable(false);
        tabla.setBackground(C_BG_SURFACE);

        // Anchos de columna
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            if (anchos[i] > 0) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
                tabla.getColumnModel().getColumn(i).setMaxWidth(anchos[i] + 20);
            }
        }

        // Centrar primera columna
        DefaultTableCellRenderer centerR = new DefaultTableCellRenderer();
        centerR.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.getColumnModel().getColumn(0).setCellRenderer(centerR);

        // Badge de estado si aplica
        if (colEstado != null) {
            tabla.getColumnModel().getColumn(colEstado).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public Component getTableCellRendererComponent(JTable t, Object v,
                        boolean sel, boolean foc, int row, int col) {
                    String val = v == null ? "" : v.toString();
                    JLabel lbl = new JLabel(val, SwingConstants.CENTER);
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    lbl.setOpaque(true);
                    if (val.equalsIgnoreCase("Aprobado") || val.equalsIgnoreCase("Activo")) {
                        lbl.setBackground(C_GREEN_LIGHT); lbl.setForeground(C_GREEN);
                    } else if (val.equalsIgnoreCase("Reprobado") || val.equalsIgnoreCase("Inactivo")) {
                        lbl.setBackground(C_RED_LIGHT);   lbl.setForeground(C_RED);
                    } else {
                        lbl.setBackground(C_AMBER_LIGHT); lbl.setForeground(C_AMBER);
                    }
                    lbl.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
                    return lbl;
                }
            });
        }

        // Header
        JTableHeader header = tabla.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(C_HEADER_BG);
        header.setForeground(C_TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 32));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(10);

        // Card contenedora
        JPanel card = crearCard();
        card.setLayout(new BorderLayout());

        JLabel lblSeccion = new JLabel("  " + titulo);
        lblSeccion.setFont(FONT_SECTION);
        lblSeccion.setForeground(C_TEXT_MUTED);
        lblSeccion.setOpaque(true);
        lblSeccion.setBackground(C_HEADER_BG);
        lblSeccion.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        card.add(lblSeccion, BorderLayout.NORTH);
        card.add(header,     BorderLayout.CENTER);  // header encima del scroll
        card.setLayout(new BorderLayout());

        // Re-ensamblar correctamente: título → header → scroll
        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.add(header, BorderLayout.NORTH);
        inner.add(scroll, BorderLayout.CENTER);

        card.add(lblSeccion, BorderLayout.NORTH);
        card.add(inner,      BorderLayout.CENTER);

        return card;
    }

    private JTextField crearCampo(String valor, boolean editable) {
        JTextField f = new JTextField(valor);
        f.setEditable(editable);
        f.setFont(FONT_VALUE);
        f.setForeground(editable ? C_TEXT_PRIMARY : C_TEXT_MUTED);
        f.setBackground(editable ? C_BG_SURFACE : C_HEADER_BG);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return f;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_LABEL);
        l.setForeground(C_TEXT_MUTED);
        return l;
    }

    // ── Lógica original intacta ───────────────────────────────────────────────

    private void cargarMateriasActivas() {
        modeloCursando.setRowCount(0);
        List<Materias> activas = adminService.obtenerMateriasCursadasPorEstudiante(estudiante.getIdEstudiante());
        for (Materias m : activas) {
            modeloCursando.addRow(new Object[]{m.getIdMateria(), m.getNombre()});
        }
    }

    private void cargarHistorialNivelacion() {
        modeloHistorial.setRowCount(0);
        List<HistorialAcademico> totalHistorial = adminService.obtenerHistorialCompleto();
        for (HistorialAcademico ha : totalHistorial) {
            if (ha.getIdEstudiante() == estudiante.getIdEstudiante()) {
                modeloHistorial.addRow(new Object[]{
                    ha.getIdHistorial(), ha.getIdMateria(), ha.getNotaFinal(), ha.getEstado()
                });
            }
        }
    }

    private void actualizarDatosEstudiante() {
        try {
            estudiante.setCodigoEstudiantil(txtCodigo.getText().trim());
            estudiante.setSemestre(Integer.parseInt(txtSemestre.getText().trim()));
            if (adminService.actualizarEstudiante(estudiante)) {
                JOptionPane.showMessageDialog(this, "Información académica del estudiante actualizada.");
                dispose();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El semestre debe ser un valor numérico.",
                "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}