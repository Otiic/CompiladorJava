/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador;

/**
 *
 * @author Franco
 */
public class Token {
    private TipoToken tipo;
    private String lexema;  // El texto original
    private int linea;
    private int columna;
    private Object valor;   // Para constantes numÃ©ricas

    public Token(TipoToken tipo, String lexema, int linea, int columna) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.linea = linea;
        this.columna = columna;
    }

    // Constructor para tokens con valor
    public Token(TipoToken tipo, String lexema, Object valor, int linea, int columna) {
        this(tipo, lexema, linea, columna);
        this.valor = valor;
    }

    // Getters
    public TipoToken getTipo() { return tipo; }
    public String getLexema() { return lexema; }
    public int getLinea() { return linea; }
    public int getColumna() { return columna; }
    public Object getValor() { return valor; }

    @Override
    public String toString() {
        return String.format("Token[%s, '%s', lÃ­nea:%d, col:%d]",
                             tipo, lexema, linea, columna);
    }
}