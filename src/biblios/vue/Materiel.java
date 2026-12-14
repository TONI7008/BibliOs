package biblios.vue;

import javafx.scene.canvas.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;

/** Façade de la borne et tablette en perspective, d'après la page 2. */
final class Materiel {
    private final Canvas fond = new Canvas(820, 880);
    private final GraphicsContext g = fond.getGraphicsContext2D();

    Canvas fond() { return fond; }

    private void plaque(double x,double y,double w,double h,double r,String couleur) {
        g.setFill(Color.web(couleur));
        g.fillRoundRect(x,y,w,h,r,r);
    }

    private void degrade(String haut, String bas) {
        g.setFill(new LinearGradient(0,0,0,1,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.web(haut)),new Stop(1,Color.web(bas))));
    }

    void dessiner(boolean lecture, boolean recu) {
        g.clearRect(0,0,820,880);
        // Pied et colonne du terminal
        plaque(72,686,457,181,14,"#1b2838");
        plaque(89,713,426,154,4,"#344457");
        plaque(573,85,230,785,24,"#92a0b2");
        degrade("#ffffff","#d8e1e9");
        g.fillRoundRect(571,80,225,783,20,20);
        plaque(571,590,225,3,0,"#98a6b7");
        plaque(571,594,225,2,0,"#edf2f7");
        plaque(589,119,189,444,22,"#a1adba");
        plaque(592,122,183,439,18,"#172535");
        plaque(604,136,159,48,10,"#304859");
        // Fente de sortie du reçu
        plaque(598,645,170,17,9,"#8292a5");
        plaque(602,647,162,10,7,"#152537");
        if (recu) {
            plaque(622,652,127,95,2,"#a8b6c4");
            plaque(619,652,127,92,2,"#ffffff");
            for (int i=0;i<6;i++) plaque(634,664+11*i,i%3==0?60:96,4,0,"#adbfce");
        }
        // Écran vertical et diode
        plaque(27,10,554,704,30,"#0b1520");
        plaque(30,13,548,697,28,"#243244");
        plaque(35,18,538,687,23,"#101924");
        plaque(295,22,19,5,5,"#5b7189");
        plaque(39,707,528,40,5,"#48596b");
        String voyant = lecture ? "#56f7b0" : "#7dbbda";
        for(int i=0;i<22;i++) plaque(56+i*23,717,12,6,6,voyant);
        // Tablette RFID en contrebas de l'écran
        double[] x = {43,565,586,8};
        g.setFill(Color.web("#485769"));
        g.fillPolygon(x,new double[]{746,746,843,843},4);
        degrade(lecture ? "#96e1c8" : "#abd6e8","#f7fafc");
        g.fillPolygon(x,new double[]{729,729,832,832},4);
        plaque(126,753,345,54,18,"#ffffffaa");
        for(int i=0;i<3;i++) {
            g.setStroke(Color.web("#334b65"));
            g.setLineWidth(2.6);
            g.strokeArc(141-i*6,776-i*6,14+i*12,14+i*12,-54,108,javafx.scene.shape.ArcType.OPEN);
        }
        g.setFont(Font.font(Style.POLICE,FontWeight.BOLD,16));
        g.setFill(Color.web("#243e58"));
        g.fillText(lecture ? "Déposez vos livres ici" : "Tablette de lecture RFID",190,786);
    }

    static Canvas logo() {
        Canvas c = new Canvas(34,32);
        GraphicsContext p = c.getGraphicsContext2D();
        p.setStroke(Color.WHITE);
        p.setLineWidth(2);
        p.strokePolyline(new double[]{2,9,17,25,32,32,25,17,9,2,2},
                         new double[]{5,5,9,5,5,24,24,28,24,24,5},11);
        p.strokeLine(17,9,17,28);
        return c;
    }

    static Canvas carte() {
        Canvas c = new Canvas(300,162);
        GraphicsContext p = c.getGraphicsContext2D();
        p.setFill(Color.web(Style.ENCRE));
        p.fillRoundRect(22,5,256,151,20,20);
        p.setFill(Color.web(Style.BLEU));
        p.fillRoundRect(22,5,256,62,20,20);
        p.fillRect(22,49,256,20);
        p.setFill(Color.WHITE);
        p.setFont(Font.font(Style.POLICE,FontWeight.BOLD,23));
        p.fillText("BibliOs",40,44);
        p.setFont(Font.font(Style.POLICE,FontWeight.NORMAL,15));
        p.fillText("UQO",225,43);
        p.fillRoundRect(40,83,220,52,6,6);
        p.setFill(Color.web(Style.ENCRE));
        for (int x=54;x<247;x+=5) p.fillRect(x,92,1+x%4,34);
        return c;
    }
}
