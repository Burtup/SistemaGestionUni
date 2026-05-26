package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import capa_Datos.entidades.Materias;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelMisCursosDocente extends JPanel {
    private JTable tablaCursos;
    private DefaultTableModel modeloTabla;
    private final DocenteService docenteService = new DocenteService();
    private Profesores perfilProfesor;

    // ── Paleta institucional ─────────────────────────────────────────────────
    private static final Color AZUL_PRIMARIO  = new Color(0x1A6FA8);
    private static final Color AZUL_HEADER_TB = new Color(0x1558A0);
    private static final Color AZUL_ACENTO    = new Color(0xEDF3FB);
    private static final Color GRIS_FONDO     = new Color(0xF4F7FC);
    private static final Color GRIS_BORDE     = new Color(0xDDE3EE);
    private static final Color GRIS_FILA_ALT  = new Color(0xF7F9FC);
    private static final Color TEXTO_OSCURO   = new Color(0x1E2A3A);
    private static final Color TEXTO_MUTED    = new Color(0x6B7A99);
    private static final Color BLANCO         = Color.WHITE;

    public PanelMisCursosDocente(Usuarios usuarioLogueado) {
        setLayout(new BorderLayout(0, 0));
        setBackground(GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        // 1. Cargar perfil del profesor
        this.perfilProfesor = docenteService.obtenerPerfilProfesor(usuarioLogueado.getIdUsuario());

        // 2. Header
        add(crearHeader(), BorderLayout.NORTH);

        // 3. Tarjeta con tabla
        JPanel tarjeta = crearTarjetaTabla();
        add(tarjeta, BorderLayout.CENTER);

        // 4. Cargar datos
        cargarMisCursos();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  CONSTRUCCIÓN VISUAL
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Fila superior: título + badge contador
        JPanel filaTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaTop.setOpaque(false);

        JLabel lblTitulo = new JLabel("Mis Cursos Asignados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(TEXTO_OSCURO);

        // Badge con cantidad de materias (se actualiza en cargarMisCursos)
        JLabel badge = new JLabel("  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_ACENTO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(AZUL_PRIMARIO);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(AZUL_PRIMARIO);
        badge.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        badge.setOpaque(false);
        badge.setName("badge"); // para encontrarlo luego

        filaTop.add(lblTitulo);
        filaTop.add(Box.createRigidArea(new Dimension(10, 0)));
        filaTop.add(badge);

        JLabel lblSubtitulo = new JLabel("Semestre Académico Actual");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(TEXTO_MUTED);

        header.add(filaTop,      BorderLayout.NORTH);
        header.add(lblSubtitulo, BorderLayout.SOUTH);

        // Guardamos referencia al badge para actualizarlo
        this.badgeContador = badge;
        return header;
    }

    // Referencia al badge para actualizarlo con el conteo real
    private JLabel badgeContador;

    private JPanel crearTarjetaTabla() {
        JPanel tarjeta = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLANCO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(GRIS_BORDE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        tarjeta.setOpaque(false);

        // Encabezado de la tarjeta con barra azul
        JPanel cabeceraTarjeta = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_HEADER_TB);
                // Solo redondeamos arriba
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 12, 12, 12);
                g2.dispose();
            }
        };
        cabeceraTarjeta.setOpaque(false);
        cabeceraTarjeta.setPreferredSize(new Dimension(0, 46));
        cabeceraTarjeta.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        JLabel lblTablaHeader = new JLabel("Listado de Asignaturas");
        lblTablaHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTablaHeader.setForeground(BLANCO);
        cabeceraTarjeta.add(lblTablaHeader, BorderLayout.WEST);

        // Tabla
        String[] columnas = {"ID", "Código", "Nombre de la Asignatura", "Créditos"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaCursos = new JTable(modeloTabla) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? BLANCO : GRIS_FILA_ALT);
                    c.setForeground(TEXTO_OSCURO);
                } else {
                    c.setBackground(new Color(0xD0E6F7));
                    c.setForeground(TEXTO_OSCURO);
                }
                // Columna créditos centrada con acento azul
                if (column == 3) {
                    c.setForeground(isRowSelected(row) ? TEXTO_OSCURO : AZUL_PRIMARIO);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                }
                return c;
            }
        };

        tablaCursos.setRowHeight(34);
        tablaCursos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaCursos.setGridColor(GRIS_BORDE);
        tablaCursos.setShowVerticalLines(true);
        tablaCursos.setIntercellSpacing(new Dimension(0, 1));
        tablaCursos.setSelectionBackground(new Color(0xD0E6F7));
        tablaCursos.setFocusable(true);

        // Encabezado de la tabla
        JTableHeader tableHeader = tablaCursos.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableHeader.setBackground(new Color(0xF0F4FA));
        tableHeader.setForeground(new Color(0x3A4B6B));
        tableHeader.setPreferredSize(new Dimension(0, 36));
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_PRIMARIO));

        // Anchos de columna
        TableColumnModel cm = tablaCursos.getColumnModel();
        cm.getColumn(0).setPreferredWidth(60);
        cm.getColumn(1).setPreferredWidth(100);
        cm.getColumn(2).setPreferredWidth(320);
        cm.getColumn(3).setPreferredWidth(80);

        // Alineación centrada para ID y Créditos
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        cm.getColumn(0).setCellRenderer(centrado);
        cm.getColumn(3).setCellRenderer(centrado);

        JScrollPane scroll = new JScrollPane(tablaCursos);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BLANCO);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        tarjeta.add(cabeceraTarjeta, BorderLayout.NORTH);
        tarjeta.add(scroll,          BorderLayout.CENTER);
        return tarjeta;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  LÓGICA DE NEGOCIO (sin cambios funcionales)
    // ─────────────────────────────────────────────────────────────────────────

    private void cargarMisCursos() {
        if (perfilProfesor == null) {
            JOptionPane.showMessageDialog(this,
                "Error: No se encontró el perfil de docente asociado a este usuario.",
                "Error de Perfil", JOptionPane.ERROR_MESSAGE);
            return;
        }

        modeloTabla.setRowCount(0);
        List<Materias> misMaterias = docenteService.listarMisCursos(perfilProfesor.getIdProfesor());

        if (misMaterias != null) {
            for (Materias mat : misMaterias) {
                modeloTabla.addRow(new Object[]{
                    mat.getIdMateria(),
                    mat.getCodigo(),
                    mat.getNombre(),
                    mat.getCreditos()
                });
            }
            // Actualizar badge con el conteo real
            if (badgeContador != null) {
                badgeContador.setText("  " + misMaterias.size() + " materias  ");
                badgeContador.revalidate();
                badgeContador.repaint();
            }
        } else {
            if (badgeContador != null) {
                badgeContador.setText("  0 materias  ");
            }
        }
    }
}