package GameFiles;

import java.awt.Rectangle;
import java.util.ArrayList;

public class Sahne {
    String ad, arkaPlan;
    ArrayList<Bina> nesneler = new ArrayList<>();
    ArrayList<Rectangle> engeller = new ArrayList<>();

    public Sahne(String ad, String arkaPlan) {
        this.ad = ad;
        this.arkaPlan = arkaPlan;
    }
}
