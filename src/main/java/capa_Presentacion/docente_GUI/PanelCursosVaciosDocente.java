package capa_Presentacion.docente_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class PanelCursosVaciosDocente extends JPanel {
    private JButton btnActualizar;

    // ── Paleta institucional (coherente con toda la suite) ───────────────────
    private static final Color AZUL_PRIMARIO = new Color(0x1A6FA8);
    private static final Color AZUL_ICONO_BG = new Color(0xEDF3FB);
    private static final Color AZUL_BORDE    = new Color(0xC2D9F0);
    private static final Color GRIS_FONDO    = new Color(0xF4F7FC);
    private static final Color GRIS_BORDE    = new Color(0xDDE3EE);
    private static final Color TEXTO_OSCURO  = new Color(0x1E2A3A);
    private static final Color TEXTO_MUTED   = new Color(0x6B7A99);
    private static final Color BLANCO        = Color.WHITE;

    public PanelCursosVaciosDocente(Runnable accionRecargar) {
        setLayout(new GridBagLayout());
        setBackground(GRIS_FONDO);

        // ── Tarjeta central ───────────────────────────────────────────────────
        JPanel tarjeta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLANCO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(GRIS_BORDE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setPreferredSize(new Dimension(380, 290));
        tarjeta.setMaximumSize(new Dimension(380, 290));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // ── Ícono ilustrativo (carpeta vacía dibujada) ────────────────────────
        JLabel iconoCarpeta = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fondo circular
                g2.setColor(AZUL_ICONO_BG);
                g2.fillOval(0, 0, 72, 72);
                g2.setColor(AZUL_BORDE);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawOval(0, 0, 71, 71);

                // Carpeta — base
                g2.setColor(new Color(0xC2D9F0));
                g2.fillRoundRect(14, 30, 44, 28, 5, 5);

                // Carpeta — pestaña
                g2.setColor(new Color(0xA0C4E8));
                g2.fillRoundRect(14, 26, 18, 8, 4, 4);

                // Líneas interiores (vacío)
                g2.setColor(new Color(0x8AAFD4));
                g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(22, 38, 50, 38);
                g2.drawLine(22, 44, 44, 44);

                // Signo de interrogación
                g2.setColor(AZUL_PRIMARIO);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("?", 36 - fm.stringWidth("?") / 2, 53);

                g2.dispose();
            }
        };
        iconoCarpeta.setPreferredSize(new Dimension(72, 72));
        iconoCarpeta.setMaximumSize(new Dimension(72, 72));
        iconoCarpeta.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ── Textos ────────────────────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("Sin cursos asignados");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(TEXTO_OSCURO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("<html><div style='text-align:center;'>No tiene cursos asignados en este momento.<br>Puede verificar nuevamente más tarde.</div></html>");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(TEXTO_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);

        // ── Botón ─────────────────────────────────────────────────────────────
        btnActualizar = new JButton("Verificar de nuevo") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = getModel().isRollover()
                    ? AZUL_PRIMARIO.darker()
                    : AZUL_PRIMARIO;
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        btnActualizar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnActualizar.setForeground(BLANCO);
        btnActualizar.setContentAreaFilled(false);
        btnActualizar.setBorderPainted(false);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setPreferredSize(new Dimension(180, 38));
        btnActualizar.setMaximumSize(new Dimension(180, 38));
        btnActualizar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnActualizar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnActualizar.addActionListener(e -> accionRecargar.run());

        // ── Ensamblar tarjeta ─────────────────────────────────────────────────
        tarjeta.add(iconoCarpeta);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 18)));
        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 8)));
        tarjeta.add(lblSub);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 24)));
        tarjeta.add(btnActualizar);

        add(tarjeta);
    }
}