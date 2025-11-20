package laboratorio.models;

import laboratorio.exceptions.*;
import java.util.ArrayList;
import java.util.List;

public class RobotManager {

    private List<Robot> robots = new ArrayList<>();

    public List<Robot> getRobots() {
        return robots;
    }

    public void setRobots(List<Robot> lista) {
        this.robots = lista;
    }

    public void agregarRobot(Robot robot) throws NumeroSerieDuplicadoException {
        for (Robot r : robots) {
            if (r.getNumeroSerie() == robot.getNumeroSerie()) {
                throw new NumeroSerieDuplicadoException("Número de serie duplicado");
            }
        }
        robots.add(robot);
    }

    public void eliminarRobot(Robot robot) {
        robots.remove(robot);
    }

    public void reemplazarRobot(Robot viejo, Robot nuevo) throws NumeroSerieDuplicadoException {


        if (viejo.getNumeroSerie() != nuevo.getNumeroSerie()) {

            for (Robot r : robots) {
                if (r.getNumeroSerie() == nuevo.getNumeroSerie()) {
                    throw new NumeroSerieDuplicadoException("Número de serie duplicado");
                }
            }
        }

        int index = robots.indexOf(viejo);
        robots.set(index, nuevo);
    }

    public List<Robot> getRobotsEnergiaBaja() {
        List<Robot> bajos = new ArrayList<>();
        for (Robot r : robots) {
            if (r.getNivelEnergia() < 20) bajos.add(r);
        }
        return bajos;
    }
}
