package org.upemor.ed03.view.Administracion.producto;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import org.upemor.ed03.controller.ProductosController;
import org.upemor.ed03.model.entity.Productos;
import org.upemor.ed03.view.Tools.BaseModelDLG;

/**
 * Diálogo modal para crear o editar productos.
 * Extiende BaseModelDLG usando el patrón Template Method.
 * 
 * @author gera_
 */
public class ProductoModalDLG extends BaseModelDLG {

    private ProductosController controller;
    private long ID;

    private JLabel lbNombre;
    private JTextField tfNombre;
    private JLabel lbPrecio;
    private JTextField tfPrecio;
    private JLabel lbStock;
    private JTextField tfStock;

    /**
     * Constructor para crear un nuevo producto (ID = 0)
     * @param padre JFrame padre del diálogo
     * @param modal true si el diálogo debe ser modal
     */
    public ProductoModalDLG(JFrame padre, boolean modal) {
        super(padre, modal);
        this.ID = 0; // ID = 0 indica un nuevo registro
        init();
    }
    
    /**
     * Constructor para editar un producto existente
     * @param padre JFrame padre del diálogo
     * @param modal true si el diálogo debe ser modal
     * @param ID Identificador del producto a editar
     */
    public ProductoModalDLG(JFrame padre, boolean modal, long ID) {
        super(padre, modal);
        this.ID = ID;
        init();
        if (ID > 0) {
            cargarDatos(); // Cargar datos solo si es un ID válido
        }
    }
    /**
     * Inicializa los componentes específicos del diálogo de productos.
     * Configura labels, text fields, layout y listeners.
     */
    private void init() {
        try {
            controller = new ProductosController();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al inicializar el controlador:\n" + ex.getMessage(), 
                "Error Crítico", 
                JOptionPane.ERROR_MESSAGE);
        }
        
        // Inicialización de componentes
        lbNombre = new JLabel("Nombre:");
        tfNombre = new JTextField();
        
        lbPrecio = new JLabel("Precio:");
        tfPrecio = new JTextField();
        
        lbStock = new JLabel("Stock:");
        tfStock = new JTextField();

        // Añadir componentes al layout
        add(lbNombre, crearRestricciones(0, 0, 12, 1, true));
        add(tfNombre, crearRestricciones(0, 1, 12, 1, true));
        
        add(lbPrecio, crearRestricciones(0, 2, 12, 1, true));
        add(tfPrecio, crearRestricciones(0, 3, 12, 1, true));
        
        add(lbStock, crearRestricciones(0, 4, 12, 1, true));
        add(tfStock, crearRestricciones(0, 5, 12, 1, true));

        // Espacio y botones
        add(new JLabel(""), crearRestricciones(0, 6, 8, 1, true));
        add(btnAceptar, crearRestricciones(8, 6, 2, 1, false));
        add(btnCancelar, crearRestricciones(10, 6, 2, 1, false));

        // Configuración del diálogo
        this.setTitle(ID > 0 ? "Editar Producto" : "Nuevo Producto");
        this.pack();
        this.setSize(400, 300);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    /**
     * Carga los datos del producto desde la base de datos y los muestra en el formulario.
     * Se ejecuta solo cuando se edita un producto existente (ID > 0).
     */
    private void cargarDatos() {
        try {
            Productos producto = controller.getById(ID);
            if (producto != null) {
                tfNombre.setText(producto.getNombre());
                tfPrecio.setText(String.valueOf(producto.getPrecio()));
                tfStock.setText(String.valueOf(producto.getStock()));
            } else {
                JOptionPane.showMessageDialog(this, 
                    "❌ No se encontró el producto con ID: " + ID, 
                    "Error - Producto no encontrado", 
                    JOptionPane.ERROR_MESSAGE);
                this.dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al cargar datos del producto:\n" + ex.getMessage(), 
                "Error de Carga", 
                JOptionPane.ERROR_MESSAGE);
            this.dispose();
        }
    }

    /**
     * Evento ejecutado al presionar el botón Aceptar.
     * Valida los campos del formulario y guarda el producto (creación o actualización).
     * Implementa el método abstracto de BaseModelDLG (patrón Template Method).
     */
    @Override
    protected void eventoBotonAceptar() {
        try {
            // Validación 1: Nombre no vacío
            if (tfNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ El nombre del producto es obligatorio", 
                    "Validación - Campo Requerido", 
                    JOptionPane.WARNING_MESSAGE);
                tfNombre.requestFocus();
                return;
            }
            
            // Validación 2: Precio válido y no negativo
            long precio;
            try {
                precio = Long.parseLong(tfPrecio.getText().trim());
                if (precio < 0) {
                    JOptionPane.showMessageDialog(this, 
                        "⚠️ El precio no puede ser negativo\nValor ingresado: " + precio, 
                        "Validación - Precio Inválido", 
                        JOptionPane.WARNING_MESSAGE);
                    tfPrecio.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ Debe ingresar un precio válido (número entero)\nEjemplo: 100, 250, 1500", 
                    "Validación - Formato de Precio", 
                    JOptionPane.WARNING_MESSAGE);
                tfPrecio.requestFocus();
                return;
            }
            
            // Validación 3: Stock válido y no negativo
            int stock;
            try {
                stock = Integer.parseInt(tfStock.getText().trim());
                if (stock < 0) {
                    JOptionPane.showMessageDialog(this, 
                        "⚠️ El stock no puede ser negativo\nValor ingresado: " + stock, 
                        "Validación - Stock Inválido", 
                        JOptionPane.WARNING_MESSAGE);
                    tfStock.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ Debe ingresar un stock válido (número entero)\nEjemplo: 10, 25, 100", 
                    "Validación - Formato de Stock", 
                    JOptionPane.WARNING_MESSAGE);
                tfStock.requestFocus();
                return;
            }
            
            // Preparar el objeto producto
            Productos producto;
            if (ID > 0) {
                // Edición de producto existente
                producto = controller.getById(ID);
                if (producto == null) {
                    JOptionPane.showMessageDialog(this, 
                        "❌ El producto con ID " + ID + " ya no existe en la base de datos", 
                        "Error - Producto Eliminado", 
                        JOptionPane.ERROR_MESSAGE);
                    this.dispose();
                    return;
                }
            } else {
                // Nuevo producto
                producto = new Productos();
            }
            
            producto.setNombre(tfNombre.getText().trim());
            producto.setPrecio(precio);
            producto.setStock(stock);
            
            // Guardar (el controlador decidirá CREATE o UPDATE)
            boolean resultado = controller.save(producto);
            if (resultado) {
                String mensaje = ID > 0 
                    ? "✅ Producto actualizado correctamente" 
                    : "✅ Producto creado correctamente";
                JOptionPane.showMessageDialog(this, 
                    mensaje + "\n\nNombre: " + producto.getNombre() + "\nPrecio: $" + producto.getPrecio() + "\nStock: " + producto.getStock(), 
                    "Operación Exitosa", 
                    JOptionPane.INFORMATION_MESSAGE);
                this.dispose(); // Cerrar el diálogo
            } else {
                JOptionPane.showMessageDialog(this, 
                    "❌ No se pudo guardar el producto en la base de datos\nIntente nuevamente", 
                    "Error de Guardado", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error inesperado al guardar el producto:\n" + e.getMessage(), 
                "Error Crítico", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("❌ Excepción en ProductoModalDLG.eventoBotonAceptar(): " + e.getMessage());
            e.printStackTrace();
        }
    }
}
