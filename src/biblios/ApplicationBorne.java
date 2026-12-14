package biblios;

import biblios.donnees.SQLite;
import biblios.metier.Bibliotheque;
import biblios.vue.Fenetre;
import javafx.application.Application;
import javafx.stage.Stage;
import java.nio.file.*;

public class ApplicationBorne extends Application {
    private SQLite depot;

    public static void main(String[] args) { launch(args); }

    @Override public void start(Stage stage) throws Exception {
        Path dossier = Path.of(System.getProperty("user.home"), ".biblios");
        Files.createDirectories(dossier);
        depot = new SQLite(dossier.resolve("borne.db").toString());
        Bibliotheque bibliotheque = new Bibliotheque(depot);
        new Fenetre(bibliotheque.borne()).ouvrir(stage);
    }

    @Override public void stop() throws Exception {
        if (depot != null) depot.close();
    }
}
