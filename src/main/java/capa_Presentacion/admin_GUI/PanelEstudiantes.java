package capa_Presentacion.admin_GUI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanelEstudiantes extends JPanel {
    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadir;

    public PanelEstudiantes() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. HEADER DEL PANEL (Título y botón añadir)
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Panel de Administración de Alumnos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAñadir = new JButton("+ Añadir Nuevo Estudiante");
        btnAñadir.setBackground(new Color(59, 89, 152)); // Azul oscuro
        btnAñadir.setForeground(Color.WHITE);
        btnAñadir.setFocusPainted(false);

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAñadir, BorderLayout.EAST);

        // 2. PANEL DE BÚSQUEDA Y FILTROS
        JPanel panelFiltros = new JPanel();
        panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        txtBuscar = new JTextField(" Buscar Estudiante por Nombre Completo, ID o Correo...");
        txtBuscar.setPreferredSize(new Dimension(800, 35));
        txtBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        // Botones de filtro simulados (pueden ser JToggleButton en el futuro)
        JPanel filaBotonesFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaBotonesFiltro.setBackground(Color.WHITE);
        filaBotonesFiltro.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        String[] filtros = {"Ver Todos (1000)", "Filtrar por Semestre", "Estado Activo", "Estado Inactivo"};
        for (String f : filtros) {
            JButton btnFiltro = new JButton(f);
            btnFiltro.setBackground(new Color(240, 242, 245));
            btnFiltro.setFocusPainted(false);
            filaBotonesFiltro.add(btnFiltro);
        }

        panelFiltros.add(txtBuscar);
        panelFiltros.add(filaBotonesFiltro);

        // 3. TABLA DE DATOS
        // Definimos las columnas basados en tu DB (Estudiantes unida con Usuarios)
        String[] columnas = {"ID", "Nombre Completo", "Código", "Email", "Semestre", "Promedio", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Evita que editen dando doble clic
            }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setRowHeight(30);
        tablaEstudiantes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaEstudiantes.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaEstudiantes);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        // Llenado de datos de prueba (Mock)
        modeloTabla.addRow(new Object[]{"101", "Juan Carlos Pérez", "EST-001", "j.perez@uni.edu", "3", "4.5", "Activo"});
        modeloTabla.addRow(new Object[]{"102", "Ana Laura García", "EST-002", "a.garcia@uni.edu", "5", "3.8", "Activo"});
        modeloTabla.addRow(new Object[]{"103", "Pedro Sánchez", "EST-003", "p.sanchez@uni.edu", "2", "4.1", "Inactivo"});

        // ENSAMBLAR EL PANEL COMPLETO
        add(panelHeader, BorderLayout.NORTH);
        add(panelFiltros, BorderLayout.CENTER);

        // Empaquetar filtros al norte y la tabla en el centro para que tome el resto del espacio
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelFiltros, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);
    }
}