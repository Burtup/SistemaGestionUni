package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Estudiantes;
import capa_Datos.entidades.Materias;
import capa_Datos.entidades.HistorialAcademico;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DialogoDetalleEstudiante extends JDialog {
    private JTextField txtCodigo, txtSemestre, txtPromedio;
    private DefaultTableModel modeloCursando, modeloHistorial;
    private AdministradorService adminService = new AdministradorService();
    private Estudiantes estudiante;

    public DialogoDetalleEstudiante(Window padre, int idEstudiante) {
        super(padre, "Ficha Academica del Estudiante", Dialog.ModalityType.APPLICATION_MODAL);
        this.estudiante = adminService.buscarEstudiantePorId(idEstudiante);

        setSize(750, 600);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(10, 10));

        // Panel superior: Información del perfil del estudiante
        JPanel panelPerfil = new JPanel(new GridLayout(2, 3, 10, 10));
        panelPerfil.setBorder(BorderFactory.createTitledBorder("Informacion de Matricula"));

        txtCodigo = new JTextField(estudiante.getCodigoEstudiantil());
        txtSemestre = new JTextField(String.valueOf(estudiante.getSemestre()));
        txtPromedio = new JTextField(String.valueOf(estudiante.getPromedioGeneral()));
        txtPromedio.setEditable(false); // El promedio lo calcula el sistema

        panelPerfil.add(new JLabel("Codigo Universitario:"));
        panelPerfil.add(new JLabel("Semestre de Ubicacion:"));
        panelPerfil.add(new JLabel("Promedio Ponderado:"));
        panelPerfil.add(txtCodigo);
        panelPerfil.add(txtSemestre);
        panelPerfil.add(txtPromedio);

        // Panel central: Listas de asignaturas y registros
        JPanel panelTablas = new JPanel(new GridLayout(2, 1, 10, 10));
        panelTablas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Subpanel 1: Materias Cursando Actualmente
        JPanel panelCursando = new JPanel(new BorderLayout());
        panelCursando.add(new JLabel("Materias Inscritas en el Periodo Vigente:"), BorderLayout.NORTH);
        modeloCursando = new DefaultTableModel(new String[]{"ID Materia", "Nombre Asignatura"}, 0);
        panelCursando.add(new JScrollPane(new JTable(modeloCursando)), BorderLayout.CENTER);

        // Subpanel 2: Sábana Histórica de Notas
        JPanel panelHistorial = new JPanel(new BorderLayout());
        panelHistorial.add(new JLabel("Sabana de Notas Historica (Semestres Anteriores):"), BorderLayout.NORTH);
        modeloHistorial = new DefaultTableModel(new String[]{"ID Registro", "ID Materia", "Nota Final", "Estado"}, 0);
        panelHistorial.add(new JScrollPane(new JTable(modeloHistorial)), BorderLayout.CENTER);

        panelTablas.add(panelCursando);
        panelTablas.add(panelHistorial);

        // Botonera de acciones de actualización
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Actualizar Registro Academico");
        JButton btnCerrar = new JButton("Cerrar");
        panelSur.add(btnCerrar);
        panelSur.add(btnGuardar);

        add(panelPerfil, BorderLayout.NORTH);
        add(panelTablas, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);

        // Cargar Datos Relacionales Orquestados
        cargarMateriasActivas();
        cargarHistorialNivelacion();

        // Listeners
        btnCerrar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> actualizarDatosEstudiante());
    }

    private void cargarMateriasActivas() {
        modeloCursando.setRowCount(0);
        List<Materias> activas = adminService.obtenerMateriasCursadasPorEstudiante(estudiante.getIdEstudiante());
        for (Materias m : activas) {
            modeloCursando.addRow(new Object[]{m.getIdMateria(), m.getNombre()});
        }
    }

    private void cargarHistorialNivelacion() {
        modeloHistorial.setRowCount(0);
        List<HistorialAcademico> totalHistorial = adminService.obtenerHistorialCompleto();
        for (HistorialAcademico ha : totalHistorial) {
            if (ha.getIdEstudiante() == estudiante.getIdEstudiante()) {
                modeloHistorial.addRow(new Object[]{ha.getIdHistorial(), ha.getIdMateria(), ha.getNotaFinal(), ha.getEstado()});
            }
        }
    }

    private void actualizarDatosEstudiante() {
        try {
            estudiante.setCodigoEstudiantil(txtCodigo.getText().trim());
            estudiante.setSemestre(Integer.parseInt(txtSemestre.getText().trim()));

            if (adminService.actualizarEstudiante(estudiante)) {
                JOptionPane.showMessageDialog(this, "Informacion academica del estudiante actualizada.");
                dispose();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El semestre debe ser un valor numerico.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}