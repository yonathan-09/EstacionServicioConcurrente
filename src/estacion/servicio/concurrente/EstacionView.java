package estacion.servicio.concurrente;

import javax.swing.*;
import java.awt.*;

public class EstacionView extends JFrame {

    // ── Colores ──────────────────────────────────────────────────────────
    private static final Color VERDE    = new Color(39,  174, 96);
    private static final Color ROJO     = new Color(192, 57,  43);
    private static final Color NARANJA  = new Color(230, 126, 34);
    private static final Color AZUL     = new Color(41,  128, 185);
    private static final Color BG_CARD  = new Color(250, 250, 253);

    // ── Panel buffer y surtidores (existentes) ───────────────────────────
    private final JProgressBar barCola;
    private final JProgressBar barSurtidores;

    // ── Panel playeros (existente) ───────────────────────────────────────
    private final JLabel[]       lblPlayeros  = new JLabel[4];
    private final JProgressBar[] barPlayeros  = new JProgressBar[4];

    // ── Panel semaforos (NUEVO) ──────────────────────────────────────────
    // mutex
    private JLabel       circMutex;
    private JLabel       lblMutexVal;
    private JLabel       lblMutexDesc;

    // empty (espaciosEnCola)
    private JLabel       circEmpty;
    private JLabel       lblEmptyVal;
    private JProgressBar barEmpty;

    // full (autosEnCola)
    private JLabel       circFull;
    private JLabel       lblFullVal;
    private JProgressBar barFull;

    // ────────────────────────────────────────────────────────────────────
    public EstacionView() {
        setTitle("Estacion de Servicio Concurrente - Productor/Consumidor");
        setSize(660, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // ── Título ───────────────────────────────────────────────────────
        JPanel pnlTitulo = new JPanel();
        pnlTitulo.setBackground(AZUL);
        JLabel titulo = new JLabel("Simulacion Grafica  Estacion de Servicio");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        pnlTitulo.add(titulo);
        add(pnlTitulo, BorderLayout.NORTH);

        // ── Centro: 4 paneles apilados ───────────────────────────────────
        JPanel pnlCentral = new JPanel(new GridLayout(4, 1, 8, 8));
        pnlCentral.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlCentral.setBackground(new Color(240, 242, 246));

        pnlCentral.add(construirPanelSemaforos());   // NUEVO — arriba
        pnlCentral.add(construirPanelCola());
        pnlCentral.add(construirPanelSurtidores());
        pnlCentral.add(construirPanelPlayeros());

        add(pnlCentral, BorderLayout.CENTER);

        // referencias para barras existentes — inicializacion ya hecha en constructores privados
        barCola       = this.barColaRef;
        barSurtidores = this.barSurtRef;

        setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════
    //  CONSTRUCCION DE PANELES
    // ════════════════════════════════════════════════════════════════════

    // Referencias internas para poder asignar a los final fields
    private JProgressBar barColaRef;
    private JProgressBar barSurtRef;

    private JPanel construirPanelSemaforos() {
        JPanel panel = tarjeta("Semaforos del Buffer  (mutex · empty · full)");
        panel.setLayout(new GridLayout(1, 3, 10, 0));

        panel.add(construirCardMutex());
        panel.add(construirCardEmpty());
        panel.add(construirCardFull());

        return panel;
    }

    private JPanel construirCardMutex() {
        JPanel p = subCard();

        JLabel title = tituloSem("mutex");
        circMutex = circulo("1", VERDE);

        JPanel info = new JPanel(new GridLayout(2, 1, 2, 2));
        info.setOpaque(false);
        lblMutexVal  = labelCentro("Libre  (permit = 1)");
        lblMutexDesc = labelChico("Exclusion mutua al buffer");
        info.add(lblMutexVal);
        info.add(lblMutexDesc);

        p.add(title,     BorderLayout.NORTH);
        p.add(circMutex, BorderLayout.CENTER);
        p.add(info,      BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirCardEmpty() {
        JPanel p = subCard();

        JLabel title = tituloSem("empty  (espacios libres)");
        circEmpty = circulo("10", VERDE);

        barEmpty = barSem(10, 10, VERDE);

        JPanel info = new JPanel(new GridLayout(2, 1, 2, 2));
        info.setOpaque(false);
        lblEmptyVal = labelCentro("10 / 10");
        JLabel desc = labelChico("Semaphore(10) — Productor");
        info.add(lblEmptyVal);
        info.add(desc);

        p.add(title,    BorderLayout.NORTH);
        p.add(circEmpty,BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 2, 4));
        bottom.setOpaque(false);
        bottom.add(info);
        bottom.add(barEmpty);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirCardFull() {
        JPanel p = subCard();

        JLabel title = tituloSem("full  (autos en cola)");
        circFull = circulo("0", new Color(180, 180, 190));

        barFull = barSem(10, 0, NARANJA);

        JPanel info = new JPanel(new GridLayout(2, 1, 2, 2));
        info.setOpaque(false);
        lblFullVal = labelCentro("0 / 10");
        JLabel desc = labelChico("Semaphore(0) — Consumidor");
        info.add(lblFullVal);
        info.add(desc);

        p.add(title,   BorderLayout.NORTH);
        p.add(circFull,BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 2, 4));
        bottom.setOpaque(false);
        bottom.add(info);
        bottom.add(barFull);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirPanelCola() {
        JPanel p = tarjeta("Buffer Compartido (Cola de Espera)");
        p.setLayout(new BorderLayout(5, 5));
        barColaRef = new JProgressBar(0, 10);
        barColaRef.setStringPainted(true);
        barColaRef.setString("Autos en cola: 0 / 10");
        barColaRef.setForeground(NARANJA);
        barColaRef.setPreferredSize(new Dimension(0, 28));
        p.add(barColaRef, BorderLayout.CENTER);
        return p;
    }

    private JPanel construirPanelSurtidores() {
        JPanel p = tarjeta("Recurso Surtidores");
        p.setLayout(new BorderLayout(5, 5));
        barSurtRef = new JProgressBar(0, 4);
        barSurtRef.setStringPainted(true);
        barSurtRef.setString("Surtidores ocupados: 0 / 4");
        barSurtRef.setForeground(new Color(46, 204, 113));
        barSurtRef.setPreferredSize(new Dimension(0, 28));
        p.add(barSurtRef, BorderLayout.CENTER);
        return p;
    }

    private JPanel construirPanelPlayeros() {
        JPanel p = tarjeta("Consumidores  (Playeros — animacion de carga)");
        p.setLayout(new GridLayout(4, 1, 4, 4));

        for (int i = 0; i < 4; i++) {
            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setOpaque(false);

            lblPlayeros[i] = new JLabel("Playero " + (i + 1) + ": Libre");
            lblPlayeros[i].setPreferredSize(new Dimension(200, 20));
            lblPlayeros[i].setFont(new Font("Arial", Font.PLAIN, 12));

            barPlayeros[i] = new JProgressBar(0, 100);
            barPlayeros[i].setValue(0);
            barPlayeros[i].setStringPainted(false);
            barPlayeros[i].setForeground(AZUL);

            fila.add(lblPlayeros[i],  BorderLayout.WEST);
            fila.add(barPlayeros[i],  BorderLayout.CENTER);
            p.add(fila);
        }
        return p;
    }

    // ════════════════════════════════════════════════════════════════════
    //  METODOS PUBLICOS — llamados desde hilos (thread-safe)
    // ════════════════════════════════════════════════════════════════════

    /**
     * Actualiza los tres semaforos en tiempo real.
     *
     * @param mutexPermits   0 = bloqueado (rojo),  1 = libre (verde)
     * @param emptyPermits   espacios libres en cola (0..10)
     * @param fullPermits    autos listos en cola    (0..10)
     */
    public void actualizarSemaforos(int mutexPermits, int emptyPermits, int fullPermits) {
        SwingUtilities.invokeLater(() -> {

            // ── mutex ────────────────────────────────────────────────────
            boolean libre = mutexPermits == 1;
            Color cm = libre ? VERDE : ROJO;
            circMutex.setText(String.valueOf(mutexPermits));
            circMutex.setBackground(cm);
            circMutex.setBorder(BorderFactory.createLineBorder(cm.darker(), 2, true));
            lblMutexVal.setText(libre ? "Libre  (permit = 1)" : "BLOQUEADO  (permit = 0)");
            lblMutexVal.setForeground(cm.darker());

            // ── empty ────────────────────────────────────────────────────
            Color ce = emptyPermits == 0  ? ROJO
                     : emptyPermits < 10  ? NARANJA
                     : VERDE;
            circEmpty.setText(String.valueOf(emptyPermits));
            circEmpty.setBackground(ce);
            circEmpty.setBorder(BorderFactory.createLineBorder(ce.darker(), 2, true));
            lblEmptyVal.setText(emptyPermits + " / 10");
            lblEmptyVal.setForeground(ce.darker());
            barEmpty.setValue(emptyPermits);
            barEmpty.setForeground(ce);

            // ── full ─────────────────────────────────────────────────────
            Color cf = fullPermits == 0   ? new Color(180, 180, 190)
                     : fullPermits == 10  ? ROJO
                     : NARANJA;
            circFull.setText(String.valueOf(fullPermits));
            circFull.setBackground(cf);
            circFull.setBorder(BorderFactory.createLineBorder(cf.darker(), 2, true));
            lblFullVal.setText(fullPermits + " / 10");
            lblFullVal.setForeground(cf.darker());
            barFull.setValue(fullPermits);
            barFull.setForeground(fullPermits > 0 ? NARANJA : new Color(180, 180, 190));
        });
    }

    // Métodos existentes sin cambios
    public void actualizarCola(final int cantidad) {
        SwingUtilities.invokeLater(() -> {
            barCola.setValue(cantidad);
            barCola.setString("Autos en cola: " + cantidad + " / 10");
        });
    }

    public void actualizarSurtidores(final int ocupados) {
        SwingUtilities.invokeLater(() -> {
            barSurtidores.setValue(ocupados);
            barSurtidores.setString("Surtidores ocupados: " + ocupados + " / 4");
        });
    }

    public void setEstadoPlayero(final int idPlayero, final String estado, final int porcentajeCarga) {
        SwingUtilities.invokeLater(() -> {
            int index = idPlayero - 1;
            lblPlayeros[index].setText("Playero " + idPlayero + ": " + estado);
            barPlayeros[index].setValue(porcentajeCarga);
        });
    }

    // ════════════════════════════════════════════════════════════════════
    //  HELPERS DE CONSTRUCCION
    // ════════════════════════════════════════════════════════════════════

    /** Circulo grande con color de fondo para mostrar el valor del semaforo */
    private JLabel circulo(String texto, Color bg) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.BOLD, 28));
        l.setOpaque(true);
        l.setBackground(bg);
        l.setForeground(Color.WHITE);
        l.setPreferredSize(new Dimension(64, 56));
        l.setBorder(BorderFactory.createLineBorder(bg.darker(), 2, true));
        return l;
    }

    private JProgressBar barSem(int max, int val, Color color) {
        JProgressBar b = new JProgressBar(0, max);
        b.setValue(val);
        b.setStringPainted(false);
        b.setForeground(color);
        b.setBackground(new Color(220, 220, 228));
        b.setPreferredSize(new Dimension(0, 8));
        return b;
    }

    private JLabel tituloSem(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Monospaced", Font.BOLD, 12));
        l.setForeground(new Color(50, 50, 80));
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return l;
    }

    private JLabel labelCentro(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setForeground(new Color(60, 60, 90));
        return l;
    }

    private JLabel labelChico(String texto) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.PLAIN, 10));
        l.setForeground(new Color(120, 120, 140));
        return l;
    }

    /** Panel con borde titulado y fondo blanco */
    private JPanel tarjeta(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 215), 1, true),
            BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(),
                titulo,
                0, 0,
                new Font("Arial", Font.BOLD, 11),
                new Color(60, 60, 100)
            )
        ));
        return p;
    }

    /** Sub-tarjeta para cada semaforo */
    private JPanel subCard() {
        JPanel p = new JPanel(new BorderLayout(4, 6));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 210, 225), 1, true),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return p;
    }
}