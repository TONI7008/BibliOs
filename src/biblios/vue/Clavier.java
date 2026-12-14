package biblios.vue;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import static biblios.vue.Style.*;

/** Les touches alimentent le champ actif, au même titre que le clavier physique. */
class Clavier extends VBox {
    private final Label message = texte("", 15, "#b3ffe1", true);
    private final GridPane touches = new GridPane();
    private TextField cible;

    Clavier() {
        setAlignment(Pos.TOP_CENTER);
        setSpacing(13);
        setPrefWidth(165);
        message.setPrefHeight(46);
        touches.setHgap(8);
        touches.setVgap(8);
        touches.setAlignment(Pos.CENTER);
        String[] chiffres = {"1","2","3","4","5","6","7","8","9","C","0","←"};
        for (int i=0; i<chiffres.length; i++) {
            String t = chiffres[i];
            Button b = bouton("", () -> taper(t));
            b.setGraphic(texte(t,20,ENCRE,true));
            b.setText(t);
            b.setStyle(b.getStyle()+"-fx-padding:0;");
            b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            b.setPrefSize(49,52);
            b.setFocusTraversable(false);
            b.setAccessibleText(t.equals("C") ? "Effacer tout" : t.equals("←") ? "Effacer le dernier chiffre" : t);

            touches.add(b,i%3,i/3);
        }
        Button ok = principal("Valider", () -> cible.fireEvent(new javafx.event.ActionEvent()));

        ok.setFocusTraversable(false);
        touches.add(ok,0,4,3,1);
        getChildren().addAll(message,texte("PAVÉ NUMÉRIQUE",12,"#b9c9df",true),touches);
    }

    void utiliser(TextField champ, String indication) {
        cible = champ;
        message.setText(indication);
        touches.setDisable(cible == null);
    }

    private void taper(String t) {
        if (t.equals("C")) cible.clear();
        else if (t.equals("←")) cible.deletePreviousChar();
        else cible.replaceSelection(t);
        cible.requestFocus();
    }
}
