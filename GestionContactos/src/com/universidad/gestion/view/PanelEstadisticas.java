package com.universidad.gestion.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel de Estadísticas - Versión Final Gabriel Monteros - UPS.
 * Rediseño con tarjetas modernas, sombras suaves y estética limpia.
 */
public class PanelEstadisticas extends JPanel {
    // Colores del Dashboard
    private final Color COLOR_FONDO = new Color(242, 244, 247);
    private final Color COLOR_AZUL = new Color(52, 152, 219);
    private final Color COLOR_AMARILLO = new Color(241, 196, 15);
    private final Color COLOR_TEXTO = new Color(44, 62, 80);

    private JLabel lblTituloPrincipal, lblTituloTarjetaTotal, lblTituloTarjetaFavs;
    private JLabel lblTotalContactos, lblTotalFavoritos;
    public JProgressBar barraProgresoEst;

    public PanelEstadisticas() {
        setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(0, 30));
        setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // 1. TÍTULO SUPERIOR
        lblTituloPrincipal = new JLabel("DASHBOARD DE REPORTES", SwingConstants.LEFT);
        lblTituloPrincipal.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 28));
        lblTituloPrincipal.setForeground(COLOR_TEXTO);
        add(lblTituloPrincipal, BorderLayout.NORTH);

        // 2. PANEL CENTRAL DE TARJETAS
        JPanel panelTarjetas = new JPanel(new GridLayout(1, 2, 30, 0));
        panelTarjetas.setOpaque(false);

        // --- TARJETA: TOTAL CONTACTOS ---
        lblTotalContactos = new JLabel("0");
        lblTituloTarjetaTotal = new JLabel("TOTAL DE CONTACTOS");
        JPanel cardTotal = crearTarjetaDashboard(lblTotalContactos, lblTituloTarjetaTotal, "", COLOR_AZUL);

        // --- TARJETA: FAVORITOS ---
        lblTotalFavoritos = new JLabel("0");
        lblTituloTarjetaFavs = new JLabel("CONTACTOS FAVORITOS");
        JPanel cardFavs = crearTarjetaDashboard(lblTotalFavoritos, lblTituloTarjetaFavs, "", COLOR_AMARILLO);

        panelTarjetas.add(cardTotal);
        panelTarjetas.add(cardFavs);
        add(panelTarjetas, BorderLayout.CENTER);

        // 3. BARRA DE PROGRESO INFERIOR (Estilizada)
        JPanel pnlSur = new JPanel(new BorderLayout(0, 10));
        pnlSur.setOpaque(false);

        barraProgresoEst = new JProgressBar(0, 100);
        barraProgresoEst.setPreferredSize(new Dimension(0, 10));
        barraProgresoEst.setBorderPainted(false);
        barraProgresoEst.setBackground(new Color(210, 215, 220));
        barraProgresoEst.setForeground(COLOR_AZUL);

        pnlSur.add(barraProgresoEst, BorderLayout.CENTER);
        add(pnlSur, BorderLayout.SOUTH);
    }

    /**
     * Crea una tarjeta con diseño limpio, icono y valor destacado.
     */
    private JPanel crearTarjetaDashboard(JLabel lblValor, JLabel lblTitulo, String icono, Color colorAcento) {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Dibujar fondo blanco redondeado
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                // Línea de acento lateral
                g2.setColor(colorAcento);
                g2.fill(new RoundRectangle2D.Float(0, 20, 6, getHeight() - 40, 5, 5));
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setLayout(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST;

        // Icono (Usando un JLabel con el emoji/caracter)
        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI", Font.PLAIN, 40));
        lblIcono.setForeground(colorAcento);
        gbc.gridy = 0; p.add(lblIcono, gbc);

        // Título de la tarjeta
        lblTitulo.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        lblTitulo.setForeground(new Color(127, 140, 141));
        gbc.gridy = 1; gbc.insets = new Insets(10, 0, 0, 0);
        p.add(lblTitulo, gbc);

        // Valor numérico
        lblValor.setFont(new Font("Segoe UI Bold", Font.PLAIN, 60));
        lblValor.setForeground(COLOR_TEXTO);
        gbc.gridy = 2; gbc.insets = new Insets(5, 0, 0, 0);
        p.add(lblValor, gbc);

        return p;
    }

    // --- MÉTODOS PARA EL CONTROLADOR ---

    public void setTotalContactos(int total) {
        lblTotalContactos.setText(String.valueOf(total));
    }

    public void setTotalFavoritos(int total) {
        lblTotalFavoritos.setText(String.valueOf(total));
    }

    public void actualizarTitulos(String principal, String t1, String t2) {
        lblTituloPrincipal.setText(principal);
        lblTituloTarjetaTotal.setText(t1);
        lblTituloTarjetaFavs.setText(t2);
    }
}