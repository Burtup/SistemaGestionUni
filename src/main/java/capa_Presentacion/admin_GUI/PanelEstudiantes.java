package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Estudiantes;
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

public class PanelEstudiantes extends JPanel {
    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnAñadir;
    private TableRowSorter<DefaultTableModel> clasificadorTabla; // Para el filtro de búsqueda

    private final AdministradorService adminService = new AdministradorService();
    private static final String PLACEHOLDER_BUSQUEDA = " Buscar Estudiante por Nombre Completo, Código o Correo...";

    public PanelEstudiantes() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // =====================================================================
        // 1. HEADER
        // =====================================================================
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Panel de Administración de Alumnos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));

        btnAñadir = new JButton("Añadir Nuevo Estudiante");
        btnAñadir.setBackground(new Color(59, 89, 152));
        btnAñadir.setForeground(Color.WHITE);
        btnAñadir.setFocusPainted(false);
        btnAñadir.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // EVENTO: Desplegar el modal de inserción de datos
        btnAñadir.addActionListener(e -> abrirDialogoAgregarEstudiante());

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(btnAñadir, BorderLayout.EAST);

        // =====================================================================
        // 2. FILTROS Y BÚSQUEDA DINIÁMICA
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

        // Lógica de Placeholder (Desaparece al enfocar)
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

        // EVENTO: Filtrado en tiempo real al escribir
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = txtBuscar.getText();
                if (texto.equals(PLACEHOLDER_BUSQUEDA) || texto.trim().isEmpty()) {
                    clasificadorTabla.setRowFilter(null);
                } else {
                    // Filtra de forma insensible a mayúsculas/minúsculas (?i)
                    clasificadorTabla.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });

        JPanel filaBotonesFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaBotonesFiltro.setBackground(Color.WHITE);
        filaBotonesFiltro.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Acciones rápidas para los botones de estado
        JButton btnTodos = new JButton("Ver Todos");
        btnTodos.addActionListener(e -> clasificadorTabla.setRowFilter(null));

        JButton btnActivos = new JButton("Estado Activo");
        btnActivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Activo$", 6))); // Columna 6

        JButton btnInactivos = new JButton("Estado Inactivo");
        btnInactivos.addActionListener(e -> clasificadorTabla.setRowFilter(RowFilter.regexFilter("^Inactivo$", 6)));

        filaBotonesFiltro.add(btnTodos);
        filaBotonesFiltro.add(btnActivos);
        filaBotonesFiltro.add(btnInactivos);

        panelFiltros.add(txtBuscar);
        panelFiltros.add(filaBotonesFiltro);

        // =====================================================================
        // 3. TABLA DE DATOS CON SORTER
        // =====================================================================
        String[] columnas = {"ID", "Nombre Completo", "Código", "Email", "Semestre", "Promedio", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setRowHeight(30);
        tablaEstudiantes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaEstudiantes.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Habilitar la clasificación y el filtrado por software
        clasificadorTabla = new TableRowSorter<>(modeloTabla);
        tablaEstudiantes.setRowSorter(clasificadorTabla);

        JScrollPane scrollTabla = new JScrollPane(tablaEstudiantes);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        // ENSAMBLAR COMPONENTES
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.add(panelFiltros, BorderLayout.NORTH);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // 4. CARGA INICIAL
        cargarDatosEstudiantes();
    }

    public void cargarDatosEstudiantes() {
        modeloTabla.setRowCount(0);
        List<Estudiantes> listaEstudiantes = adminService.listarEstudiantes();

        if (listaEstudiantes != null) {
            for (Estudiantes est : listaEstudiantes) {
                Usuarios usu = adminService.buscarUsuarioPorId(est.getIdUsuario());

                if (usu != null) {
                    Object[] fila = {
                            est.getIdEstudiante(),
                            usu.getNombre() + " " + usu.getApellido(),
                            est.getCodigoEstudiantil(),
                            usu.getCorreo(),
                            est.getSemestre(),
                            est.getPromedioGeneral(),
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
    private void abrirDialogoAgregarEstudiante() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Registrar Nuevo Estudiante", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(450, 480);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(8, 2, 10, 10));
        panelForm.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField txtNombre = new JTextField();
        JTextField txtApellido = new JTextField();
        JTextField txtCorreo = new JTextField("@universidad.edu.co");
        JPasswordField txtPassword = new JPasswordField();
        JTextField txtCodigo = new JTextField();
        JSpinner spnSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        JTextField txtPromedio = new JTextField("0.0");

        panelForm.add(new JLabel("Nombres:")); panelForm.add(txtNombre);
        panelForm.add(new JLabel("Apellidos:")); panelForm.add(txtApellido);
        panelForm.add(new JLabel("Correo Institucional:")); panelForm.add(txtCorreo);
        panelForm.add(new JLabel("Contraseña Temporal:")); panelForm.add(txtPassword);
        panelForm.add(new JLabel("Código Estudiantil:")); panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Semestre Actual:")); panelForm.add(spnSemestre);
        panelForm.add(new JLabel("Promedio Inicial:")); panelForm.add(txtPromedio);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnGuardar = new JButton("Guardar Registro");
        JButton btnCancelar = new JButton("Cancelar");

        btnGuardar.setBackground(new Color(40, 167, 69));
        btnGuardar.setForeground(Color.WHITE);

        panelAcciones.add(btnCancelar);
        panelAcciones.add(btnGuardar);

        dialogo.add(panelForm, BorderLayout.CENTER);
        dialogo.add(panelAcciones, BorderLayout.SOUTH);

        btnGuardar.addActionListener(e -> {
            try {
                // 1. Instanciamos el objeto Usuario con sus datos visuales
                Usuarios nuevoUsu = new Usuarios();
                nuevoUsu.setNombre(txtNombre.getText().trim());
                nuevoUsu.setApellido(txtApellido.getText().trim());
                nuevoUsu.setCorreo(txtCorreo.getText().trim());
                nuevoUsu.setPasswordHash(new String(txtPassword.getPassword()));
                nuevoUsu.setEstado(true);

                // 2. Instanciamos el objeto Estudiante con sus datos visuales
                Estudiantes nuevoEst = new Estudiantes();
                nuevoEst.setCodigoEstudiantil(txtCodigo.getText().trim());
                nuevoEst.setSemestre((Integer) spnSemestre.getValue());
                nuevoEst.setPromedioGeneral(Double.parseDouble(txtPromedio.getText().trim()));

                // Definimos la lista de roles
                List<Integer> roles = new ArrayList<>();
                roles.add(3);

                // 3. Invocamos el mét-odo unificado del Servicio

                boolean exito = adminService.registrarYVincularEstudiante(nuevoUsu, nuevoEst, roles);

                if (exito) {
                    JOptionPane.showMessageDialog(dialogo, "🎉 Estudiante registrado y vinculado con éxito en la Base de Datos.");
                    cargarDatosEstudiantes(); // Refrescar la JTable en tiempo real
                    dialogo.dispose();        // Cerrar el formulario modal
                } else {
                    JOptionPane.showMessageDialog(dialogo, "❌ No se pudo completar el registro.\nVerifique que el correo contenga el dominio institucional y la contraseña tenga 6 o más caracteres.", "Error de Negocio", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogo, "❌ Formato numérico incorrecto en el campo 'Promedio'. Asegúrese de usar un punto (ej: 3.5).", "Error de datos", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dialogo.dispose());
        dialogo.setVisible(true);
    }
}