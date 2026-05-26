package capa_Presentacion.estudiante_GUI;

import capa_Logica.servicios.EstudianteService;
import capa_Datos.entidades.Matriculas;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

public class PanelMisMateriasEstudiante extends JPanel {

    // ─── Paleta coherente con el sistema ─────────────────────────────────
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
    private static final Color C_TABLE_HEADER = new Color(0xF1F5F9);
    private static final Color C_TABLE_STRIPE = new Color(0xFAFBFD);
    private static final Color C_ROW_HOVER    = new Color(0xEFF6FF);

    // Badges de estado
    private static final Color C_BADGE_ACTIVA_BG    = new Color(0xDCFCE7);
    private static final Color C_BADGE_ACTIVA_FG    = new Color(0x15803D);
    private static final Color C_BADGE_CANCELADA_BG = new Color(0xFEE2E2);
    private static final Color C_BADGE_CANCELADA_FG = new Color(0xB91C1C);
    private static final Color C_BADGE_OTRO_BG      = new Color(0xF1F5F9);
    private static final Color C_BADGE_OTRO_FG      = new Color(0x475569);

    // ─── Fuentes ──────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD,  11);
    private static final Font FONT_TABLE_H = new Font("Segoe UI", Font.BOLD,  12);

    // ─── Componentes funcionales (mismos nombres que el original) ─────────
    private JTable            tablaMaterias;
    private DefaultTableModel modeloTabla;
    private EstudianteService estudianteService = new EstudianteService();
    private int               idEstudianteActual;

    // Hover de tabla
    private int filaHover = -1;

    // ══════════════════════════════════════════════════════════════════════
    public PanelMisMateriasEstudiante(int idEstudiante) {
        this.idEstudianteActual = idEstudiante;

        setLayout(new BorderLayout(0, 0));
        setBackground(C_BG_MAIN);

        add(crearCabecera(),  BorderLayout.NORTH);
        add(crearCuerpo(),    BorderLayout.CENTER);
        add(crearFooter(),    BorderLayout.SOUTH);

        cargarMaterias();
    }

    // ══════════════════════════════════════════════════════════════════════
    //  SECCIONES DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout());
        cab.setBackground(C_SIDEBAR);
        cab.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel izq = new JPanel();
        izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
        izq.setOpaque(false);

        JLabel lblTitulo = new JLabel("📖  Mis Materias Matriculadas");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Consulta y gestión de tu carga académica actual");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(new Color(0x93C5FD));

        izq.add(lblTitulo);
        izq.add(Box.createRigidArea(new Dimension(0, 4)));
        izq.add(lblSub);

        cab.add(izq, BorderLayout.WEST);
        return cab;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 0));
        cuerpo.setBackground(C_BG_MAIN);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 28, 0, 28));

        cuerpo.add(crearPanelTabla(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearPanelTabla() {
        // Tarjeta con sombra
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fill(new RoundRectangle2D.Float(3, 3, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.setColor(C_BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4, getHeight() - 4, 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 4));

        // Modelo de tabla — mismas columnas del original
        String[] columnas = {"ID Matrícula", "ID Materia", "Estado", "Fecha de Matrícula"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaMaterias = new JTable(modeloTabla) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);

                // Columna "Estado" → badge personalizado
                if (col == 2 && c instanceof JLabel) {
                    String estado = (String) modeloTabla.getValueAt(row, col);
                    JLabel lbl = (JLabel) c;
                    lbl.setOpaque(true);
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    if ("ACTIVA".equalsIgnoreCase(estado)) {
                        lbl.setBackground(C_BADGE_ACTIVA_BG);
                        lbl.setForeground(C_BADGE_ACTIVA_FG);
                    } else if ("CANCELADA".equalsIgnoreCase(estado)) {
                        lbl.setBackground(C_BADGE_CANCELADA_BG);
                        lbl.setForeground(C_BADGE_CANCELADA_FG);
                    } else {
                        lbl.setBackground(C_BADGE_OTRO_BG);
                        lbl.setForeground(C_BADGE_OTRO_FG);
                    }
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    return lbl;
                }

                if (!isRowSelected(row)) {
                    c.setBackground(row == filaHover ? C_ROW_HOVER
                                  : row % 2 == 0    ? C_BG_CARD
                                                    : C_TABLE_STRIPE);
                    c.setForeground(C_TEXT_DARK);
                } else {
                    c.setBackground(new Color(0xDBEAFE));
                    c.setForeground(C_TEXT_DARK);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                }
                return c;
            }
        };

        tablaMaterias.setFont(FONT_BODY);
        tablaMaterias.setRowHeight(38);
        tablaMaterias.setShowVerticalLines(false);
        tablaMaterias.setGridColor(C_BORDER);
        tablaMaterias.setIntercellSpacing(new Dimension(0, 0));
        tablaMaterias.setFillsViewportHeight(true);
        tablaMaterias.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tablaMaterias.setSelectionBackground(new Color(0xDBEAFE));
        tablaMaterias.setSelectionForeground(C_TEXT_DARK);

        // Header
        JTableHeader header = tablaMaterias.getTableHeader();
        header.setFont(FONT_TABLE_H);
        header.setBackground(C_TABLE_HEADER);
        header.setForeground(C_TEXT_MID);
        header.setBorder(new MatteBorder(0, 0, 2, 0, C_BORDER));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        // Anchos de columna
        tablaMaterias.getColumnModel().getColumn(0).setPreferredWidth(100);
        tablaMaterias.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaMaterias.getColumnModel().getColumn(2).setPreferredWidth(110);
        tablaMaterias.getColumnModel().getColumn(3).setPreferredWidth(160);

        // Hover
        tablaMaterias.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int f = tablaMaterias.rowAtPoint(e.getPoint());
                if (f != filaHover) { filaHover = f; tablaMaterias.repaint(); }
            }
        });
        tablaMaterias.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { filaHover = -1; tablaMaterias.repaint(); }
        });

        JScrollPane scroll = new JScrollPane(tablaMaterias);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_CARD);
        scroll.setBackground(C_BG_CARD);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll,  BorderLayout.CENTER);
        return card;
    }

    private JPanel crearFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(C_BG_MAIN);
        footer.setBorder(BorderFactory.createEmptyBorder(14, 28, 20, 28));

        JLabel hint = new JLabel("Solo se pueden cancelar materias con estado ACTIVA · doble clic para seleccionar");
        hint.setFont(FONT_SMALL);
        hint.setForeground(C_TEXT_LIGHT);

        JButton btnCancelar = crearBoton("✕  Cancelar Materia", C_DANGER, C_DANGER_HOVER);
        btnCancelar.addActionListener(e -> procesarCancelacion());

        footer.add(hint,        BorderLayout.WEST);
        footer.add(btnCancelar, BorderLayout.EAST);
        return footer;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HELPERS DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JButton crearBoton(String texto, Color bg, Color hover) {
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
                g2.setColor(hov ? hover : bg);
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
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        return btn;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  LÓGICA DE NEGOCIO — sin cambios respecto al original
    // ══════════════════════════════════════════════════════════════════════

    private void cargarMaterias() {
        modeloTabla.setRowCount(0);
        List<Matriculas> misMatriculas =
            estudianteService.verMisMateriasMatriculadas(idEstudianteActual);

        for (Matriculas m : misMatriculas) {
            modeloTabla.addRow(new Object[]{
                m.getIdMatricula(),
                m.getIdMateria(),
                m.getEstado(),
                m.getFechaMatricula()
            });
        }
    }

    private void procesarCancelacion() {
        int fila = tablaMaterias.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                "Seleccione una materia de la tabla para cancelar.",
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int    idMatricula = (int)    modeloTabla.getValueAt(fila, 0);
        String estado      = (String) modeloTabla.getValueAt(fila, 2);

        if (!"ACTIVA".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,
                "Solo se pueden cancelar materias en estado ACTIVA.",
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de cancelar esta materia?",
            "Confirmar Cancelación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = estudianteService.cancelarMateria(idMatricula);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Materia cancelada exitosamente.");
                cargarMaterias();
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudo cancelar la materia.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}