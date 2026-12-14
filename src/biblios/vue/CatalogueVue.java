package biblios.vue;

import biblios.metier.*;
import java.sql.SQLException;
import java.util.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Window;
import java.util.function.Function;
import static biblios.vue.Style.*;

/** Consultation libre. Le bouton Lire ne s'active que pendant un prêt. */
final class CatalogueVue {
    static String ouvrir(Window parent, Borne borne) throws SQLException {
        Dialog<String> dialogue = new Dialog<>();
        dialogue.initOwner(parent);
        dialogue.setTitle("BibliOs  ·  Catalogue des exemplaires");
        dialogue.setResizable(true);
        TableView<Exemplaire> table = new TableView<>();
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Aucun résultat"));
        Set<String> pris = borne.indisponibles();
        Pret p = borne.courant();
        boolean lecture = p!=null && p.date()==null;
        List<Exemplaire> choix = lecture ? p.exemplaires() : List.of();
        Function<Exemplaire,String> statut = e -> pris.contains(e.rfid()) ? "Emprunté" :
                choix.contains(e) ? "Sélectionné" : "Disponible";
        colonne(table,"RFID",95,Exemplaire::rfid);
        colonne(table,"Titre",155,e -> e.livre().titre());
        colonne(table,"Auteur",165,e -> e.livre().auteur());
        colonne(table,"Édition",120,e -> e.livre().edition());
        colonne(table,"Année",68,e -> ""+e.livre().annee());
        colonne(table,"Pages",65,e -> ""+e.livre().pages());
        colonne(table,"Statut",105,statut);
        TextField recherche = new TextField();
        champ(recherche,"Titre, auteur ou RFID");
        HBox.setHgrow(recherche,Priority.ALWAYS);
        ComboBox<String> filtre = new ComboBox<>();
        filtre.getItems().addAll("Tous","Disponible","Emprunté","Sélectionné");
        filtre.setValue("Tous");
        filtre.setPrefHeight(50);
        Runnable actualiser = () -> {
            String q = recherche.getText().strip().toLowerCase(Locale.ROOT);
            table.getItems().clear();
            for (Exemplaire e : borne.catalogue().tous()) {
                String mots = e.rfid()+" "+e.livre().titre()+" "+e.livre().auteur();
                if (mots.toLowerCase(Locale.ROOT).contains(q) &&
                    (filtre.getValue().equals("Tous") || filtre.getValue().equals(statut.apply(e))))
                    table.getItems().add(e);
            }
        };
        recherche.textProperty().addListener(o -> actualiser.run());
        filtre.setOnAction(e -> actualiser.run());
        actualiser.run();
        VBox v = new VBox(10,titre("Catalogue des ouvrages"),texte("Recherche par titre, auteur ou RFID",16,GRIS,false),new HBox(10,recherche,filtre),table);
        v.setPadding(new Insets(14));
        v.setPrefSize(Math.min(988,parent.getWidth()*.96),Math.min(690,parent.getHeight()*.84));
        v.setStyle(BASE+"-fx-background-color:white;");
        filtre.setAccessibleText("Disponibilité");
        table.setFixedCellSize(46);
        table.setStyle(BASE+"-fx-selection-bar:"+BLEU+";-fx-selection-bar-non-focused:"+BLEU+";-fx-cell-focus-inner-border:"+BLEU+";");
        VBox.setVgrow(table,Priority.ALWAYS);
        dialogue.getDialogPane().setContent(v);
        ButtonType lire = new ButtonType("Lire la puce",ButtonBar.ButtonData.OK_DONE);
        if (lecture) {
            dialogue.getDialogPane().getButtonTypes().add(lire);
            var bouton = dialogue.getDialogPane().lookupButton(lire);
            bouton.setDisable(true);
            table.getSelectionModel().selectedItemProperty().addListener((o,a,e) ->
                bouton.setDisable(e==null || !statut.apply(e).equals("Disponible")));
        }
        dialogue.getDialogPane().getButtonTypes().add(new ButtonType("Retour",ButtonBar.ButtonData.CANCEL_CLOSE));
        for (ButtonType type : dialogue.getDialogPane().getButtonTypes()) {
            Button touche = (Button) dialogue.getDialogPane().lookupButton(type);
            touche.setMinHeight(46);
            touche.setStyle(BASE+"-fx-background-radius:7;-fx-background-color:"+(type==lire?BLEU:PALE)+";-fx-text-fill:"+(type==lire?"white":ENCRE)+";");
        }
        dialogue.setResultConverter(b -> b==lire ? table.getSelectionModel().getSelectedItem().rfid() : null);
        return dialogue.showAndWait().orElse(null);
    }

    private static void colonne(TableView<Exemplaire> table,String nom,int largeur,Function<Exemplaire,String> valeur) {
        TableColumn<Exemplaire,String> c = new TableColumn<>(nom);
        c.setPrefWidth(largeur*1.17);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(valeur.apply(cell.getValue())));
        table.getColumns().add(c);
    }
}
