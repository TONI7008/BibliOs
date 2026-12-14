package biblios.vue;

import biblios.metier.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import static biblios.vue.Style.*;

/** Vue principale. Borne est seule responsable des règles de prêt. */
public class Fenetre {
    private final Borne borne;
    private final Materiel materiel = new Materiel();
    private final Clavier clavier = new Clavier();
    private final VBox contenu = colonne(14);
    private final Label erreur = texte("",15,"#b22c28",true);
    private final Label etape = texte("",14,BLEU,true);
    private final TextField compte = new TextField();
    private final PasswordField nip = new PasswordField();
    private final TextField rfid = new TextField();
    private Stage fenetre;

    public Fenetre(Borne borne) { this.borne = borne; }

    public void ouvrir(Stage stage) {
        fenetre = stage;
        Pane machine = new Pane(materiel.fond());
        machine.setPrefSize(820,880);
        VBox ecran = ecran();
        ecran.relocate(49,34);
        clavier.relocate(601,137);
        Label lecteur = texte("LECTEUR  /  NIP",14,ENCRE,true);
        lecteur.relocate(621,90);
        Label sortie = texte("SORTIE DU REÇU",13,GRIS,true);
        sortie.relocate(622,613);
        Label numero = texte("02",54,"#66788e",true);
        numero.relocate(644,764);
        machine.getChildren().addAll(ecran,clavier,lecteur,sortie,numero);

        // Un groupe non redimensionné préserve les proportions sur les petits écrans.
        Group groupe = new Group(machine);
        StackPane racine = new StackPane();
        StackPane cadre = new StackPane(new Group(groupe));
        cadre.setStyle("-fx-background-color:#E2E8F0;");
        ScrollPane vue = new ScrollPane(cadre);
        vue.setFitToHeight(true);
        vue.setFitToWidth(true);
        vue.setStyle("-fx-background-color:transparent;");
        racine.getChildren().add(vue);
        racine.setStyle("-fx-background-color:#E2E8F0;");
        Runnable adapter = () -> {
            double echelle = Math.max(0.92, Math.min(racine.getWidth()/840, racine.getHeight()/915));
            groupe.setScaleX(echelle);
            groupe.setScaleY(echelle);
        };
        racine.widthProperty().addListener(o -> adapter.run());
        racine.heightProperty().addListener(o -> adapter.run());
        Rectangle2D zone = Screen.getPrimary().getVisualBounds();
        stage.setScene(new Scene(racine,Math.min(1080,zone.getWidth()*.94),Math.min(950,zone.getHeight()*.91)));
        stage.setTitle("BibliOs   ·   Bibliothèque UQO   /   Borne 02");
        stage.setMinWidth(600);
        stage.setMinHeight(515);
        champ(compte,"Numéro de compte");
        champ(nip,"NIP à 5 chiffres");
        champ(rfid,"Ex. 12345678");
        nip.setTextFormatter(chiffres(5));
        rfid.setTextFormatter(chiffres(8));
        compte.setOnAction(e -> demanderNip());
        nip.setOnAction(e -> identifier());
        rfid.setOnAction(e -> ajouter(rfid.getText()));
        accueil();
        stage.show();
    }

    private TextFormatter<String> chiffres(int max) {
        return new TextFormatter<>(c -> c.getControlNewText().matches("[0-9]{0,"+max+"}") ? c : null);
    }

    private VBox ecran() {
        HBox haut = new HBox(10,Materiel.logo(),texte("BibliOs",26,"white",true),ressort(),texte("Bibliothèque UQO",16,"white",false));
        haut.setAlignment(Pos.CENTER_LEFT);
        haut.setPadding(new Insets(16,22,16,22));
        haut.setStyle("-fx-background-color:"+ENCRE+";-fx-background-radius:10 10 0 0;");
        Button catalogue = bouton("Catalogue",this::catalogue);
        Button annuler = bouton("Réinitialiser",this::accueil);
        HBox bas = new HBox(8,catalogue,ressort(),annuler);
        bas.setPadding(new Insets(9,16,14,16));
        erreur.setWrapText(true);
        erreur.setMaxWidth(460);
        contenu.setPadding(new Insets(4,20,4,20));
        VBox.setVgrow(contenu,Priority.ALWAYS);
        contenu.setMinHeight(0);
        VBox v = colonne(6);
        v.setPrefSize(510,655);
        v.setMaxSize(510,655);
        v.setStyle("-fx-background-color:white;-fx-background-radius:12;");
        VBox.setMargin(etape,new Insets(10,0,0,0));
        v.getChildren().addAll(haut,etape,contenu,bas);
        erreur.visibleProperty().bind(erreur.textProperty().isNotEmpty());
        erreur.managedProperty().bind(erreur.visibleProperty());
        return v;
    }

    private void page(String nom, TextField cible, String indication) {
        contenu.getChildren().clear();
        erreur.setText("");
        etape.setText(nom);
        clavier.utiliser(cible,indication);
        Pret p = borne.courant();
        materiel.dessiner(cible == rfid,p != null && p.date()!=null);
        if (cible != null) Platform.runLater(cible::requestFocus);
    }

    private void accueil() {
        borne.terminer();
        compte.clear();
        nip.clear();
        rfid.clear();
        page("Étape 1 sur 3    ·    Identification",null,"En attente");
        HBox choix = new HBox(10,bouton("Sara  ·  12345",() -> choisir("sara123")),
                bouton("Oscar  ·  54321",() -> choisir("oscar456")));
        choix.setAlignment(Pos.CENTER);
        contenu.getChildren().addAll(titre("Emprunter des livres"),
                texte("Utilisez le numéro inscrit sur votre carte.",17,GRIS,false),
                Materiel.carte(),principal("Entrer mon numéro de compte",this::saisieCompte),
                texte("Comptes de test et NIP",13,GRIS,true),choix);
    }

    private void choisir(String nom) {
        compte.setText(nom);
        demanderNip();
    }

    private void saisieCompte() {
        page("Étape 1 sur 3    ·    Identification",null,"Compte");
        contenu.getChildren().addAll(titre("Numéro de compte"),compte,erreur,
            texte("Comptes de test : sara123 ou oscar456",16,GRIS,false),
            principal("Continuer",this::demanderNip),bouton("Retour",this::accueil));
        Platform.runLater(compte::requestFocus);
    }

    private void demanderNip() {
        if (compte.getText().length()>32) { erreur.setText("Vérifiez votre numéro de compte."); return; }
        if (compte.getText().isBlank()) { erreur.setText("Saisissez votre compte."); return; }
        nip.clear();
        page("Étape 1 sur 3    ·    Identification",nip,"NIP  ·  5 chiffres");
        contenu.getChildren().addAll(Materiel.carte(),titre("Entrez votre NIP"),
            texte("Compte  ·  "+compte.getText().strip(),17,GRIS,false),nip,erreur,
            principal("Ouvrir la session",this::identifier),bouton("Changer de compte",this::saisieCompte));
    }

    private void identifier() {
        executer(() -> {
            borne.identifier(compte.getText().strip().toLowerCase(Locale.ROOT),nip.getText());
            nip.clear();
            lecture();
        });
        nip.selectAll();
    }

    private void ajouter(String code) {
        executer(() -> {
            borne.saisirExemplaire(code);
            lecture();
        });
        rfid.selectAll();
        rfid.requestFocus();
    }

    private void lecture() {
        Pret p = borne.courant();
        page("Étape 2 sur 3    ·    "+"Prêt de "+p.usager().nom(),rfid,"RFID  ·  8 chiffres");
        rfid.clear();
        Button lire = principal("Lire",() -> ajouter(rfid.getText()));
        lire.setMinWidth(90);
        HBox.setHgrow(rfid,Priority.ALWAYS);
        HBox saisie = new HBox(10,rfid,lire);
        saisie.setAlignment(Pos.CENTER);
        VBox lignes = new VBox(6);
        for (Exemplaire e : p.exemplaires()) {
            Button retirer = bouton("×",() -> { borne.retirer(e.rfid()); lecture(); });
            retirer.setAccessibleText("Retirer "+e.rfid());
            VBox livre = new VBox(2,texte(e.livre().titre(),17,ENCRE,true),
                    texte(e.rfid(),15,GRIS,false));
            livre.setMinWidth(0);
            HBox ligne = new HBox(8,livre,ressort(),
                texte(Recu.format(Pret.echeance(LocalDate.now())),16,VERT,true),retirer);
            ligne.setAlignment(Pos.CENTER_LEFT);
            ligne.setStyle("-fx-background-color:#F0F8F6;-fx-border-color:#16775B;-fx-border-width:0 0 0 4;-fx-padding:7 10;");
            lignes.getChildren().add(ligne);
        }
        if (lignes.getChildren().isEmpty())
            lignes.getChildren().add(texte("Saisissez un code ou ouvrez le catalogue.",16,GRIS,false));
        ScrollPane liste = new ScrollPane(lignes);
        liste.setFitToWidth(true);
        liste.setPrefHeight(165);
        liste.setStyle("-fx-background-color:transparent;-fx-background:white;");
        Button fin = principal("Finaliser l’emprunt",() -> executer(() -> { borne.finaliser(); recu(); }));
        fin.setDisable(p.exemplaires().isEmpty());
        contenu.getChildren().addAll(titre("Ajouter un exemplaire"),texte("Code RFID à 8 chiffres",16,GRIS,false),saisie,erreur,
            new HBox(texte("Documents · "+p.exemplaires().size(),16,ENCRE,true),ressort(),
                texte("Retour prévu",16,ENCRE,true)),liste,fin);
        Platform.runLater(() -> liste.setVvalue(1));
    }

    private void catalogue() {
        executer(() -> {
            Pret p = borne.courant();
            String code = CatalogueVue.ouvrir(fenetre,borne);
            if (code != null) ajouter(code);
            else if (p != null && p.date()==null) rfid.requestFocus();
        });
    }

    private void recu() {
        page("Étape 3 sur 3    ·    Reçu",null,"Prêt validé");
        Pret p = borne.courant();
        contenu.getChildren().addAll(titre("Souhaitez-vous un reçu ?"),
            texte("Emprunt enregistré  ·  "+p.exemplaires().size()+(p.exemplaires().size()==1?" document":" documents"),17,"#12744f",true),
            Recu.apercu(p),erreur,principal("Imprimer le reçu",() -> {
                if (Recu.imprimer(fenetre,p)) accueil();
                else erreur.setText("Impression annulée ou indisponible.");
            }),bouton("Enregistrer le reçu (.txt)",() -> executer(() -> {
                if (Recu.enregistrer(fenetre,p)) accueil();
            })),bouton("Terminer sans reçu",this::accueil));
    }

    private interface Action { void faire() throws Exception; }

    private void executer(Action action) {
        try { action.faire(); }
        catch (SQLException e) { erreur.setText("Conflit de prêt ou base indisponible. Vérifiez le catalogue."); }
        catch (Exception e) { erreur.setText(e.getMessage()); }
    }
}
