package biblios;

import java.nio.file.*;


/** Le JAR unique sélectionne les modules natifs correspondant au JDK utilisé. */
public class Main {
    public static String plateforme(String os, String arch) {
        boolean intel = arch.equals("amd64") || arch.equals("x86_64");
        if (os.startsWith("Mac") && arch.equals("aarch64")) return "mac-aarch64";
        if (os.startsWith("Mac") && intel) return "mac";
        if (os.startsWith("Windows") && intel) return "win";
        if (os.startsWith("Linux") && intel) return "linux";
        throw new IllegalArgumentException("Plateforme non fournie : " + os + " " + arch);
    }

    public static void main(String[] args) throws Exception {
        Path jar = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        boolean eclipse = args.length == 1 && args[0].equals("--eclipse");
        if (Files.isDirectory(jar) && !eclipse) {
            // Dans Eclipse, les classes sont dans build/eclipse et JavaFX est déjà sur le chemin de classes.
            if (javafxAutrePlateforme(jar)) return;
            ApplicationBorne.main(args);
            return;
        }
        String cible = plateforme(System.getProperty("os.name"), System.getProperty("os.arch"));
        if (Files.isDirectory(jar)) {
            configurer(jar, cible);
            return;
        }
        Path modules = jar.resolveSibling("lib").resolve(cible);
        if (!Files.isDirectory(modules))
            throw new IllegalStateException("Décompressez aussi le dossier lib à côté de BibliOs.jar.");
        if (eclipse) {
            configurer(jar, cible);
            return;
        }
        String java = Path.of(System.getProperty("java.home"), "bin",
                cible.equals("win") ? "java.exe" : "java").toString();
        Process app = new ProcessBuilder(java, "-Duser.home=" + System.getProperty("user.home"),
                "--module-path", modules.toString(), "--add-modules", "javafx.controls",
                "-cp", jar.toString(), "biblios.ApplicationBorne").inheritIO().start();
        System.exit(app.waitFor());
    }

    /** Les bibliothèques natives de JavaFX ne se chargent pas si .classpath vise une autre plateforme. */
    static boolean javafxAutrePlateforme(Path classes) throws Exception {
        String cible;
        try { cible = plateforme(System.getProperty("os.name"), System.getProperty("os.arch")); }
        catch (IllegalArgumentException e) { return false; }
        String chemin = System.getProperty("java.class.path").replace('\\', '/');
        if (!chemin.contains("/javafx-graphics") || chemin.contains("lib/" + cible + "/javafx-graphics")) return false;
        configurer(classes, cible);
        System.err.println("Le projet visait les modules JavaFX d’une autre plateforme. Dans Eclipse, sélectionnez "
                + "le projet BibliOs, appuyez sur F5, puis relancez.");
        return true;
    }

    /** Pointe les modules JavaFX de .classpath vers la plateforme du JDK, depuis le JAR ou depuis build/eclipse. */
    static void configurer(Path depart, String cible) throws Exception {
        Path dossier = depart;
        while (dossier != null && !Files.exists(dossier.resolve(".classpath"))) dossier = dossier.getParent();
        if (dossier == null) throw new IllegalStateException("Fichier .classpath introuvable au-dessus de " + depart);
        Path fichier = dossier.resolve(".classpath");
        String xml = Files.readString(fichier);
        Files.writeString(fichier, xml.replaceAll("lib/(linux|win|mac|mac-aarch64)/javafx-", "lib/"+cible+"/javafx-"));
        System.out.println("Eclipse : JavaFX " + cible + " dans " + fichier);
    }
}
