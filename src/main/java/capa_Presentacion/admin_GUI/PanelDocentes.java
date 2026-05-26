package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

public class PanelDocentes extends JPanel {

    // ── Paleta ────────────────────────────────────────────────────────────────
    private static final Color C_BG_PAGE      = new Color(245, 247, 250);
    private static final Color C_BG_SURFACE   = new Color(255, 255, 255);
    private static final Color C_BORDER       = new Color(226, 232, 240);
    private static final Color C_BLUE         = new Color(24,  95, 165);
    private static final Color C_BLUE_LIGHT   = new Color(230, 241, 251);
    private static final Color C_GREEN        = new Color(22, 101, 52);
    private static final Color C_GREEN_LIGHT  = new Color(220, 252, 231);
    private static final Color C_RED          = new Color(153,  27,  27);
    private static final Color C_RED_LIGHT    = new Color(254, 226, 226);
    private static final Color C_TEXT_PRIMARY = new Color(15,  23,  42);
    private static final Color C_TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color C_ROW_ALT      = new Color(252, 253, 254);
    private static final Color C_ROW_HOVER    = new Color(248, 250, 252);
    private static final Color C_HEADER_BG    = new Color(248, 250, 252);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  17);
    private static final Font FONT_LABEL   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER  = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_HINT    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_CHIP    = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  13);

    // ── Componentes (igual que antes) ─────────────────────────────────────────
    private JTable tablaDocentes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadirProfesor;
    private TableRowSorter<DefaultTableModel> clasificadorTabla;

    private final AdministradorService adminService = new AdministradorService();
    private static final String PLACEHOLDER = "Buscar por nombre, código o especialidad...";

    public PanelDocentes() {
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

        JLabel lblTitulo = new JLabel("Plantilla docente y asignaciones académicas");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(C_TEXT_PRIMARY);

        btnAñadirProfesor = new JButton("+ Registrar nuevo profesor") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(12, 68, 124)
                          : getModel().isRollover() ? new Color(20, 80, 140) : C_BLUE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnAñadirProfesor.setFont(FONT_BTN);
        btnAñadirProfesor.setForeground(Color.WHITE);
        btnAñadirProfesor.setBackground(C_BLUE);
        btnAñadirProfesor.setContentAreaFilled(false);
        btnAñadirProfesor.setBorderPainted(false);
        btnAñadirProfesor.setFocusPainted(false);
        btnAñadirProfesor.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAñadirProfesor.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnAñadirProfesor.addActionListener(e -> abrirDialogoAgregarProfesor());

        filaHeader.add(lblTitulo,         BorderLayout.WEST);
        filaHeader.add(btnAñadirProfesor, BorderLayout.EAST);
        panelTop.add(filaHeader, BorderLayout.NORTH);

        // ── Búsqueda ──────────────────────────────────────────────────────────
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
                    clasificadorTabla.setRowFilter(null);
                }
            }
        });

        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String texto = txtBuscar.getText();
                if (texto.equals(PLACEHOLDER) || texto.trim().isEmpty()) {
                    clasificadorTabla.setRowFilter(null);
                } else {
                    clasificadorTabla.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });

        searchBox.add(iconoBusqueda, BorderLayout.WEST);
        searchBox.add(txtBuscar,     BorderLayout.CENTER);

        // ── Chips de filtro ───────────────────────────────────────────────────
        JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaFiltros.setOpaque(false);
        filaFiltros.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JButton[] chips = {
            crearChip("Ver todos"),
            crearChip("Estado activo"),
            crearChip("Estado inactivo")
        };
        chips[0].setBackground(C_BLUE_LIGHT);
        chips[0].setForeground(C_BLUE);

        chips[0].addActionListener(e -> { clasificadorTabla.setRowFilter(null);                                   activarChip(chips, chips[0]); });
        chips[1].addActionListener(e -> { clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Activo$",   5)); activarChip(chips, chips[1]); });
        chips[2].addActionListener(e -> { clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Inactivo$", 5)); activarChip(chips, chips[2]); });

        for (JButton chip : chips) filaFiltros.add(chip);

        JPanel wrapSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapSearch.setOpaque(false);
        wrapSearch.add(searchBox);

        JPanel panelFiltros = new JPanel(new BorderLayout());
        panelFiltros.setOpaque(false);
        panelFiltros.add(wrapSearch,  BorderLayout.NORTH);
        panelFiltros.add(filaFiltros, BorderLayout.SOUTH);

        panelTop.add(panelFiltros, BorderLayout.SOUTH);

        // ── Tabla ─────────────────────────────────────────────────────────────
        String[] columnas = {"ID Docente", "Código", "Nombre del profesor", "Especialidad", "Título académico", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaDocentes = new JTable(modeloTabla) {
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
                    c.setForeground(col <= 1 ? C_TEXT_MUTED : C_TEXT_PRIMARY);
                }
                return c;
            }
        };

        // Renderer especial para columna "Estado" con badge de color
        tablaDocentes.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(v == null ? "" : v.toString(), SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setOpaque(true);
                boolean activo = "Activo".equals(v);
                lbl.setBackground(activo ? C_GREEN_LIGHT : C_RED_LIGHT);
                lbl.setForeground(activo ? C_GREEN : C_RED);
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return lbl;
            }
        });

        tablaDocentes.setFont(FONT_TABLE);
        tablaDocentes.setRowHeight(38);
        tablaDocentes.setShowVerticalLines(false);
        tablaDocentes.setShowHorizontalLines(true);
        tablaDocentes.setGridColor(C_BORDER);
        tablaDocentes.setIntercellSpacing(new Dimension(0, 1));
        tablaDocentes.setSelectionBackground(C_BLUE_LIGHT);
        tablaDocentes.setSelectionForeground(C_BLUE);
        tablaDocentes.setFocusable(false);
        tablaDocentes.setBackground(C_BG_SURFACE);

        // Anchos
        tablaDocentes.getColumnModel().getColumn(0).setMaxWidth(90);
        tablaDocentes.getColumnModel().getColumn(0).setPreferredWidth(80);
        tablaDocentes.getColumnModel().getColumn(1).setPreferredWidth(110);
        tablaDocentes.getColumnModel().getColumn(2).setPreferredWidth(200);
        tablaDocentes.getColumnModel().getColumn(3).setPreferredWidth(160);
        tablaDocentes.getColumnModel().getColumn(4).setPreferredWidth(160);
        tablaDocentes.getColumnModel().getColumn(5).setMaxWidth(100);
        tablaDocentes.getColumnModel().getColumn(5).setPreferredWidth(90);

        DefaultTableCellRenderer centerR = new DefaultTableCellRenderer();
        centerR.setHorizontalAlignment(SwingConstants.CENTER);
        tablaDocentes.getColumnModel().getColumn(0).setCellRenderer(centerR);

        clasificadorTabla = new TableRowSorter<>(modeloTabla);
        tablaDocentes.setRowSorter(clasificadorTabla);

        // Header
        JTableHeader header = tablaDocentes.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(C_HEADER_BG);
        header.setForeground(C_TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER));
        header.setReorderingAllowed(false);

        // Scroll
        JScrollPane scroll = new JScrollPane(tablaDocentes);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(C_BG_SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        // Card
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

        JLabel lblHint = new JLabel("  💡 Haz clic en el encabezado de una columna para ordenar");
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

        cargarDatosDocentes();
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JButton crearChip(String texto) {
        JButton chip = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 99, 99));
                g2.setColor(C_BORDER);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 99, 99));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        chip.setFont(FONT_CHIP);
        chip.setBackground(C_BG_SURFACE);
        chip.setForeground(C_TEXT_MUTED);
        chip.setContentAreaFilled(false);
        chip.setBorderPainted(false);
        chip.setFocusPainted(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        return chip;
    }

    private void activarChip(JButton[] chips, JButton activo) {
        for (JButton c : chips) {
            c.setBackground(C_BG_SURFACE);
            c.setForeground(C_TEXT_MUTED);
        }
        activo.setBackground(C_BLUE_LIGHT);
        activo.setForeground(C_BLUE);
        for (JButton c : chips) c.repaint();
    }

    // ── Lógica original intacta ───────────────────────────────────────────────

    public void cargarDatosDocentes() {
        modeloTabla.setRowCount(0);
        List<Profesores> listaProfesores = adminService.listarProfesores();
        if (listaProfesores != null) {
            for (Profesores prof : listaProfesores) {
                Usuarios usu = adminService.buscarUsuarioPorId(prof.getIdUsuario());
                if (usu != null) {
                    modeloTabla.addRow(new Object[]{
                        prof.getIdProfesor(),
                        prof.getCodigoDocente(),
                        usu.getNombre() + " " + usu.getApellido(),
                        prof.getEspecialidad(),
                        prof.getTituloAcademico(),
                        usu.getEstado() ? "Activo" : "Inactivo"
                    });
                }
            }
        }
    }

    private void abrirDialogoAgregarProfesor() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Registrar nuevo docente", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(460, 500);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setLayout(new BorderLayout(0, 0));
        dialogo.getContentPane().setBackground(C_BG_PAGE);

        // Título del diálogo
        JLabel lblDialTitulo = new JLabel("Datos del nuevo docente");
        lblDialTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblDialTitulo.setForeground(C_TEXT_PRIMARY);
        lblDialTitulo.setBorder(BorderFactory.createEmptyBorder(20, 24, 12, 24));

        JPanel panelForm = new JPanel(new GridLayout(7, 2, 10, 10));
        panelForm.setBackground(C_BG_PAGE);
        panelForm.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));

        JTextField txtNombre       = crearCampo();
        JTextField txtApellido     = crearCampo();
        JTextField txtCorreo       = crearCampo();
        txtCorreo.setText("@universidad.edu.co");
        JPasswordField txtPassword = new JPasswordField();
        estilizarCampo(txtPassword);
        JTextField txtCodigoDocente = crearCampo();
        JTextField txtEspecialidad  = crearCampo();
        JTextField txtTitulo        = crearCampo();

        panelForm.add(etiqueta("Nombres:"));             panelForm.add(txtNombre);
        panelForm.add(etiqueta("Apellidos:"));           panelForm.add(txtApellido);
        panelForm.add(etiqueta("Correo institucional:")); panelForm.add(txtCorreo);
        panelForm.add(etiqueta("Contraseña temporal:")); panelForm.add(txtPassword);
        panelForm.add(etiqueta("Código docente:"));      panelForm.add(txtCodigoDocente);
        panelForm.add(etiqueta("Especialidad / área:")); panelForm.add(txtEspecialidad);
        panelForm.add(etiqueta("Título académico:"));    panelForm.add(txtTitulo);

        // Acciones del diálogo
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        panelAcciones.setBackground(C_BG_SURFACE);
        panelAcciones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, C_BORDER));

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(FONT_LABEL);
        btnCancelar.setForeground(C_TEXT_MUTED);
        btnCancelar.setBackground(C_BG_SURFACE);
        btnCancelar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)
        ));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton btnGuardar = new JButton("Guardar docente") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 101, 52));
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

        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnGuardar);

        JPanel wrapForm = new JPanel(new BorderLayout());
        wrapForm.setBackground(C_BG_PAGE);
        wrapForm.add(lblDialTitulo, BorderLayout.NORTH);
        wrapForm.add(panelForm,     BorderLayout.CENTER);

        dialogo.add(wrapForm,       BorderLayout.CENTER);
        dialogo.add(panelAcciones,  BorderLayout.SOUTH);

        // ── Lógica de guardado (original intacta) ─────────────────────────────
        btnGuardar.addActionListener(e -> {
            Usuarios nuevoUsu = new Usuarios();
            nuevoUsu.setNombre(txtNombre.getText().trim());
            nuevoUsu.setApellido(txtApellido.getText().trim());
            nuevoUsu.setCorreo(txtCorreo.getText().trim());
            nuevoUsu.setPasswordHash(new String(txtPassword.getPassword()));
            nuevoUsu.setEstado(true);

            Profesores nuevoProf = new Profesores();
            nuevoProf.setCodigoDocente(txtCodigoDocente.getText().trim());
            nuevoProf.setEspecialidad(txtEspecialidad.getText().trim());
            nuevoProf.setTituloAcademico(txtTitulo.getText().trim());

            List<Integer> roles = new ArrayList<>();
            roles.add(2);

            boolean exito = adminService.registrarYVincularProfesor(nuevoUsu, nuevoProf, roles);

            if (exito) {
                JOptionPane.showMessageDialog(dialogo, "Profesor registrado y asignado de forma exitosa.");
                cargarDatosDocentes();
                dialogo.dispose();
            } else {
                JOptionPane.showMessageDialog(dialogo,
                    "No se pudo registrar el docente.\nRevise que el formato de correo coincida con el dominio y la clave cumpla la longitud mínima.",
                    "Error en negocio", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());
        dialogo.setVisible(true);
    }

    // ── Helpers para el formulario ────────────────────────────────────────────
    private JTextField crearCampo() {
        JTextField f = new JTextField();
        estilizarCampo(f);
        return f;
    }

    private void estilizarCampo(JTextField f) {
        f.setFont(FONT_LABEL);
        f.setForeground(C_TEXT_PRIMARY);
        f.setBackground(C_BG_SURFACE);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONT_LABEL);
        l.setForeground(C_TEXT_MUTED);
        return l;
    }
}