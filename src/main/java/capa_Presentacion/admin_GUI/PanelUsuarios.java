package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelUsuarios extends JPanel {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadirUsuario;

    private AdministradorService adminService = new AdministradorService();

    public PanelUsuarios() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Administración del Sistema: Usuarios");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAñadirUsuario = new JButton("+ Registrar Usuario");
        btnAñadirUsuario.setBackground(new Color(40, 167, 69));
        btnAñadirUsuario.setForeground(Color.WHITE);
        btnAñadirUsuario.setFocusPainted(false);

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAñadirUsuario, BorderLayout.EAST);

        // Búsqueda y Filtros
        JPanel panelFiltros = new JPanel();
        panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        txtBuscar = new JTextField(" Buscar por ID, Nombre o Correo institucional...");
        txtBuscar.setPreferredSize(new Dimension(800, 35));
        txtBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaFiltros.setBackground(Color.WHITE);
        filaFiltros.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        String[] filtrosRoles = {"Todos", "Administradores", "Profesores", "Estudiantes"};
        for (String f : filtrosRoles) {
            JButton btnFiltro = new JButton(f);
            btnFiltro.setBackground(new Color(240, 242, 245));
            filaFiltros.add(btnFiltro);
        }

        panelFiltros.add(txtBuscar);
        panelFiltros.add(filaFiltros);

        // Tabla
        String[] columnas = {"ID", "Nombres", "Apellidos", "Correo Institucional", "Roles", "Estado", "Acciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(30);
        tablaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollTabla = new JScrollPane(tablaUsuarios);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelFiltros, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // CARGAR DATOS
        cargarDatosUsuarios();
    }

    private void cargarDatosUsuarios() {
        modeloTabla.setRowCount(0);
        List<Usuarios> listaUsuarios = adminService.listarTodosLosUsuarios();

        if (listaUsuarios != null) {
            for (Usuarios usu : listaUsuarios) {

                //TODO: Necesito crear un método en tu AdministradorService que consulte la tabla
                // intermedia "usuario_roles" y "roles". Por ahora un placeholder.
                String rolesStr = "Ver Roles (Pendiente)";

                Object[] fila = {
                        usu.getIdUsuario(),
                        usu.getNombre(),
                        usu.getApellido(),
                        usu.getCorreo(),
                        rolesStr,
                        usu.getEstado() ? "Activo" : "Inactivo", // retorna ooolean? checkear
                        "Editar"
                };
                modeloTabla.addRow(fila);
            }
        }
    }
}