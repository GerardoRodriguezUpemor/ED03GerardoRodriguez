package org.upemor.agricola.view;

import org.upemor.agricola.controller.AppController;
import org.upemor.agricola.model.entity.*;
import org.upemor.agricola.model.repository.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Ventana principal de la aplicación agrícola.
 * Interfaz moderna con pestañas, dashboard y gestión completa de datos.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class PrincipalAgricolaDLG extends JFrame {
    
    private AppController controller;
    private JTabbedPane tabbedPane;
    private JPanel dashboardPanel;
    private JPanel zonasPanel;
    private JPanel cultivosPanel;
    private JPanel origenesPanel;
    private JPanel ciclosPanel;
    private JPanel siembrasPanel;
    private JPanel importPanel;
    private JPanel replicaPanel;
    
    // Labels para el Dashboard
    private JLabel lblTotalZonas;
    private JLabel lblTotalCultivos;
    private JLabel lblTotalOrigenes;
    private JLabel lblTotalCiclos;
    private JLabel lblTotalSiembras;
    private JLabel lblEstadoConexion;
    
    // Tablas
    private JTable tblZonas;
    private JTable tblCultivos;
    private JTable tblOrigenes;
    private JTable tblCiclos;
    private JTable tblSiembras;
    
    // Modelos de tablas
    private DefaultTableModel modelZonas;
    private DefaultTableModel modelCultivos;
    private DefaultTableModel modelOrigenes;
    private DefaultTableModel modelCiclos;
    private DefaultTableModel modelSiembras;
    
    public PrincipalAgricolaDLG() {
        controller = new AppController();
        initComponents();
        configurarVentana();
        cargarDatos();
    }
    
    private void initComponents() {
        // Configuración de la ventana principal
        setTitle("🌾 Sistema de Gestión Agrícola - UPEMOR");
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Panel principal con BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // Barra de herramientas superior
        JToolBar toolBar = crearBarraHerramientas();
        mainPanel.add(toolBar, BorderLayout.NORTH);
        
        // Panel de pestañas (centro)
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Crear todas las pestañas
        crearDashboard();
        crearPanelZonas();
        crearPanelCultivos();
        crearPanelOrigenes();
        crearPanelCiclos();
        crearPanelSiembras();
        crearPanelImportacion();
        crearPanelReplicacion();
        
        // Agregar pestañas al tabbedPane
        tabbedPane.addTab("📊 Dashboard", new ImageIcon(), dashboardPanel, "Panel de control y estadísticas");
        tabbedPane.addTab("🌍 Zonas", new ImageIcon(), zonasPanel, "Gestión de zonas agrícolas");
        tabbedPane.addTab("🌾 Cultivos", new ImageIcon(), cultivosPanel, "Gestión de cultivos");
        tabbedPane.addTab("💧 Orígenes", new ImageIcon(), origenesPanel, "Gestión de orígenes de volumen");
        tabbedPane.addTab("📅 Ciclos", new ImageIcon(), ciclosPanel, "Gestión de ciclos agrícolas");
        tabbedPane.addTab("🌱 Siembras", new ImageIcon(), siembrasPanel, "Gestión de siembras");
        tabbedPane.addTab("📥 Importar CSV", new ImageIcon(), importPanel, "Importar datos desde CSV");
        tabbedPane.addTab("🔄 Replicación", new ImageIcon(), replicaPanel, "Replicar datos entre bases de datos");
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        // Panel de estado (inferior)
        JPanel statusPanel = crearPanelEstado();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private JToolBar crearBarraHerramientas() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        toolBar.setBackground(new Color(60, 90, 153));
        toolBar.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Botón Actualizar
        JButton btnActualizar = crearBotonToolbar("🔄 Actualizar", "Actualizar todos los datos", 
            e -> {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "✅ Datos actualizados correctamente", 
                    "Actualización", JOptionPane.INFORMATION_MESSAGE);
            });
        
        // Botón Importar CSV
        JButton btnImportar = crearBotonToolbar("📥 Importar CSV", "Importar datos desde archivo CSV", 
            e -> tabbedPane.setSelectedIndex(6));
        
        // Botón Replicar
        JButton btnReplicar = crearBotonToolbar("🔄 Replicar BD", "Replicar datos entre bases de datos", 
            e -> tabbedPane.setSelectedIndex(7));
        
        // Botón Reportes
        JButton btnReportes = crearBotonToolbar("📊 Reportes", "Generar reportes", 
            e -> JOptionPane.showMessageDialog(this, "Funcionalidad en desarrollo", 
                "Reportes", JOptionPane.INFORMATION_MESSAGE));
        
        toolBar.add(btnActualizar);
        toolBar.addSeparator(new Dimension(20, 0));
        toolBar.add(btnImportar);
        toolBar.add(btnReplicar);
        toolBar.addSeparator(new Dimension(20, 0));
        toolBar.add(btnReportes);
        
        // Espaciador
        toolBar.add(Box.createHorizontalGlue());
        
        // Label de conexión
        lblEstadoConexion = new JLabel("🟢 Conectado");
        lblEstadoConexion.setForeground(Color.WHITE);
        lblEstadoConexion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        toolBar.add(lblEstadoConexion);
        
        return toolBar;
    }
    
    private JButton crearBotonToolbar(String texto, String tooltip, java.awt.event.ActionListener action) {
        JButton btn = new JButton(texto);
        btn.setToolTipText(tooltip);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(70, 130, 180));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        
        return btn;
    }
    
    private void crearDashboard() {
        dashboardPanel = new JPanel(new BorderLayout(15, 15));
        dashboardPanel.setBackground(Color.WHITE);
        dashboardPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel titulo = new JLabel("Dashboard de Gestión Agrícola");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(60, 90, 153));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        dashboardPanel.add(titulo, BorderLayout.NORTH);
        
        // Panel central con tarjetas de estadísticas
        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setBackground(Color.WHITE);
        
        // Crear tarjetas de estadísticas
        JPanel cardZonas = crearTarjetaEstadistica("🌍 Zonas Agrícolas", "0", new Color(52, 152, 219));
        lblTotalZonas = (JLabel) ((JPanel) cardZonas.getComponent(1)).getComponent(0);
        
        JPanel cardCultivos = crearTarjetaEstadistica("🌾 Cultivos", "0", new Color(46, 204, 113));
        lblTotalCultivos = (JLabel) ((JPanel) cardCultivos.getComponent(1)).getComponent(0);
        
        JPanel cardOrigenes = crearTarjetaEstadistica("💧 Orígenes", "0", new Color(155, 89, 182));
        lblTotalOrigenes = (JLabel) ((JPanel) cardOrigenes.getComponent(1)).getComponent(0);
        
        JPanel cardCiclos = crearTarjetaEstadistica("📅 Ciclos", "0", new Color(241, 196, 15));
        lblTotalCiclos = (JLabel) ((JPanel) cardCiclos.getComponent(1)).getComponent(0);
        
        JPanel cardSiembras = crearTarjetaEstadistica("🌱 Siembras", "0", new Color(231, 76, 60));
        lblTotalSiembras = (JLabel) ((JPanel) cardSiembras.getComponent(1)).getComponent(0);
        
        JPanel cardBD = crearTarjetaEstadistica("💾 Base de Datos", "MariaDB", new Color(52, 73, 94));
        
        statsPanel.add(cardZonas);
        statsPanel.add(cardCultivos);
        statsPanel.add(cardOrigenes);
        statsPanel.add(cardCiclos);
        statsPanel.add(cardSiembras);
        statsPanel.add(cardBD);
        
        dashboardPanel.add(statsPanel, BorderLayout.CENTER);
        
        // Panel inferior con información adicional
        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        infoPanel.setBackground(Color.WHITE);
        
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setText("ℹ️ Información del Sistema\n\n" +
                        "• Base de Datos: agricola_local\n" +
                        "• Servidor: localhost:3306 (XAMPP)\n" +
                        "• Motor: MariaDB/MySQL\n" +
                        "• Estado: ✅ Conectado\n\n" +
                        "Funcionalidades:\n" +
                        "✓ Gestión completa de entidades agrícolas\n" +
                        "✓ Importación masiva desde CSV (35,000+ registros)\n" +
                        "✓ Replicación multi-base de datos\n" +
                        "✓ Operaciones CRUD en tiempo real");
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        infoPanel.add(infoArea);
        
        dashboardPanel.add(infoPanel, BorderLayout.SOUTH);
    }
    
    private JPanel crearTarjetaEstadistica(String titulo, String valor, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel valorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        valorPanel.setBackground(color);
        
        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValor.setForeground(Color.WHITE);
        
        valorPanel.add(lblValor);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(valorPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void crearPanelZonas() {
        zonasPanel = crearPanelTabla(
            "🌍 Gestión de Zonas Agrícolas",
            new String[]{"ID", "Código", "Nombre", "Estado", "Superficie (ha)"},
            () -> {
                ZonaAgricolaRepository repo = new ZonaAgricolaRepository();
                return repo.consultarTodos(ConexionBD.MARIADB_LOCAL);
            }
        );
        tblZonas = (JTable) ((JScrollPane) ((JPanel) zonasPanel.getComponent(1)).getComponent(0)).getViewport().getView();
        modelZonas = (DefaultTableModel) tblZonas.getModel();
    }
    
    private void crearPanelCultivos() {
        cultivosPanel = crearPanelTabla(
            "🌾 Gestión de Cultivos",
            new String[]{"ID", "Código", "Nombre", "Nombre Científico", "Tipo", "Días Ciclo"},
            () -> {
                CultivoRepository repo = new CultivoRepository();
                return repo.consultarTodos(ConexionBD.MARIADB_LOCAL);
            }
        );
        tblCultivos = (JTable) ((JScrollPane) ((JPanel) cultivosPanel.getComponent(1)).getComponent(0)).getViewport().getView();
        modelCultivos = (DefaultTableModel) tblCultivos.getModel();
    }
    
    private void crearPanelOrigenes() {
        origenesPanel = crearPanelTabla(
            "💧 Gestión de Orígenes de Volumen",
            new String[]{"ID", "Código", "Descripción", "Tipo"},
            () -> {
                OrigenVolumenRepository repo = new OrigenVolumenRepository();
                return repo.consultarTodos(ConexionBD.MARIADB_LOCAL);
            }
        );
        tblOrigenes = (JTable) ((JScrollPane) ((JPanel) origenesPanel.getComponent(1)).getComponent(0)).getViewport().getView();
        modelOrigenes = (DefaultTableModel) tblOrigenes.getModel();
    }
    
    private void crearPanelCiclos() {
        ciclosPanel = crearPanelTabla(
            "📅 Gestión de Ciclos Agrícolas",
            new String[]{"ID", "Código", "Descripción", "Año", "Tipo", "Fecha Inicio", "Fecha Fin"},
            () -> {
                CicloAgricolaRepository repo = new CicloAgricolaRepository();
                return repo.consultarTodos(ConexionBD.MARIADB_LOCAL);
            }
        );
        tblCiclos = (JTable) ((JScrollPane) ((JPanel) ciclosPanel.getComponent(1)).getComponent(0)).getViewport().getView();
        modelCiclos = (DefaultTableModel) tblCiclos.getModel();
    }
    
    private void crearPanelSiembras() {
        siembrasPanel = crearPanelTabla(
            "🌱 Gestión de Siembras",
            new String[]{"ID", "Código", "Zona ID", "Cultivo ID", "Ciclo ID", "Fecha Siembra", "Superficie"},
            () -> {
                SiembraRepository repo = new SiembraRepository();
                return repo.consultarTodos(ConexionBD.MARIADB_LOCAL);
            }
        );
        tblSiembras = (JTable) ((JScrollPane) ((JPanel) siembrasPanel.getComponent(1)).getComponent(0)).getViewport().getView();
        modelSiembras = (DefaultTableModel) tblSiembras.getModel();
    }
    
    private JPanel crearPanelTabla(String titulo, String[] columnas, DataLoader dataLoader) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(60, 90, 153));
        panel.add(lblTitulo, BorderLayout.NORTH);
        
        // Tabla
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(60, 90, 153));
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(220, 220, 220));
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnNuevo = crearBoton("➕ Nuevo", new Color(46, 204, 113));
        JButton btnEditar = crearBoton("✏️ Editar", new Color(52, 152, 219));
        JButton btnEliminar = crearBoton("🗑️ Eliminar", new Color(231, 76, 60));
        JButton btnActualizar = crearBoton("🔄 Actualizar", new Color(155, 89, 182));
        
        btnActualizar.addActionListener(e -> {
            try {
                cargarDatosTabla(model, dataLoader);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al cargar datos: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        buttonPanel.add(btnNuevo);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        buttonPanel.add(btnActualizar);
        
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    @FunctionalInterface
    interface DataLoader {
        List<?> load() throws Exception;
    }
    
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 35));
        
        // Efecto hover
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }
    
    private void crearPanelImportacion() {
        importPanel = new JPanel(new BorderLayout(15, 15));
        importPanel.setBackground(Color.WHITE);
        importPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titulo = new JLabel("📥 Importación de Datos desde CSV");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(new Color(60, 90, 153));
        importPanel.add(titulo, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lblArchivo = new JLabel("📄 Archivo CSV:");
        lblArchivo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(lblArchivo, gbc);
        
        JTextField txtArchivo = new JTextField("datosSiembra01.csv");
        txtArchivo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtArchivo.setPreferredSize(new Dimension(400, 35));
        gbc.gridx = 1;
        centerPanel.add(txtArchivo, gbc);
        
        JButton btnSeleccionar = crearBoton("📁 Seleccionar", new Color(52, 152, 219));
        gbc.gridx = 2;
        centerPanel.add(btnSeleccionar, gbc);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(600, 30));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 3;
        centerPanel.add(progressBar, gbc);
        
        JTextArea txtLog = new JTextArea(15, 50);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollLog = new JScrollPane(txtLog);
        gbc.gridy = 2;
        centerPanel.add(scrollLog, gbc);
        
        JButton btnImportar = crearBoton("📥 Importar Datos", new Color(46, 204, 113));
        btnImportar.setPreferredSize(new Dimension(200, 45));
        btnImportar.addActionListener(e -> {
            txtLog.setText("");
            progressBar.setValue(0);
            
            SwingWorker<Void, String> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() {
                    try {
                        publish("🔄 Iniciando importación...\n");
                        progressBar.setValue(10);
                        
                        String csvPath = txtArchivo.getText();
                        publish("📖 Leyendo archivo: " + csvPath + "\n");
                        progressBar.setValue(30);
                        
                        controller.ejecutarMigracion(csvPath);
                        progressBar.setValue(80);
                        
                        publish("✅ Importación completada exitosamente\n");
                        progressBar.setValue(100);
                        
                        cargarDatos();
                    } catch (Exception ex) {
                        publish("❌ Error: " + ex.getMessage() + "\n");
                    }
                    return null;
                }
                
                @Override
                protected void process(List<String> chunks) {
                    for (String msg : chunks) {
                        txtLog.append(msg);
                    }
                }
            };
            
            worker.execute();
        });
        
        gbc.gridy = 3;
        gbc.gridwidth = 3;
        centerPanel.add(btnImportar, gbc);
        
        importPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    private void crearPanelReplicacion() {
        replicaPanel = new JPanel(new BorderLayout(15, 15));
        replicaPanel.setBackground(Color.WHITE);
        replicaPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titulo = new JLabel("🔄 Replicación entre Bases de Datos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titulo.setForeground(new Color(60, 90, 153));
        replicaPanel.add(titulo, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        centerPanel.setBackground(Color.WHITE);
        
        JPanel card1 = crearTarjetaReplicacion("Local → Remoto", 
            "Replicar datos de MariaDB Local a MariaDB Remoto", new Color(52, 152, 219));
        JPanel card2 = crearTarjetaReplicacion("Local → SQLite", 
            "Replicar datos de MariaDB Local a SQLite", new Color(46, 204, 113));
        JPanel card3 = crearTarjetaReplicacion("Remoto → Local", 
            "Replicar datos de MariaDB Remoto a Local", new Color(155, 89, 182));
        
        centerPanel.add(card1);
        centerPanel.add(card2);
        centerPanel.add(card3);
        
        replicaPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    private JPanel crearTarjetaReplicacion(String titulo, String descripcion, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(color);
        
        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        JButton btnReplicar = crearBoton("🔄 Replicar", color);
        btnReplicar.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Replicación iniciada...", 
                "Replicación", JOptionPane.INFORMATION_MESSAGE);
            controller.ejecutarReplica();
            JOptionPane.showMessageDialog(this, "✅ Replicación completada", 
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
        });
        
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.add(lblTitulo);
        infoPanel.add(lblDesc);
        
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(btnReplicar, BorderLayout.EAST);
        
        return card;
    }
    
    private JPanel crearPanelEstado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(60, 90, 153));
        panel.setBorder(new EmptyBorder(8, 15, 8, 15));
        
        JLabel lblEstado = new JLabel("Sistema de Gestión Agrícola - UPEMOR | Sofia Perez & Gerardo Rodriguez | 2025");
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        panel.add(lblEstado, BorderLayout.WEST);
        
        return panel;
    }
    
    private void cargarDatos() {
        try {
            // Cargar contadores del dashboard
            ZonaAgricolaRepository zonaRepo = new ZonaAgricolaRepository();
            CultivoRepository cultivoRepo = new CultivoRepository();
            OrigenVolumenRepository origenRepo = new OrigenVolumenRepository();
            CicloAgricolaRepository cicloRepo = new CicloAgricolaRepository();
            SiembraRepository siembraRepo = new SiembraRepository();
            
            int totalZonas = zonaRepo.contar(ConexionBD.MARIADB_LOCAL);
            int totalCultivos = cultivoRepo.contar(ConexionBD.MARIADB_LOCAL);
            int totalOrigenes = origenRepo.contar(ConexionBD.MARIADB_LOCAL);
            int totalCiclos = cicloRepo.contar(ConexionBD.MARIADB_LOCAL);
            int totalSiembras = siembraRepo.contar(ConexionBD.MARIADB_LOCAL);
            
            lblTotalZonas.setText(String.valueOf(totalZonas));
            lblTotalCultivos.setText(String.valueOf(totalCultivos));
            lblTotalOrigenes.setText(String.valueOf(totalOrigenes));
            lblTotalCiclos.setText(String.valueOf(totalCiclos));
            lblTotalSiembras.setText(String.valueOf(totalSiembras));
            
            // Cargar tablas
            if (modelZonas != null) {
                cargarDatosTabla(modelZonas, () -> zonaRepo.consultarTodos(ConexionBD.MARIADB_LOCAL));
            }
            if (modelCultivos != null) {
                cargarDatosTabla(modelCultivos, () -> cultivoRepo.consultarTodos(ConexionBD.MARIADB_LOCAL));
            }
            if (modelOrigenes != null) {
                cargarDatosTabla(modelOrigenes, () -> origenRepo.consultarTodos(ConexionBD.MARIADB_LOCAL));
            }
            if (modelCiclos != null) {
                cargarDatosTabla(modelCiclos, () -> cicloRepo.consultarTodos(ConexionBD.MARIADB_LOCAL));
            }
            if (modelSiembras != null) {
                cargarDatosTabla(modelSiembras, () -> siembraRepo.consultarTodos(ConexionBD.MARIADB_LOCAL));
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + ex.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cargarDatosTabla(DefaultTableModel model, DataLoader dataLoader) throws Exception {
        model.setRowCount(0);
        
        List<?> lista = dataLoader.load();
        for (Object obj : lista) {
            if (obj instanceof ZonaAgricola) {
                ZonaAgricola z = (ZonaAgricola) obj;
                model.addRow(new Object[]{z.getId(), z.getCodigo(), z.getNombre(), z.getEstado(), z.getSuperficieHectareas()});
            } else if (obj instanceof Cultivo) {
                Cultivo c = (Cultivo) obj;
                model.addRow(new Object[]{c.getId(), c.getCodigo(), c.getNombre(), c.getNombreCientifico(), c.getTipo(), c.getDiasCiclo()});
            } else if (obj instanceof OrigenVolumen) {
                OrigenVolumen o = (OrigenVolumen) obj;
                model.addRow(new Object[]{o.getId(), o.getCodigo(), o.getDescripcion(), o.getTipo()});
            } else if (obj instanceof CicloAgricola) {
                CicloAgricola ca = (CicloAgricola) obj;
                model.addRow(new Object[]{ca.getId(), ca.getCodigo(), ca.getDescripcion(), ca.getAnio(), ca.getTipoCiclo(), ca.getFechaInicio(), ca.getFechaFin()});
            } else if (obj instanceof Siembra) {
                Siembra s = (Siembra) obj;
                model.addRow(new Object[]{s.getId(), s.getCodigo(), s.getZonaAgricolaId(), s.getCultivoId(), s.getCicloAgricolaId(), s.getFechaSiembra(), s.getSuperficieSembrada()});
            }
        }
    }
    
    private void configurarVentana() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PrincipalAgricolaDLG ventana = new PrincipalAgricolaDLG();
            ventana.setVisible(true);
        });
    }
}
