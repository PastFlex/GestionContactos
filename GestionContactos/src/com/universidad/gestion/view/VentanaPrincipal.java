package com.universidad.gestion.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Ventana Principal - Versión Gabriel Monteros - UPS.
 * Implementa navegación lateral dinámica y alineación de marca.
 */
public class VentanaPrincipal extends JFrame {

    // Paneles modulares
    public PanelContactos pnlContactos;
    public PanelEstadisticas pnlEstadisticas;

    // Navegación
    public JPanel contentArea;
    public CardLayout cardLayout;
    public JButton btnNavGestion, btnNavEstadisticas;

    // Menú Contextual (Instanciados para evitar NullPointerException)
    public JMenuItem itemExportar, itemEliminar;

    public VentanaPrincipal() {
        // --- 1. CONFIGURACIÓN DE VENTANA ---
        setTitle("SISTEMA DE GESTIÓN - Gabriel Monteros - UPS");
        setSize(1250, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color colorSidebar = new Color(33, 47, 61); // Azul oscuro profesional
        Color colorFondo = new Color(242, 244, 247);

        setLayout(new BorderLayout());

        // --- 2. INSTANCIACIÓN DE ITEMS DE MENÚ ---
        itemEliminar = new JMenuItem("Eliminar Contacto");
        itemEliminar.setForeground(new Color(192, 57, 43));
        itemExportar = new JMenuItem("Exportar a CSV");

        // --- 3. DISEÑO DE SIDEBAR (BARRA LATERAL) ---
        JPanel sidebar = new JPanel();
        sidebar.setBackground(colorSidebar);
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setLayout(new BorderLayout());

        // Panel Superior: Logo y Nombre
        JPanel pnlLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 40));
        pnlLogo.setOpaque(false);
        JLabel lblLogo = new JLabel("<html>GABRIEL MONTEROS<br>UPS</html>");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlLogo.add(lblLogo);

        // Panel Central: Botones de Navegación
        JPanel pnlBotones = new JPanel();
        pnlBotones.setOpaque(false);
        pnlBotones.setLayout(new BoxLayout(pnlBotones, BoxLayout.Y_AXIS));
        pnlBotones.setBorder(new EmptyBorder(20, 0, 20, 0));

        btnNavGestion = crearBotonMenu("GESTIÓN", true);
        btnNavEstadisticas = crearBotonMenu("REPORTES", false);

        pnlBotones.add(btnNavGestion);
        pnlBotones.add(Box.createRigidArea(new Dimension(0, 15)));
        pnlBotones.add(btnNavEstadisticas);

        // Panel Inferior: Pie de página
        JLabel lblDev = new JLabel("Gabriel Monteros - UPS - 2026");
        lblDev.setForeground(new Color(120, 130, 140));
        lblDev.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDev.setHorizontalAlignment(SwingConstants.CENTER);
        lblDev.setBorder(new EmptyBorder(0, 0, 20, 0));

        sidebar.add(pnlLogo, BorderLayout.NORTH);
        sidebar.add(pnlBotones, BorderLayout.CENTER);
        sidebar.add(lblDev, BorderLayout.SOUTH);

        // --- 4. ÁREA DE CONTENIDO ---
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);

        pnlContactos = new PanelContactos();
        pnlEstadisticas = new PanelEstadisticas();

        contentArea.add(pnlContactos, "GESTION");
        contentArea.add(pnlEstadisticas, "ESTADISTICAS");

        // --- 5. MENÚ CONTEXTUAL (Clic Derecho en Tabla) ---
        JPopupMenu menuContextual = new JPopupMenu();
        menuContextual.add(itemEliminar);
        menuContextual.addSeparator();
        menuContextual.add(itemExportar);
        pnlContactos.tablaContactos.setComponentPopupMenu(menuContextual);

        // --- 6. ENSAMBLAJE ---
        add(sidebar, BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);
    }

    /**
     * Crea los botones del menú lateral con alineación específica.
     */
    private JButton crearBotonMenu(String texto, boolean seleccionado) {
        JButton b = new JButton(texto);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(280, 50));
        b.setPreferredSize(new Dimension(280, 50));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        actualizarEstiloBoton(b, seleccionado);
        return b;
    }

    /**
     * Mueve la barra indicadora y cambia el estilo visual dinámicamente.
     */
    public void actualizarEstiloBoton(JButton boton, boolean seleccionado) {
        if (seleccionado) {
            boton.setFont(new Font("Segoe UI", Font.BOLD, 15));
            boton.setForeground(Color.WHITE);
            // Barra blanca a la izquierda y margen para alinear texto con el logo
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 5, 0, 0, Color.WHITE),
                    BorderFactory.createEmptyBorder(0, 55, 0, 0)
            ));
        } else {
            boton.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            boton.setForeground(new Color(170, 180, 190));
            // Sin barra, manteniendo el mismo margen para evitar saltos de texto
            boton.setBorder(BorderFactory.createEmptyBorder(0, 60, 0, 0));
        }
    }
}