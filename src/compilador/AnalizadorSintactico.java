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
import java.util.List;

public class AnalizadorSintactico {

    private List<Token> tokens;
    private int posicion = 0;
    private TablaSimbolos tablaSimbolos = new TablaSimbolos();
    private List<String> errores = new ArrayList<>();

    public AnalizadorSintactico(List<Token> tokens) {
        this.tokens = tokens;
    }

    public void analizar() {
        try {
            programa();
            System.out.println("\n✓ Análisis sintáctico completado exitosamente");
        } catch (Exception e) {
            errores.add(e.getMessage());
            System.err.println("✗ " + e.getMessage());
        }
    }

    // Regla: programa → sentencia*
    private void programa() throws Exception {
        while (!esTokenActual(TipoToken.EOF)) {
            sentencia();
        }
    }

    // Regla: sentencia → declaracion | asignacion | lectura | escritura | si | mientras
    private void sentencia() throws Exception {
        Token actual = tokenActual();

        switch (actual.getTipo()) {
            case LONG:
            case DOUBLE:
                declaracion();
                break;

            case IDENTIFICADOR:
                asignacion();
                break;

            case READ:
                lectura();
                break;

            case WRITE:
                escritura();
                break;

            case IF:
                estructuraSi();
                break;

            case WHILE:
                estructuraMientras();
                break;

            default:
                throw new Exception(String.format(
                        "Error sintáctico [línea %d]: se esperaba una sentencia, se encontró '%s'",
                        actual.getLinea(), actual.getLexema()
                ));
        }
    }

    // Regla: declaracion → tipo identificador (COMA identificador)* PUNTO_COMA
    private void declaracion() throws Exception {
        Token tipoToken = tokenActual();
        String tipo = tipoToken.getLexema(); // "long" o "double"
        avanzar();

        do {
            if (!esTokenActual(TipoToken.IDENTIFICADOR)) {
                throw new Exception(String.format(
                        "Error sintáctico [línea %d]: se esperaba un identificador",
                        tokenActual().getLinea()
                ));
            }

            Token id = tokenActual();
            Simbolo simbolo = new Simbolo(id.getLexema(), tipo, "global", id.getLinea());

            try {
                tablaSimbolos.agregar(simbolo);
            } catch (Exception e) {
                errores.add(e.getMessage());
            }

            avanzar();

            if (esTokenActual(TipoToken.COMA)) {
                avanzar(); // Consumir coma
            } else {
                break;
            }
        } while (true);

        consumir(TipoToken.PUNTO_COMA, "se esperaba ';'");
    }

    // Regla: asignacion → identificador ASIGNACION expresion PUNTO_COMA
    private void asignacion() throws Exception {
        avanzar();
        consumir(TipoToken.ASIGNACION, "se esperaba '='");
        expresion();
        consumir(TipoToken.PUNTO_COMA, "se esperaba ';'");
    }

    // Regla: lectura → READ PARENTESIS_IZQ identificador PARENTESIS_DER PUNTO_COMA
    private void lectura() throws Exception {
        avanzar(); // Consumir 'read'
        consumir(TipoToken.PARENTESIS_IZQ, "se esperaba '('");

        if (!esTokenActual(TipoToken.IDENTIFICADOR)) {
            throw new Exception(String.format(
                    "Error sintáctico [línea %d]: se esperaba un identificador",
                    tokenActual().getLinea()
            ));
        }

        avanzar();
        consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        consumir(TipoToken.PUNTO_COMA, "se esperaba ';'");
    }

    // Regla: escritura → WRITE PARENTESIS_IZQ expresion PARENTESIS_DER PUNTO_COMA
    private void escritura() throws Exception {
        avanzar(); // Consumir 'write'
        consumir(TipoToken.PARENTESIS_IZQ, "se esperaba '('");
        expresion();
        consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        consumir(TipoToken.PUNTO_COMA, "se esperaba ';'");
    }

    // Regla: si → IF PARENTESIS_IZQ condicion PARENTESIS_DER THEN sentencia (ELSE sentencia)?
    private void estructuraSi() throws Exception {
        avanzar(); // Consumir 'if'
        consumir(TipoToken.PARENTESIS_IZQ, "se esperaba '('");
        condicion();
        consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        consumir(TipoToken.THEN, "se esperaba 'then'");

        sentencia();

        if (esTokenActual(TipoToken.ELSE)) {
            avanzar();
            sentencia();
        }
    }

    // Regla: mientras → WHILE PARENTESIS_IZQ condicion PARENTESIS_DER bloque
    private void estructuraMientras() throws Exception {
        avanzar(); // Consumir 'while'
        consumir(TipoToken.PARENTESIS_IZQ, "se esperaba '('");
        condicion();
        consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        bloque();
    }

    // Regla: bloque → LLAVE_IZQ sentencia* LLAVE_DER | sentencia
    private void bloque() throws Exception {
        if (esTokenActual(TipoToken.LLAVE_IZQ)) {
            avanzar();
            while (!esTokenActual(TipoToken.LLAVE_DER) && !esTokenActual(TipoToken.EOF)) {
                sentencia();
            }
            consumir(TipoToken.LLAVE_DER, "se esperaba '}'");
        } else {
            sentencia();
        }
    }

    // Regla: condicion → condicionAnd (OR condicionAnd)*
    private void condicion() throws Exception {
        condicionAnd();

        while (esTokenActual(TipoToken.OR)) {
            avanzar(); // Consumir ||
            condicionAnd();
        }
    }

    // Regla: condicionAnd → condicionNot (AND condicionNot)*
    private void condicionAnd() throws Exception {
        condicionNot();

        while (esTokenActual(TipoToken.AND)) {
            avanzar(); // Consumir &&
            condicionNot();
        }
    }

    // Regla: condicionNot → NOT? condicionSimple
    private void condicionNot() throws Exception {
        if (esTokenActual(TipoToken.NOT)) {
            avanzar(); // Consumir !
        }
        condicionSimple();
    }

    // Regla: condicionSimple → expresion operador_relacional expresion | PARENTESIS_IZQ condicion PARENTESIS_DER
    private void condicionSimple() throws Exception {
        // Si empieza con paréntesis, puede ser una condición agrupada
        if (esTokenActual(TipoToken.PARENTESIS_IZQ)) {
            avanzar();
            condicion(); // Recursivo para condiciones anidadas
            consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        } else {
            // Comparación simple: expresion op expresion
            expresion();

            Token op = tokenActual();
            if (esOperadorRelacional(op.getTipo())) {
                avanzar();
                expresion();
            } else {
                throw new Exception(String.format(
                        "Error sintáctico [línea %d]: se esperaba un operador relacional",
                        op.getLinea()
                ));
            }
        }
    }

    // Expresiones aritméticas (simplificado)
    private void expresion() throws Exception {
        termino();

        while (esTokenActual(TipoToken.SUMA) || esTokenActual(TipoToken.RESTA)) {
            avanzar();
            termino();
        }
    }

    private void termino() throws Exception {
        factor();

        while (esTokenActual(TipoToken.MULTIPLICACION) || esTokenActual(TipoToken.DIVISION)) {
            avanzar();
            factor();
        }
    }

    // ✅ CORRECCIÓN: Agregar soporte para CADENA en factor
    private void factor() throws Exception {
        Token actual = tokenActual();

        if (esTokenActual(TipoToken.PARENTESIS_IZQ)) {
            avanzar();
            expresion();
            consumir(TipoToken.PARENTESIS_DER, "se esperaba ')'");
        } else if (esTokenActual(TipoToken.IDENTIFICADOR)) {
            avanzar();
        } else if (esTokenActual(TipoToken.CONSTANTE_ENTERA)
                || esTokenActual(TipoToken.CONSTANTE_REAL)) {
            avanzar();
        } else if (esTokenActual(TipoToken.CADENA)) {
            // ✅ NUEVO: Aceptar cadenas en expresiones (para write, etc.)
            avanzar();
        } else {
            throw new Exception(String.format(
                    "Error sintáctico [línea %d]: se esperaba un identificador, constante o cadena",
                    actual.getLinea()
            ));
        }
    }

    // Métodos auxiliares
    private Token tokenActual() {
        return tokens.get(posicion);
    }

    private void avanzar() {
        if (posicion < tokens.size() - 1) {
            posicion++;
        }
    }

    private boolean esTokenActual(TipoToken tipo) {
        return tokenActual().getTipo() == tipo;
    }

    private void consumir(TipoToken tipo, String mensajeError) throws Exception {
        if (!esTokenActual(tipo)) {
            throw new Exception(String.format(
                    "Error sintáctico [línea %d]: %s, se encontró '%s'",
                    tokenActual().getLinea(), mensajeError, tokenActual().getLexema()
            ));
        }
        avanzar();
    }

    private boolean esOperadorRelacional(TipoToken tipo) {
        return tipo == TipoToken.MAYOR || tipo == TipoToken.MENOR
                || tipo == TipoToken.MAYOR_IGUAL || tipo == TipoToken.MENOR_IGUAL
                || tipo == TipoToken.IGUAL_IGUAL || tipo == TipoToken.DISTINTO
                || tipo == TipoToken.DISTINTO_ALT;
    }

    public TablaSimbolos getTablaSimbolos() {
        return tablaSimbolos;
    }

    public List<String> getErrores() {
        return errores;
    }
}