package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class DialogoAsentarNotas extends JDialog {
    private JTable tablaPlanilla;
    private DefaultTableModel modeloTabla;
    private JButton btnGuardar;
    private JButton btnCancelar;

    // ── Paleta institucional (idéntica a la referencia) ──────────────────────
    private static final Color AZUL_PRIMARIO   = new Color(0x1A6FA8);
    private static final Color AZUL_HEADER     = new Color(0x1558A0);
    private static final Color AZUL_SIDEBAR    = new Color(0xEDF3FB);
    private static final Color BLANCO          = Color.WHITE;
    private static final Color GRIS_BORDE      = new Color(0xDDE3EE);
    private static final Color GRIS_FILA_ALT   = new Color(0xF7F9FC);
    private static final Color TEXTO_OSCURO    = new Color(0x1E2A3A);
    private static final Color TEXTO_MUTED     = new Color(0x6B7A99);
    private static final Color VERDE_OK        = new Color(0x1A9E60);
    private static final Color ROJO_CANCEL     = new Color(0xE24B4A);

    private final DocenteService docenteService = new DocenteService();
    private int idMateria;
    private int idEvaluacion;
    private List<Integer> listaIdsEstudiantes = new ArrayList<>();

    public DialogoAsentarNotas(Window padre, int idMateria, int idEvaluacion, String tituloEvaluacion) {
        super(padre, "Planilla de Calificaciones", Dialog.ModalityType.APPLICATION_MODAL);
        this.idMateria   = idMateria;
        this.idEvaluacion = idEvaluacion;

        setSize(620, 510);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        setBackground(BLANCO);
        getRootPane().setBorder(BorderFactory.createLineBorder(GRIS_BORDE, 1));

        // ── 1. Barra de título personalizada ─────────────────────────────────
        JPanel barraHeader = crearBarraTitulo(tituloEvaluacion);
        add(barraHeader, BorderLayout.NORTH);

        // ── 2. Panel central ─────────────────────────────────────────────────
        JPanel panelCentral = new JPanel(new BorderLayout(0, 0));
        panelCentral.setBackground(BLANCO);

        // Instrucción sutil debajo del header
        JPanel panelInstruccion = crearPanelInstruccion();
        panelCentral.add(panelInstruccion, BorderLayout.NORTH);

        // Tabla
        JScrollPane scrollPane = crearTablaEstilizada();
        panelCentral.add(scrollPane, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // ── 3. Panel de botones ───────────────────────────────────────────────
        JPanel panelBotones = crearPanelBotones();
        add(panelBotones, BorderLayout.SOUTH);

        // ── Eventos ───────────────────────────────────────────────────────────
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> procesarGuardadoNotas());

        cargarPlanillaEstudiantes();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  CONSTRUCCIÓN DE COMPONENTES VISUALES
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel crearBarraTitulo(String tituloEvaluacion) {
        JPanel barra = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_HEADER);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        barra.setPreferredSize(new Dimension(0, 62));
        barra.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 16));

        // Ícono de documento (cuadrado redondeado dibujado)
        JLabel icono = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(2, 8, 30, 36, 6, 6);
                g2.setColor(BLANCO);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(2, 8, 30, 36, 6, 6);
                // líneas simulando texto
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawLine(9, 18, 25, 18);
                g2.drawLine(9, 24, 25, 24);
                g2.drawLine(9, 30, 19, 30);
                g2.dispose();
            }
        };
        icono.setPreferredSize(new Dimension(38, 62));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);

        JLabel lblTitulo = new JLabel("Planilla de Calificaciones");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitulo.setForeground(BLANCO);

        JLabel lblSub = new JLabel("Evaluación: " + tituloEvaluacion);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(255, 255, 255, 190));

        textos.add(lblTitulo);
        textos.add(lblSub);

        // Botón X cerrar
        JButton btnX = new JButton("✕") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnX.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnX.setForeground(new Color(255, 255, 255, 200));
        btnX.setContentAreaFilled(false);
        btnX.setBorderPainted(false);
        btnX.setFocusPainted(false);
        btnX.setPreferredSize(new Dimension(30, 30));
        btnX.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnX.addActionListener(e -> dispose());

        barra.add(icono, BorderLayout.WEST);
        barra.add(textos, BorderLayout.CENTER);
        barra.add(btnX, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearPanelInstruccion() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(AZUL_SIDEBAR);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, GRIS_BORDE),
            BorderFactory.createEmptyBorder(9, 18, 9, 18)
        ));

        JLabel lbl = new JLabel("  Haga doble clic sobre la celda de 'Nota' para editar · Rango válido: 0.0 – 5.0");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(TEXTO_MUTED);

        // pequeño ícono info
        JLabel icoInfo = new JLabel("ℹ");
        icoInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        icoInfo.setForeground(AZUL_PRIMARIO);

        panel.add(icoInfo, BorderLayout.WEST);
        panel.add(lbl, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane crearTablaEstilizada() {
        String[] columnas = {"ID Estudiante", "Nombre Completo", "Nota (0.0 – 5.0)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };

        tablaPlanilla = new JTable(modeloTabla) {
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
                // columna de nota — resaltar si editable
                if (column == 2) {
                    c.setForeground(AZUL_PRIMARIO);
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                }
                return c;
            }
        };

        tablaPlanilla.setRowHeight(34);
        tablaPlanilla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaPlanilla.setGridColor(GRIS_BORDE);
        tablaPlanilla.setShowVerticalLines(true);
        tablaPlanilla.setIntercellSpacing(new Dimension(0, 0));
        tablaPlanilla.setSelectionBackground(new Color(0xD0E6F7));
        tablaPlanilla.setFocusable(true);

        // Encabezado de tabla
        JTableHeader header = tablaPlanilla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(0xF0F4FA));
        header.setForeground(new Color(0x3A4B6B));
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, AZUL_PRIMARIO));

        // Anchos de columna
        TableColumnModel cm = tablaPlanilla.getColumnModel();
        cm.getColumn(0).setPreferredWidth(110);
        cm.getColumn(1).setPreferredWidth(270);
        cm.getColumn(2).setPreferredWidth(140);

        // Alineación centrada para ID y Nota
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        cm.getColumn(0).setCellRenderer(centrado);
        cm.getColumn(2).setCellRenderer(centrado);

        JScrollPane scroll = new JScrollPane(tablaPlanilla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(BLANCO);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, GRIS_BORDE));

        btnCancelar = crearBoton("Cancelar", ROJO_CANCEL, false);
        btnGuardar  = crearBoton("Guardar Notas", VERDE_OK, true);

        panel.add(btnCancelar);
        panel.add(btnGuardar);
        return panel;
    }

    /**
     * Crea un botón estilizado reutilizable.
     * @param texto   Etiqueta del botón
     * @param color   Color de acento
     * @param relleno true = fondo sólido, false = contorno
     */
    private JButton crearBoton(String texto, Color color, boolean relleno) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = relleno ? color : BLANCO;
                Color hover = relleno ? color.darker() : new Color(color.getRed(), color.getGreen(), color.getBlue(), 18);
                g2.setColor(getModel().isRollover() ? hover : base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (!relleno) {
                    g2.setColor(color);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
            @Override
            public boolean isOpaque() { return false; }
        };
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(relleno ? BLANCO : color);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(130, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  LÓGICA DE NEGOCIO (sin cambios funcionales)
    // ─────────────────────────────────────────────────────────────────────────

    private void cargarPlanillaEstudiantes() {
        modeloTabla.setRowCount(0);
        listaIdsEstudiantes.clear();

        List<Object[]> planilla = docenteService.listarEstudiantesConNotas(idMateria, idEvaluacion);

        if (planilla != null && !planilla.isEmpty()) {
            for (Object[] filaData : planilla) {
                int idEstudiante     = (int) filaData[0];
                String nombreCompleto = (String) filaData[1];
                Object notaValue     = filaData[2];

                listaIdsEstudiantes.add(idEstudiante);
                modeloTabla.addRow(new Object[]{idEstudiante, nombreCompleto, (notaValue != null) ? notaValue : ""});
            }
        } else {
            // Datos de prueba/mock por si la tabla de matrículas en MySQL aún está vacía
            listaIdsEstudiantes.add(101);
            modeloTabla.addRow(new Object[]{101, "Carlos Mario Bedoya", "4.5"});
            listaIdsEstudiantes.add(102);
            modeloTabla.addRow(new Object[]{102, "Daniela Torres Jimenez", ""});
        }
    }

    private void procesarGuardadoNotas() {
        if (tablaPlanilla.isEditing()) {
            tablaPlanilla.getCellEditor().stopCellEditing();
        }

        int totalFilas = modeloTabla.getRowCount();

        try {
            for (int i = 0; i < totalFilas; i++) {
                int idEstudiante = listaIdsEstudiantes.get(i);
                String strNota   = modeloTabla.getValueAt(i, 2).toString().trim();

                if (!strNota.isEmpty()) {
                    double valorNota = Double.parseDouble(strNota);

                    if (valorNota < 0.0 || valorNota > 5.0) {
                        JOptionPane.showMessageDialog(this,
                            "La nota de la fila " + (i + 1) + " debe estar entre 0.0 y 5.0",
                            "Validación Fallida", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    docenteService.guardarCalificacionEstudiante(idEstudiante, idEvaluacion, valorNota);
                }
            }

            JOptionPane.showMessageDialog(this, "Planilla de notas guardada y sincronizada con éxito.");
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Asegúrese de ingresar solo números en las calificaciones\n(Use el punto '.' para los decimales).",
                "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}