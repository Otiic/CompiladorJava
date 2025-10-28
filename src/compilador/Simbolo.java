/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador;

/**
 *
 * @author Franco
 */
public class Simbolo {
    private String nombre;
    private String tipo;        // "long" o "double"
    private Object valor;
    private String ambito;      // "global", "local", etc.
    private int lineaDeclaracion;
    
    public Simbolo(String nombre, String tipo, String ambito, int lineaDeclaracion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.ambito = ambito;
        this.lineaDeclaracion = lineaDeclaracion;
    }
    
    // Getters y setters
    public String getNombre() { return nombre; }
    public String getTipo() { return tipo; }
    public Object getValor() { return valor; }
    public void setValor(Object valor) { this.valor = valor; }
    public String getAmbito() { return ambito; }
    public int getLineaDeclaracion() { return lineaDeclaracion; }
    
    @Override
    public String toString() {
        return String.format("%-15s %-10s %-10s %-10s %d", 
                           nombre, tipo, valor != null ? valor : "-", ambito, lineaDeclaracion);
    }
}