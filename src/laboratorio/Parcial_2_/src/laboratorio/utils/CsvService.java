package laboratorio.utils;

import laboratorio.models.Robot;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvService {

    public static void guardarCSV(String ruta, List<Robot> robots) throws IOException {

        if (robots == null)
            return;

        try (FileWriter writer = new FileWriter(ruta)) {

            writer.write("nombre;nivelEnergia;numeroSerie\n");

            for (Robot r : robots) {
                writer.write(
                        r.getNombre() + ";" +
                        r.getNivelEnergia() + ";" +
                        r.getNumeroSerie() + "\n"
                );
            }
        }
    }
}
