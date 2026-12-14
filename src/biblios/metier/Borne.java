package biblios.metier;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/** Contrôleur du cas d'utilisation Emprunter documents. Une session par borne. */
public class Borne {
    private final Catalogue catalogue;
    private final Depot depot;
    private Pret pret;

    public Borne(Catalogue catalogue, Depot depot) {
        this.catalogue = catalogue;
        this.depot = depot;
    }

    public void identifier(String compte, String nip) throws SQLException {
        if (pret != null) throw new IllegalStateException("Session déjà ouverte.");
        if (!nip.matches("[0-9]{5}")) throw new IllegalArgumentException("NIP de 5 chiffres requis.");
        Usager u = depot.identifier(compte, nip);
        if (u == null) throw new IllegalArgumentException("Compte ou NIP incorrect.");
        pret = new Pret(u);
    }

    public void saisirExemplaire(String code) throws SQLException {
        Pret p = session();
        Exemplaire e = catalogue.chercher(code);
        if (indisponibles().contains(code))
            throw new IllegalArgumentException("Cet exemplaire est déjà emprunté.");
        p.ajouter(e);
    }

    public void retirer(String code) { session().retirer(catalogue.chercher(code)); }

    public void finaliser() throws SQLException {
        Pret p = session();
        p.verifierOuvert();
        if (p.exemplaires().isEmpty()) throw new IllegalStateException("Ajoutez un exemplaire.");
        LocalDate jour = LocalDate.now();
        depot.enregistrer(p, jour);
        p.confirmer(jour);
    }

    private Pret session() {
        if (pret == null) throw new IllegalStateException("Identifiez-vous.");
        return pret;
    }

    public void terminer() { pret = null; }
    public Pret courant() { return pret; }
    public Catalogue catalogue() { return catalogue; }
    public Set<String> indisponibles() throws SQLException { return depot.indisponibles(); }
}
