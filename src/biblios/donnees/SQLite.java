package biblios.donnees;

import biblios.metier.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class SQLite implements Depot, AutoCloseable {
    private final Connection db;

    public SQLite(String fichier) throws SQLException, IOException {
        db = DriverManager.getConnection("jdbc:sqlite:" + fichier);
        try (Statement s = db.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("CREATE TABLE IF NOT EXISTS usager(compte TEXT PRIMARY KEY, nom TEXT, nip TEXT UNIQUE CHECK(length(nip)=5))");
            s.execute("CREATE TABLE IF NOT EXISTS livre(id INTEGER PRIMARY KEY, titre TEXT, auteur TEXT, edition TEXT, annee INTEGER, pages INTEGER, UNIQUE(titre,auteur,edition,annee))");
            s.execute("CREATE TABLE IF NOT EXISTS exemplaire(rfid TEXT PRIMARY KEY CHECK(length(rfid)=8), livre INTEGER REFERENCES livre(id))");
            s.execute("CREATE TABLE IF NOT EXISTS emprunt(rfid TEXT PRIMARY KEY REFERENCES exemplaire(rfid), compte TEXT REFERENCES usager(compte), jour TEXT)");
            try (ResultSet r = s.executeQuery("SELECT count(*) FROM exemplaire")) {
                if (r.getInt(1) > 0) return;
            }
            initialiser();
        }
    }

    // Les deux prêts de démonstration ne sont insérés qu'à la création.
    private void initialiser() throws SQLException, IOException {
        db.setAutoCommit(false);
        try (var flux = getClass().getResourceAsStream("/catalogue.tsv");
             var lignes = new BufferedReader(new InputStreamReader(flux, StandardCharsets.UTF_8));
             var s = db.createStatement();
             var livre = db.prepareStatement("INSERT OR IGNORE INTO livre(titre,auteur,edition,annee,pages) VALUES(?,?,?,?,?)");
             var copie = db.prepareStatement("INSERT INTO exemplaire SELECT ?,id FROM livre WHERE titre=? AND auteur=? AND edition=? AND annee=?");
             var ancien = db.prepareStatement("INSERT INTO emprunt VALUES(?,'oscar456',date('now','localtime'))")) {
            s.execute("INSERT INTO usager VALUES('sara123','Sara','12345'),('oscar456','Oscar','54321')");
            for (String ligne : lignes.lines().toList()) {
                String[] c = ligne.split("\t");
                for (int i = 1; i <= 5; i++) {
                    livre.setString(i, c[i]);
                    copie.setString(i, c[i-1]);
                }
                livre.executeUpdate();
                copie.executeUpdate();
                if (c[6].equals("borrowed")) {
                    ancien.setString(1, c[0]);
                    ancien.executeUpdate();
                }
            }
            db.commit();
        } catch (Exception e) {
            db.rollback();
            throw e;
        } finally { db.setAutoCommit(true); }
    }

    public List<Exemplaire> charger() throws SQLException {
        List<Exemplaire> liste = new ArrayList<>();
        Map<Integer,Livre> livres = new HashMap<>();
        try (var s = db.createStatement();
             var r = s.executeQuery("SELECT * FROM exemplaire e JOIN livre l ON e.livre=l.id ORDER BY e.rowid")) {
            while (r.next()) {
                int id = r.getInt("id");
                if (!livres.containsKey(id))
                    livres.put(id, new Livre(r.getString("titre"), r.getString("auteur"),
                        r.getString("edition"), r.getInt("annee"), r.getInt("pages")));
                liste.add(new Exemplaire(r.getString("rfid"), livres.get(id)));
            }
        }
        return liste;
    }

    public Usager identifier(String compte, String nip) throws SQLException {
        try (var q = db.prepareStatement("SELECT nom FROM usager WHERE compte=? AND nip=?")) {
            q.setString(1, compte);
            q.setString(2, nip);
            try (var r = q.executeQuery()) {
                return r.next() ? new Usager(compte, r.getString(1)) : null;
            }
        }
    }

    public Set<String> indisponibles() throws SQLException {
        Set<String> codes = new HashSet<>();
        try (var s = db.createStatement(); var r = s.executeQuery("SELECT rfid FROM emprunt")) {
            while (r.next()) codes.add(r.getString(1));
        }
        return codes;
    }

    // La clé primaire RFID protège aussi contre deux validations concurrentes.
    public void enregistrer(Pret pret, LocalDate jour) throws SQLException {
        db.setAutoCommit(false);
        try (var q = db.prepareStatement("INSERT INTO emprunt VALUES(?,?,?)")) {
            for (Exemplaire e : pret.exemplaires()) {
                q.setString(1, e.rfid());
                q.setString(2, pret.usager().compte());
                q.setString(3, jour.toString());
                q.executeUpdate();
            }
            db.commit();
        } catch (SQLException e) {
            db.rollback();
            throw e;
        } finally { db.setAutoCommit(true); }
    }

    public void close() throws SQLException { db.close(); }
}
