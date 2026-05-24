package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import capa_Datos.entidades.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

    public PanelNotasDocente(Usuarios usuarioLogueado) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        this.perfilProfesor = docenteService.obtenerPerfilProfesor(usuarioLogueado.getIdUsuario());

        // =====================================================================
        // 1. HEADER Y SELECTOR DE CURSOS
        // =====================================================================
        JPanel panelTop = new JPanel(new BorderLayout(10, 10));
        panelTop.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Gestión de Evaluaciones y Calificaciones");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel panelSelector = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSelector.setBackground(Color.WHITE);
        panelSelector.add(new JLabel("Seleccione una Asignatura: "));

        comboCursos = new JComboBox<>();
        comboCursos.setPreferredSize(new Dimension(300, 30));
        comboCursos.addActionListener(e -> cargarEvaluacionesDelCursoSeleccionado());
        panelSelector.add(comboCursos);

        panelTop.add(lblTitulo, BorderLayout.NORTH);
        panelTop.add(panelSelector, BorderLayout.CENTER);

        // =====================================================================
        // 2. TABLA DE EVALUACIONES (Corregida sin el campo descripción)
        // =====================================================================
        String[] columnas = {"ID Eval.", "Nombre", "Porcentaje (%)", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaEvaluaciones = new JTable(modeloTabla);
        tablaEvaluaciones.setRowHeight(30);
        tablaEvaluaciones.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaEvaluaciones.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaEvaluaciones);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        // =====================================================================
        // 3. BOTONERA DE ACCIONES
        // =====================================================================
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAcciones.setBackground(Color.WHITE);

        btnCrearEvaluacion = new JButton("+ Nueva Evaluación");
        btnCrearEvaluacion.setBackground(new Color(40, 167, 69));
        btnCrearEvaluacion.setForeground(Color.WHITE);
        btnCrearEvaluacion.setFocusPainted(false);

        btnAsentarNota = new JButton("Asentar Notas");
        btnAsentarNota.setBackground(new Color(0, 123, 255));
        btnAsentarNota.setForeground(Color.WHITE);
        btnAsentarNota.setFocusPainted(false);

        panelAcciones.add(btnCrearEvaluacion);
        panelAcciones.add(btnAsentarNota);

        // Eventos
        btnCrearEvaluacion.addActionListener(e -> abrirDialogoNuevaEvaluacion());

        btnAsentarNota.addActionListener(e -> {
            int filaSeleccionada = tablaEvaluaciones.getSelectedRow();

            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione una evaluación de la tabla primero para poder asentar notas.", "Evaluación Requerida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idEval = (int) tablaEvaluaciones.getValueAt(filaSeleccionada, 0);
            String nombreEval = (String) tablaEvaluaciones.getValueAt(filaSeleccionada, 1); // Columna 1 ahora es Nombre

            int indexCurso = comboCursos.getSelectedIndex();
            Materias materiaSeleccionada = listaMisMaterias.get(indexCurso);

            Window padre = SwingUtilities.getWindowAncestor(this);
            DialogoAsentarNotas planilla = new DialogoAsentarNotas(padre, materiaSeleccionada.getIdMateria(), idEval, nombreEval);
            planilla.setVisible(true);
        });

        // =====================================================================
        // ENSAMBLAJE
        // =====================================================================
        add(panelTop, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);

        cargarComboCursos();
    }

    private void cargarComboCursos() {
        if (perfilProfesor == null) return;
        listaMisMaterias = docenteService.listarMisCursos(perfilProfesor.getIdProfesor());
        comboCursos.removeAllItems();

        for (Materias mat : listaMisMaterias) {
            comboCursos.addItem(mat.getIdMateria() + " - " + mat.getNombre()); // Corregido
        }
    }

    private void cargarEvaluacionesDelCursoSeleccionado() {
        int index = comboCursos.getSelectedIndex();
        if (index == -1 || listaMisMaterias == null) return;

        Materias materiaSeleccionada = listaMisMaterias.get(index);
        modeloTabla.setRowCount(0);

        List<Evaluaciones> evaluaciones = docenteService.listarEvaluacionesPorCurso(materiaSeleccionada.getIdMateria());

        for (Evaluaciones eval : evaluaciones) {
            Object[] fila = {
                    eval.getIdEvaluacion(),
                    eval.getNombre(), // Corregido
                    eval.getPorcentaje() + " %",
                    eval.getFecha()   // Corregido
            };
            modeloTabla.addRow(fila);
        }
    }

    private void abrirDialogoNuevaEvaluacion() {
        int index = comboCursos.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un curso primero.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Materias materiaSeleccionada = listaMisMaterias.get(index);

        JTextField txtNombre = new JTextField();
        JTextField txtPorcentaje = new JTextField();

        // Corregido: Sin campo de descripción
        Object[] campos = {
                "Nombre de la Evaluación (Ej. Parcial 1):", txtNombre,
                "Porcentaje sobre nota final (Ej. 25.0):", txtPorcentaje
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos, "Programar Nueva Evaluación", JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                Evaluaciones nuevaEval = new Evaluaciones();

                // Mapeo exacto según tu entidad Evaluaciones
                nuevaEval.setIdMateria(materiaSeleccionada.getIdMateria());
                nuevaEval.setIdProfesor(perfilProfesor.getIdProfesor()); // AÑADIDO: Requerido por tu entidad
                nuevaEval.setNombre(txtNombre.getText().trim());
                nuevaEval.setPorcentaje(Double.parseDouble(txtPorcentaje.getText().trim()));

                // AÑADIDO: Generar la fecha actual automáticamente para MySQL
                nuevaEval.setFecha(new java.sql.Date(System.currentTimeMillis()));

                boolean exito = docenteService.crearEvaluacion(nuevaEval);
                if (exito) {
                    JOptionPane.showMessageDialog(this, "Evaluación guardada exitosamente.");
                    cargarEvaluacionesDelCursoSeleccionado();
                } else {
                    JOptionPane.showMessageDialog(this, "El porcentaje es inválido o hubo un error al guardar.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El porcentaje debe ser numérico (Ej. 20.5).", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}