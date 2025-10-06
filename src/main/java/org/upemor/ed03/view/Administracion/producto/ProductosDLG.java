package org.upemor.ed03.view.Administracion.producto;

import java.util.List;
import javax.swing.JOptionPane;

import org.upemor.ed03.ED03;
import org.upemor.ed03.controller.ProductosController;
import org.upemor.ed03.model.entity.Productos;
import org.upemor.ed03.view.Tools.BaseDLG;

/**
 * Panel de administración de productos con tabla CRUD.
 * Extiende BaseDLG usando el patrón Template Method para gestionar
 * las operaciones de búsqueda, creación, edición y eliminación de productos.
 * 
 * @author gera_
 */
public class ProductosDLG extends BaseDLG {

    private ProductosController controller;

    /**
     * Constructor del panel de productos.
     * Inicializa el controlador, configura la tabla y carga los datos iniciales.
     */
    public ProductosDLG() {
        super(null, false);
        init();
    }

    /**
     * Inicializa los componentes específicos del panel de productos.
     * Configura columnas de la tabla, textos de botones y carga datos iniciales.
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

        // Configurar columnas de la tabla
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("Nombre");
        modeloTabla.addColumn("Precio");
        modeloTabla.addColumn("Stock");

        // Configurar textos específicos
        lbBuscar.setText("Nombre del producto a buscar:");
        btnBuscar.setText("Buscar Producto");
        btnAgregar.setText("Agregar Producto");
        btnEditar.setText("Editar Producto");
        btnEliminar.setText("Eliminar Producto");

        // Cargar datos iniciales
        eventoBotonBuscar();
    }

    /**
     * Evento del botón Buscar.
     * Busca productos por nombre (si hay texto) o muestra todos los productos (si está vacío).
     * Actualiza la tabla con los resultados de la búsqueda.
     * Implementa el método abstracto de BaseDLG (patrón Template Method).
     */
    @Override
    protected void eventoBotonBuscar() {
        try {
            // Limpiar la tabla
            while (modeloTabla.getRowCount() > 0) {
                modeloTabla.removeRow(0);
            }

            // Obtener texto de búsqueda
            String textoBusqueda = tfBuscar.getText().trim();
            List<Productos> productos;
            
            // Si hay texto de búsqueda, filtrar por nombre
            if (!textoBusqueda.isEmpty()) {
                productos = controller.searchByName(textoBusqueda);
            } else {
                productos = controller.getAll();
            }

            // Llenar la tabla con los productos
            for (Productos producto : productos) {
                Object[] datos = {
                    producto.getId(),
                    producto.getNombre(),
                    producto.getPrecio(),
                    producto.getStock()
                };
                modeloTabla.addRow(datos);
            }
            
            // Mensaje informativo si no hay resultados
            if (productos.isEmpty() && !textoBusqueda.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "ℹ️ No se encontraron productos con el nombre: \"" + textoBusqueda + "\"", 
                    "Sin Resultados", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al buscar productos:\n" + ex.getMessage(), 
                "Error de Búsqueda", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("❌ Excepción en ProductosDLG.eventoBotonBuscar(): " + ex.getMessage());
        }
    }

    /**
     * Evento del botón Eliminar.
     * Elimina el producto seleccionado después de confirmar con el usuario.
     * Actualiza la tabla después de la eliminación.
     * Implementa el método abstracto de BaseDLG (patrón Template Method).
     */
    @Override
    protected void eventoBotonEliminar() {
        try {
            long ID = seleccionarID();
            if (ID <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ Debe seleccionar un producto de la tabla para eliminar", 
                    "Selección Requerida", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Confirmar eliminación
            int confirmacion = JOptionPane.showConfirmDialog(this, 
                "⚠️ ¿Está seguro de eliminar el producto seleccionado?\n\nEsta acción no se puede deshacer.", 
                "Confirmar Eliminación", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE);

            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean eliminado = controller.delete(ID);
                if (eliminado) {
                    JOptionPane.showMessageDialog(this, 
                        "✅ Producto eliminado correctamente", 
                        "Eliminación Exitosa", 
                        JOptionPane.INFORMATION_MESSAGE);
                    eventoBotonBuscar(); // Actualizar la tabla
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "❌ No se pudo eliminar el producto\nEs posible que ya haya sido eliminado", 
                        "Error de Eliminación", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al eliminar producto:\n" + ex.getMessage(), 
                "Error Crítico", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("❌ Excepción en ProductosDLG.eventoBotonEliminar(): " + ex.getMessage());
        }
    }

    /**
     * Evento del botón Editar.
     * Abre el diálogo modal para editar el producto seleccionado.
     * Actualiza la tabla después de cerrar el diálogo.
     * Implementa el método abstracto de BaseDLG (patrón Template Method).
     */
    @Override
    protected void eventoBotonEditar() {
        try {
            long ID = seleccionarID();
            if (ID <= 0) {
                JOptionPane.showMessageDialog(this, 
                    "⚠️ Debe seleccionar un producto de la tabla para editar", 
                    "Selección Requerida", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Mostrar diálogo modal para edición
            new ProductoModalDLG(
                ED03.getPrincipalDlg(), // JFrame padre
                true, // Modal
                ID // ID del producto a editar
            );

            // Actualizar tabla después de cerrar el diálogo
            eventoBotonBuscar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al editar producto:\n" + ex.getMessage(), 
                "Error de Edición", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("❌ Excepción en ProductosDLG.eventoBotonEditar(): " + ex.getMessage());
        }
    }

    /**
     * Evento del botón Agregar.
     * Abre el diálogo modal para crear un nuevo producto.
     * Actualiza la tabla después de cerrar el diálogo.
     * Implementa el método abstracto de BaseDLG (patrón Template Method).
     */
    @Override
    protected void eventoBotonAgregar() {
        try {
            // Mostrar diálogo modal para nuevo producto
            new ProductoModalDLG(
                ED03.getPrincipalDlg(), // JFrame padre
                true // Modal
            );

            // Actualizar tabla después de cerrar el diálogo
            eventoBotonBuscar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "❌ Error al agregar producto:\n" + ex.getMessage(), 
                "Error de Creación", 
                JOptionPane.ERROR_MESSAGE);
            System.err.println("❌ Excepción en ProductosDLG.eventoBotonAgregar(): " + ex.getMessage());
        }
    }
}
