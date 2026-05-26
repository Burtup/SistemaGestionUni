package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Materias;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class PanelMaterias extends JPanel {

    // ── Paleta ────────────────────────────────────────────────────────────────
    private static final Color C_BG_PAGE      = new Color(245, 247, 250);
    private static final Color C_BG_SURFACE   = new Color(255, 255, 255);
    private static final Color C_BORDER       = new Color(226, 232, 240);
    private static final Color C_BLUE         = new Color(24,  95, 165);
    private static final Color C_BLUE_LIGHT   = new Color(230, 241, 251);
    private static final Color C_AMBER        = new Color(120,  80,   5);
    private static final Color C_AMBER_LIGHT  = new Color(254, 243, 199);
    private static final Color C_TEXT_PRIMARY = new Color(15,  23,  42);
    private static final Color C_TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color C_ROW_ALT      = new Color(252, 253, 254);
    private static final Color C_ROW_HOVER    = new Color(248, 250, 252);
    private static final Color C_HEADER_BG    = new Color(248, 250, 252);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  17);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_HINT   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  13);

    // ── Componentes (igual que antes) ─────────────────────────────────────────
    private JTable tablaMaterias;
    private DefaultTableModel modeloTablaMaterias;
    private JTextField txtBuscar;
    private JButton btnDefinirMalla;
    private AdministradorService adminService = new AdministradorService();

    private static final String PLACEHOLDER = "Buscar por código o nombre de materia...";

    public PanelMaterias() {
        setLayout(new BorderLayout());
        setBackground(C_BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ── Encabezado ────────────────────────────────────────────────────────
        JPanel panelTop = new JPanel(new BorderLayout(0, 14));
        panelTop.setOpaque(false);
        panelTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        // Fila título + botón
        JPanel filaHeader = new JPanel(new BorderLayout());
        filaHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Catálogo de materias del sistema");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRIMARY);

        btnDefinirMalla = new JButton("📋  Definir malla curricular") {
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
        btnDefinirMalla.setFont(FONT_BTN);
        btnDefinirMalla.setForeground(Color.WHITE);
        btnDefinirMalla.setContentAreaFilled(false);
        btnDefinirMalla.setBorderPainted(false);
        btnDefinirMalla.setFocusPainted(false);
        btnDefinirMalla.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDefinirMalla.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        filaHeader.add(lblTitulo,      BorderLayout.WEST);
        filaHeader.add(btnDefinirMalla, BorderLayout.EAST);
        panelTop.add(filaHeader, BorderLayout.NORTH);

        // ── Barra de búsqueda ─────────────────────────────────────────────────
        JPanel searchBox = new JPanel(new BorderLayout(8, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(C_BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 10, 10));
                g2.dispose();
            }
        };
        searchBox.setOpaque(false);
        searchBox.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        searchBox.setPreferredSize(new Dimension(420, 38));
        searchBox.setMaximumSize(new Dimension(420, 38));

        JLabel iconoBusqueda = new JLabel("🔍");
        iconoBusqueda.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

        txtBuscar = new JTextField();
        txtBuscar.setBorder(BorderFactory.createEmptyBorder());
        txtBuscar.setFont(FONT_LABEL);
        txtBuscar.setForeground(C_TEXT_MUTED);
        txtBuscar.setOpaque(false);
        txtBuscar.setText(PLACEHOLDER);

        txtBuscar.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (txtBuscar.getText().equals(PLACEHOLDER)) {
                    txtBuscar.setText("");
                    txtBuscar.setForeground(C_TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (txtBuscar.getText().trim().isEmpty()) {
                    txtBuscar.setText(PLACEHOLDER);
                    txtBuscar.setForeground(C_TEXT_MUTED);
                }
            }
        });

        searchBox.add(iconoBusqueda, BorderLayout.WEST);
        searchBox.add(txtBuscar,     BorderLayout.CENTER);

        JPanel wrapSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapSearch.setOpaque(false);
        wrapSearch.add(searchBox);

        JPanel panelBusqueda = new JPanel(new BorderLayout());
        panelBusqueda.setOpaque(false);
        panelBusqueda.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        panelBusqueda.add(wrapSearch, BorderLayout.WEST);

        panelTop.add(panelBusqueda, BorderLayout.SOUTH);

        // ── Tabla ─────────────────────────────────────────────────────────────
        // NOTA: columna ID en posición 0, necesaria para el doble clic (igual que antes)
        String[] columnas = {"ID", "Código", "Nombre de la materia", "Créditos", "Descripción"};
        modeloTablaMaterias = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaMaterias = new JTable(modeloTablaMaterias) {
            private int filaHover = -1;
            {
                addMouseMotionListener(new MouseMotionAdapter() {
                    @Override public void mouseMoved(MouseEvent e) {
                        int f = rowAtPoint(e.getPoint());
                        if (f != filaHover) { filaHover = f; repaint(); }
                    }
                });
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseExited(MouseEvent e) { filaHover = -1; repaint(); }
                });
            }
            @Override public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(C_BLUE_LIGHT);
                    c.setForeground(C_BLUE);
                } else if (row == filaHover) {
                    c.setBackground(C_ROW_HOVER);
                    c.setForeground(C_TEXT_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? C_BG_SURFACE : C_ROW_ALT);
                    c.setForeground(col == 0 ? C_TEXT_MUTED : C_TEXT_PRIMARY);
                }
                return c;
            }
        };

        // Renderer especial para columna "Créditos" — badge ámbar
        tablaMaterias.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setOpaque(true);
                lbl.setBackground(sel ? C_BLUE_LIGHT : C_AMBER_LIGHT);
                lbl.setForeground(sel ? C_BLUE : C_AMBER);
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return lbl;
            }
        });

        tablaMaterias.setFont(FONT_TABLE);
        tablaMaterias.setRowHeight(38);
        tablaMaterias.setShowVerticalLines(false);
        tablaMaterias.setShowHorizontalLines(true);
        tablaMaterias.setGridColor(C_BORDER);
        tablaMaterias.setIntercellSpacing(new Dimension(0, 0));
        tablaMaterias.setSelectionBackground(C_BLUE_LIGHT);
        tablaMaterias.setSelectionForeground(C_BLUE);
        tablaMaterias.setFocusable(false);
        tablaMaterias.setBackground(C_BG_SURFACE);

        // Anchos de columna
        tablaMaterias.getColumnModel().getColumn(0).setMaxWidth(60);
        tablaMaterias.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaMaterias.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablaMaterias.getColumnModel().getColumn(1).setMaxWidth(130);
        tablaMaterias.getColumnModel().getColumn(2).setPreferredWidth(220);
        tablaMaterias.getColumnModel().getColumn(3).setMaxWidth(90);
        tablaMaterias.getColumnModel().getColumn(3).setPreferredWidth(80);
        tablaMaterias.getColumnModel().getColumn(4).setPreferredWidth(300);

        // ID centrado
        DefaultTableCellRenderer centerR = new DefaultTableCellRenderer();
        centerR.setHorizontalAlignment(SwingConstants.CENTER);
        tablaMaterias.getColumnModel().getColumn(0).setCellRenderer(centerR);

        // Header
        JTableHeader header = tablaMaterias.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(C_HEADER_BG);
        header.setForeground(C_TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        // Scroll
        JScrollPane scroll = new JScrollPane(tablaMaterias);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        // Card redondeada
        JPanel card = new JPanel(new BorderLayout()) {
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

        JLabel lblHint = new JLabel("  💡 Doble clic en una materia para ver su detalle y editar");
        lblHint.setFont(FONT_HINT);
        lblHint.setForeground(C_TEXT_MUTED);
        lblHint.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblHint.setOpaque(true);
        lblHint.setBackground(C_HEADER_BG);

        JPanel cardFooter = new JPanel(new BorderLayout());
        cardFooter.setOpaque(false);
        cardFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        cardFooter.add(lblHint, BorderLayout.WEST);

        card.add(header,     BorderLayout.NORTH);
        card.add(scroll,     BorderLayout.CENTER);
        card.add(cardFooter, BorderLayout.SOUTH);

        // ── Ensamblar ─────────────────────────────────────────────────────────
        add(panelTop, BorderLayout.NORTH);
        add(card,     BorderLayout.CENTER);

        // ── Eventos (sin cambios) ─────────────────────────────────────────────
        configurarBuscadorDinamico();
        configurarDobleClicTabla();
        cargarTablaPrincipal();
    }

    // ── Lógica original intacta ───────────────────────────────────────────────

    private void cargarTablaPrincipal() {
        modeloTablaMaterias.setRowCount(0);
        List<Materias> listaMaterias = adminService.listarMaterias();
        if (listaMaterias != null) {
            for (Materias mat : listaMaterias) {
                modeloTablaMaterias.addRow(new Object[]{
                    mat.getIdMateria(),
                    mat.getCodigo(),
                    mat.getNombre(),
                    mat.getCreditos(),
                    mat.getDescripcion() != null ? mat.getDescripcion() : "Sin descripción"
                });
            }
        }
    }

    private void configurarBuscadorDinamico() {
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent evt) {
                String texto = txtBuscar.getText();
                if (texto.equals(PLACEHOLDER)) return;
                List<Materias> materiasFiltradas = adminService.buscarMateriasPorFiltro(texto);
                modeloTablaMaterias.setRowCount(0);
                for (Materias m : materiasFiltradas) {
                    modeloTablaMaterias.addRow(new Object[]{
                        m.getIdMateria(),
                        m.getCodigo(),
                        m.getNombre(),
                        m.getCreditos(),
                        m.getDescripcion() != null ? m.getDescripcion() : "Sin descripción"
                    });
                }
            }
        });
    }

    private void configurarDobleClicTabla() {
        tablaMaterias.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaMaterias.getSelectedRow();
                    if (fila != -1) {
                        int idMateria = (int) tablaMaterias.getValueAt(fila, 0);
                        Window ancestro = SwingUtilities.getWindowAncestor(PanelMaterias.this);
                        DialogoDetalleMateria dialogo = new DialogoDetalleMateria(ancestro, idMateria);
                        dialogo.setVisible(true);
                        cargarTablaPrincipal(); // Refrescar al cerrar
                    }
                }
            }
        });
    }
}