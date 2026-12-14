package biblios.metier;

import java.time.LocalDate;
import java.util.*;

/** Un prêt regroupe les exemplaires choisis, sans quantité par titre. */
public class Pret {
    private final Usager usager;
    private final List<Exemplaire> selection = new ArrayList<>();
    private LocalDate date;

    public Pret(Usager usager) { this.usager = usager; }

    public void ajouter(Exemplaire e) {
        verifierOuvert();
        if (selection.contains(e)) throw new IllegalArgumentException("Puce déjà lue.");
        selection.add(e);
    }

    public void retirer(Exemplaire e) {
        verifierOuvert();
        if (!selection.remove(e)) throw new IllegalArgumentException("Exemplaire absent.");
    }

    public void verifierOuvert() {
        if (date != null) throw new IllegalStateException("Prêt déjà enregistré.");
    }

    void confirmer(LocalDate jour) { date = jour; }
    public LocalDate date() { return date; }
    public static LocalDate echeance(LocalDate jour) { return jour.plusDays(14); }
    public LocalDate retour() { return date == null ? null : echeance(date); }
    public Usager usager() { return usager; }
    public List<Exemplaire> exemplaires() { return List.copyOf(selection); }
}
