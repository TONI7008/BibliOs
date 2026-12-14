package biblios.vue;

import biblios.metier.*;
import java.io.*;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.print.PrinterJob;
import javafx.scene.control.TextArea;
import javafx.scene.text.*;
import javafx.stage.*;

final class Recu {
    static String format(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    static String texte(Pret p) {
        StringBuilder s = new StringBuilder("BibliOs · Bibliothèque UQO\n");
        s.append(p.usager().compte()).append("  ·  ").append(format(p.date())).append("\n\n");
        for (Exemplaire e : p.exemplaires()) {
            s.append(e.livre().titre()).append("  ·  ").append(e.rfid())
             .append("\nRetour le ").append(format(p.retour())).append("\n\n");
        }
        return s.toString();
    }

    static TextArea apercu(Pret p) {
        TextArea vue = new TextArea(texte(p));
        vue.setEditable(false);
        vue.setWrapText(true);
        vue.setPrefHeight(184);
        vue.setStyle(Style.BASE);
        return vue;
    }

    static boolean enregistrer(Window parent, Pret p) throws IOException {
        FileChooser choix = new FileChooser();
        choix.setInitialFileName("BibliOs-"+p.date()+".txt");
        File fichier = choix.showSaveDialog(parent);
        if (fichier == null) return false;
        Files.writeString(fichier.toPath(),texte(p));
        return true;
    }

    static boolean imprimer(Window parent, Pret p) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job==null || !job.showPrintDialog(parent)) return false;
        Text feuille = new Text(texte(p));
        feuille.setFont(Font.font(12));
        feuille.setWrappingWidth(job.getJobSettings().getPageLayout().getPrintableWidth());
        if (!job.printPage(feuille)) { job.cancelJob(); return false; }
        return job.endJob();
    }
}
