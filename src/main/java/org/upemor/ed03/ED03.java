package org.upemor.ed03;

import com.formdev.flatlaf.themes.FlatMacLightLaf;
import javax.swing.UIManager;
import lombok.Getter;

import org.upemor.ed03.model.repository.MiConexion;
import org.upemor.ed03.view.PrincipalDlg;

/**@author gera_**/
public class ED03 {

    @Getter
    private static PrincipalDlg principalDlg;

    public static void main(String[] args) {
        System.out.println("Iniciando aplicación de Inventario de Productos...");
        
        try {
            // Inicializar la conexión a la base de datos
            MiConexion.getInstancia();
            
            // Configurar el look and feel de FlatLaf
            FlatMacLightLaf.setup();
            UIManager.put("Button.arc", 999);
            UIManager.put("Component.arc", 999);
            UIManager.put("ProgressBar.arc", 999);
            UIManager.put("TextComponent.arc", 999);
            UIManager.setLookAndFeel(new FlatMacLightLaf());
            
            // Crear la ventana principal
            principalDlg = new PrincipalDlg();
        } catch (Exception e) {
            System.err.println("Error al iniciar la aplicación: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
