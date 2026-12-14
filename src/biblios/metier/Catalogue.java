package biblios.metier;

import java.util.*;

public class Catalogue {
    private final Map<String, Exemplaire> index = new LinkedHashMap<>();

    public Catalogue(List<Exemplaire> exemplaires) {
        for (Exemplaire e : exemplaires)
            if (index.putIfAbsent(e.rfid(), e) != null)
                throw new IllegalArgumentException("RFID en double dans le catalogue.");
    }

    public Exemplaire chercher(String code) {
        if (!code.matches("[0-9]{8}"))
            throw new IllegalArgumentException("Saisissez exactement 8 chiffres.");
        if (!index.containsKey(code))
            throw new IllegalArgumentException("Puce inconnue. Vérifiez le code RFID.");
        return index.get(code);
    }

    public List<Exemplaire> tous() { return List.copyOf(index.values()); }
}
