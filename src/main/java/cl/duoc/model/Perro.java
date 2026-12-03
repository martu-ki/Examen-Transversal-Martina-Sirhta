package cl.duoc.model;

import java.math.BigDecimal;

public class Perro extends Mascota {
    private double peso;

    public Perro(double peso) {
        this.peso = peso;
    }
    public Perro(long id, String codigo, String nombre, double peso) {
        super(id, codigo, nombre);
        this.peso = peso;
    }
    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }
}
