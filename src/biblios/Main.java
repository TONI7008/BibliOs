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
        if (Files.isDirectory(jar)) {
            // Dans Eclipse, JavaFX est déjà sur le chemin de classes.
            ApplicationBorne.main(args);
            return;
        }
        String cible = plateforme(System.getProperty("os.name"), System.getProperty("os.arch"));
        Path modules = jar.resolveSibling("lib").resolve(cible);
        if (!Files.isDirectory(modules))
            throw new IllegalStateException("Décompressez aussi le dossier lib à côté de BibliOs.jar.");
        if (args.length == 1 && args[0].equals("--eclipse")) {
            Path fichier = jar.resolveSibling(".classpath");
            String xml = Files.readString(fichier);
            Files.writeString(fichier, xml.replaceAll("lib/(linux|win|mac|mac-aarch64)/javafx-", "lib/"+cible+"/javafx-"));
            System.out.println("Eclipse : JavaFX " + cible);
            return;
        }
        String java = Path.of(System.getProperty("java.home"), "bin",
                cible.equals("win") ? "java.exe" : "java").toString();
        Process app = new ProcessBuilder(java, "-Duser.home=" + System.getProperty("user.home"),
                "--module-path", modules.toString(), "--add-modules", "javafx.controls",
                "-cp", jar.toString(), "biblios.ApplicationBorne").inheritIO().start();
        System.exit(app.waitFor());
    }
}
