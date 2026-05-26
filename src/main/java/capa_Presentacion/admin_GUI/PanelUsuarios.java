package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Usuarios;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class PanelUsuarios extends JPanel {

    // ── Paleta ────────────────────────────────────────────────────────────────
    private static final Color C_BG_PAGE      = new Color(245, 247, 250);
    private static final Color C_BG_SURFACE   = new Color(255, 255, 255);
    private static final Color C_BORDER       = new Color(226, 232, 240);
    private static final Color C_BLUE         = new Color(24,  95, 165);
    private static final Color C_BLUE_LIGHT   = new Color(230, 241, 251);
    private static final Color C_TEXT_PRIMARY = new Color(15,  23,  42);
    private static final Color C_TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color C_ROW_HOVER    = new Color(248, 250, 252);
    private static final Color C_HEADER_BG    = new Color(248, 250, 252);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  17);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_HINT   = new Font("Segoe UI", Font.PLAIN, 12);

    // ── Componentes (igual que antes) ─────────────────────────────────────────
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTablaUsuarios;
    private JTextField txtBuscar;
    private AdministradorService adminService = new AdministradorService();

    public PanelUsuarios() {
        setLayout(new BorderLayout());
        setBackground(C_BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // ── Encabezado ────────────────────────────────────────────────────────
        JPanel panelTop = new JPanel(new BorderLayout(0, 16));
        panelTop.setOpaque(false);
        panelTop.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel lblTitulo = new JLabel("Gestión de usuarios");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRIMARY);
        panelTop.add(lblTitulo, BorderLayout.NORTH);

        // ── Barra de búsqueda ─────────────────────────────────────────────────
        JPanel panelBusqueda = new JPanel(new BorderLayout());
        panelBusqueda.setOpaque(false);
        panelBusqueda.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel searchBox = new JPanel(new BorderLayout(8, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(C_BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 10, 10));
                g2.dispose();
            }
        };
        searchBox.setOpaque(false);
        searchBox.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        searchBox.setMaximumSize(new Dimension(420, 38));
        searchBox.setPreferredSize(new Dimension(420, 38));

        JLabel iconoBusqueda = new JLabel("🔍");
        iconoBusqueda.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

        txtBuscar = new JTextField();
        txtBuscar.setBorder(BorderFactory.createEmptyBorder());
        txtBuscar.setFont(FONT_LABEL);
        txtBuscar.setForeground(C_TEXT_PRIMARY);
        txtBuscar.setBackground(C_BG_SURFACE);
        txtBuscar.setOpaque(false);

        // Placeholder
        txtBuscar.setText("Buscar por nombre, apellido o correo...");
        txtBuscar.setForeground(C_TEXT_MUTED);
        txtBuscar.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (txtBuscar.getText().startsWith("Buscar")) {
                    txtBuscar.setText("");
                    txtBuscar.setForeground(C_TEXT_PRIMARY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (txtBuscar.getText().isBlank()) {
                    txtBuscar.setText("Buscar por nombre, apellido o correo...");
                    txtBuscar.setForeground(C_TEXT_MUTED);
                }
            }
        });

        searchBox.add(iconoBusqueda, BorderLayout.WEST);
        searchBox.add(txtBuscar,     BorderLayout.CENTER);

        JPanel wrapSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapSearch.setOpaque(false);
        wrapSearch.add(searchBox);

        panelBusqueda.add(wrapSearch, BorderLayout.WEST);
        panelTop.add(panelBusqueda, BorderLayout.SOUTH);

        // ── Tabla ─────────────────────────────────────────────────────────────
        String[] columnas = {"ID", "Nombre", "Apellido", "Correo"};
        modeloTablaUsuarios = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaUsuarios = new JTable(modeloTablaUsuarios) {
            private int filaHover = -1;
            {
                addMouseMotionListener(new MouseMotionAdapter() {
                    @Override public void mouseMoved(MouseEvent e) {
                        int fila = rowAtPoint(e.getPoint());
                        if (fila != filaHover) { filaHover = fila; repaint(); }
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
                    c.setBackground(row % 2 == 0 ? C_BG_SURFACE : new Color(252, 253, 254));
                    c.setForeground(col == 0 ? C_TEXT_MUTED : C_TEXT_PRIMARY);
                }
                return c;
            }
        };

        tablaUsuarios.setFont(FONT_TABLE);
        tablaUsuarios.setRowHeight(38);
        tablaUsuarios.setShowVerticalLines(false);
        tablaUsuarios.setShowHorizontalLines(true);
        tablaUsuarios.setGridColor(C_BORDER);
        tablaUsuarios.setIntercellSpacing(new Dimension(0, 1));
        tablaUsuarios.setSelectionBackground(C_BLUE_LIGHT);
        tablaUsuarios.setSelectionForeground(C_BLUE);
        tablaUsuarios.setFocusable(false);
        tablaUsuarios.setBackground(C_BG_SURFACE);

        // Anchos de columna
        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(55);
        tablaUsuarios.getColumnModel().getColumn(0).setMaxWidth(70);
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(180);
        tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(260);

        // Alineación centrada en ID
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tablaUsuarios.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        // Header estilizado
        JTableHeader header = tablaUsuarios.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(C_HEADER_BG);
        header.setForeground(C_TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        // Scroll + tarjeta contenedora
        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_SURFACE);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C_BG_SURFACE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setColor(C_BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);

        // Hint doble clic
        JLabel lblHint = new JLabel("  💡 Doble clic en una fila para ver el detalle del usuario");
        lblHint.setFont(FONT_HINT);
        lblHint.setForeground(C_TEXT_MUTED);
        lblHint.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblHint.setOpaque(true);
        lblHint.setBackground(C_HEADER_BG);

        JPanel cardFooter = new JPanel(new BorderLayout());
        cardFooter.setOpaque(false);
        cardFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));
        cardFooter.add(lblHint, BorderLayout.WEST);

        card.add(header,      BorderLayout.NORTH);
        card.add(scroll,      BorderLayout.CENTER);
        card.add(cardFooter,  BorderLayout.SOUTH);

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
        modeloTablaUsuarios.setRowCount(0);
        List<Usuarios> lista = adminService.listarTodosLosUsuarios();
        for (Usuarios u : lista) {
            modeloTablaUsuarios.addRow(new Object[]{
                u.getIdUsuario(), u.getNombre(), u.getApellido(), u.getCorreo()
            });
        }
    }

    private void configurarBuscadorDinamico() {
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent evt) {
                String texto = txtBuscar.getText();
                if (texto.startsWith("Buscar")) return; // Es el placeholder
                String filtro = texto.toLowerCase().trim();
                List<Usuarios> todos = adminService.listarTodosLosUsuarios();
                modeloTablaUsuarios.setRowCount(0);
                for (Usuarios u : todos) {
                    if (u.getNombre().toLowerCase().contains(filtro)  ||
                        u.getApellido().toLowerCase().contains(filtro)||
                        u.getCorreo().toLowerCase().contains(filtro)) {
                        modeloTablaUsuarios.addRow(new Object[]{
                            u.getIdUsuario(), u.getNombre(), u.getApellido(), u.getCorreo()
                        });
                    }
                }
            }
        });
    }

    private void configurarDobleClicTabla() {
        tablaUsuarios.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaUsuarios.getSelectedRow();
                    if (fila != -1) {
                        int idUsuario = (int) tablaUsuarios.getValueAt(fila, 0);
                        Window ancestro = SwingUtilities.getWindowAncestor(PanelUsuarios.this);
                        DialogoDetalleUsuario dialogo = new DialogoDetalleUsuario(ancestro, idUsuario);
                        dialogo.setVisible(true);
                        cargarTablaPrincipal(); // Refrescar cambios
                    }
                }
            }
        });
    }
}