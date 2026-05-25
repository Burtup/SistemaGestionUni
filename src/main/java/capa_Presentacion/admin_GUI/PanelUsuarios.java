package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Usuarios;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class PanelUsuarios extends JPanel {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTablaUsuarios;
    private JTextField txtBuscar;
    private AdministradorService adminService = new AdministradorService();

    public PanelUsuarios() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // Barra superior de búsqueda
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.setBackground(Color.WHITE);
        panelSuperior.add(new JLabel("Buscar usuario (Nombre o Correo):"));
        txtBuscar = new JTextField(20);
        panelSuperior.add(txtBuscar);
        add(panelSuperior, BorderLayout.NORTH);

        // Configuración de Tabla
        String[] columnas = {"ID", "Nombre", "Apellido", "Correo"};
        modeloTablaUsuarios = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaUsuarios = new JTable(modeloTablaUsuarios);
        tablaUsuarios.setRowHeight(25);
        add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        // Inicializar Eventos
        configurarBuscadorDinamico();
        configurarDobleClicTabla();

        cargarTablaPrincipal();
    }

    private void cargarTablaPrincipal() {
        modeloTablaUsuarios.setRowCount(0);
        List<Usuarios> lista = adminService.listarTodosLosUsuarios();
        for (Usuarios u : lista) {
            modeloTablaUsuarios.addRow(new Object[]{u.getIdUsuario(), u.getNombre(), u.getApellido(), u.getCorreo()});
        }
    }

    private void configurarBuscadorDinamico() {
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String filtro = txtBuscar.getText().toLowerCase().trim();
                List<Usuarios> todos = adminService.listarTodosLosUsuarios();

                modeloTablaUsuarios.setRowCount(0);
                for (Usuarios u : todos) {
                    if (u.getNombre().toLowerCase().contains(filtro) ||
                            u.getApellido().toLowerCase().contains(filtro) ||
                            u.getCorreo().toLowerCase().contains(filtro)) {
                        modeloTablaUsuarios.addRow(new Object[]{u.getIdUsuario(), u.getNombre(), u.getApellido(), u.getCorreo()});
                    }
                }
            }
        });
    }

    private void configurarDobleClicTabla() {
        tablaUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaUsuarios.getSelectedRow();
                    if (fila != -1) {
                        int idUsuario = (int) tablaUsuarios.getValueAt(fila, 0);
                        Window ancestro = SwingUtilities.getWindowAncestor(PanelUsuarios.this);

                        // Abrir diálogo de edición de usuario y roles
                        DialogoDetalleUsuario dialogo = new DialogoDetalleUsuario(ancestro, idUsuario);
                        dialogo.setVisible(true);

                        cargarTablaPrincipal(); // Refrescar cambios
                    }
                }
            }
        });
    }
}