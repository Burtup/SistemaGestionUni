package capa_Presentacion.admin_GUI;

import capa_Logica.servicios.AdministradorService;
import capa_Datos.entidades.Materias;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelMaterias extends JPanel {
    private JTable tablaMaterias;
    private DefaultTableModel modeloTablaMaterias;
    private JTextField txtBuscar;
    private JButton btnDefinirMalla;

    // Inyectamos el servicio del administrador
    private AdministradorService adminService = new AdministradorService();

    public PanelMaterias() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // CONTENEDOR DE CABECERA (Organiza el título y los controles de búsqueda de arriba a abajo)
        JPanel panelCabeceraGlobal = new JPanel(new BorderLayout(10, 10));
        panelCabeceraGlobal.setBackground(Color.WHITE);

        // Fila 1: Título del módulo y botón de Malla Académica
        JPanel panelTituloYBoton = new JPanel(new BorderLayout());
        panelTituloYBoton.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel("Catálogo de Materias del Sistema");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panelTituloYBoton.add(lblTitulo, BorderLayout.WEST);

        // CORRECCIÓN: Inicializamos el botón para evitar el NullPointerException
        btnDefinirMalla = new JButton("Definir Malla Curricular");
        panelTituloYBoton.add(btnDefinirMalla, BorderLayout.EAST);

        // Fila 2: Barra de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.add(new JLabel("Buscar materia (Codigo o Nombre): "));
        txtBuscar = new JTextField(25);
        panelBusqueda.add(txtBuscar);

        // Unimos las dos filas en la cabecera global
        panelCabeceraGlobal.add(panelTituloYBoton, BorderLayout.NORTH);
        panelCabeceraGlobal.add(panelBusqueda, BorderLayout.SOUTH);

        // Lo inyectamos en la zona norte del layout general del panel
        add(panelCabeceraGlobal, BorderLayout.NORTH);

        // CONFIGURACIÓN DE LA TABLA
        // NOTA: Para que el doble clic funcione y busque por ID, la primera columna DEBE ser el ID.
        // La ocultaremos visualmente si lo deseas después, pero se necesita en el modelo de datos.
        String[] columnas = {"ID", "Código", "Nombre de la Materia", "Créditos", "Descripción"};
        modeloTablaMaterias = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaMaterias = new JTable(modeloTablaMaterias);
        tablaMaterias.setRowHeight(30);
        tablaMaterias.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tablaMaterias.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollTabla = new JScrollPane(tablaMaterias);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        add(scrollTabla, BorderLayout.CENTER);

        // ACTIVAR LOS LISTENERS INTERNOS
        configurarBuscadorDinamico();
        configurarDobleClicTabla();

        // Llamamos al método de carga real
        cargarTablaPrincipal();
    }

    private void cargarTablaPrincipal() {
        modeloTablaMaterias.setRowCount(0); // Limpiar datos estáticos previos
        List<Materias> listaMaterias = adminService.listarMaterias();

        if (listaMaterias != null) {
            for (Materias mat : listaMaterias) {
                Object[] fila = {
                        mat.getIdMateria(), // ID cargado en la columna 0 para el doble clic
                        mat.getCodigo(),
                        mat.getNombre(),
                        mat.getCreditos(),
                        mat.getDescripcion() != null ? mat.getDescripcion() : "Sin descripción"
                };
                modeloTablaMaterias.addRow(fila);
            }
        }
    }

    // Lógica del buscador filtrando en memoria a través del servicio
    private void configurarBuscadorDinamico() {
        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String filtro = txtBuscar.getText();
                List<Materias> materiasFiltradas = adminService.buscarMateriasPorFiltro(filtro);

                modeloTablaMaterias.setRowCount(0);
                for (Materias m : materiasFiltradas) {
                    modeloTablaMaterias.addRow(new Object[]{
                            m.getIdMateria(),
                            m.getCodigo(),
                            m.getNombre(),
                            m.getCreditos(),
                            m.getDescripcion() != null ? m.getDescripcion() : "Sin descripción"
                    });
                }
            }
        });
    }

    // Lógica para detectar el doble clic y abrir la ventana de detalles
    private void configurarDobleClicTabla() {
        tablaMaterias.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int fila = tablaMaterias.getSelectedRow();
                    if (fila != -1) {
                        // Recuperamos el ID mapeado de la columna 0 de forma segura
                        int idMateria = (int) tablaMaterias.getValueAt(fila, 0);

                        // Buscamos la ventana abuela (AdminVista) para centrar el JDialog modal
                        Window ancestro = SwingUtilities.getWindowAncestor(PanelMaterias.this);

                        // Abrimos el diálogo que creamos en la respuesta anterior
                        DialogoDetalleMateria dialogo = new DialogoDetalleMateria(ancestro, idMateria);
                        dialogo.setVisible(true);

                        // Al cerrar el diálogo modal, refrescamos la tabla por si hubo cambios
                        cargarTablaPrincipal();
                    }
                }
            }
        });
    }
}