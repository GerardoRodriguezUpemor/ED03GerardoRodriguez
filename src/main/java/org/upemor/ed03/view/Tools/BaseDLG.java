package org.upemor.ed03.view.Tools;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**@author gera_**/
public abstract class BaseDLG extends JPanel {
    
    protected JLabel lbBuscar;
    protected JTextField tfBuscar;
    protected JButton btnBuscar;

    protected JButton btnEliminar;
    protected JButton btnEditar;
    protected JButton btnAgregar;

    protected DefaultTableModel modeloTabla;
    protected JTable tbResultado;

    // Constructor para paneles de listado
    public BaseDLG(JFrame padre, boolean modal) {
        initComponents();
    }

    // Inicializa los componentes comunes para todos los paneles de listado
    private void initComponents() {
        // Etiqueta de búsqueda
        lbBuscar = new JLabel("Proporciona el nombre a buscar:");
        lbBuscar.setFont(this.getFont().deriveFont(Font.BOLD));
        
        // Campo de búsqueda
        tfBuscar = new JTextField();
        
        // Botón de búsqueda con estilo
        btnBuscar = new JButton("Buscar");
        btnBuscar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnBuscar.setForeground(Color.decode("#C5E7CD"));
        btnBuscar.setBackground(Color.decode("#4CD964"));
        btnBuscar.addActionListener(event -> {eventoBotonBuscar();});

        // Botón de eliminar con estilo
        btnEliminar = new JButton("Eliminar");
        btnEliminar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnEliminar.setForeground(Color.decode("#C5E7CD"));
        btnEliminar.setBackground(Color.decode("#FF2D55"));
        btnEliminar.addActionListener(event -> {eventoBotonEliminar();});
        
        // Botón de editar con estilo
        btnEditar = new JButton("Editar");
        btnEditar.setForeground(Color.decode("#C5E7CD"));
        btnEditar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnEditar.setBackground(Color.decode("#898989"));
        btnEditar.addActionListener(event -> {eventoBotonEditar();});

        // Botón de agregar con estilo
        btnAgregar = new JButton("Agregar");
        btnAgregar.setForeground(Color.decode("#C5E7CD"));
        btnAgregar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnAgregar.setBackground(Color.decode("#007AFF"));
        btnAgregar.addActionListener(event -> {eventoBotonAgregar();});

        // Configuración de la tabla
        modeloTabla = new DefaultTableModel();
        tbResultado = new JTable();
        tbResultado.setModel(modeloTabla);
        tbResultado.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tbResultado.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Configuración del layout y añadir componentes
        this.setLayout(new GridBagLayout());
        this.add(lbBuscar, crearRestricciones(0,0,12,1,true));
        this.add(tfBuscar, crearRestricciones(0,1,10,1,true));
        this.add(btnBuscar, crearRestricciones(10,1,2,1,false));

        this.add(new JLabel(""),crearRestricciones(0,2,6,1,true));
        this.add(btnEliminar, crearRestricciones(6,2,2,1,false));
        this.add(btnEditar, crearRestricciones(8,2,2,1,false));
        this.add(btnAgregar, crearRestricciones(10,2,2,1,false));

        // Scroll para la tabla
        JScrollPane scrollPane = new JScrollPane(tbResultado);
        this.add(scrollPane, crearRestricciones(0,3,12,10,true));
    }

    // Obtiene el ID seleccionado en la tabla
    protected long seleccionarID() throws Exception {
        int filaSeleccionada = tbResultado.getSelectedRow();
        if (filaSeleccionada < 0) {
            return 0;
        }
        long ID = (long) tbResultado.getValueAt(filaSeleccionada, 0);
        return ID;
    }

    // Crea restricciones para el GridBagLayout
    private GridBagConstraints constraints;
    protected GridBagConstraints crearRestricciones(
            int posicionX, int posicionY, int tamanioX, int tamanioY, boolean responsivo) {
        if (constraints == null)
            constraints = new GridBagConstraints();
        constraints.gridx = posicionX;      // Posición en columna (X)
        constraints.gridy = posicionY;      // Posición en fila (Y)
        constraints.gridwidth = tamanioX;   // Tamaño en columnas (X)
        constraints.gridheight = tamanioY;  // Tamaño en filas (Y)
        constraints.ipadx = 10;             // Padding X
        constraints.ipady = 10;             // Padding Y
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = responsivo ? 1.0 : 0.0;
        return constraints;
    }

    // Métodos abstractos que deben implementar las clases hijas
    protected abstract void eventoBotonEliminar();
    protected abstract void eventoBotonEditar();
    protected abstract void eventoBotonAgregar();
    protected abstract void eventoBotonBuscar();
}
