package laboratorio.models;

public abstract class Robot {
    protected String nombre;
    protected int nivelEnergia;
    protected int numeroSerie;

    public Robot(String nombre, int nivelEnergia, int numeroSerie) {
        this.nombre = nombre;
        this.nivelEnergia = nivelEnergia;
        this.numeroSerie = numeroSerie;
    }

    public String getNombre() { return nombre; }
    public int getNivelEnergia() { return nivelEnergia; }
    public int getNumeroSerie() { return numeroSerie; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setNivelEnergia(int nivelEnergia) { this.nivelEnergia = nivelEnergia; }

    public String getTipo() {
        return this instanceof RobotDomestico ? "Doméstico" : "Industrial";
    }

    @Override
    public String toString() {
        return nombre + " (Serie: " + numeroSerie + ")";
    }
}
