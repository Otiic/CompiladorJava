/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador;

/**
 *
 * @author Franco
 */
public enum TipoToken {
    // Palabras reservadas
    LONG, DOUBLE, IF, THEN, ELSE, WHILE, BREAK, READ, WRITE,
    
    // Identificadores y constantes
    IDENTIFICADOR, CONSTANTE_ENTERA, CONSTANTE_REAL, CADENA,
    
    // Operadores aritmÃ©ticos
    SUMA, RESTA, MULTIPLICACION, DIVISION,
    
    // Operadores relacionales
    MAYOR, MENOR, MAYOR_IGUAL, MENOR_IGUAL, 
    IGUAL_IGUAL, DISTINTO, DISTINTO_ALT,  // == y != y <>
    
    // AsignaciÃ³n
    ASIGNACION,  // =
    
    // AgrupaciÃ³n
    PARENTESIS_IZQ, PARENTESIS_DER,
    LLAVE_IZQ, LLAVE_DER,
    
    // Delimitadores
    PUNTO_COMA, COMA,
    
    // Opcionales (si los implementas)
    MAS_IGUAL, MENOS_IGUAL, POR_IGUAL, DIV_IGUAL,
    AND, OR, NOT,
    
    // Control
    EOF  // Fin de archivo
}