package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class DialogoAsentarNotas extends JDialog {
    private JTable tablaPlanilla;
    private DefaultTableModel modeloTabla;
    private JButton btnGuardar;
    private JButton btnCancelar;

    private final DocenteService docenteService = new DocenteService();
    private int idMateria;
    private int idEvaluacion;
    private List<Integer> listaIdsEstudiantes = new ArrayList<>(); // Para rastrear las filas

    public DialogoAsentarNotas(Window padre, int idMateria, int idEvaluacion, String tituloEvaluacion) {
        super(padre, "Planilla de Calificaciones - " + tituloEvaluacion, Dialog.ModalityType.APPLICATION_MODAL);
        this.idMateria = idMateria;
        this.idEvaluacion = idEvaluacion;

        setSize(550, 450);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(10, 10));

        // 1. Panel Superior Informativo
        JPanel panelInfo = new JPanel(new GridLayout(2, 1));
        panelInfo.setBackground(new Color(248, 249, 250));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblInfo = new JLabel("Evaluación: " + tituloEvaluacion);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel lblInstruccion = new JLabel(" Haga doble clic sobre la celda de la columna 'Nota' para modificar el valor (0.0 - 5.0).");
        lblInstruccion.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInstruccion.setForeground(Color.DARK_GRAY);

        panelInfo.add(lblInfo);
        panelInfo.add(lblInstruccion);

        // 2. Tabla de Estudiantes (Solo la columna 'Nota' es editable)
        String[] columnas = {"ID Estudiante", "Nombre Completo", "Nota (0.0 - 5.0)"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // Solo permitimos editar la columna de la Nota
            }
        };

        tablaPlanilla = new JTable(modeloTabla);
        tablaPlanilla.setRowHeight(25);
        tablaPlanilla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaPlanilla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tablaPlanilla);
        scrollPane.getViewport().setBackground(Color.WHITE);

        // 3. Botones de Acción Inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnGuardar = new JButton("Guardar Notas");
        btnGuardar.setBackground(new Color(0, 123, 255));
        btnGuardar.setForeground(Color.WHITE);

        btnCancelar = new JButton("Cancelar");

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        // Agregar componentes al JDialog
        add(panelInfo, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        // Eventos
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> procesarGuardadoNotas());

        // Cargar los alumnos inscritos
        cargarPlanillaEstudiantes();
    }

    private void cargarPlanillaEstudiantes() {
        modeloTabla.setRowCount(0);
        listaIdsEstudiantes.clear();

        // Solicitamos al servicio la lista de alumnos vinculados a esta materia
        List<Object[]> planilla = docenteService.listarEstudiantesConNotas(idMateria, idEvaluacion);

        if (planilla != null && !planilla.isEmpty()) {
            for (Object[] filaData : planilla) {
                int idEstudiante = (int) filaData[0];
                String nombreCompleto = (String) filaData[1];
                Object notaValue = filaData[2];

                listaIdsEstudiantes.add(idEstudiante); // Guardamos el ID en el mismo orden de las filas
                modeloTabla.addRow(new Object[]{idEstudiante, nombreCompleto, (notaValue != null) ? notaValue : ""});
            }
        } else {
            // Datos de prueba/mock por si tu tabla de matrículas en MySQL aún está vacía
            listaIdsEstudiantes.add(101);
            modeloTabla.addRow(new Object[]{101, "Carlos Mario Bedoya", "4.5"});
            listaIdsEstudiantes.add(102);
            modeloTabla.addRow(new Object[]{102, "Daniela Torres Jimenez", ""});
        }
    }

    private void procesarGuardadoNotas() {
        // Asegurar que se detenga cualquier edición activa de celda antes de leer los datos
        if (tablaPlanilla.isEditing()) {
            tablaPlanilla.getCellEditor().stopCellEditing();
        }

        int totalFilas = modeloTabla.getRowCount();

        try {
            // Recorremos la tabla fila por fila enviando las notas al servicio
            for (int i = 0; i < totalFilas; i++) {
                int idEstudiante = listaIdsEstudiantes.get(i);
                String strNota = modeloTabla.getValueAt(i, 2).toString().trim();

                if (!strNota.isEmpty()) {
                    double valorNota = Double.parseDouble(strNota);

                    if (valorNota < 0.0 || valorNota > 5.0) {
                        JOptionPane.showMessageDialog(this, "La nota de la fila " + (i + 1) + " debe estar entre 0.0 y 5.0", "Validación Fallida", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    // Persistencia en cascada a MySQL
                    docenteService.guardarCalificacionEstudiante(idEstudiante, idEvaluacion, valorNota);
                }
            }

            JOptionPane.showMessageDialog(this, " Planilla de notas guardada y sincronizada con éxito.");
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Asegúrese de ingresar solo números en las calificaciones (Use el punto '.' para los decimales).", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}