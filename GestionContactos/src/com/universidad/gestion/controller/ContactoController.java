package com.universidad.gestion.controller;

import com.universidad.gestion.model.Contacto;
import com.universidad.gestion.model.ContactoDAO;
import com.universidad.gestion.view.VentanaPrincipal;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class ContactoController {
    private final VentanaPrincipal vista;
    private final ContactoDAO modelo;
    private final TableRowSorter<DefaultTableModel> sorter;
    private ResourceBundle rb;

    public ContactoController(VentanaPrincipal vista, ContactoDAO modelo) {
        this.vista = vista;
        this.modelo = modelo;
        this.sorter = new TableRowSorter<>(vista.pnlContactos.modeloTabla);
        this.vista.pnlContactos.tablaContactos.setRowSorter(sorter);

        // Carga inicial en Español
        cargarIdioma("es");

        initListeners();
        actualizarTodo();
        configurarDeseleccionGlobal();
    }

    private void initListeners() {
        // --- Navegación Dinámica (Sidebar) ---
        vista.btnNavGestion.addActionListener(e -> cambiarVista("GESTION", vista.btnNavGestion));
        vista.btnNavEstadisticas.addActionListener(e -> cambiarVista("ESTADISTICAS", vista.btnNavEstadisticas));

        // --- Acciones de Gestión ---
        vista.pnlContactos.btnAgregar.addActionListener(e -> guardarContacto());
        vista.pnlContactos.btnModificar.addActionListener(e -> modificarContacto());
        vista.pnlContactos.btnEliminar.addActionListener(e -> eliminarContacto());
        vista.pnlContactos.btnExportar.addActionListener(e -> exportarConProgreso());
        vista.pnlContactos.comboIdiomas.addActionListener(e -> gestionarIdioma());

        // --- Menú Contextual (Clic Derecho) ---
        vista.itemEliminar.addActionListener(e -> eliminarContacto());
        vista.itemExportar.addActionListener(e -> exportarConProgreso());

        // --- Buscador ---
        vista.pnlContactos.txtFiltro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String texto = vista.pnlContactos.txtFiltro.getText();
                // Si el texto es igual al placeholder, no filtrar
                if (rb != null && texto.equals(rb.getString("placeholder.buscar"))) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
                }
            }
        });

        // --- Selección de Fila ---
        vista.pnlContactos.tablaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFila();
            }
        });

        // --- Listener para Favoritos (Alertas Traducidas) ---
        vista.pnlContactos.modeloTabla.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                int fila = e.getFirstRow();
                int col = e.getColumn();
                if (col == 4) {
                    Boolean fav = (Boolean) vista.pnlContactos.modeloTabla.getValueAt(fila, col);
                    String cedula = (String) vista.pnlContactos.modeloTabla.getValueAt(fila, 1);
                    modelo.cambiarEstadoFavorito(cedula, fav);
                    actualizarDashboard();

                    String msgKey = fav ? "msg.favorito.si" : "msg.favorito.no";
                    mostrarMensaje(msgKey, JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
    }

    private void configurarDeseleccionGlobal() {
        // Permite deseleccionar al hacer clic en el fondo del panel
        vista.pnlContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                vista.pnlContactos.tablaContactos.clearSelection();
                limpiarCampos();
            }
        });
    }

    private void cambiarVista(String cardName, JButton botonActivo) {
        vista.cardLayout.show(vista.contentArea, cardName);
        // Mueve la barra indicadora blanca al botón seleccionado dinámicamente
        vista.actualizarEstiloBoton(vista.btnNavGestion, botonActivo == vista.btnNavGestion);
        vista.actualizarEstiloBoton(vista.btnNavEstadisticas, botonActivo == vista.btnNavEstadisticas);
    }

    private void gestionarIdioma() {
        String sel = (String) vista.pnlContactos.comboIdiomas.getSelectedItem();
        String lang = switch (sel) {
            case "Ingles" -> "en";
            case "Portugués" -> "pt";
            default -> "es";
        };
        cargarIdioma(lang);
        aplicarTraducciones();
        actualizarTodo();
    }

    private void cargarIdioma(String lang) {
        try {
            this.rb = ResourceBundle.getBundle("i18n.traducción", new Locale(lang));
        } catch (Exception e) {
            System.err.println("Error al cargar i18n para: " + lang);
        }
    }

    private void aplicarTraducciones() {
        if (rb == null) return;

        // 1. Cabeceras de Tabla
        String[] cabeceras = {
                rb.getString("col.nombres"), rb.getString("col.cedula"),
                rb.getString("col.telf"), rb.getString("col.email"),
                rb.getString("col.favorito")
        };
        vista.pnlContactos.modeloTabla.setColumnIdentifiers(cabeceras);

        // 2. Sidebar y Navegación
        vista.btnNavGestion.setText(rb.getString("tab.gestion"));
        vista.btnNavEstadisticas.setText(rb.getString("tab.estadisticas"));

        // 3. Panel de Datos (Inputs y Botones)
        vista.pnlContactos.lblTituloDatos.setText(rb.getString("titulo.datos"));
        vista.pnlContactos.lblCedula.setText(rb.getString("label.cedula"));
        vista.pnlContactos.lblNombre.setText(rb.getString("label.nombre"));
        vista.pnlContactos.lblTelefono.setText(rb.getString("label.telefono"));
        vista.pnlContactos.lblCorreo.setText(rb.getString("label.correo"));
        vista.pnlContactos.btnAgregar.setText(rb.getString("btn.guardar"));

        // 4. Botones de Acción
        vista.pnlContactos.btnModificar.setText(rb.getString("btn.modificar"));
        vista.pnlContactos.btnEliminar.setText(rb.getString("btn.eliminar"));
        vista.pnlContactos.btnExportar.setText(rb.getString("btn.exportar"));

        // 5. Placeholder del Buscador (Corrección solicitada)
        vista.pnlContactos.txtFiltro.setText(rb.getString("placeholder.buscar"));

        // 6. Dashboard
        vista.pnlEstadisticas.actualizarTitulos(
                rb.getString("dashboard.titulo"),
                rb.getString("card.total"),
                rb.getString("card.favoritos")
        );
    }

    private void actualizarTodo() {
        actualizarTabla();
        actualizarDashboard();
        // Actualizar Recuento Traducido
        if (rb != null) {
            int total = modelo.obtenerTodos().size();
            vista.pnlContactos.lblRecuento.setText(rb.getString("label.recuento") + ": " + total);
        }
    }

    private void actualizarDashboard() {
        List<Contacto> lista = modelo.obtenerTodos();
        vista.pnlEstadisticas.setTotalContactos(lista.size());
        vista.pnlEstadisticas.setTotalFavoritos((int) lista.stream().filter(Contacto::isFavorito).count());
    }

    private void actualizarTabla() {
        DefaultTableModel dt = vista.pnlContactos.modeloTabla;
        dt.setRowCount(0);
        for (Contacto c : modelo.obtenerTodos()) {
            dt.addRow(new Object[]{c.getNombre(), c.getCedula(), c.getTelefono(), c.getCorreo(), c.isFavorito()});
        }
    }

    private void guardarContacto() {
        String ced = vista.pnlContactos.txtCedula.getText().trim();
        String nom = vista.pnlContactos.txtNombre.getText().trim();
        if (!ced.isEmpty() && !nom.isEmpty()) {
            modelo.agregarContacto(new Contacto(ced, nom, vista.pnlContactos.txtTelefono.getText(), vista.pnlContactos.txtCorreo.getText()));
            actualizarTodo();
            limpiarCampos();
            mostrarMensaje("msg.guardado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void modificarContacto() {
        int fila = vista.pnlContactos.tablaContactos.getSelectedRow();
        if (fila != -1) {
            int i = vista.pnlContactos.tablaContactos.convertRowIndexToModel(fila);
            String ced = vista.pnlContactos.modeloTabla.getValueAt(i, 1).toString();
            if (modelo.eliminarContacto(ced)) {
                guardarContacto();
            }
        }
    }

    private void eliminarContacto() {
        int fila = vista.pnlContactos.tablaContactos.getSelectedRow();
        if (fila != -1) {
            int confirm = JOptionPane.showConfirmDialog(vista, rb.getString("msg.confirmar.eliminar"), "Gabriel Monteros - UPS", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int i = vista.pnlContactos.tablaContactos.convertRowIndexToModel(fila);
                String ced = vista.pnlContactos.modeloTabla.getValueAt(i, 1).toString();
                if (modelo.eliminarContacto(ced)) {
                    actualizarTodo();
                    limpiarCampos();
                    mostrarMensaje("msg.eliminado", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }
    }

    private void exportarConProgreso() {
        new Thread(() -> {
            try {
                vista.pnlContactos.btnExportar.setEnabled(false);
                for (int i = 0; i <= 100; i += 10) {
                    final int p = i;
                    SwingUtilities.invokeLater(() -> vista.pnlContactos.barraProgreso.setValue(p));
                    Thread.sleep(80);
                }
                modelo.exportarCSV("contactos_monteros.csv");
                mostrarMensaje("barra.exito", JOptionPane.INFORMATION_MESSAGE);
                SwingUtilities.invokeLater(() -> vista.pnlContactos.barraProgreso.setValue(0));
            } catch (Exception ex) { ex.printStackTrace(); }
            finally { vista.pnlContactos.btnExportar.setEnabled(true); }
        }).start();
    }

    private void mostrarMensaje(String key, int tipo) {
        if (rb != null) {
            JOptionPane.showMessageDialog(vista, rb.getString(key), "Gabriel Monteros - UPS", tipo);
        }
    }

    private void seleccionarFila() {
        int fila = vista.pnlContactos.tablaContactos.getSelectedRow();
        if (fila != -1) {
            int i = vista.pnlContactos.tablaContactos.convertRowIndexToModel(fila);
            DefaultTableModel m = vista.pnlContactos.modeloTabla;
            vista.pnlContactos.txtNombre.setText(m.getValueAt(i, 0).toString());
            vista.pnlContactos.txtCedula.setText(m.getValueAt(i, 1).toString());
            vista.pnlContactos.txtTelefono.setText(m.getValueAt(i, 2).toString());
            vista.pnlContactos.txtCorreo.setText(m.getValueAt(i, 3).toString());
        }
    }

    private void limpiarCampos() {
        vista.pnlContactos.txtCedula.setText("");
        vista.pnlContactos.txtNombre.setText("");
        vista.pnlContactos.txtTelefono.setText("");
        vista.pnlContactos.txtCorreo.setText("");
        vista.pnlContactos.tablaContactos.clearSelection();
    }
}