package capa_Presentacion.login_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.net.URL;
import java.util.Random;

public class PanelFondo extends JPanel {
    private Image imagenFondo;

    // ── Estrellas ────────────────────────────────────────────────────────────
    private static final int NUM_ESTRELLAS = 120;
    private final float[] estrellasX     = new float[NUM_ESTRELLAS];
    private final float[] estrellasY     = new float[NUM_ESTRELLAS];
    private final float[] estrellasR     = new float[NUM_ESTRELLAS];
    private final float[] estrellasAlpha = new float[NUM_ESTRELLAS];
    private final int[]   estrellasTipo  = new int[NUM_ESTRELLAS];

    // ── Cometas (3 independientes) ───────────────────────────────────────────
    private static final int NUM_COMETAS = 3;

    // Dirección normalizada de cada cometa (fracción del panel por frame)
    private final float[] cometaDX = { 0.0022f,  0.0018f,  0.0015f };
    private final float[] cometaDY = { 0.0014f, -0.0012f,  0.0020f };

    // Color de cada cometa
    private final Color[] cometaColor = {
        new Color(255, 255, 255),
        new Color(170, 210, 255),
        new Color(255, 238, 180)
    };

    // Longitud de la cola en frames (historial de posiciones)
    private static final int COLA_MAX = 40;
    private final float[][] cometaHistX = new float[NUM_COMETAS][COLA_MAX];
    private final float[][] cometaHistY = new float[NUM_COMETAS][COLA_MAX];
    private final int[]     cometaLen   = new int[NUM_COMETAS]; // cuántos puntos activos

    // Fase de vida: 0=apareciendo, 1=visible, 2=desapareciendo, 3=reiniciando
    private final int[]   cometaFase  = new int[NUM_COMETAS];
    private final float[] cometaAlpha = new float[NUM_COMETAS]; // 0-1
    private final int[]   cometaEspera = new int[NUM_COMETAS];  // frames antes de reaparecer

    // ── Agujero negro ────────────────────────────────────────────────────────
    private float anim = 0f;   // ángulo general (radianes)
    private float pulso = 0f;  // pulsación del halo

    // ── Timer ────────────────────────────────────────────────────────────────
    private final Timer timer;
    private final Random rnd = new Random(42);

    // ────────────────────────────────────────────────────────────────────────
    public PanelFondo() {
        URL rutaImagen = getClass().getResource("/imagenes/fondo2.jpg");
        if (rutaImagen != null) {
            imagenFondo = new ImageIcon(rutaImagen).getImage();
        } else {
            System.err.println("Error: No se encontró la imagen de fondo en resources/imagenes/fondo.jpg");
        }

        generarEstrellas();
        iniciarCometas();

        // ~60 fps
        timer = new Timer(16, e -> {
            tickCometas();
            anim  += 0.025f;
            pulso += 0.045f;
            repaint();
        });
        timer.start();
    }

    // Llama esto cuando el panel se cierre para liberar el timer
    public void detenerAnimacion() {
        timer.stop();
    }

    // ── Estrellas ────────────────────────────────────────────────────────────
    private void generarEstrellas() {
        Random r = new Random(42);
        for (int i = 0; i < NUM_ESTRELLAS; i++) {
            estrellasX[i]     = r.nextFloat();
            estrellasY[i]     = r.nextFloat();
            estrellasR[i]     = 0.5f + r.nextFloat() * 1.5f;
            estrellasAlpha[i] = 0.5f + r.nextFloat() * 0.5f;
            estrellasTipo[i]  = r.nextInt(3);
        }
    }

    // ── Cometas – inicialización ─────────────────────────────────────────────
    private void iniciarCometas() {
        // Puntos de entrada distintos para cada cometa
        float[][] origenes = {
            { 0.05f, 0.20f },
            { 0.02f, 0.65f },
            { 0.30f, 0.95f }
        };
        for (int i = 0; i < NUM_COMETAS; i++) {
            for (int j = 0; j < COLA_MAX; j++) {
                cometaHistX[i][j] = origenes[i][0];
                cometaHistY[i][j] = origenes[i][1];
            }
            cometaLen[i]   = 0;
            cometaFase[i]  = 3; // arrancan en espera
            cometaAlpha[i] = 0f;
            // Esperas escalonadas para que no salgan todas juntas
            cometaEspera[i] = 40 + i * 80;
        }
    }

    // ── Cometas – lógica por frame ───────────────────────────────────────────
    private void tickCometas() {
        for (int i = 0; i < NUM_COMETAS; i++) {
            switch (cometaFase[i]) {

                case 3: // Esperando para aparecer
                    cometaEspera[i]--;
                    if (cometaEspera[i] <= 0) {
                        respawnCometa(i);
                        cometaFase[i] = 0;
                    }
                    break;

                case 0: // Apareciendo (fade-in)
                    cometaAlpha[i] = Math.min(1f, cometaAlpha[i] + 0.025f);
                    moverCometa(i);
                    if (cometaAlpha[i] >= 1f) cometaFase[i] = 1;
                    break;

                case 1: // Visible y moviéndose
                    moverCometa(i);
                    // Cuando sale del panel → empieza a desvanecerse
                    float nx = cometaHistX[i][0];
                    float ny = cometaHistY[i][0];
                    if (nx > 1.05f || nx < -0.05f || ny > 1.05f || ny < -0.05f) {
                        cometaFase[i] = 2;
                    }
                    break;

                case 2: // Desapareciendo (fade-out)
                    cometaAlpha[i] = Math.max(0f, cometaAlpha[i] - 0.03f);
                    moverCometa(i);
                    if (cometaAlpha[i] <= 0f) {
                        cometaFase[i]   = 3;
                        cometaEspera[i] = 60 + rnd.nextInt(120); // pausa aleatoria
                        cometaLen[i]    = 0;
                    }
                    break;
            }
        }
    }

    private void moverCometa(int i) {
        // Desplaza el historial (índice 0 = cabeza/núcleo)
        for (int j = Math.min(cometaLen[i], COLA_MAX - 2); j >= 0; j--) {
            cometaHistX[i][j + 1] = cometaHistX[i][j];
            cometaHistY[i][j + 1] = cometaHistY[i][j];
        }
        cometaHistX[i][0] += cometaDX[i];
        cometaHistY[i][0] += cometaDY[i];
        if (cometaLen[i] < COLA_MAX - 1) cometaLen[i]++;
    }

    private void respawnCometa(int i) {
        // Elige un borde de entrada aleatorio
        float sx, sy;
        int borde = rnd.nextInt(4);
        switch (borde) {
            case 0: sx = rnd.nextFloat(); sy = -0.02f; break; // arriba
            case 1: sx = -0.02f; sy = rnd.nextFloat(); break; // izquierda
            case 2: sx = rnd.nextFloat(); sy = 1.02f;  break; // abajo
            default:sx = 1.02f;  sy = rnd.nextFloat(); break; // derecha
        }
        // Dirección hacia el interior con variación
        cometaDX[i] = (0.5f - sx) * 0.006f + (rnd.nextFloat() - 0.5f) * 0.002f;
        cometaDY[i] = (0.5f - sy) * 0.006f + (rnd.nextFloat() - 0.5f) * 0.002f;

        for (int j = 0; j < COLA_MAX; j++) {
            cometaHistX[i][j] = sx;
            cometaHistY[i][j] = sy;
        }
        cometaLen[i]   = 1;
        cometaAlpha[i] = 0f;
    }

    // ────────────────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (imagenFondo != null) {
            g.drawImage(imagenFondo, 0, 0, getWidth(), getHeight(), this);
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,  RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,     RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // 1. Fondo negro espacial
        g2.setColor(new Color(5, 10, 20));
        g2.fillRect(0, 0, w, h);

        // 2. Nebulosas
        paintNebulosas(g2, w, h);

        // 3. Estrellas
        paintEstrellas(g2, w, h);

        // 4. Cometas animados
        for (int i = 0; i < NUM_COMETAS; i++) {
            if (cometaLen[i] > 0) paintCometa(g2, w, h, i);
        }

        // 5. Agujero negro animado
        paintAgujeroNegro(g2, w, h);

        g2.dispose();
    }

    // ── Nebulosas ────────────────────────────────────────────────────────────
    private void paintNebulosas(Graphics2D g2, int w, int h) {
        Composite orig = g2.getComposite();

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
        g2.setColor(new Color(13, 31, 60));
        g2.fillOval(0, (int)(h * 0.1f), (int)(w * 0.38f), (int)(h * 0.55f));

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
        g2.setColor(new Color(17, 34, 68));
        g2.fillOval((int)(w * 0.02f), (int)(h * 0.05f), (int)(w * 0.22f), (int)(h * 0.40f));

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
        g2.setColor(new Color(26, 13, 46));
        g2.fillOval((int)(w * 0.60f), (int)(h * 0.50f), (int)(w * 0.42f), (int)(h * 0.50f));

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
        g2.setColor(new Color(34, 10, 58));
        g2.fillOval((int)(w * 0.65f), (int)(h * 0.55f), (int)(w * 0.28f), (int)(h * 0.38f));

        g2.setComposite(orig);
    }

    // ── Estrellas ────────────────────────────────────────────────────────────
    private void paintEstrellas(Graphics2D g2, int w, int h) {
        Color[] colores = {
            new Color(255, 255, 255),
            new Color(180, 210, 255),
            new Color(255, 240, 180)
        };
        Composite orig = g2.getComposite();
        for (int i = 0; i < NUM_ESTRELLAS; i++) {
            float x = estrellasX[i] * w;
            float y = estrellasY[i] * h;
            float r = estrellasR[i];
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, estrellasAlpha[i]));
            g2.setColor(colores[estrellasTipo[i]]);
            g2.fill(new Ellipse2D.Float(x - r, y - r, r * 2, r * 2));
            if (r > 1.4f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, estrellasAlpha[i] * 0.45f));
                g2.setStroke(new BasicStroke(0.6f));
                g2.drawLine((int)x, (int)(y - r * 3), (int)x, (int)(y + r * 3));
                g2.drawLine((int)(x - r * 3), (int)y, (int)(x + r * 3), (int)y);
            }
        }
        g2.setComposite(orig);
    }

    // ── Cometa ───────────────────────────────────────────────────────────────
    private void paintCometa(Graphics2D g2, int w, int h, int idx) {
        float baseAlpha = cometaAlpha[idx];
        if (baseAlpha <= 0f) return;

        Color color = cometaColor[idx];
        int   len   = cometaLen[idx];
        Composite orig = g2.getComposite();

        // Cola: segmentos con opacidad creciente hacia el núcleo
        for (int j = len - 1; j > 0; j--) {
            float t     = 1f - (float) j / len;          // 0 en cola, 1 en núcleo
            float alpha = t * t * baseAlpha * 0.75f;
            float grosor = 0.6f + t * 1.8f;

            int x0 = (int)(cometaHistX[idx][j]     * w);
            int y0 = (int)(cometaHistY[idx][j]     * h);
            int x1 = (int)(cometaHistX[idx][j - 1] * w);
            int y1 = (int)(cometaHistY[idx][j - 1] * h);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(color);
            g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x0, y0, x1, y1);
        }

        // Núcleo
        int nx = (int)(cometaHistX[idx][0] * w);
        int ny = (int)(cometaHistY[idx][0] * h);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, baseAlpha * 0.25f));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Float(nx - 7, ny - 7, 14, 14));

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, baseAlpha * 0.55f));
        g2.fill(new Ellipse2D.Float(nx - 4, ny - 4, 8, 8));

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, baseAlpha));
        g2.fill(new Ellipse2D.Float(nx - 2.5f, ny - 2.5f, 5, 5));

        g2.setComposite(orig);
    }

    // ── Agujero negro animado ─────────────────────────────────────────────────
    private void paintAgujeroNegro(Graphics2D g2, int w, int h) {
        int cx = (int)(w * 0.91f);
        int cy = (int)(h * 0.14f);

        Composite orig = g2.getComposite();

        // Halo pulsante exterior
        float haloExtra = (float)(Math.sin(pulso) * 6);   // oscila ±6 px
        float haloAlpha = 0.10f + 0.06f * (float)Math.sin(pulso);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, haloAlpha));
        g2.setColor(new Color(100, 40, 200));
        int hw = (int)(100 + haloExtra);
        int hh = (int)(40  + haloExtra * 0.3f);
        g2.setStroke(new BasicStroke(8f));
        g2.draw(new Ellipse2D.Float(cx - hw/2f, cy - hh/2f, hw, hh));

        // Disco de acreción violeta (capas)
        Color[] violetas = {
            new Color(74,  27, 140),
            new Color(107, 47, 173),
            new Color(139, 63, 206),
            new Color(170, 85, 224)
        };
        int[] anchos = { 90, 76, 62, 50 };
        int[] altos  = { 36, 30, 24, 18 };
        float[] alfas = { 0.12f, 0.18f, 0.25f, 0.32f };

        for (int i = 0; i < violetas.length; i++) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfas[i]));
            g2.setColor(violetas[i]);
            g2.setStroke(new BasicStroke(5f - i));
            g2.draw(new Ellipse2D.Float(cx - anchos[i]/2f, cy - altos[i]/2f, anchos[i], altos[i]));
        }

        // Disco caliente rotante: dibujamos 6 arcos cortos distribuidos por el ángulo anim
        Color[] calidos = {
            new Color(255, 140,  0),
            new Color(255, 200,  0),
            new Color(255, 255, 150)
        };
        int[] anchosC = { 38, 28, 20 };
        int[] altosC  = { 12,  8,  5 };
        float[] alfasC = { 0.55f, 0.65f, 0.70f };

        for (int k = 0; k < calidos.length; k++) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfasC[k]));
            g2.setColor(calidos[k]);
            g2.setStroke(new BasicStroke(2.2f - k * 0.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            // Arco que rota: usamos drawArc con inicio giratorio
            int startAngle = (int) Math.toDegrees(anim * (k % 2 == 0 ? 1 : -1));
            int arcLen = 110 + k * 20;   // apertura del arco en grados
            g2.drawArc(cx - anchosC[k]/2, cy - altosC[k]/2,
                       anchosC[k], altosC[k],
                       startAngle, arcLen);
            // Arco opuesto para dar sensación de disco completo
            g2.drawArc(cx - anchosC[k]/2, cy - altosC[k]/2,
                       anchosC[k], altosC[k],
                       startAngle + 180, arcLen);
        }

        // Singularidad: negro absoluto
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        g2.setColor(Color.BLACK);
        int r = 18;
        g2.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));

        // Anillo de sombra gravitacional pulsante
        float sombra = 2f + (float)(Math.sin(pulso * 0.7f));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g2.setColor(new Color(10, 0, 20));
        g2.setStroke(new BasicStroke(sombra));
        g2.draw(new Ellipse2D.Float(cx - r - 2, cy - r - 2, (r + 2) * 2, (r + 2) * 2));

        g2.setComposite(orig);
    }
}