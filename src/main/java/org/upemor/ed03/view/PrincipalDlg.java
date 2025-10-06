package org.upemor.ed03.view;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

import org.upemor.ed03.view.Administracion.producto.ProductosDLG;

/**@author gera_**/
public class PrincipalDlg extends JFrame {
    
    // Panel actual que se está mostrando
    private JPanel panelActual;
    
    public PrincipalDlg() {
        init();
    }
    
    private void init() {
        // Configurar el menú principal
        JMenuBar menuPrincipal = new JMenuBar();
            JMenu menuInventario = new JMenu("Inventario");
                JMenuItem gestionarProductos = new JMenuItem("Gestionar Productos");
                    // Cuando se hace clic en este menú, se abre el nuevo panel de productos
                    gestionarProductos.addActionListener(cmd -> cambiarContenido(new ProductosDLG()));
                menuInventario.add(gestionarProductos);
            menuPrincipal.add(menuInventario);
        
        this.setJMenuBar(menuPrincipal);
        
        // Configurar la ventana principal
        this.setTitle("Sistema de Inventario");
        this.setSize(900, 600);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Por defecto, mostrar el nuevo panel de gestión de productos
        // Solo creo el panel una vez
        panelActual = new ProductosDLG();
        this.getContentPane().add(panelActual);
        
        this.setVisible(true);
    }
    
    // Método para cambiar el contenido del panel principal
    private void cambiarContenido(JPanel nuevoPanel) {
        // Si el panel es del mismo tipo que el actual, no hacemos nada
        if (panelActual != null && panelActual.getClass() == nuevoPanel.getClass()) {
            return;
        }
        
        this.getContentPane().removeAll();
        panelActual = nuevoPanel;
        this.getContentPane().add(panelActual);
        this.revalidate();
        this.repaint();
    }
}
