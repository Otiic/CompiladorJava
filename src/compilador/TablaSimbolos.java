/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador;

/**
 *
 * @author Franco
 */
import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {
    private Map<String, Simbolo> simbolos = new HashMap<>();
    
    public void agregar(Simbolo simbolo) throws Exception {
        if (simbolos.containsKey(simbolo.getNombre())) {
            throw new Exception(String.format(
                "Error semÃ¡ntico: variable '%s' ya declarada en lÃ­nea %d", 
                simbolo.getNombre(), 
                simbolos.get(simbolo.getNombre()).getLineaDeclaracion()
            ));
        }
        simbolos.put(simbolo.getNombre(), simbolo);
    }
    
    public Simbolo buscar(String nombre) {
        return simbolos.get(nombre);
    }
    
    public boolean existe(String nombre) {
        return simbolos.containsKey(nombre);
    }
    
    public void imprimir() {
        System.out.println("\n=== TABLA DE SÃMBOLOS ===");
        System.out.println(String.format("%-15s %-10s %-10s %-10s %s", 
                                        "Nombre", "Tipo", "Valor", "Ãmbito", "LÃ­nea"));
        System.out.println("=".repeat(60));
        
        for (Simbolo s : simbolos.values()) {
            System.out.println(s);
        }
    }
}