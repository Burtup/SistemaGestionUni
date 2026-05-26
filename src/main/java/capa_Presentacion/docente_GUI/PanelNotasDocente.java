package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import capa_Datos.entidades.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelNotasDocente extends JPanel {
    private JComboBox<String> comboCursos;
    private JTable tablaEvaluaciones;
    private DefaultTableModel modeloTabla;
    private JButton btnCrearEvaluacion;
    private JButton btnAsentarNota;

    private final DocenteService docenteService = new DocenteService();
    private Profesores perfilProfesor;
    private List<Materias> listaMisMaterias;

    // ── Paleta institucional ─────────────────────────────────────────────────
    private static final Color AZUL_PRIMARIO  = new Color(0x1A6FA8);
    private static final Color AZUL_HEADER_TB = new Color(0x1558A0);
    private static final Color AZUL_ACENTO    = new Color(0xEDF3FB);
    private static final Color AZUL_BORDE     = new Color(0xC2D9F0);
    private static final Color GRIS_FONDO     = new Color(0xF4F7FC);
    private static final Color GRIS_BORDE     = new Color(0xDDE3EE);
    private static final Color GRIS_FILA_ALT  = new Color(0xF7F9FC);
    private static final Color TEXTO_OSCURO   = new Color(0x1E2A3A);
    private static final Color TEXTO_MUTED    = new Color(0x6B7A99);
    private static final Color VERDE_OK       = new Color(0x1A9E60);
    private static final Color BLANCO         = Color.WHITE;

    public PanelNotasDocente(Usuarios usuarioLogueado) {
        setLayout(new BorderLayout(0, 0));
        setBackground(GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        this.perfilProfesor = docenteService.obtenerPerfilProfesor(usuarioLogueado.getIdUsuario());

        add(crearHeader(),       BorderLayout.NORTH);
        add(crearTarjetaTabla(), BorderLayout.CENTER);
        add(crearPanelAcciones(), BorderLayout.SOUTH);

        // Eventos
        btnCrearEvaluacion.addActionListener(e -> abrirDialogoNuevaEvaluacion());
        btnAsentarNota.addActionListener(e -> {
            int fila = tablaEvaluaciones.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this,
                    "Seleccione una evaluación de la tabla primero para poder asentar notas.",
                    "Evaluación Requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int    idEval    = (int)    tablaEvaluaciones.getValueAt(fila, 0);
            String nombreEval = (String) tablaEvaluaciones.getValueAt(fila, 1);
            int    index     = comboCursos.getSelectedIndex();
            Materias materia = listaMisMaterias.get(index);
            Window padre = SwingUtilities.getWindowAncestor(this);
            new DialogoAsentarNotas(padre, materia.getIdMateria(), idEval, nombreEval).setVisible(true);
        });

        cargarComboCursos();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  CONSTRUCCIÓN VISUAL
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Título
        JLabel lblTitulo = new JLabel("Gestión de Evaluaciones");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Registre y administre las calificaciones por asignatura");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(TEXTO_MUTED);

        // Panel títulos
        JPanel titulos = new JPanel(new BorderLayout(0, 3));
        titulos.setOpaque(false);
        titulos.add(lblTitulo, BorderLayout.NORTH);
        titulos.add(lblSub,    BorderLayout.SOUTH);

        // Selector de asignatura en tarjeta
        JPanel selectorCard = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLANCO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(AZUL_BORDE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        selectorCard.setOpaque(false);
        selectorCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lblSelector = new JLabel("Asignatura: ");
        lblSelector.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSelector.setForeground(TEXTO_MUTED);

        comboCursos = new JComboBox<>();
        comboCursos.setPreferredSize(new Dimension(320, 30));
        comboCursos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboCursos.setBackground(BLANCO);
        comboCursos.addActionListener(e -> cargarEvaluacionesDelCursoSeleccionado());

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        fila.setOpaque(false);
        fila.add(lblSelector);
        fila.add(comboCursos);

        selectorCard.add(fila);
        header.add(titulos,      BorderLayout.NORTH);
        header.add(selectorCard, BorderLayout.SOUTH);
        return header;
    }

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

        // Cabecera azul
        JPanel cabecera = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_HEADER_TB);
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 12, 12, 12);
                g2.dispose();
            }
        };
        cabecera.setOpaque(false);
        cabecera.setPreferredSize(new Dimension(0, 46));
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));

        JLabel lblCabecera = new JLabel("Evaluaciones Programadas");
        lblCabecera.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCabecera.setForeground(BLANCO);
        cabecera.add(lblCabecera, BorderLayout.WEST);

        // Tabla
        String[] columnas = {"ID", "Nombre", "Porcentaje (%)", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaEvaluaciones = new JTable(modeloTabla) {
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
                // Porcentaje con acento verde
                if (column == 2 && !isRowSelected(row)) {
                    c.setForeground(VERDE_OK);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                }
                return c;
            }
        };

        tablaEvaluaciones.setRowHeight(34);
        tablaEvaluaciones.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaEvaluaciones.setGridColor(GRIS_BORDE);
        tablaEvaluaciones.setShowVerticalLines(true);
        tablaEvaluaciones.setIntercellSpacing(new Dimension(0, 1));
        tablaEvaluaciones.setSelectionBackground(new Color(0xD0E6F7));

        JTableHeader tableHeader = tablaEvaluaciones.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableHeader.setBackground(new Color(0xF0F4FA));
        tableHeader.setForeground(new Color(0x3A4B6B));
        tableHeader.setPreferredSize(new Dimension(0, 36));
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_PRIMARIO));

        TableColumnModel cm = tablaEvaluaciones.getColumnModel();
        cm.getColumn(0).setPreferredWidth(60);
        cm.getColumn(1).setPreferredWidth(240);
        cm.getColumn(2).setPreferredWidth(120);
        cm.getColumn(3).setPreferredWidth(120);

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        cm.getColumn(0).setCellRenderer(centrado);
        cm.getColumn(2).setCellRenderer(centrado);
        cm.getColumn(3).setCellRenderer(centrado);

        JScrollPane scroll = new JScrollPane(tablaEvaluaciones);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BLANCO);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        tarjeta.add(cabecera, BorderLayout.NORTH);
        tarjeta.add(scroll,   BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelAcciones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        panel.setOpaque(false);

        btnCrearEvaluacion = crearBoton("+ Nueva Evaluación", VERDE_OK);
        btnAsentarNota     = crearBoton("Asentar Notas",      AZUL_PRIMARIO);

        panel.add(btnCrearEvaluacion);
        panel.add(btnAsentarNota);
        return panel;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.darker() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(BLANCO);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(170, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  LÓGICA DE NEGOCIO (sin cambios funcionales)
    // ─────────────────────────────────────────────────────────────────────────

    private void cargarComboCursos() {
        if (perfilProfesor == null) return;
        listaMisMaterias = docenteService.listarMisCursos(perfilProfesor.getIdProfesor());
        comboCursos.removeAllItems();
        for (Materias mat : listaMisMaterias) {
            comboCursos.addItem(mat.getIdMateria() + " - " + mat.getNombre());
        }
    }

    private void cargarEvaluacionesDelCursoSeleccionado() {
        int index = comboCursos.getSelectedIndex();
        if (index == -1 || listaMisMaterias == null) return;

        Materias materia = listaMisMaterias.get(index);
        modeloTabla.setRowCount(0);

        List<Evaluaciones> evaluaciones = docenteService.listarEvaluacionesPorCurso(materia.getIdMateria());
        for (Evaluaciones eval : evaluaciones) {
            modeloTabla.addRow(new Object[]{
                eval.getIdEvaluacion(),
                eval.getNombre(),
                eval.getPorcentaje() + " %",
                eval.getFecha()
            });
        }
    }

    private void abrirDialogoNuevaEvaluacion() {
        int index = comboCursos.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un curso primero.",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Materias materia = listaMisMaterias.get(index);
        JTextField txtNombre     = new JTextField();
        JTextField txtPorcentaje = new JTextField();

        Object[] campos = {
            "Nombre de la Evaluación (Ej. Parcial 1):", txtNombre,
            "Porcentaje sobre nota final (Ej. 25.0):",  txtPorcentaje
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos,
            "Programar Nueva Evaluación", JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                Evaluaciones nuevaEval = new Evaluaciones();
                nuevaEval.setIdMateria(materia.getIdMateria());
                nuevaEval.setIdProfesor(perfilProfesor.getIdProfesor());
                nuevaEval.setNombre(txtNombre.getText().trim());
                nuevaEval.setPorcentaje(Double.parseDouble(txtPorcentaje.getText().trim()));
                nuevaEval.setFecha(new java.sql.Date(System.currentTimeMillis()));

                boolean exito = docenteService.crearEvaluacion(nuevaEval);
                if (exito) {
                    JOptionPane.showMessageDialog(this, "Evaluación guardada exitosamente.");
                    cargarEvaluacionesDelCursoSeleccionado();
                } else {
                    JOptionPane.showMessageDialog(this, "El porcentaje es inválido o hubo un error al guardar.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El porcentaje debe ser numérico (Ej. 20.5).",
                    "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}