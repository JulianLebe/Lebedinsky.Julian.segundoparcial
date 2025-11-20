package laboratorio;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import laboratorio.utils.JsonService;
import laboratorio.models.RobotManager;

public class MainApp extends Application {

    public static final String RUTA_JSON = "robots.json";

    public static RobotManager manager = new RobotManager();

    @Override
    public void start(Stage stage) throws Exception {

        try {
            manager.setRobots(JsonService.cargar(RUTA_JSON));
        } catch (Exception e) {
            System.out.println("Advertencia: no se pudo cargar el JSON inicial.");
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/laboratorio/views/principal.fxml"));
        Scene scene = new Scene(loader.load());

        stage.setScene(scene);
        stage.setTitle("Gestión de Robots");
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        try {
            JsonService.guardar(RUTA_JSON, manager.getRobots());
        } catch (Exception e) {
            System.out.println("Error al guardar JSON al cerrar: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
