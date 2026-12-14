import biblios.donnees.SQLite;
import biblios.metier.*;
import java.time.LocalDate;
import java.sql.SQLException;
import java.nio.file.*;

public class TestBorne {
    interface Action { void faire() throws Exception; }

    static void refus(Action action) throws Exception {
        try { action.faire(); }
        catch (IllegalArgumentException | IllegalStateException attendu) { return; }
        throw new AssertionError("Refus attendu");
    }

    public static void main(String[] args) throws Exception {
        boolean verifie = false;
        assert verifie = true;
        if (!verifie) throw new IllegalStateException("Assertions désactivées : lancez les tests avec -ea "
                + "(dans Eclipse, configuration BibliOs - tests).");
        assert biblios.Main.plateforme("Windows 11", "amd64").equals("win");
        assert biblios.Main.plateforme("Mac OS X", "aarch64").equals("mac-aarch64");
        assert biblios.Main.plateforme("Mac OS X", "x86_64").equals("mac");
        assert biblios.Main.plateforme("Linux", "amd64").equals("linux");
        Path fichier = Files.createTempFile("biblios-test", ".db");
        try (SQLite db = new SQLite(fichier.toString())) {
            Borne b = new Bibliotheque(db).borne();
            assert b.catalogue().tous().size() == 11;
            assert b.indisponibles().size() == 2;
            refus(() -> b.saisirExemplaire("12345678"));
            refus(() -> b.identifier("sara123","1234"));
            refus(() -> b.identifier("sara123","54321"));
            b.identifier("sara123","12345");
            refus(b::finaliser);
            refus(() -> b.saisirExemplaire("123456"));
            refus(() -> b.saisirExemplaire("00000000"));
            refus(() -> b.saisirExemplaire("45678901"));
            b.saisirExemplaire("12345678");
            refus(() -> b.saisirExemplaire("12345678"));
            b.saisirExemplaire("01234567");
            assert b.courant().exemplaires().size() == 2;
            assert b.catalogue().chercher("01234567").livre() == b.catalogue().chercher("12345678").livre();
            b.retirer("01234567");
            assert b.courant().exemplaires().size() == 1;
            b.terminer();
            assert b.indisponibles().size() == 2;
            b.identifier("oscar456","54321");
            b.saisirExemplaire("01234567");
            b.saisirExemplaire("12345678");
            b.finaliser();
            assert b.courant().retour().equals(LocalDate.now().plusDays(14));
            refus(b::finaliser);
            refus(() -> b.retirer("12345678"));
        }
        try (SQLite db = new SQLite(fichier.toString())) {
            Borne b = new Bibliotheque(db).borne();
            assert b.indisponibles().size() == 4;
            b.identifier("sara123","12345");
            refus(() -> b.saisirExemplaire("01234567"));
            b.saisirExemplaire("78901234");
            b.saisirExemplaire("23456789");
            Borne autre = new Bibliotheque(db).borne();
            autre.identifier("oscar456","54321");
            autre.saisirExemplaire("23456789");
            autre.finaliser();
            try { b.finaliser(); throw new AssertionError(); }
            catch (SQLException conflit) { assert !b.indisponibles().contains("78901234"); }
        }
        Files.delete(fichier);
        System.out.println("Tests BibliOs réussis.");
    }
}
