package org.example;

import org.example.jatek.jatek;
import org.example.kezeles.jatekkezeles;
import org.example.model.helyzet;
import org.example.model.irany;
import org.example.model.jarmu;
import org.example.model.jarmutulajdonos;
import org.example.model.jatekos;
import org.example.model.kijarat;
import org.example.model.tabla;

public class Main {

    public static void main(String[] args) {

        // Jatektabla letrehozasa
        tabla tabla = new tabla(6, 12);

        // Kijaratok beallitasa
        tabla.beallitkijarat(new kijarat(
                new helyzet(2, 11),
                irany.VIZSZINTES,
                1,
                jarmutulajdonos.HUMAN));

        tabla.beallitkijarat(new kijarat(
                new helyzet(4, 0),
                irany.VIZSZINTES,
                -1,
                jarmutulajdonos.GEPI));

        // Emberi celjarmu
        tabla.hozzaadjarmu(new jarmu(
                "A", 2, new helyzet(2, 1),
                irany.VIZSZINTES, jarmutulajdonos.HUMAN, true));

        // Gepi celjarmu
        tabla.hozzaadjarmu(new jarmu(
                "B", 2, new helyzet(4, 9),
                irany.VIZSZINTES, jarmutulajdonos.GEPI, true));

        // Az emberi celjarmu utjat akadalyozo jarmuvek
        tabla.hozzaadjarmu(new jarmu(
                "C", 2, new helyzet(1, 4),
                irany.FUGGOLEGES, jarmutulajdonos.SEMLEGES, false));

        tabla.hozzaadjarmu(new jarmu(
                "D", 2, new helyzet(1, 7),
                irany.FUGGOLEGES, jarmutulajdonos.SEMLEGES, false));

        // A gepi celjarmu utjat akadalyozo jarmuvek
        tabla.hozzaadjarmu(new jarmu(
                "E", 2, new helyzet(3, 2),
                irany.FUGGOLEGES, jarmutulajdonos.GEPI, false));

        tabla.hozzaadjarmu(new jarmu(
                "F", 2, new helyzet(3, 5),
                irany.FUGGOLEGES, jarmutulajdonos.SEMLEGES, false));

        tabla.hozzaadjarmu(new jarmu(
                "G", 2, new helyzet(3, 7),
                irany.FUGGOLEGES, jarmutulajdonos.GEPI, false));

        // Jatekosok letrehozasa
        jatekos ember = new jatekos("Jatekos", false);
        jatekos gep = new jatekos("Gep", true);

        // Jatekkezeles letrehozasa
        jatekkezeles kezeles = new jatekkezeles(tabla, ember, gep);

        // Jatek inditasa
        jatek ujJatek = new jatek(kezeles);
        ujJatek.start();
    }
}