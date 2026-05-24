package capa_Presentacion.estudiante_GUI;

import capa_Logica.servicios.EstudianteService;
import capa_Datos.entidades.Matriculas;
import capa_Datos.entidades.Materias;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelMisMateriasEstudiante extends JPanel {
    private JTable tablaMaterias;
    private DefaultTableModel modeloTabla;
    private EstudianteService estudianteService = new EstudianteService();
    private int idEstudianteActual;

    public PanelMisMateriasEstudiante(int idEstudiante) {
        this.idEstudianteActual = idEstudiante;
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitulo = new JLabel("Mis Materias Matriculadas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        String[] columnas = {"ID Matricula", "ID Materia", "Estado", "Fecha"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaMaterias = new JTable(modeloTabla);
        tablaMaterias.setRowHeight(30);
        JScrollPane scrollTabla = new JScrollPane(tablaMaterias);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAcciones.setBackground(Color.WHITE);
        JButton btnCancelar = new JButton("Cancelar Materia");
        btnCancelar.setBackground(new Color(220, 53, 69));
        btnCancelar.setForeground(Color.WHITE);

        btnCancelar.addActionListener(e -> procesarCancelacion());
        panelAcciones.add(btnCancelar);

        add(lblTitulo, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);

        cargarMaterias();
    }

    private void cargarMaterias() {
        modeloTabla.setRowCount(0);
        List<Matriculas> misMatriculas = estudianteService.verMisMateriasMatriculadas(idEstudianteActual);

        for (Matriculas m : misMatriculas) {
            Object[] fila = {
                    m.getIdMatricula(),
                    m.getIdMateria(), // Si tuvieras un join, aquí iría el nombre. Por ahora es el ID.
                    m.getEstado(),
                    m.getFechaMatricula()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void procesarCancelacion() {
        int fila = tablaMaterias.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una materia de la tabla para cancelar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idMatricula = (int) tablaMaterias.getValueAt(fila, 0);
        String estado = (String) tablaMaterias.getValueAt(fila, 2);

        if (!"ACTIVA".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this, "Solo se pueden cancelar materias en estado ACTIVA.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Esta seguro de cancelar esta materia?", "Confirmar Cancelacion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean exito = estudianteService.cancelarMateria(idMatricula);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Materia cancelada exitosamente.");
                cargarMaterias();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo cancelar la materia.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}