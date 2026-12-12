package cl.duoc.supermercado;

import cl.duoc.supermercado.controller.MainController;
import cl.duoc.supermercado.dao.ProductoDAOImpl;
import cl.duoc.supermercado.repository.ProductoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

        MainController controller = loader.getController();
        controller.setRepository(new ProductoRepository(new ProductoDAOImpl()));

        stage.setTitle("Supermercado MercaFácil — Gestión de productos");
        stage.setScene(scene);
        stage.show();
    }
}
