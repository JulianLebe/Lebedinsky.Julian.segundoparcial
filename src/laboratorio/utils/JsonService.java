package laboratorio.utils;

import com.google.gson.*;
import laboratorio.models.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class JsonService {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void guardar(String ruta, List<Robot> robots) throws IOException {

        JsonArray array = new JsonArray();

        for (Robot r : robots) {
            JsonObject obj = new JsonObject();
            obj.addProperty("nombre", r.getNombre());
            obj.addProperty("nivelEnergia", r.getNivelEnergia());
            obj.addProperty("numeroSerie", r.getNumeroSerie());

            if (r instanceof RobotDomestico dom) {
                obj.addProperty("tipo", "DOMESTICO");
                obj.addProperty("cantidadTareas", dom.getCantidadTareas());
            } else if (r instanceof RobotIndustrial ind) {
                obj.addProperty("tipo", "INDUSTRIAL");
                obj.addProperty("capacidadCarga", ind.getCapacidadCarga());
            }

            array.add(obj);
        }

        try (Writer writer = new FileWriter(ruta)) {
            gson.toJson(array, writer);
        }
    }

    public static List<Robot> cargar(String ruta) throws IOException {

        File file = new File(ruta);
        List<Robot> lista = new ArrayList<>();

        if (!file.exists()) {
            return lista;
        }

        try (Reader reader = new FileReader(ruta)) {

            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonArray()) return lista;

            JsonArray array = element.getAsJsonArray();

            for (JsonElement el : array) {
                JsonObject obj = el.getAsJsonObject();

                String tipo = obj.get("tipo").getAsString();
                String nombre = obj.get("nombre").getAsString();
                int energia = obj.get("nivelEnergia").getAsInt();
                int numeroSerie = obj.get("numeroSerie").getAsInt();

                if ("DOMESTICO".equals(tipo)) {
                    int tareas = obj.get("cantidadTareas").getAsInt();
                    lista.add(new RobotDomestico(nombre, energia, numeroSerie, tareas));
                } else if ("INDUSTRIAL".equals(tipo)) {
                    double carga = obj.get("capacidadCarga").getAsDouble();
                    lista.add(new RobotIndustrial(nombre, energia, numeroSerie, carga));
                }
            }
        }

        return lista;
    }
}
