package cl.duoc.model;

public class Gato extends Mascota {

    public static final String TIPO = "Gato";

    private double peso;

    public Gato(double peso) {
        this.peso = peso;
    }

    public Gato(long id, String codigo, String nombre, double peso) {
        super(id, codigo, nombre);
        this.peso = peso;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
