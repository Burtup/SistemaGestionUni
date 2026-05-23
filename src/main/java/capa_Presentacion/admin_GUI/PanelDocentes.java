package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelDocentes extends JPanel {
    private JTable tablaDocentes;
    private DefaultTableModel modeloTabla;
    private JButton btnAsignarMateria;

    // Inyectamos el servicio del administrador
    private AdministradorService adminService = new AdministradorService();

    public PanelDocentes() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Plantilla Docente y Asignaciones Académicas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAsignarMateria = new JButton("Asignar Materia a Docente");
        btnAsignarMateria.setBackground(new Color(108, 117, 125));
        btnAsignarMateria.setForeground(Color.WHITE);
        btnAsignarMateria.setFocusPainted(false);

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAsignarMateria, BorderLayout.EAST);

        String[] columnas = {"ID Docente", "Código", "Nombre del Profesor", "Especialidad", "Título Académico", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaDocentes = new JTable(modeloTabla);
        tablaDocentes.setRowHeight(30);
        tablaDocentes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaDocentes.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaDocentes);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);

        // Llamamos al método de carga real
        cargarDatosDocentes();
    }

    private void cargarDatosDocentes() {
        modeloTabla.setRowCount(0); // Limpiar datos de prueba
        List<Profesores> listaProfesores = adminService.listarProfesores();

        if (listaProfesores != null) {
            for (Profesores prof : listaProfesores) {
                // Cruzamos el ID de usuario para traer los datos personales
                Usuarios usu = adminService.buscarUsuarioPorId(prof.getIdUsuario());

                if (usu != null) {
                    Object[] fila = {
                            prof.getIdProfesor(),
                            prof.getCodigoDocente(),
                            usu.getNombre() + " " + usu.getApellido(),
                            prof.getEspecialidad(),
                            prof.getTituloAcademico(),
                            usu.getEstado() ? "Activo" : "Inactivo"
                    };
                    modeloTabla.addRow(fila);
                }
            }
        }
    }
}