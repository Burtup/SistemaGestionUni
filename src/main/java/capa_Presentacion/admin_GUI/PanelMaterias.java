package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Materias;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelMaterias extends JPanel {
    private JTable tablaMaterias;
    private DefaultTableModel modeloTabla;
    private JButton btnDefinirMalla;

    // Inyectamos el servicio del administrador
    private AdministradorService adminService = new AdministradorService();

    public PanelMaterias() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Catálogo de Materias del Sistema");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnDefinirMalla = new JButton("Configurar Prerrequisitos");
        btnDefinirMalla.setBackground(new Color(23, 162, 184));
        btnDefinirMalla.setForeground(Color.WHITE);
        btnDefinirMalla.setFocusPainted(false);

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnDefinirMalla, BorderLayout.EAST);

        String[] columnas = {"ID", "Código", "Nombre de la Materia", "Créditos", "Descripción"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaMaterias = new JTable(modeloTabla);
        tablaMaterias.setRowHeight(30);
        tablaMaterias.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaMaterias.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaMaterias);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);
        add(scrollTabla, BorderLayout.CENTER);

        // Llamamos al método de carga real
        cargarDatosMaterias();
    }

    private void cargarDatosMaterias() {
        modeloTabla.setRowCount(0); // Limpiar datos estáticos previos
        List<Materias> listaMaterias = adminService.listarMaterias();

        if (listaMaterias != null) {
            for (Materias mat : listaMaterias) {
                Object[] fila = {
                        mat.getIdMateria(),
                        mat.getCodigo(),
                        mat.getNombre(),
                        mat.getCreditos(),
                        mat.getDescripcion() != null ? mat.getDescripcion() : "Sin descripción"
                };
                modeloTabla.addRow(fila);
            }
        }
    }
}