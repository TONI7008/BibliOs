package biblios.metier;

/** Une puce identifie un seul exemplaire, même si deux titres sont identiques. */
public record Exemplaire(String rfid, Livre livre) {
    public Exemplaire {
        if (!rfid.matches("[0-9]{8}"))
            throw new IllegalArgumentException("Le RFID doit contenir 8 chiffres.");
    }
}
