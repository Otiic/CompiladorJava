package ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;

/**
 * Editor de código con resaltado de sintaxis en tiempo real
 */
public class CodeEditor extends JTextPane {

    private final SimpleSyntaxHighlighter highlighter;
    private final Timer debounceTimer;
    private Font currentFont;

    public CodeEditor(CompilerService compiler) {
        super();

        // Inicializar resaltador
        this.highlighter = new SimpleSyntaxHighlighter(getStyledDocument(), compiler);
        
        // Configuración visual
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(new Color(0x1E1E1E));
        setForeground(new Color(0xEAEAEA));
        setCaretColor(new Color(0xEAEAEA));
        setEditorFont(Utils.defaultMonoFont(15));
        
        // Listener para resaltar cuando cambie el documento
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                programarResaltado();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                programarResaltado();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                programarResaltado();
            }
        });

        // Timer para evitar resaltar en cada tecla (debounce)
        this.debounceTimer = new Timer(150, e -> resaltar());
        this.debounceTimer.setRepeats(false);
        
        // Resaltado inicial
        SwingUtilities.invokeLater(this::resaltar);
    }

    /**
     * Programa el resaltado después de un pequeño delay
     */
    private void programarResaltado() {
        // Solo resaltar si no estamos en medio de un resaltado
        Boolean highlightInProgress = (Boolean) getStyledDocument()
            .getProperty("highlightInProgress");
        
        if (highlightInProgress == null || !highlightInProgress) {
            debounceTimer.restart();
        }
    }

    /**
     * Resalta el código actual
     */
    private void resaltar() {
        highlighter.highlight(getText());
    }

    /**
     * Obtiene la fuente actual del editor
     */
    public Font getCurrentFont() {
        return currentFont;
    }

    /**
     * Establece la fuente del editor
     */
    public void setEditorFont(Font font) {
        this.currentFont = font;
        setFont(font);
        
        // Aplicar la fuente a todo el documento
        StyledDocument doc = getStyledDocument();
        MutableAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setFontFamily(attrs, font.getFamily());
        StyleConstants.setFontSize(attrs, font.getSize());
        doc.setCharacterAttributes(0, doc.getLength(), attrs, false);
        
        // Volver a resaltar para aplicar colores con la nueva fuente
        resaltar();
    }
}
