package org.upemor.agricola;

import org.upemor.agricola.view.PrincipalAgricolaDLG;

import javax.swing.*;

/**
 * Clase principal de la aplicación agrícola con interfaz gráfica.
 * 
 * Características:
 * - Interfaz gráfica moderna y dinámica
 * - Dashboard con estadísticas en tiempo real
 * - Gestión CRUD de todas las entidades
 * - Importación masiva desde CSV
 * - Replicación entre bases de datos
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class MainApp {
    public static void main(String[] args) {
        // Configurar Look and Feel del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Lanzar interfaz gráfica en el Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            System.out.println("� Iniciando Sistema de Gestión Agrícola...");
            
            PrincipalAgricolaDLG ventana = new PrincipalAgricolaDLG();
            ventana.setVisible(true);
            
            System.out.println("✅ Interfaz gráfica iniciada correctamente");
            System.out.println("📊 Dashboard disponible en la pestaña principal");
            System.out.println("🌾 ¡Sistema listo para usar!");
        });
    }
}
