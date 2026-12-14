package biblios.metier;

/** Notice commune à tous les exemplaires de cette édition. */
public record Livre(String titre, String auteur, String edition, int annee, int pages) {}
