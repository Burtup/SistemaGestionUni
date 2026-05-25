package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Estudiantes;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelEstudiantes extends JPanel {
    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTablaEstudiantes;
    private JTextField txtBuscar;
    private AdministradorService adminService = new AdministradorService();

    public PanelEstudiantes() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.setBackground(Color.WHITE);
        panelSuperior.add(new JLabel("Filtrar Estudiante (Codigo):"));
        txtBuscar = new JTextField(15);
        panelSuperior.add(txtBuscar);
        add(panelSuperior, BorderLayout.NORTH);

        String[] columnas = {"ID Estudiante", "ID Usuario", "Codigo Estudiantil", "Semestre Actual"};
        modeloTablaEstudiantes = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaEstudiantes = new JTable(modeloTablaEstudiantes);
        tablaEstudiantes.setRowHeight(25);
        add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);

        configurarBuscadorDinamico();
        configurarDobleClicTabla();

        cargarTablaPrincipal();
    }

    private void cargarTablaPrincipal() {
        modeloTablaEstudiantes.setRowCount(0);
        List<Estudiantes> lista = adminService.listarEstudiantes();
        for (Estudiantes e : lista) {
            modeloTablaEstudiantes.addRow(new Object[]{e.getIdEstudiante(), e.getIdUsuario(), e.getCodigoEstudiantil(), e.getSemestre()});
        }
    }

    private void configurarBuscadorDinamico() {
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String filtro = txtBuscar.getText().toLowerCase().trim();
                List<Estudiantes> todos = adminService.listarEstudiantes();

                modeloTablaEstudiantes.setRowCount(0);
                for (Estudiantes e : todos) {
                    if (e.getCodigoEstudiantil().toLowerCase().contains(filtro)) {
                        modeloTablaEstudiantes.addRow(new Object[]{e.getIdEstudiante(), e.getIdUsuario(), e.getCodigoEstudiantil(), e.getSemestre()});
                    }
                }
            }
        });
    }

    private void configurarDobleClicTabla() {
        tablaEstudiantes.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaEstudiantes.getSelectedRow();
                    if (fila != -1) {
                        int idEstudiante = (int) tablaEstudiantes.getValueAt(fila, 0);
                        Window ancestro = SwingUtilities.getWindowAncestor(PanelEstudiantes.this);

                        // Desplegar ficha académica completa
                        DialogoDetalleEstudiante dialogo = new DialogoDetalleEstudiante(ancestro, idEstudiante);
                        dialogo.setVisible(true);

                        cargarTablaPrincipal();
                    }
                }
            }
        });
    }
}