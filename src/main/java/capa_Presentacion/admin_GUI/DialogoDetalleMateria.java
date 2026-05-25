package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Materias;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Estudiantes;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DialogoDetalleMateria extends JDialog {
    private JTextField txtNombre, txtCodigo, txtCreditos;
    private JTextArea txtDescripcion;
    private DefaultTableModel modeloAlumnos, modeloPrerrequisitos;
    private JComboBox<String> comboMateriasDisponibles;
    private JLabel lblProfesor;
    private JButton btnGuardar, btnAgregarPrerrequisito, btnRemoverPrerrequisito;

    private AdministradorService adminService = new AdministradorService();
    private Materias materia;

    public DialogoDetalleMateria(Window padre, int idMateria) {
        super(padre, "Configuracion y Detalles de Asignatura", Dialog.ModalityType.APPLICATION_MODAL);
        this.materia = adminService.buscarMateriaPorId(idMateria);

        setSize(700, 600);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(10, 10));

        // Panel Izquierdo: Formulario de edición basico
        JPanel panelIzquierdo = new JPanel(new GridLayout(5, 1, 5, 5));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelIzquierdo.setPreferredSize(new Dimension(280, 0));

        txtNombre = new JTextField(materia.getNombre());
        txtCodigo = new JTextField(materia.getCodigo());
        txtCreditos = new JTextField(String.valueOf(materia.getCreditos()));
        txtDescripcion = new JTextArea(materia.getDescripcion());

        panelIzquierdo.add(new JLabel("Codigo:"));
        panelIzquierdo.add(txtCodigo);
        panelIzquierdo.add(new JLabel("Nombre Asignatura:"));
        panelIzquierdo.add(txtNombre);
        panelIzquierdo.add(new JLabel("Creditos:"));
        panelIzquierdo.add(txtCreditos);

        // Panel Derecho: Listas Cruzadas (Profesor, Alumnos, Prerrequisitos)
        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblProfesor = new JLabel("Docente asignado: Sin Profesor");
        List<Profesores> profes = adminService.obtenerProfesoresDeMateria(materia.getIdMateria());
        if (!profes.isEmpty()) {
            lblProfesor.setText("Docente asignado: ID Profesor " + profes.get(0).getIdProfesor());
        }
        panelDerecho.add(lblProfesor);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 10)));

        // Tabla Alumnos Matriculados
        panelDerecho.add(new JLabel("Estudiantes Inscritos Activos:"));
        modeloAlumnos = new DefaultTableModel(new String[]{"ID Estudiante", "Codigo"}, 0);
        JTable tablaAlumnos = new JTable(modeloAlumnos);
        panelDerecho.add(new JScrollPane(tablaAlumnos));
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));

        // Sección Prerrequisitos
        panelDerecho.add(new JLabel("Prerrequisitos Academicos:"));
        modeloPrerrequisitos = new DefaultTableModel(new String[]{"ID", "Nombre Requisito"}, 0);
        JTable tablaPrereq = new JTable(modeloPrerrequisitos);
        panelDerecho.add(new JScrollPane(tablaPrereq));

        // Panel de control para agregar nuevos prerrequisitos
        JPanel panelControlesPrereq = new JPanel(new FlowLayout(FlowLayout.LEFT));
        comboMateriasDisponibles = new JComboBox<>();
        btnAgregarPrerrequisito = new JButton("Asignar");
        btnRemoverPrerrequisito = new JButton("Quitar");
        panelControlesPrereq.add(comboMateriasDisponibles);
        panelControlesPrereq.add(btnAgregarPrerrequisito);
        panelControlesPrereq.add(btnRemoverPrerrequisito);
        panelDerecho.add(panelControlesPrereq);

        // Cargar listas
        cargarAlumnos();
        cargarPrerrequisitos();
        cargarComboMaterias();

        // Botonera de salida
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Actualizar Materia");
        panelSur.add(btnGuardar);

        add(panelIzquierdo, BorderLayout.WEST);
        add(panelDerecho, BorderLayout.CENTER);
        add(panelSur, BorderLayout.SOUTH);

        // Listeners
        btnGuardar.addActionListener(e -> actualizarDatosMateria());
        btnAgregarPrerrequisito.addActionListener(e -> agregarPrerrequisitoFlujo());
        btnRemoverPrerrequisito.addActionListener(e -> removerPrerrequisitoFlujo(tablaPrereq));
    }

    private void cargarAlumnos() {
        modeloAlumnos.setRowCount(0);
        List<Estudiantes> lista = adminService.obtenerEstudiantesInscritosEnMateria(materia.getIdMateria());
        for (Estudiantes est : lista) {
            modeloAlumnos.addRow(new Object[]{est.getIdEstudiante(), est.getCodigoEstudiantil()});
        }
    }

    private void cargarPrerrequisitos() {
        modeloPrerrequisitos.setRowCount(0);
        List<Materias> lista = adminService.obtenerPrerrequisitosDeMateria(materia.getIdMateria());
        for (Materias m : lista) {
            modeloPrerrequisitos.addRow(new Object[]{m.getIdMateria(), m.getNombre()});
        }
    }

    private void cargarComboMaterias() {
        comboMateriasDisponibles.removeAllItems();
        List<Materias> todas = adminService.listarMaterias();
        for (Materias m : todas) {
            if (m.getIdMateria() != materia.getIdMateria()) {
                comboMateriasDisponibles.addItem(m.getIdMateria() + " - " + m.getNombre());
            }
        }
    }

    private void agregarPrerrequisitoFlujo() {
        String item = (String) comboMateriasDisponibles.getSelectedItem();
        if (item == null) return;
        int idReq = Integer.parseInt(item.split(" - ")[0]);

        boolean exito = adminService.establecerPrerrequisito(materia.getIdMateria(), idReq);
        if (exito) {
            cargarPrerrequisitos();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo asignar el prerrequisito.");
        }
    }

    private void removerPrerrequisitoFlujo(JTable tabla) {
        int fila = tabla.getSelectedRow();
        if (fila == -1) return;
        int idReq = (int) modeloPrerrequisitos.getValueAt(fila, 0);

        adminService.eliminarPrerrequisito(materia.getIdMateria(), idReq);
        cargarPrerrequisitos();
    }

    private void actualizarDatosMateria() {
        try {
            materia.setCodigo(txtCodigo.getText().trim());
            materia.setNombre(txtNombre.getText().trim());
            materia.setCreditos(Integer.parseInt(txtCreditos.getText().trim()));
            materia.setDescripcion(txtDescripcion.getText().trim());

            if (adminService.actualizarMateria(materia)) {
                JOptionPane.showMessageDialog(this, "Materia modificada con exito.");
                dispose();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Creditos debe ser un entero.", "Formato invalido", JOptionPane.ERROR_MESSAGE);
        }
    }
}