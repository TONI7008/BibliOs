package biblios.vue;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.util.Duration;

/** Palette commune, états du clavier, dimensions des commandes et mouvements. */
final class Style {
    static final String BLEU = "#0369A1", ENCRE = "#0F172A", GRIS = "#475569";
    static final String FOND = "#F8FAFC", PALE = "#E8ECF1", VERT = "#116249", ROUGE = "#B22C28";
    /** Courbe de sortie franche : le mouvement démarre tout de suite et se pose en douceur. */
    static final Interpolator SORTIE = Interpolator.SPLINE(0.23, 1, 0.32, 1);
    /** -Dbiblios.mouvementReduit=true garde les fondus et retire les déplacements. */
    static final boolean MOUVEMENT_REDUIT = Boolean.getBoolean("biblios.mouvementReduit");
    static final String POLICE = "Atkinson Hyperlegible";
    static final String BASE = "-fx-font-family:'"+POLICE+"';-fx-font-size:16;-fx-focus-color:"+BLEU+";";
    static {
        for (String variante : new String[]{"Regular","Bold"})
            Font.loadFont(Style.class.getResource("/fonts/"+variante+".ttf").toExternalForm(),16);
    }

    static Label texte(String s, int taille, String couleur, boolean gras) {
        Label l = new Label(s);
        l.setStyle("-fx-font-family:'"+POLICE+"';-fx-font-size:"+taille+";-fx-text-fill:"+couleur+
                ";-fx-font-weight:"+(gras?"bold":"normal")+";");
        return l;
    }

    static Label titre(String s) { return texte(s, 31, ENCRE, true); }

    static Button bouton(String nom, Runnable action) { return commande(nom,action,false); }

    static Button principal(String nom, Runnable action) {
        Button b = commande(nom,action,true);
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }

    private static Button commande(String nom, Runnable action, boolean principal) {
        Button b = new Button(nom);
        b.setOnAction(e -> action.run());
        b.setMinSize(48,48);
        Runnable peindre = () -> {
            boolean actif = b.isHover() || b.isPressed();
            String fond = principal ? (actif ? "#075075" : BLEU) : (actif ? "#D4E5F2" : PALE);
            b.setStyle(BASE+"-fx-font-weight:bold;-fx-background-radius:7;-fx-cursor:hand;"
                +"-fx-padding:"+(b.getGraphic()==null?"9 15":"0")+";-fx-background-color:"+fond+";-fx-text-fill:"+(principal?"white":ENCRE)
                +";-fx-border-radius:7;-fx-border-width:2;-fx-border-color:"+(b.isFocused()?ENCRE:"transparent")+";");
        };
        b.focusedProperty().addListener(o -> peindre.run());
        b.hoverProperty().addListener(o -> peindre.run());
        b.pressedProperty().addListener(o -> peindre.run());
        peindre.run();
        enfoncer(b);
        return b;
    }

    /** Le bouton cède dès l'appui (100 ms) et revient au relâchement (160 ms), en partant de sa taille du moment. */
    static void enfoncer(Node b) {
        if (MOUVEMENT_REDUIT) return;
        ScaleTransition t = new ScaleTransition(Duration.millis(100), b);
        t.setInterpolator(SORTIE);
        b.pressedProperty().addListener((o, avant, appui) -> {
            t.stop();
            t.setDuration(Duration.millis(appui ? 100 : 160));
            t.setToX(appui ? 0.97 : 1);
            t.setToY(appui ? 0.97 : 1);
            t.play();
        });
    }

    /** Fondu d'arrivée. Avec un décalage vertical, le contenu se pose depuis le bas. */
    static void apparaitre(Node n, double millis, double decalage) {
        FadeTransition f = new FadeTransition(Duration.millis(millis), n);
        f.setFromValue(0);
        f.setToValue(1);
        f.setInterpolator(SORTIE);
        if (decalage == 0 || MOUVEMENT_REDUIT) { f.play(); return; }
        TranslateTransition t = new TranslateTransition(Duration.millis(millis), n);
        t.setFromY(decalage);
        t.setToY(0);
        t.setInterpolator(SORTIE);
        new ParallelTransition(f, t).play();
    }

    /** Message d'erreur : la couleur est doublée d'une pastille, pour qui distingue mal le rouge. */
    static Label erreur() {
        Label l = texte("", 15, ROUGE, true);
        Text point = new Text("!");
        point.setFill(Color.WHITE);
        point.setFont(Font.font(POLICE, FontWeight.BOLD, 13));
        StackPane pastille = new StackPane(new Circle(9, Color.web(ROUGE)), point);
        l.setGraphic(pastille);
        l.setGraphicTextGap(8);
        l.setWrapText(true);
        return l;
    }

    static void champ(TextField f, String aide) {
        f.setAccessibleText(aide);
        f.setPromptText(aide);
        Runnable peindre = () -> f.setStyle(BASE+"-fx-font-size:20;-fx-background-color:white;-fx-padding:10;"
            + "-fx-border-radius:7;-fx-background-radius:7;-fx-border-width:2;-fx-border-color:"
            + (f.isFocused()?BLEU:"#64748B")+";-fx-prompt-text-fill:"+GRIS+";");
        f.focusedProperty().addListener(o -> peindre.run());
        peindre.run();
    }

    static VBox colonne(int espace) {
        VBox v = new VBox(espace);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    static Region ressort() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }
}
