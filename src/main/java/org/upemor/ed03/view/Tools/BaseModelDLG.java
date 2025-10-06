package org.upemor.ed03.view.Tools;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;

/**@author gera_**/
public abstract class BaseModelDLG extends JDialog {

    protected long ID = 0;
    protected JButton btnAceptar;
    protected JButton btnCancelar;

    // Constructor para diálogos modales
    public BaseModelDLG(JFrame padre, boolean modal) {
        super(padre, modal);
        init();
    }

    // Inicializa los componentes comunes para todos los diálogos modales
    private void init() {
        // Botón Aceptar con estilo
        btnAceptar = new JButton("Aceptar");
        btnAceptar.setForeground(Color.decode("#C5E7CD"));
        btnAceptar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnAceptar.setBackground(Color.decode("#007AFF"));
        btnAceptar.addActionListener(event -> {eventoBotonAceptar();});

        // Botón Cancelar con estilo
        btnCancelar = new JButton("Cancelar");
        btnCancelar.setForeground(Color.decode("#C5E7CD"));
        btnCancelar.setFont(this.getFont().deriveFont(Font.BOLD));
        btnCancelar.setBackground(Color.decode("#FF2D55"));
        btnCancelar.addActionListener(event -> {eventoBotonCancelar();});

        // Configurar el layout del diálogo
        setLayout(new GridBagLayout());
        this.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    //Evento al presionar el botón Cancelar
    protected void eventoBotonCancelar() {
        this.dispose();
    }

    // Evento al presionar el botón Aceptar (debe ser implementado por clases hijas)
    protected abstract void eventoBotonAceptar();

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
}
