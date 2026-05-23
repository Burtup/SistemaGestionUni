package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Profesores;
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

public class PanelDocentes extends JPanel {
    private JTable tablaDocentes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadirProfesor;
    private TableRowSorter<DefaultTableModel> clasificadorTabla;

    private final AdministradorService adminService = new AdministradorService();
    private static final String PLACEHOLDER_BUSQUEDA = " Buscar Profesor por Nombre, Código o Especialidad...";

    public PanelDocentes() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // =====================================================================
        // 1. HEADER
        // =====================================================================
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Plantilla Docente y Asignaciones Académicas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAñadirProfesor = new JButton("+ Registrar Nuevo Profesor");
        btnAñadirProfesor.setBackground(new Color(108, 117, 125));
        btnAñadirProfesor.setForeground(Color.WHITE);
        btnAñadirProfesor.setFocusPainted(false);
        btnAñadirProfesor.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // EVENTO: Abrir formulario flotante para guardar docente
        btnAñadirProfesor.addActionListener(e -> abrirDialogoAgregarProfesor());

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAñadirProfesor, BorderLayout.EAST);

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

        // Lógica del Placeholder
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

        // Filtrado en tiempo real al teclear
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

        JPanel filaBotonesFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaBotonesFiltro.setBackground(Color.WHITE);
        filaBotonesFiltro.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton btnTodos = new JButton("Ver Todos");
        btnTodos.addActionListener(e -> clasificadorTabla.setRowFilter(null));

        JButton btnActivos = new JButton("Estado Activo");
        btnActivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Activo$", 5))); // Columna 5

        JButton btnInactivos = new JButton("Estado Inactivo");
        btnInactivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Inactivo$", 5)));

        filaBotonesFiltro.add(btnTodos);
        filaBotonesFiltro.add(btnActivos);
        filaBotonesFiltro.add(btnInactivos);

        panelFiltros.add(txtBuscar);
        panelFiltros.add(filaBotonesFiltro);

        // =====================================================================
        // 3. TABLA DE DATOS
        // =====================================================================
        String[] columnas = {"ID Docente", "Código", "Nombre del Profesor", "Especialidad", "Título Académico", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaDocentes = new JTable(modeloTabla);
        tablaDocentes.setRowHeight(30);
        tablaDocentes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaDocentes.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        clasificadorTabla = new TableRowSorter<>(modeloTabla);
        tablaDocentes.setRowSorter(clasificadorTabla);

        JScrollPane scrollTabla = new JScrollPane(tablaDocentes);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelFiltros, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // 4. CARGA INICIAL DESDE BD
        cargarDatosDocentes();
    }

    public void cargarDatosDocentes() {
        modeloTabla.setRowCount(0);
        List<Profesores> listaProfesores = adminService.listarProfesores();

        if (listaProfesores != null) {
            for (Profesores prof : listaProfesores) {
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

    // =====================================================================
    // FORMULARIO EMERGENTE MODAL (JDialog)
    // =====================================================================
    private void abrirDialogoAgregarProfesor() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Registrar Nuevo Docente", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(450, 480);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(7, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField txtNombre = new JTextField();
        JTextField txtApellido = new JTextField();
        JTextField txtCorreo = new JTextField("@universidad.edu.co");
        JPasswordField txtPassword = new JPasswordField();
        JTextField txtCodigoDocente = new JTextField();
        JTextField txtEspecialidad = new JTextField();
        JTextField txtTitulo = new JTextField();

        panelForm.add(new JLabel("Nombres:")); panelForm.add(txtNombre);
        panelForm.add(new JLabel("Apellidos:")); panelForm.add(txtApellido);
        panelForm.add(new JLabel("Correo Institucional:")); panelForm.add(txtCorreo);
        panelForm.add(new JLabel("Contraseña Temporal:")); panelForm.add(txtPassword);
        panelForm.add(new JLabel("Código Docente:")); panelForm.add(txtCodigoDocente);
        panelForm.add(new JLabel("Especialidad / Área:")); panelForm.add(txtEspecialidad);
        panelForm.add(new JLabel("Título Académico:")); panelForm.add(txtTitulo);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar Docente");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.setBackground(new Color(40, 167, 69));
        btnGuardar.setForeground(Color.WHITE);

        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnGuardar);

        dialogo.add(panelForm, BorderLayout.CENTER);
        dialogo.add(panelAcciones, BorderLayout.SOUTH);

        // LÓGICA DE GUARDADO
        btnGuardar.addActionListener(e -> {
            // 1. Armar entidad base Usuario
            Usuarios nuevoUsu = new Usuarios();
            nuevoUsu.setNombre(txtNombre.getText().trim());
            nuevoUsu.setApellido(txtApellido.getText().trim());
            nuevoUsu.setCorreo(txtCorreo.getText().trim());
            nuevoUsu.setPasswordHash(new String(txtPassword.getPassword()));
            nuevoUsu.setEstado(true);

            // 2. Armar entidad secundaria Profesor
            Profesores nuevoProf = new Profesores();
            nuevoProf.setCodigoDocente(txtCodigoDocente.getText().trim());
            nuevoProf.setEspecialidad(txtEspecialidad.getText().trim());
            nuevoProf.setTituloAcademico(txtTitulo.getText().trim());

            // El rol de Profesor suele mapearse como ID = 2 en las tablas
            List<Integer> roles = new ArrayList<>();
            roles.add(2);

            // 3. Enviar al mét-odo unificado
            boolean exito = adminService.registrarYVincularProfesor(nuevoUsu, nuevoProf, roles);

            if (exito) {
                JOptionPane.showMessageDialog(dialogo, "Profesor registrado y asignado de forma exitosa.");
                cargarDatosDocentes(); // Actualizar tabla automáticamente
                dialogo.dispose();
            } else {
                JOptionPane.showMessageDialog(dialogo, "❌ No se pudo registrar el docente.\nRevise que el formato de correo coincida con el dominio y la clave cumpla la longitud mínima.", "Error en Negocio", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());
        dialogo.setVisible(true);
    }
}