package capa_Presentacion.docente_GUI;

import javax.swing.*;
import java.awt.*;

public class PanelCursosVaciosDocente extends JPanel {
    private JButton btnActualizar;

    public PanelCursosVaciosDocente(Runnable accionRecargar) {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel lblMensaje = new JLabel("No tiene cursos asignados actualmente.");
        lblMensaje.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblMensaje.setForeground(Color.GRAY);

        btnActualizar = new JButton("Verificar de nuevo");
        btnActualizar.addActionListener(e -> accionRecargar.run());

        gbc.gridx = 0;
        gbc.gridy = 0;
        add(lblMensaje, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(20, 0, 0, 0);
        add(btnActualizar, gbc);
    }
}
