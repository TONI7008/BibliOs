package biblios.metier;

import java.sql.SQLException;

/** Construit le catalogue et le transmet au contrôleur de la borne. */
public class Bibliotheque {
    private final Borne borne;

    public Bibliotheque(Depot depot) throws SQLException {
        Catalogue catalogue = new Catalogue(depot.charger());
        borne = new Borne(catalogue, depot);
    }

    public Borne borne() { return borne; }
}
