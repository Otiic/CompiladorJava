package ui;

import compilador.TipoToken;
import javax.swing.text.*;
import java.awt.*;
import java.util.List;

/**
 * Resaltador de sintaxis simple que colorea el código en tiempo real
 */
public class SimpleSyntaxHighlighter {

    private final StyledDocument doc;
    private final CompilerService compiler;

    // Estilos de colores (tema oscuro tipo VS Code)
    private final AttributeSet stDefault;
    private final AttributeSet stKeyword;
    private final AttributeSet stIdentifier;
    private final AttributeSet stNumber;
    private final AttributeSet stString;
    private final AttributeSet stOperator;
    private final AttributeSet stDelimiter;

    public SimpleSyntaxHighlighter(StyledDocument doc, CompilerService compiler) {
        this.doc = doc;
        this.compiler = compiler;

        // Inicializar estilos
        this.stDefault = createStyle(new Color(0xEAEAEA), Font.PLAIN);
        this.stKeyword = createStyle(new Color(0xC586C0), Font.BOLD);      // Morado
        this.stIdentifier = createStyle(new Color(0x9CDCFE), Font.PLAIN);  // Azul claro
        this.stNumber = createStyle(new Color(0xB5CEA8), Font.PLAIN);      // Verde claro
        this.stString = createStyle(new Color(0xCE9178), Font.PLAIN);      // Naranja
        this.stOperator = createStyle(new Color(0xD4D4D4), Font.BOLD);     // Gris claro
        this.stDelimiter = createStyle(new Color(0xFFD700), Font.BOLD);    // Amarillo/dorado
    }

    /**
     * Crea un estilo con color y tipo de fuente
     */
    private AttributeSet createStyle(Color color, int fontStyle) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, color);
        StyleConstants.setBold(style, (fontStyle & Font.BOLD) != 0);
        StyleConstants.setItalic(style, (fontStyle & Font.ITALIC) != 0);
        return style;
    }

    /**
     * Resalta el código fuente completo
     * NOTA: El parámetro 'texto' ya no se usa, se mantiene por compatibilidad
     */
    public void highlight(String texto) {
        try {
            // Evitar que los cambios de estilo disparen eventos
            doc.putProperty("highlightInProgress", Boolean.TRUE);

            // ✅ SOLUCIÓN: Obtener el texto directamente del documento
            // Esto garantiza sincronización perfecta entre análisis y aplicación de estilos
            String textoReal = doc.getText(0, doc.getLength());

            // 1. Resetear todo al estilo por defecto
            doc.setCharacterAttributes(0, doc.getLength(), stDefault, true);

            // 2. Analizar léxicamente el texto REAL del documento
            List<CompilerService.TokenInfo> tokens = compiler.analizarLexico(textoReal);

            // 3. Aplicar estilos según el tipo de token
            for (CompilerService.TokenInfo token : tokens) {
                int inicio = token.posicionInicio;
                int longitud = token.longitud;

                // Validar que la posición esté dentro del documento
                if (inicio < 0 || inicio + longitud > doc.getLength()) {
                    continue;
                }

                AttributeSet estilo = elegirEstilo(token.tipo);
                doc.setCharacterAttributes(inicio, longitud, estilo, false);
            }

        } catch (Exception e) {
            // Ignorar errores durante el resaltado
            // El código puede estar incompleto mientras se escribe
        } finally {
            doc.putProperty("highlightInProgress", Boolean.FALSE);
        }
    }

    /**
     * Elige el estilo apropiado según el tipo de token
     */
    private AttributeSet elegirEstilo(TipoToken tipo) {
        if (tipo == null) {
            return stDefault;
        }

        switch (tipo) {
            // Palabras reservadas
            case LONG:
            case DOUBLE:
            case IF:
            case THEN:
            case ELSE:
            case WHILE:
            case BREAK:
            case READ:
            case WRITE:
                return stKeyword;

            // Identificadores
            case IDENTIFICADOR:
                return stIdentifier;

            // Números
            case CONSTANTE_ENTERA:
            case CONSTANTE_REAL:
                return stNumber;

            // Cadenas
            case CADENA:
                return stString;

            // Operadores
            case SUMA:
            case RESTA:
            case MULTIPLICACION:
            case DIVISION:
            case MAYOR:
            case MENOR:
            case MAYOR_IGUAL:
            case MENOR_IGUAL:
            case IGUAL_IGUAL:
            case DISTINTO:
            case DISTINTO_ALT:
            case ASIGNACION:
            case MAS_IGUAL:
            case MENOS_IGUAL:
            case POR_IGUAL:
            case DIV_IGUAL:
            case AND:
            case OR:
            case NOT:
                return stOperator;

            // Delimitadores
            case PARENTESIS_IZQ:
            case PARENTESIS_DER:
            case LLAVE_IZQ:
            case LLAVE_DER:
            case PUNTO_COMA:
            case COMA:
                return stDelimiter;

            // Por defecto
            case EOF:
            default:
                return stDefault;
        }
    }
}