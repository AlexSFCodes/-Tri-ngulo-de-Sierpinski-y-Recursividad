import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    private int nivel = 4;
    private int contadorLlamadas = 0;

    private static final Color[] COLORES = {
            new Color(0xFF6B6B), new Color(0xFF9F43), new Color(0xF9CA24),
            new Color(0x6AB04C), new Color(0x22A6B3), new Color(0x686DE0),
            new Color(0xBE2EDD),
    };

    private final JPanel canvas = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            int margen = 30;
            int w = getWidth()  - 2 * margen;
            int h = getHeight() - 2 * margen;
            int ax = margen + w / 2, ay = margen;
            int bx = margen,          by = margen + h;
            int cx = margen + w,      cy = margen + h;
            contadorLlamadas = 0;
            dibujarSierpinski(g2, ax, ay, bx, by, cx, cy, nivel);
            g2.setColor(new Color(200, 200, 200));
            g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
            g2.drawString("Nivel: " + nivel +
                    "  |  Llamadas recursivas: " + contadorLlamadas, 10, 15);
        }
    };

    /**
     * Dibuja el Triangulo de Sierpinski de forma recursiva.
     *
     * @param g  contexto grafico
     * @param ax, ay  vertice A (cima)
     * @param bx, by  vertice B (inferior izquierdo)
     * @param cx, cy  vertice C (inferior derecho)
     * @param n  nivel de recursion actual (0 = caso base)
     */
    private void dibujarSierpinski(Graphics2D g,
                                   int ax, int ay,
                                   int bx, int by,
                                   int cx, int cy,
                                   int n) {
        contadorLlamadas++;

        // ── CASO BASE ────────────────────────────────────────────────────────
        // Cuando n == 0 no hay mas subdivisiones: dibujamos el triangulo solido.
        if (n == 0) {
            int[] xs = {ax, bx, cx};
            int[] ys = {ay, by, cy};
            // Color varia segun la profundidad n actual (no el nivel global)
            g.setColor(COLORES[n % COLORES.length]);
            g.fillPolygon(xs, ys, 3);
            g.setColor(Color.BLACK);
            g.drawPolygon(xs, ys, 3);
            return;
        }

        // ── CASO RECURSIVO ───────────────────────────────────────────────────
        // 1. Calcular los puntos medios de cada lado.
        int mabX = (ax + bx) / 2, mabY = (ay + by) / 2;   // medio AB
        int mbcX = (bx + cx) / 2, mbcY = (by + cy) / 2;   // medio BC
        int macX = (ax + cx) / 2, macY = (ay + cy) / 2;   // medio AC

        // 2. Color del nivel actual (varia con n para colorear por profundidad)
        g.setColor(COLORES[n % COLORES.length]);

        // 3. Tres llamadas recursivas, cada una con nivel - 1
        dibujarSierpinski(g, ax,   ay,   mabX, mabY, macX, macY, n - 1); // sub-triángulo superior
        dibujarSierpinski(g, mabX, mabY, bx,   by,   mbcX, mbcY, n - 1); // sub-triángulo inferior izq.
        dibujarSierpinski(g, macX, macY, mbcX, mbcY, cx,   cy,   n - 1); // sub-triángulo inferior der.
    }

    public Main() {
        setTitle("Triangulo de Sierpinski");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        canvas.setBackground(new Color(30, 30, 40));
        canvas.setPreferredSize(new Dimension(700, 620));
        add(canvas, BorderLayout.CENTER);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        controles.setBackground(new Color(20, 20, 30));

        JLabel lbl = new JLabel("Nivel:");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Monospaced", Font.BOLD, 14));

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(nivel, 0, 10, 1);
        JSpinner spinner = new JSpinner(spinnerModel);
        spinner.setFont(new Font("Monospaced", Font.BOLD, 14));
        spinner.setPreferredSize(new Dimension(70, 30));

        JTextField txtNivel = new JTextField(String.valueOf(nivel), 5);
        txtNivel.setFont(new Font("Monospaced", Font.BOLD, 14));

        JButton btnAplicar = new JButton("Aplicar");
        btnAplicar.setFont(new Font("Monospaced", Font.BOLD, 13));
        btnAplicar.setBackground(new Color(70, 130, 180));
        btnAplicar.setForeground(Color.WHITE);
        btnAplicar.setFocusPainted(false);

        JLabel lblEscribe = new JLabel("  o escribe:");
        lblEscribe.setForeground(new Color(180, 180, 180));

        spinner.addChangeListener(e -> {
            nivel = (int) spinner.getValue();
            txtNivel.setText(String.valueOf(nivel));
            canvas.repaint();
        });

        btnAplicar.addActionListener(e -> {
            try {
                int v = Integer.parseInt(txtNivel.getText().trim());
                if (v < 0 || v > 10) throw new NumberFormatException();
                nivel = v;
                spinner.setValue(nivel);
                canvas.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Ingresa un numero entre 0 y 10", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        txtNivel.addActionListener(e -> btnAplicar.doClick());

        controles.add(lbl);
        controles.add(spinner);
        controles.add(lblEscribe);
        controles.add(txtNivel);
        controles.add(btnAplicar);

        add(controles, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}