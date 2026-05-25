package capa_Presentacion.admin_GUI;

import capa_Datos.entidades.Usuarios;
import capa_Datos.entidades.Roles;
import capa_Logica.servicios.AdministradorService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DialogoDetalleUsuario extends JDialog {
    private JTextField txtNombre, txtApellido, txtCorreo;
    private JCheckBox chkAdmin, chkDocente, chkEstudiante;
    private JButton btnGuardar, btnCancelar;
    private AdministradorService adminService = new AdministradorService();
    private Usuarios usuario;

    public DialogoDetalleUsuario(Window padre, int idUsuario) {
        super(padre, "Detalles del Usuario", Dialog.ModalityType.APPLICATION_MODAL);
        this.usuario = adminService.buscarUsuarioPorId(idUsuario);

        setSize(400, 450);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(10, 10));

        JPanel panelCampos = new JPanel(new GridLayout(5, 2, 10, 10));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        txtNombre = new JTextField(usuario.getNombre());
        txtApellido = new JTextField(usuario.getApellido());
        txtCorreo = new JTextField(usuario.getCorreo());

        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Apellido:"));
        panelCampos.add(txtApellido);
        panelCampos.add(new JLabel("Correo Institucional:"));
        panelCampos.add(txtCorreo);

        // Bloque de Roles
        JPanel panelRoles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        chkAdmin = new JCheckBox("Admin");
        chkDocente = new JCheckBox("Docente");
        chkEstudiante = new JCheckBox("Estudiante");

        panelRoles.add(chkAdmin);
        panelRoles.add(chkDocente);
        panelRoles.add(chkEstudiante);

        panelCampos.add(new JLabel("Roles Asignados:"));
        panelCampos.add(panelRoles);

        marcarRolesActuales();

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnGuardar = new JButton("Guardar Cambios");
        btnCancelar = new JButton("Cancelar");
        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);

        add(panelCampos, BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> procesarGuardado());
    }

    private void marcarRolesActuales() {
        List<Roles> asignados = adminService.obtenerRolesDeUsuario(usuario.getIdUsuario());
        for (Roles r : asignados) {
            if (r.getId_Rol() == 1) chkAdmin.setSelected(true);
            if (r.getId_Rol() == 2) chkDocente.setSelected(true);
            if (r.getId_Rol() == 3) chkEstudiante.setSelected(true);
        }
    }

    private void procesarGuardado() {
        usuario.setNombre(txtNombre.getText().trim());
        usuario.setApellido(txtApellido.getText().trim());
        usuario.setCorreo(txtCorreo.getText().trim());

        if (!usuario.getCorreo().contains("@universidad.edu.co")) {
            JOptionPane.showMessageDialog(this, "El correo debe ser institucional.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean exito = adminService.actualizarUsuario(usuario);
        if (exito) {
            // Sincronizar roles modificados de la cuenta
            sincronizarRol(1, chkAdmin.isSelected());
            sincronizarRol(2, chkDocente.isSelected());
            sincronizarRol(3, chkEstudiante.isSelected());

            JOptionPane.showMessageDialog(this, "Usuario modificado correctamente.");
            dispose();
        }
    }

    private void sincronizarRol(int idRol, boolean seleccionado) {
        if (seleccionado) {
            adminService.asignarRolAUsuario(usuario.getIdUsuario(), idRol);
        } else {
            adminService.removerRolDeUsuario(usuario.getIdUsuario(), idRol);
        }
    }
}