package capa_Presentacion.docente_GUI;

import capa_Logica.servicios.DocenteService;
import capa_Datos.entidades.Materias;
import capa_Datos.entidades.Profesores;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelMisCursosDocente extends JPanel {
    private JTable tablaCursos;
    private DefaultTableModel modeloTabla;
    private final DocenteService docenteService = new DocenteService();
    private Profesores perfilProfesor;

    public PanelMisCursosDocente(Usuarios usuarioLogueado) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Cargar el perfil del profesor operativo
        this.perfilProfesor = docenteService.obtenerPerfilProfesor(usuarioLogueado.getIdUsuario());

        // 2. HEADER
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Mis Cursos Asignados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel lblSubtitulo = new JLabel("Semestre Académico Actual");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(Color.GRAY);

        panelHeader.add(lblTitulo, BorderLayout.NORTH);
        panelHeader.add(lblSubtitulo, BorderLayout.SOUTH);

        // 3. TABLA DE DATOS
        String[] columnas = {"ID Materia", "Código", "Nombre de la Asignatura", "Créditos"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; } // Tabla de solo lectura
        };

        tablaCursos = new JTable(modeloTabla);
        tablaCursos.setRowHeight(30);
        tablaCursos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaCursos.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaCursos);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);

        // 4. CARGAR DATOS
        cargarMisCursos();
    }

    private void cargarMisCursos() {
        if (perfilProfesor == null) {
            JOptionPane.showMessageDialog(this, "Error: No se encontró el perfil de docente asociado a este usuario.", "Error de Perfil", JOptionPane.ERROR_MESSAGE);
            return;
        }

        modeloTabla.setRowCount(0);
        List<Materias> misMaterias = docenteService.listarMisCursos(perfilProfesor.getIdProfesor());

        if (misMaterias != null) {
            for (Materias mat : misMaterias) {
                Object[] fila = {
                        mat.getIdMateria(),
                        mat.getCodigo(),
                        mat.getNombre(),
                        mat.getCreditos()
                };
                modeloTabla.addRow(fila);
            }
        }
    }
}