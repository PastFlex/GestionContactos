package com.universidad.gestion.view;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel de Gestión de Contactos - Rediseño para Gabriel Monteros - UPS.
 * Implementa estética de tarjetas, renderizado de tabla mejorado y deselección.
 */
public class PanelContactos extends JPanel {
    // Paleta de Colores Moderna
    private final Color COLOR_FONDO = new Color(242, 244, 247);
    private final Color COLOR_TARJETA = Color.WHITE;
    private final Color COLOR_PRIMARIO = new Color(52, 152, 219); // Azul moderno
    private final Color COLOR_TEXTO = new Color(44, 62, 80);

    // Componentes públicos para el controlador
    public JLabel lblTituloDatos, lblCedula, lblNombre, lblTelefono, lblCorreo, lblRecuento;
    public JTextField txtCedula, txtNombre, txtTelefono, txtCorreo, txtFiltro;
    public JButton btnAgregar, btnModificar, btnEliminar, btnExportar;
    public JComboBox<String> comboIdiomas;
    public JTable tablaContactos;
    public DefaultTableModel modeloTabla;
    public JProgressBar barraProgreso;

    public PanelContactos() {
        setBackground(COLOR_FONDO);
        setLayout(new BorderLayout(25, 25));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // --- 1. BARRA SUPERIOR (Buscador e Idiomas) ---
        JPanel pnlSuperior = new JPanel(new BorderLayout());
        pnlSuperior.setOpaque(false);

        txtFiltro = new JTextField(" Buscar contactos...");
        txtFiltro.setPreferredSize(new Dimension(350, 40));
        txtFiltro.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        txtFiltro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        comboIdiomas = new JComboBox<>(new String[]{"Español", "Ingles", "Portugués"});
        comboIdiomas.setPreferredSize(new Dimension(130, 40));

        pnlSuperior.add(txtFiltro, BorderLayout.WEST);
        pnlSuperior.add(comboIdiomas, BorderLayout.EAST);

        // --- 2. ÁREA CENTRAL (Formulario y Tabla) ---
        JPanel pnlCuerpo = new JPanel(new GridBagLayout());
        pnlCuerpo.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();

        // PANEL DE DATOS (Tarjeta Redondeada)
        JPanel pnlForm = crearTarjetaRedondeada();
        pnlForm.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 20, 10, 20);
        c.fill = GridBagConstraints.HORIZONTAL;

        lblTituloDatos = new JLabel("REGISTRO");
        lblTituloDatos.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTituloDatos.setForeground(COLOR_PRIMARIO);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.insets = new Insets(10, 20, 30, 20);
        pnlForm.add(lblTituloDatos, c);

        c.gridwidth = 1; c.insets = new Insets(10, 20, 10, 20);
        agregarCampo(pnlForm, lblCedula = new JLabel("Cédula:"), txtCedula = new JTextField(15), c, 1);
        agregarCampo(pnlForm, lblNombre = new JLabel("Nombre:"), txtNombre = new JTextField(15), c, 2);
        agregarCampo(pnlForm, lblTelefono = new JLabel("Teléfono:"), txtTelefono = new JTextField(15), c, 3);
        agregarCampo(pnlForm, lblCorreo = new JLabel("Email:"), txtCorreo = new JTextField(15), c, 4);

        btnAgregar = crearBotonEstilizado("GUARDAR", COLOR_PRIMARIO, Color.WHITE);
        c.gridy = 5; c.gridx = 0; c.gridwidth = 2; c.insets = new Insets(30, 20, 15, 20);
        pnlForm.add(btnAgregar, c);

        // TABLA DE CONTACTOS
        configurarTabla();
        JScrollPane scroll = new JScrollPane(tablaContactos);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 225, 225)));
        scroll.getViewport().setBackground(Color.WHITE);

        gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        gbc.gridx = 0; gbc.weightx = 0.35; pnlCuerpo.add(pnlForm, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65; gbc.insets = new Insets(0, 20, 0, 0);
        pnlCuerpo.add(scroll, gbc);

        // --- 3. BARRA INFERIOR (Acciones y Progreso) ---
        JPanel pnlInferior = new JPanel(new BorderLayout(0, 20));
        pnlInferior.setOpaque(false);

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        pnlBotones.setOpaque(false);

        // Colores específicos solicitados
        btnModificar = crearBotonEstilizado("MODIFICAR", new Color(52, 152, 219), Color.WHITE);
        btnEliminar = crearBotonEstilizado("ELIMINAR", new Color(231, 76, 60), Color.WHITE);
        btnExportar = crearBotonEstilizado("EXPORTAR CSV", new Color(46, 204, 113), Color.WHITE);

        pnlBotones.add(btnModificar);
        pnlBotones.add(btnEliminar);
        pnlBotones.add(btnExportar);

        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setPreferredSize(new Dimension(0, 8));
        barraProgreso.setBorderPainted(false);
        barraProgreso.setBackground(new Color(220, 225, 230));
        barraProgreso.setForeground(COLOR_PRIMARIO);

        lblRecuento = new JLabel("Contactos en sistema: 0");
        lblRecuento.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));

        pnlInferior.add(pnlBotones, BorderLayout.NORTH);
        pnlInferior.add(barraProgreso, BorderLayout.CENTER);
        pnlInferior.add(lblRecuento, BorderLayout.SOUTH);

        add(pnlSuperior, BorderLayout.NORTH);
        add(pnlCuerpo, BorderLayout.CENTER);
        add(pnlInferior, BorderLayout.SOUTH);
    }

    private void agregarCampo(JPanel p, JLabel lbl, JTextField txt, GridBagConstraints c, int fila) {
        lbl.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        txt.setPreferredSize(new Dimension(0, 38));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 215, 215)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        c.gridy = fila; c.gridx = 0; p.add(lbl, c);
        c.gridx = 1; p.add(txt, c);
    }

    private JPanel crearTarjetaRedondeada() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_TARJETA);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.dispose();
            }
        };
    }

    private JButton crearBotonEstilizado(String texto, Color bg, Color fg) {
        JButton b = new JButton(texto);
        b.setPreferredSize(new Dimension(175, 45));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void configurarTabla() {
        String[] columnas = {"Nombres", "Cédula", "Teléfono", "Email", "Favorito"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public Class<?> getColumnClass(int c) { return c == 4 ? Boolean.class : Object.class; }
        };
        tablaContactos = new JTable(modeloTabla);
        tablaContactos.setRowHeight(40);
        tablaContactos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaContactos.setSelectionBackground(new Color(52, 152, 219, 40));
        tablaContactos.setSelectionForeground(COLOR_TEXTO);
        tablaContactos.setFocusable(false);
        tablaContactos.setShowVerticalLines(false);
        tablaContactos.setGridColor(new Color(240, 240, 240));

        // Renderizador para filas alternas y quitar cuadro de enfoque
        tablaContactos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                }
                setBorder(noFocusBorder);
                return c;
            }
        });

        JTableHeader header = tablaContactos.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }
}