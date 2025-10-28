package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel de salida con pestañas para consola, errores, símbolos y tokens
 */
public class OutputPanel extends JTabbedPane {

    private final JTextArea consola;
    private final JTextArea errores;
    private final JTable tablaSimbolos;
    private final JTable tablaTokens;

    public OutputPanel() {
        setBackground(new Color(0x222222));
        setForeground(new Color(0xEAEAEA));

        // Crear componentes
        consola = crearAreaTexto();
        errores = crearAreaTexto();
        tablaSimbolos = crearTabla();
        tablaTokens = crearTabla();

        // Agregar pestañas
        addTab("📋 Consola", new JScrollPane(consola));
        addTab("❌ Errores", new JScrollPane(errores));
        addTab("📊 Tabla de símbolos", new JScrollPane(tablaSimbolos));
        addTab("🔤 Tokens", new JScrollPane(tablaTokens));
    }

    /**
     * Crea un área de texto con estilo
     */
    private JTextArea crearAreaTexto() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setBackground(new Color(0x1E1E1E));
        area.setForeground(new Color(0xEAEAEA));
        area.setFont(Utils.defaultMonoFont(14));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return area;
    }

    /**
     * Crea una tabla con estilo
     */
    private JTable crearTabla() {
        JTable tabla = new JTable();
        tabla.setFillsViewportHeight(true);
        tabla.setShowGrid(true);
        tabla.setGridColor(new Color(0x3C3F41));
        tabla.setRowHeight(24);
        tabla.setFont(Utils.defaultMonoFont(13));
        tabla.setForeground(new Color(0xEAEAEA));
        tabla.setBackground(new Color(0x1E1E1E));
        tabla.getTableHeader().setBackground(new Color(0x2B2B2B));
        tabla.getTableHeader().setForeground(new Color(0xDDDDDD));
        tabla.getTableHeader().setFont(Utils.defaultMonoFont(13));
        return tabla;
    }

    /**
     * Agrega texto a la consola
     */
    public void agregarConsola(String texto) {
        consola.append(texto);
        consola.setCaretPosition(consola.getDocument().getLength());
        setSelectedIndex(0); // Mostrar pestaña consola
    }

    /**
     * Agrega texto a la pestaña de errores
     */
    public void agregarError(String texto) {
        errores.append(texto);
        errores.setCaretPosition(errores.getDocument().getLength());
        setSelectedIndex(1); // Mostrar pestaña errores
    }

    /**
     * Limpia todo el contenido
     */
    public void limpiarTodo() {
        consola.setText("");
        errores.setText("");
        tablaSimbolos.setModel(new DefaultTableModel());
        tablaTokens.setModel(new DefaultTableModel());
    }

    /**
     * Establece los tokens en la tabla
     */
    public void establecerTokens(List<CompilerService.TokenInfo> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            String[] columnas = {"Información"};
            Object[][] datos = {{"No hay tokens"}};
            tablaTokens.setModel(new DefaultTableModel(datos, columnas));
            return;
        }

        String[] columnas = {"Lexema", "Tipo", "Línea", "Columna", "Posición", "Longitud"};
        Object[][] datos = new Object[tokens.size()][6];

        for (int i = 0; i < tokens.size(); i++) {
            CompilerService.TokenInfo token = tokens.get(i);
            datos[i][0] = token.lexema;
            datos[i][1] = token.tipo.toString();
            datos[i][2] = token.linea;
            datos[i][3] = token.columna;
            datos[i][4] = token.posicionInicio;
            datos[i][5] = token.longitud;
        }

        tablaTokens.setModel(new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        // Ajustar ancho de columnas
        tablaTokens.getColumnModel().getColumn(0).setPreferredWidth(150); // Lexema
        tablaTokens.getColumnModel().getColumn(1).setPreferredWidth(180); // Tipo
        tablaTokens.getColumnModel().getColumn(2).setPreferredWidth(60);  // Línea
        tablaTokens.getColumnModel().getColumn(3).setPreferredWidth(70);  // Columna
        tablaTokens.getColumnModel().getColumn(4).setPreferredWidth(80);  // Posición
        tablaTokens.getColumnModel().getColumn(5).setPreferredWidth(80);  // Longitud
    }

    /**
     * Establece los símbolos en la tabla
     */
    public void establecerSimbolos(List<CompilerService.SymbolInfo> simbolos) {
        if (simbolos == null || simbolos.isEmpty()) {
            String[] columnas = {"Información"};
            Object[][] datos = {{"No hay símbolos"}};
            tablaSimbolos.setModel(new DefaultTableModel(datos, columnas));
            return;
        }

        String[] columnas = {"Nombre", "Tipo", "Valor", "Ámbito", "Línea"};
        Object[][] datos = new Object[simbolos.size()][5];

        for (int i = 0; i < simbolos.size(); i++) {
            CompilerService.SymbolInfo simbolo = simbolos.get(i);
            datos[i][0] = simbolo.nombre;
            datos[i][1] = simbolo.tipo;
            datos[i][2] = simbolo.valor != null ? simbolo.valor : "-";
            datos[i][3] = simbolo.ambito;
            datos[i][4] = simbolo.linea;
        }

        tablaSimbolos.setModel(new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        // Ajustar ancho de columnas
        tablaSimbolos.getColumnModel().getColumn(0).setPreferredWidth(150); // Nombre
        tablaSimbolos.getColumnModel().getColumn(1).setPreferredWidth(100); // Tipo
        tablaSimbolos.getColumnModel().getColumn(2).setPreferredWidth(100); // Valor
        tablaSimbolos.getColumnModel().getColumn(3).setPreferredWidth(100); // Ámbito
        tablaSimbolos.getColumnModel().getColumn(4).setPreferredWidth(80);  // Línea
    }
}
