package capa_Presentacion.login_GUI;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class PanelFondo extends JPanel {
    private Image imagenFondo;

    public PanelFondo() {
        // Cargamos la imagen de forma segura desde la carpeta de recursos (resources)
        URL rutaImagen = getClass().getResource("/imagenes/fondo2.jpg");
        if (rutaImagen != null) {
            imagenFondo = new ImageIcon(rutaImagen).getImage();
        } else {
            System.err.println("Error: No se encontró la imagen de fondo en resources/imagenes/fondo.jpg");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Si la imagen cargó correctamente, la dibujamos
        if (imagenFondo != null) {
            // El g.drawImage la escala dinámicamente al ancho y alto actual del panel
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
        }
    }
}