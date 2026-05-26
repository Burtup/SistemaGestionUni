package capa_Presentacion.estudiante_GUI;

import capa_Logica.servicios.EstudianteService;
import capa_Datos.entidades.Notas;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

public class PanelNotasEstudiante extends JPanel {

    // ─── Paleta coherente con el sistema ─────────────────────────────────
    private static final Color C_BG_MAIN      = new Color(0xF0F4F8);
    private static final Color C_BG_CARD      = Color.WHITE;
    private static final Color C_SIDEBAR      = new Color(0x1E3A5F);
    private static final Color C_TEXT_DARK    = new Color(0x0F172A);
    private static final Color C_TEXT_MID     = new Color(0x475569);
    private static final Color C_TEXT_LIGHT   = new Color(0x94A3B8);
    private static final Color C_BORDER       = new Color(0xE2E8F0);
    private static final Color C_TABLE_HEADER = new Color(0xF1F5F9);
    private static final Color C_TABLE_STRIPE = new Color(0xFAFBFD);
    private static final Color C_ROW_HOVER    = new Color(0xEFF6FF);

    // Badges de nota por rango
    private static final Color C_BADGE_ALTA_BG  = new Color(0xDCFCE7);
    private static final Color C_BADGE_ALTA_FG  = new Color(0x15803D);
    private static final Color C_BADGE_MED_BG   = new Color(0xFEF9C3);
    private static final Color C_BADGE_MED_FG   = new Color(0x92400E);
    private static final Color C_BADGE_BAJA_BG  = new Color(0xFEE2E2);
    private static final Color C_BADGE_BAJA_FG  = new Color(0xB91C1C);

    // ─── Fuentes ──────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_TABLE_H = new Font("Segoe UI", Font.BOLD,  12);

    // ─── Componentes funcionales (mismos nombres que el original) ─────────
    private JTable            tablaNotas;
    private DefaultTableModel modeloTabla;
    private EstudianteService estudianteService = new EstudianteService();
    private int               idEstudianteActual;

    private int filaHover = -1;

    // ══════════════════════════════════════════════════════════════════════
    public PanelNotasEstudiante(int idEstudiante) {
        this.idEstudianteActual = idEstudiante;

        setLayout(new BorderLayout(0, 0));
        setBackground(C_BG_MAIN);

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearCuerpo(),   BorderLayout.CENTER);
        add(crearFooter(),   BorderLayout.SOUTH);

        cargarNotas();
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

        JLabel lblTitulo = new JLabel("📊  Mis Calificaciones Parciales");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Registro de notas por evaluación académica");
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(new Color(0x93C5FD));

        izq.add(lblTitulo);
        izq.add(Box.createRigidArea(new Dimension(0, 4)));
        izq.add(lblSub);

        cab.add(izq, BorderLayout.WEST);

        // Chips de leyenda de colores
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        leyenda.setOpaque(false);
        leyenda.add(crearChipLeyenda("≥ 3.5  Aprobado",  C_BADGE_ALTA_BG, C_BADGE_ALTA_FG));
        leyenda.add(crearChipLeyenda("≥ 3.0  Regular",   C_BADGE_MED_BG,  C_BADGE_MED_FG));
        leyenda.add(crearChipLeyenda("< 3.0  Reprobado", C_BADGE_BAJA_BG, C_BADGE_BAJA_FG));
        cab.add(leyenda, BorderLayout.EAST);

        return cab;
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new BorderLayout());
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

        // Modelo — mismas columnas del original
        String[] columnas = {"ID Nota", "ID Evaluación", "Calificación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaNotas = new JTable(modeloTabla) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);

                // Columna "Calificación" (col 2) → badge por rango numérico
                if (col == 2 && c instanceof JLabel) {
                    JLabel lbl = (JLabel) c;
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    lbl.setOpaque(true);
                    try {
                        double nota = Double.parseDouble(
                            modeloTabla.getValueAt(row, col).toString());
                        if (nota >= 3.5) {
                            lbl.setBackground(C_BADGE_ALTA_BG);
                            lbl.setForeground(C_BADGE_ALTA_FG);
                        } else if (nota >= 3.0) {
                            lbl.setBackground(C_BADGE_MED_BG);
                            lbl.setForeground(C_BADGE_MED_FG);
                        } else {
                            lbl.setBackground(C_BADGE_BAJA_BG);
                            lbl.setForeground(C_BADGE_BAJA_FG);
                        }
                    } catch (NumberFormatException ex) {
                        lbl.setBackground(new Color(0xF1F5F9));
                        lbl.setForeground(C_TEXT_MID);
                    }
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

        tablaNotas.setFont(FONT_BODY);
        tablaNotas.setRowHeight(38);
        tablaNotas.setShowVerticalLines(false);
        tablaNotas.setGridColor(C_BORDER);
        tablaNotas.setIntercellSpacing(new Dimension(0, 0));
        tablaNotas.setFillsViewportHeight(true);
        tablaNotas.setSelectionBackground(new Color(0xDBEAFE));
        tablaNotas.setSelectionForeground(C_TEXT_DARK);

        // Header
        JTableHeader header = tablaNotas.getTableHeader();
        header.setFont(FONT_TABLE_H);
        header.setBackground(C_TABLE_HEADER);
        header.setForeground(C_TEXT_MID);
        header.setBorder(new MatteBorder(0, 0, 2, 0, C_BORDER));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        // Anchos
        tablaNotas.getColumnModel().getColumn(0).setPreferredWidth(100);
        tablaNotas.getColumnModel().getColumn(1).setPreferredWidth(140);
        tablaNotas.getColumnModel().getColumn(2).setPreferredWidth(130);

        // Hover
        tablaNotas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int f = tablaNotas.rowAtPoint(e.getPoint());
                if (f != filaHover) { filaHover = f; tablaNotas.repaint(); }
            }
        });
        tablaNotas.addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { filaHover = -1; tablaNotas.repaint(); }
        });

        JScrollPane scroll = new JScrollPane(tablaNotas);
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

        JLabel hint = new JLabel("Las calificaciones son de carácter informativo · contacta a tu docente para aclaraciones");
        hint.setFont(FONT_SMALL);
        hint.setForeground(C_TEXT_LIGHT);

        footer.add(hint, BorderLayout.WEST);
        return footer;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HELPERS DE UI
    // ══════════════════════════════════════════════════════════════════════

    private JLabel crearChipLeyenda(String texto, Color bg, Color fg) {
        JLabel chip = new JLabel(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setFont(new Font("Segoe UI", Font.BOLD, 10));
        chip.setForeground(fg);
        chip.setOpaque(false);
        chip.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return chip;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  LÓGICA DE NEGOCIO — sin cambios respecto al original
    // ══════════════════════════════════════════════════════════════════════

    private void cargarNotas() {
        modeloTabla.setRowCount(0);
        List<Notas> misNotas = estudianteService.verMisNotasParciales(idEstudianteActual);

        for (Notas n : misNotas) {
            modeloTabla.addRow(new Object[]{
                n.getIdNota(),
                n.getIdEvaluacion(),
                n.getNota()
            });
        }
    }
}