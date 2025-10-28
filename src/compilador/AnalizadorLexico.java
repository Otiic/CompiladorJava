/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador;

/**
 *
 * @author Franco
 */
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalizadorLexico {
    private String codigoFuente;
    private int posicion = 0;
    private int linea = 1;
    private int columna = 1;
    private List<String> errores = new ArrayList<>();

    // Mapa de palabras reservadas
    private static final Map<String, TipoToken> palabrasReservadas = new HashMap<>();

    static {
        palabrasReservadas.put("long", TipoToken.LONG);
        palabrasReservadas.put("double", TipoToken.DOUBLE);
        palabrasReservadas.put("if", TipoToken.IF);
        palabrasReservadas.put("then", TipoToken.THEN);
        palabrasReservadas.put("else", TipoToken.ELSE);
        palabrasReservadas.put("while", TipoToken.WHILE);
        palabrasReservadas.put("break", TipoToken.BREAK);
        palabrasReservadas.put("read", TipoToken.READ);
        palabrasReservadas.put("write", TipoToken.WRITE);
    }

    public AnalizadorLexico(String codigoFuente) {
        this.codigoFuente = codigoFuente;
    }

    // Método principal: obtiene todos los tokens
    public List<Token> analizar() {
        List<Token> tokens = new ArrayList<>();

        while (!esFinDeArchivo()) {
            Token token = siguienteToken();
            if (token != null) {
                tokens.add(token);
            }
        }

        // Agregar token EOF
        tokens.add(new Token(TipoToken.EOF, "", linea, columna));

        return tokens;
    }

    // Obtiene el siguiente token
    private Token siguienteToken() {
        saltarEspaciosYComentarios();

        if (esFinDeArchivo()) {
            return null;
        }

        int lineaInicio = linea;
        int columnaInicio = columna;
        char c = caracterActual();

        // Identificadores y palabras reservadas
        if (esLetra(c) || c == '_') {
            return leerIdentificador(lineaInicio, columnaInicio);
        }

        // Números
        if (esDigito(c)) {
            return leerNumero(lineaInicio, columnaInicio);
        }

        // Cadenas
        if (c == '"') {
            return leerCadena(lineaInicio, columnaInicio);
        }

        // Operadores y símbolos
        return leerOperador(lineaInicio, columnaInicio);
    }

    // Lee un identificador o palabra reservada
    private Token leerIdentificador(int lineaInicio, int columnaInicio) {
        StringBuilder sb = new StringBuilder();

        while (!esFinDeArchivo() && (esLetraODigito(caracterActual()) || caracterActual() == '_')) {
            sb.append(caracterActual());
            avanzar();
        }

        String lexema = sb.toString();

        // Verificar longitud máxima (32 caracteres recomendado)
        if (lexema.length() > 32) {
            errores.add(String.format("Error léxico [línea %d, col %d]: identificador demasiado largo '%s'",
                    lineaInicio, columnaInicio, lexema));
        }

        // ¿Es palabra reservada?
        TipoToken tipo = palabrasReservadas.get(lexema);
        if (tipo != null) {
            return new Token(tipo, lexema, lineaInicio, columnaInicio);
        }

        // Es identificador
        return new Token(TipoToken.IDENTIFICADOR, lexema, lineaInicio, columnaInicio);
    }

    // Lee un número (entero o real)
    private Token leerNumero(int lineaInicio, int columnaInicio) {
        StringBuilder sb = new StringBuilder();
        boolean esReal = false;

        // Parte entera
        while (!esFinDeArchivo() && esDigito(caracterActual())) {
            sb.append(caracterActual());
            avanzar();
        }

        // ¿Tiene parte decimal?
        if (!esFinDeArchivo() && caracterActual() == '.') {
            // Verificar que después del punto venga un dígito
            if (posicion + 1 < codigoFuente.length() && esDigito(codigoFuente.charAt(posicion + 1))) {
                esReal = true;
                sb.append(caracterActual());
                avanzar();

                // Parte decimal
                while (!esFinDeArchivo() && esDigito(caracterActual())) {
                    sb.append(caracterActual());
                    avanzar();
                }
            }
        }

        String lexema = sb.toString();

        if (esReal) {
            double valor = Double.parseDouble(lexema);
            return new Token(TipoToken.CONSTANTE_REAL, lexema, valor, lineaInicio, columnaInicio);
        } else {
            long valor = Long.parseLong(lexema);
            return new Token(TipoToken.CONSTANTE_ENTERA, lexema, valor, lineaInicio, columnaInicio);
        }
    }

    // Lee una cadena entre comillas
    // ✅ CORRECCIÓN: Incluir las comillas en el lexema para el resaltado correcto
    private Token leerCadena(int lineaInicio, int columnaInicio) {
        StringBuilder sb = new StringBuilder();

        // Incluir comilla inicial
        sb.append(caracterActual()); // Agregar "
        avanzar(); // Saltar comilla inicial

        while (!esFinDeArchivo() && caracterActual() != '"') {
            if (caracterActual() == '\n') {
                errores.add(String.format("Error léxico [línea %d, col %d]: cadena sin cerrar",
                        lineaInicio, columnaInicio));
                break;
            }
            sb.append(caracterActual());
            avanzar();
        }

        // Incluir comilla final si existe
        if (!esFinDeArchivo()) {
            sb.append(caracterActual()); // Agregar "
            avanzar(); // Saltar comilla final
        }

        return new Token(TipoToken.CADENA, sb.toString(), lineaInicio, columnaInicio);
    }

    // Lee operadores y símbolos
    private Token leerOperador(int lineaInicio, int columnaInicio) {
        char c = caracterActual();
        avanzar();

        switch (c) {
            case '+':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.MAS_IGUAL, "+=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.SUMA, "+", lineaInicio, columnaInicio);

            case '-':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.MENOS_IGUAL, "-=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.RESTA, "-", lineaInicio, columnaInicio);

            case '*':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.POR_IGUAL, "*=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.MULTIPLICACION, "*", lineaInicio, columnaInicio);

            case '/':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.DIV_IGUAL, "/=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.DIVISION, "/", lineaInicio, columnaInicio);

            case '=':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.IGUAL_IGUAL, "==", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.ASIGNACION, "=", lineaInicio, columnaInicio);

            case '!':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.DISTINTO, "!=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.NOT, "!", lineaInicio, columnaInicio);

            case '<':
                if (!esFinDeArchivo()) {
                    if (caracterActual() == '=') {
                        avanzar();
                        return new Token(TipoToken.MENOR_IGUAL, "<=", lineaInicio, columnaInicio);
                    } else if (caracterActual() == '>') {
                        avanzar();
                        return new Token(TipoToken.DISTINTO_ALT, "<>", lineaInicio, columnaInicio);
                    }
                }
                return new Token(TipoToken.MENOR, "<", lineaInicio, columnaInicio);

            case '>':
                if (!esFinDeArchivo() && caracterActual() == '=') {
                    avanzar();
                    return new Token(TipoToken.MAYOR_IGUAL, ">=", lineaInicio, columnaInicio);
                }
                return new Token(TipoToken.MAYOR, ">", lineaInicio, columnaInicio);

            case '&':
                if (!esFinDeArchivo() && caracterActual() == '&') {
                    avanzar();
                    return new Token(TipoToken.AND, "&&", lineaInicio, columnaInicio);
                }
                break;

            case '|':
                if (!esFinDeArchivo() && caracterActual() == '|') {
                    avanzar();
                    return new Token(TipoToken.OR, "||", lineaInicio, columnaInicio);
                }
                break;

            case '(': return new Token(TipoToken.PARENTESIS_IZQ, "(", lineaInicio, columnaInicio);
            case ')': return new Token(TipoToken.PARENTESIS_DER, ")", lineaInicio, columnaInicio);
            case '{': return new Token(TipoToken.LLAVE_IZQ, "{", lineaInicio, columnaInicio);
            case '}': return new Token(TipoToken.LLAVE_DER, "}", lineaInicio, columnaInicio);
            case ';': return new Token(TipoToken.PUNTO_COMA, ";", lineaInicio, columnaInicio);
            case ',': return new Token(TipoToken.COMA, ",", lineaInicio, columnaInicio);
        }

        // Carácter no reconocido
        errores.add(String.format("Error léxico [línea %d, col %d]: carácter no reconocido '%c'",
                lineaInicio, columnaInicio, c));
        return null;
    }

    // Salta espacios en blanco y comentarios
    private void saltarEspaciosYComentarios() {
        while (!esFinDeArchivo()) {
            char c = caracterActual();

            // Espacios en blanco
            if (c == ' ' || c == '\t' || c == '\r') {
                avanzar();
                continue;
            }

            // Nueva línea
            if (c == '\n') {
                avanzar();
                linea++;
                columna = 1;
                continue;
            }

            // Comentario de una línea
            if (c == '/' && mirarSiguiente() == '/') {
                while (!esFinDeArchivo() && caracterActual() != '\n') {
                    avanzar();
                }
                continue;
            }

            // Comentario multilínea
            if (c == '/' && mirarSiguiente() == '*') {
                int lineaInicio = linea;
                avanzar(); // Saltar /
                avanzar(); // Saltar *

                boolean cerrado = false;
                while (!esFinDeArchivo()) {
                    if (caracterActual() == '*' && mirarSiguiente() == '/') {
                        avanzar(); // Saltar *
                        avanzar(); // Saltar /
                        cerrado = true;
                        break;
                    }
                    if (caracterActual() == '\n') {
                        avanzar();
                        linea++;
                        columna = 1;
                    } else {
                        avanzar();
                    }
                }

                if (!cerrado) {
                    errores.add(String.format("Error léxico [línea %d]: comentario sin cerrar", lineaInicio));
                }
                continue;
            }

            // No es espacio ni comentario
            break;
        }
    }

    // Métodos auxiliares
    private char caracterActual() {
        return codigoFuente.charAt(posicion);
    }

    private char mirarSiguiente() {
        if (posicion + 1 >= codigoFuente.length()) {
            return '\0';
        }
        return codigoFuente.charAt(posicion + 1);
    }

    private void avanzar() {
        if (!esFinDeArchivo()) {
            posicion++;
            columna++;
        }
    }

    private boolean esFinDeArchivo() {
        return posicion >= codigoFuente.length();
    }

    private boolean esLetra(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private boolean esDigito(char c) {
        return c >= '0' && c <= '9';
    }

    private boolean esLetraODigito(char c) {
        return esLetra(c) || esDigito(c);
    }

    public List<String> getErrores() {
        return errores;
    }
}