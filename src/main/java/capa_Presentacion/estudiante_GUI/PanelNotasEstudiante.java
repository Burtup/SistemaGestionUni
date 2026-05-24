package capa_Presentacion.estudiante_GUI;

import capa_Logica.servicios.EstudianteService;
import capa_Datos.entidades.Notas;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelNotasEstudiante extends JPanel {
    private JTable tablaNotas;
    private DefaultTableModel modeloTabla;
    private EstudianteService estudianteService = new EstudianteService();
    private int idEstudianteActual;

    public PanelNotasEstudiante(int idEstudiante) {
        this.idEstudianteActual = idEstudiante;
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Mis Calificaciones Parciales");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        String[] columnas = {"ID Nota", "ID Evaluacion", "Calificacion"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaNotas = new JTable(modeloTabla);
        tablaNotas.setRowHeight(30);
        JScrollPane scrollTabla = new JScrollPane(tablaNotas);

        add(lblTitulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);

        cargarNotas();
    }

    private void cargarNotas() {
        modeloTabla.setRowCount(0);
        List<Notas> misNotas = estudianteService.verMisNotasParciales(idEstudianteActual);

        for (Notas n : misNotas) {
            Object[] fila = {
                    n.getIdNota(),
                    n.getIdEvaluacion(),
                    n.getNota()
            };
            modeloTabla.addRow(fila);
        }
    }
}