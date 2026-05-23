package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Usuarios;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class PanelUsuarios extends JPanel {
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadirUsuario;
    private TableRowSorter<DefaultTableModel> clasificadorTabla;

    private final AdministradorService adminService = new AdministradorService();
    private static final String PLACEHOLDER_BUSQUEDA = " Buscar por ID, Nombre o Correo institucional...";

    public PanelUsuarios() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // =====================================================================
        // 1. HEADER
        // =====================================================================
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Administración del Sistema: Usuarios");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAñadirUsuario = new JButton("+ Registrar Usuario");
        btnAñadirUsuario.setBackground(new Color(40, 167, 69));
        btnAñadirUsuario.setForeground(Color.WHITE);
        btnAñadirUsuario.setFocusPainted(false);
        btnAñadirUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // EVENTO: Disparar el formulario de inserción
        btnAñadirUsuario.addActionListener(e -> abrirDialogoAgregarUsuario());

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAñadirUsuario, BorderLayout.EAST);

        // =====================================================================
        // 2. FILTROS Y BÚSQUEDA DINÁMICA
        // =====================================================================
        JPanel panelFiltros = new JPanel();
        panelFiltros.setLayout(new BoxLayout(panelFiltros, BoxLayout.Y_AXIS));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        txtBuscar = new JTextField(PLACEHOLDER_BUSQUEDA);
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscar.setForeground(Color.GRAY);
        txtBuscar.setPreferredSize(new Dimension(800, 35));
        txtBuscar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        // Control del Placeholder
        txtBuscar.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtBuscar.getText().equals(PLACEHOLDER_BUSQUEDA)) {
                    txtBuscar.setText("");
                    txtBuscar.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (txtBuscar.getText().trim().isEmpty()) {
                    txtBuscar.setText(PLACEHOLDER_BUSQUEDA);
                    txtBuscar.setForeground(Color.GRAY);
                }
            }
        });

        // Filtrado en caliente al teclear
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = txtBuscar.getText();
                if (texto.equals(PLACEHOLDER_BUSQUEDA) || texto.trim().isEmpty()) {
                    clasificadorTabla.setRowFilter(null);
                } else {
                    clasificadorTabla.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });

        JPanel filaFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaFiltros.setBackground(Color.WHITE);
        filaFiltros.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnTodos = new JButton("Ver Todos");
        btnTodos.addActionListener(e -> clasificadorTabla.setRowFilter(null));

        JButton btnActivos = new JButton("Activos");
        btnActivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Activo$", 5))); // Columna 5

        JButton btnInactivos = new JButton("Inactivos");
        btnInactivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Inactivo$", 5)));

        filaFiltros.add(btnTodos);
        filaFiltros.add(btnActivos);
        filaFiltros.add(btnInactivos);

        panelFiltros.add(txtBuscar);
        panelFiltros.add(filaFiltros);

        // =====================================================================
        // 3. TABLA DE DATOS
        // =====================================================================
        String[] columnas = {"ID", "Nombres", "Apellidos", "Correo Institucional", "Roles", "Estado", "Acciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setRowHeight(30);
        tablaUsuarios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        clasificadorTabla = new TableRowSorter<>(modeloTabla);
        tablaUsuarios.setRowSorter(clasificadorTabla);

        JScrollPane scrollTabla = new JScrollPane(tablaUsuarios);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelFiltros, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // 4. CARGA INICIAL
        cargarDatosUsuarios();
    }

    public void cargarDatosUsuarios() {
        modeloTabla.setRowCount(0);
        List<Usuarios> listaUsuarios = adminService.listarTodosLosUsuarios();

        if (listaUsuarios != null) {
            for (Usuarios usu : listaUsuarios) {
                // Placeholder temporal para la concatenación de nombres de roles
                String rolesStr = "Asignado";

                Object[] fila = {
                        usu.getIdUsuario(),
                        usu.getNombre(),
                        usu.getApellido(),
                        usu.getCorreo(),
                        rolesStr,
                        usu.getEstado() ? "Activo" : "Inactivo",
                        "Gestionar"
                };
                modeloTabla.addRow(fila);
            }
        }
    }

    // =====================================================================
    // FORMULARIO EMERGENTE MODAL (JDialog)
    // =====================================================================
    private void abrirDialogoAgregarUsuario() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Registrar Nuevo Usuario Base", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(450, 430);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JTextField txtNombre = new JTextField();
        JTextField txtApellido = new JTextField();
        JTextField txtCorreo = new JTextField("@universidad.edu.co");
        JPasswordField txtPassword = new JPasswordField();

        panelForm.add(new JLabel("Nombres:")); panelForm.add(txtNombre);
        panelForm.add(new JLabel("Apellidos:")); panelForm.add(txtApellido);
        panelForm.add(new JLabel("Correo Institucional:")); panelForm.add(txtCorreo);
        panelForm.add(new JLabel("Contraseña Temporal:")); panelForm.add(txtPassword);

        // Sección de selección de roles (Multiselección)
        JPanel panelRolesContainer = new JPanel(new BorderLayout());
        panelRolesContainer.setBorder(BorderFactory.createTitledBorder(" Asignación de Roles Iniciales "));

        JPanel panelCheckboxes = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JCheckBox chkAdmin = new JCheckBox("Administrador");
        JCheckBox chkDocente = new JCheckBox("Docente");
        JCheckBox chkEstudiante = new JCheckBox("Estudiante");

        panelCheckboxes.add(chkAdmin);
        panelCheckboxes.add(chkDocente);
        panelCheckboxes.add(chkEstudiante);
        panelRolesContainer.add(panelCheckboxes, BorderLayout.CENTER);

        // Agrupación central
        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(panelForm, BorderLayout.NORTH);
        panelCentro.add(panelRolesContainer, BorderLayout.CENTER);

        // Botones Inferiores
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Registrar Usuario");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.setBackground(new Color(40, 167, 69));
        btnGuardar.setForeground(Color.WHITE);

        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnGuardar);

        dialogo.add(panelCentro, BorderLayout.CENTER);
        dialogo.add(panelAcciones, BorderLayout.SOUTH);

        // LÓGICA DE PERSISTENCIA DIRECTA
        btnGuardar.addActionListener(e -> {
            // 1. Armamos la entidad limpia
            Usuarios nuevoUsu = new Usuarios();
            nuevoUsu.setNombre(txtNombre.getText().trim());
            nuevoUsu.setApellido(txtApellido.getText().trim());
            nuevoUsu.setCorreo(txtCorreo.getText().trim());
            nuevoUsu.setPasswordHash(new String(txtPassword.getPassword()));
            nuevoUsu.setEstado(true);

            // 2. Evaluamos qué roles seleccionó el operador
            List<Integer> rolesSeleccionados = new ArrayList<>();
            if (chkAdmin.isSelected()) rolesSeleccionados.add(1);      // ID Rol Admin = 1
            if (chkDocente.isSelected()) rolesSeleccionados.add(2);    // ID Rol Docente = 2
            if (chkEstudiante.isSelected()) rolesSeleccionados.add(3); // ID Rol Estudiante = 3

            if (rolesSeleccionados.isEmpty()) {
                JOptionPane.showMessageDialog(dialogo, " Debe seleccionar al menos un rol para el usuario.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 3. Enviamos a la regla de negocio del administrador
            boolean exito = adminService.registrarNuevoUsuario(nuevoUsu, rolesSeleccionados);

            if (exito) {
                JOptionPane.showMessageDialog(dialogo, "Usuario e ID de roles persistidos correctamente.");
                cargarDatosUsuarios(); // Refrescar vista
                dialogo.dispose();
            } else {
                JOptionPane.showMessageDialog(dialogo, "❌ Error de validación interna.\nVerifique el dominio del correo institucional o longitud de clave mínima.", "Error de Datos", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());
        dialogo.setVisible(true);
    }
}