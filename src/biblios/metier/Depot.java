package biblios.metier;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

/** Contrat de stockage de la borne. */
public interface Depot {
    List<Exemplaire> charger() throws SQLException;
    Usager identifier(String compte, String nip) throws SQLException;
    Set<String> indisponibles() throws SQLException;
    void enregistrer(Pret pret, LocalDate jour) throws SQLException;
}
