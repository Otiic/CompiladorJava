package ui;

import compilador.*;
import java.util.*;

/**
 * Servicio simple que conecta la UI con el compilador
 * Sin reflexión - acceso directo a las clases
 */
public class CompilerService {

    /**
     * Resultado de la compilación
     */
    public static class CompileResult {
        public final List<String> messages;
        public final List<SymbolInfo> symbols;
        public final List<TokenInfo> tokens;
        public final boolean success;

        public CompileResult(boolean success, List<String> messages,
                           List<SymbolInfo> symbols, List<TokenInfo> tokens) {
            this.success = success;
            this.messages = messages != null ? messages : new ArrayList<>();
            this.symbols = symbols != null ? symbols : new ArrayList<>();
            this.tokens = tokens != null ? tokens : new ArrayList<>();
        }
    }

    /**
     * Información de un token para la UI
     */
    public static class TokenInfo {
        public final String lexema;
        public final TipoToken tipo;
        public final int linea;
        public final int columna;
        public final int posicionInicio;
        public final int longitud;

        public TokenInfo(Token token, int posicionInicio) {
            this.lexema = token.getLexema();
            this.tipo = token.getTipo();
            this.linea = token.getLinea();
            this.columna = token.getColumna();
            this.posicionInicio = posicionInicio;
            this.longitud = lexema != null ? lexema.length() : 0;
        }
    }

    /**
     * Información de un símbolo para la UI
     */
    public static class SymbolInfo {
        public final String nombre;
        public final String tipo;
        public final Object valor;
        public final String ambito;
        public final int linea;

        public SymbolInfo(Simbolo simbolo) {
            this.nombre = simbolo.getNombre();
            this.tipo = simbolo.getTipo();
            this.valor = simbolo.getValor();
            this.ambito = simbolo.getAmbito();
            this.linea = simbolo.getLineaDeclaracion();
        }
    }

    /**
     * Analiza léxicamente el código fuente
     * Usado para el resaltado de sintaxis en tiempo real
     */
    public List<TokenInfo> analizarLexico(String codigoFuente) {
        try {
            AnalizadorLexico lexico = new AnalizadorLexico(codigoFuente);
            List<Token> tokens = lexico.analizar();

            return calcularPosicionesTokens(tokens, codigoFuente);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Compila el código fuente completo
     */
    public CompileResult compilar(String codigoFuente) {
        List<String> mensajes = new ArrayList<>();
        List<TokenInfo> tokensInfo = new ArrayList<>();
        List<SymbolInfo> symbolsInfo = new ArrayList<>();

        try {
            // 1. Análisis Léxico
            AnalizadorLexico lexico = new AnalizadorLexico(codigoFuente);
            List<Token> tokens = lexico.analizar();

            // Guardar tokens con posiciones
            tokensInfo = calcularPosicionesTokens(tokens, codigoFuente);

            // Verificar errores léxicos
            List<String> erroresLexicos = lexico.getErrores();
            if (!erroresLexicos.isEmpty()) {
                mensajes.addAll(erroresLexicos);
                return new CompileResult(false, mensajes, symbolsInfo, tokensInfo);
            }

            // 2. Análisis Sintáctico
            AnalizadorSintactico sintactico = new AnalizadorSintactico(tokens);
            sintactico.analizar();

            // Verificar errores sintácticos
            List<String> erroresSintacticos = sintactico.getErrores();
            if (!erroresSintacticos.isEmpty()) {
                mensajes.addAll(erroresSintacticos);
                // Extraer símbolos parciales si existen
                symbolsInfo = extraerSimbolos(sintactico.getTablaSimbolos());
                return new CompileResult(false, mensajes, symbolsInfo, tokensInfo);
            }

            // 3. Extraer tabla de símbolos
            symbolsInfo = extraerSimbolos(sintactico.getTablaSimbolos());

            mensajes.add("✓ Compilación exitosa");
            return new CompileResult(true, mensajes, symbolsInfo, tokensInfo);

        } catch (Exception e) {
            mensajes.add("Error inesperado: " + e.getMessage());
            return new CompileResult(false, mensajes, symbolsInfo, tokensInfo);
        }
    }

    /**
     * Calcula las posiciones de inicio de cada token en el texto
     */
    private List<TokenInfo> calcularPosicionesTokens(List<Token> tokens, String codigoFuente) {
        List<TokenInfo> result = new ArrayList<>();

        // Convertir el código en líneas para facilitar el cálculo
        String[] lineas = codigoFuente.split("\n", -1);

        for (Token token : tokens) {
            if (token.getTipo() == TipoToken.EOF) {
                continue; // Ignorar EOF
            }

            int posicion = calcularPosicionAbsoluta(lineas, token.getLinea(), token.getColumna());
            result.add(new TokenInfo(token, posicion));
        }

        return result;
    }

    /**
     * Calcula la posición absoluta en el texto dado línea y columna
     */
    private int calcularPosicionAbsoluta(String[] lineas, int linea, int columna) {
        int posicion = 0;

        // Sumar longitudes de líneas anteriores (línea empieza en 1)
        for (int i = 0; i < linea - 1 && i < lineas.length; i++) {
            posicion += lineas[i].length() + 1; // +1 por el \n
        }

        // Agregar la columna (columna empieza en 1)
        posicion += columna - 1;

        return posicion;
    }

    /**
     * Extrae los símbolos de la tabla para mostrar en la UI
     */
    private List<SymbolInfo> extraerSimbolos(TablaSimbolos tabla) {
        List<SymbolInfo> result = new ArrayList<>();

        if (tabla == null) {
            return result;
        }

        // Acceder a los símbolos usando reflexión simple
        try {
            java.lang.reflect.Field field = TablaSimbolos.class.getDeclaredField("simbolos");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Simbolo> simbolos = (Map<String, Simbolo>) field.get(tabla);

            for (Simbolo simbolo : simbolos.values()) {
                result.add(new SymbolInfo(simbolo));
            }
        } catch (Exception e) {
            // Si falla, devolver lista vacía
        }

        return result;
    }
}
