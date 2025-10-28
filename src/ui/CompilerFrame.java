package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Ventana principal de la aplicación
 */
public class CompilerFrame extends JFrame {

    private final CodeEditor editor;
    private final OutputPanel outputPanel;
    private final CompilerService compiler;

    public CompilerFrame() {
        super("Mini IDE - Compilador");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setLocationByPlatform(true);

        // Inicializar componentes
        this.compiler = new CompilerService();
        this.editor = new CodeEditor(compiler);
        this.outputPanel = new OutputPanel();

        // Panel dividido: editor arriba, salida abajo
        JSplitPane splitPane = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            crearPanelEditor(),
            outputPanel
        );
        splitPane.setResizeWeight(0.70); // 70% editor, 30% salida

        // Layout principal
        setLayout(new BorderLayout());
        add(crearBarraHerramientas(), BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        setJMenuBar(crearMenuBar());

        // Maximizar ventana
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // Ajustar divisor después de renderizar
        SwingUtilities.invokeLater(() -> splitPane.setDividerLocation(0.75));

        pack();
    }

    /**
     * Crea el panel del editor con números de línea
     */
    private JComponent crearPanelEditor() {
        LineNumberGutter gutter = new LineNumberGutter(editor);
        JScrollPane scrollPane = new JScrollPane(editor);
        scrollPane.setRowHeaderView(gutter);
        return scrollPane;
    }

    /**
     * Crea la barra de herramientas superior
     */
    private JToolBar crearBarraHerramientas() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        // Botón compilar
        JButton btnCompilar = new JButton("▶ Compilar");
        btnCompilar.setFocusable(false);
        btnCompilar.setToolTipText("Compilar el código (F5)");
        btnCompilar.addActionListener(this::compilar);

        // Botón limpiar
        JButton btnLimpiar = new JButton("🗑 Limpiar salida");
        btnLimpiar.setFocusable(false);
        btnLimpiar.setToolTipText("Limpiar panel de salida");
        btnLimpiar.addActionListener(e -> outputPanel.limpiarTodo());

        toolbar.add(btnCompilar);
        toolbar.addSeparator();
        toolbar.add(btnLimpiar);

        return toolbar;
    }

    /**
     * Crea la barra de menú
     */
    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.addActionListener(e -> dispose());
        menuArchivo.add(itemSalir);

        // Menú Edición
        JMenu menuEdicion = new JMenu("Edición");
        JMenuItem itemFuente = new JMenuItem("Cambiar fuente...");
        itemFuente.addActionListener(e -> cambiarFuente());
        menuEdicion.add(itemFuente);

        // Menú Ejecutar
        JMenu menuEjecutar = new JMenu("Ejecutar");
        JMenuItem itemCompilar = new JMenuItem("Compilar");
        itemCompilar.setAccelerator(KeyStroke.getKeyStroke("F5"));
        itemCompilar.addActionListener(this::compilar);
        menuEjecutar.add(itemCompilar);

        menuBar.add(menuArchivo);
        menuBar.add(menuEdicion);
        menuBar.add(menuEjecutar);

        return menuBar;
    }

    /**
     * Muestra el diálogo para cambiar la fuente
     */
    private void cambiarFuente() {
        FontChooserDialog dialog = new FontChooserDialog(this, editor.getCurrentFont());
        Font nuevaFuente = dialog.choose();
        if (nuevaFuente != null) {
            editor.setEditorFont(nuevaFuente);
        }
    }

    /**
     * Compila el código actual
     */
    private void compilar(ActionEvent e) {
        outputPanel.limpiarTodo();
        String codigo = editor.getText();

        outputPanel.agregarConsola("╔═══════════════════════════════════════╗\n");
        outputPanel.agregarConsola("║    COMPILADOR C-LIKE - ANÁLISIS       ║\n");
        outputPanel.agregarConsola("╚═══════════════════════════════════════╝\n\n");

        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        outputPanel.agregarConsola("CÓDIGO FUENTE:\n");
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        outputPanel.agregarConsola(codigo.isEmpty() ? "(vacío)\n" : codigo + "\n");
        outputPanel.agregarConsola("\n");

        // Compilar
        CompilerService.CompileResult resultado = compiler.compilar(codigo);

        // Mostrar tokens
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        outputPanel.agregarConsola("ANÁLISIS LÉXICO:\n");
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        
        if (resultado.tokens.isEmpty()) {
            outputPanel.agregarConsola("(no se encontraron tokens)\n");
        } else {
            outputPanel.agregarConsola(
                String.format("Se encontraron %d tokens:\n\n", resultado.tokens.size())
            );
            for (CompilerService.TokenInfo token : resultado.tokens) {
                outputPanel.agregarConsola(
                    String.format("  %-20s [%-20s] línea:%d col:%d\n",
                        "'" + token.lexema + "'",
                        token.tipo,
                        token.linea,
                        token.columna
                    )
                );
            }
        }
        outputPanel.agregarConsola("\n");

        // Mostrar tabla de símbolos
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        outputPanel.agregarConsola("ANÁLISIS SINTÁCTICO:\n");
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        
        if (resultado.symbols.isEmpty()) {
            outputPanel.agregarConsola("(no hay símbolos declarados)\n");
        } else {
            outputPanel.agregarConsola(
                String.format("Tabla de símbolos (%d entradas):\n\n", resultado.symbols.size())
            );
            outputPanel.agregarConsola(
                String.format("  %-15s %-10s %-10s %-10s %s\n",
                    "Nombre", "Tipo", "Valor", "Ámbito", "Línea")
            );
            outputPanel.agregarConsola("  " + "─".repeat(60) + "\n");
            
            for (CompilerService.SymbolInfo symbol : resultado.symbols) {
                outputPanel.agregarConsola(
                    String.format("  %-15s %-10s %-10s %-10s %d\n",
                        symbol.nombre,
                        symbol.tipo,
                        symbol.valor != null ? symbol.valor : "-",
                        symbol.ambito,
                        symbol.linea
                    )
                );
            }
        }
        outputPanel.agregarConsola("\n");

        // Mostrar resultado final
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        outputPanel.agregarConsola("RESULTADO:\n");
        outputPanel.agregarConsola("─────────────────────────────────────────\n");
        
        if (resultado.success) {
            outputPanel.agregarConsola("✓ ¡Compilación exitosa!\n");
            outputPanel.agregarConsola("  No se encontraron errores.\n");
        } else {
            outputPanel.agregarConsola("✗ Compilación fallida\n\n");
            outputPanel.agregarConsola("Errores:\n");
            for (String mensaje : resultado.messages) {
                outputPanel.agregarError("  • " + mensaje + "\n");
            }
        }

        // Llenar pestañas de tokens y símbolos
        outputPanel.establecerTokens(resultado.tokens);
        outputPanel.establecerSimbolos(resultado.symbols);
    }
}
