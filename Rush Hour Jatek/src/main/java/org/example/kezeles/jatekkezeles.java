package org.example.kezeles;

import org.example.model.jarmutulajdonos;
import org.example.model.jatekos;
import org.example.model.tabla;

/**
 * A jatek menetet vezerli: ki kovetkezik, lepesek vegrehajtasa,
 * gyoztes megallapitasa.
 */
public class jatekkezeles {

    private final tabla tabla;
    private final jatekos ember;
    private final jatekos gep;

    private final mozgaskezeles mozgaskezeles = new mozgaskezeles();
    private final aikezeles aikezeles = new aikezeles();
    private final nyeresszeriakezeles nyeresszeriakezeles = new nyeresszeriakezeles();

    private boolean emberikorkovetkezik = true;
    private boolean jatekvege = false;
    private jarmutulajdonos gyoztes = jarmutulajdonos.SEMLEGES;

    public jatekkezeles(tabla tabla, jatekos ember, jatekos gep) {
        if (tabla == null || ember == null || gep == null) {
            throw new IllegalArgumentException("A jatek adatai nem lehetnek null ertekuek!");
        }
        this.tabla = tabla;
        this.ember = ember;
        this.gep = gep;
    }

    public void emberilepes(String azonosito, int lepesszam) {
        ellenorizJatekFut();
        if (!emberikorkovetkezik) {
            throw new IllegalStateException("Most a gep kovetkezik!");
        }

        tabla.keresjarmu(azonosito)
                .orElseThrow(() -> new IllegalArgumentException("Nem talalhato ilyen jarmu!"));

        mozgaskezeles.mozgat(tabla, azonosito, lepesszam);

        if (!nyert(jarmutulajdonos.HUMAN, ember)) {
            emberikorkovetkezik = false;
        }
    }

    public void gepilepes() {
        ellenorizJatekFut();
        if (emberikorkovetkezik) {
            throw new IllegalStateException("Most az emberi jatekos kovetkezik!");
        }

        aikezeles.vegrehajtlepest(tabla);

        if (!nyert(jarmutulajdonos.GEPI, gep)) {
            emberikorkovetkezik = true;
        }
    }

    private void ellenorizJatekFut() {
        if (jatekvege) {
            throw new IllegalStateException("A jatek mar veget ert!");
        }
    }

    /** Ha a fel nyert, lezarja a jatekot es noveli a jatekos gyozelmeit. */
    private boolean nyert(jarmutulajdonos fel, jatekos jatekos) {
        if (!nyeresszeriakezeles.ellenoriz(tabla, fel)) {
            return false;
        }
        jatekvege = true;
        gyoztes = fel;
        jatekos.novelgyozelmek();
        return true;
    }

    public boolean isemberikorkovetkezik() {
        return emberikorkovetkezik;
    }

    public boolean isjatekvege() {
        return jatekvege;
    }

    public jarmutulajdonos getgyoztes() {
        return gyoztes;
    }

    public tabla gettabla() {
        return tabla;
    }

    public jatekos getember() {
        return ember;
    }

    public jatekos getgep() {
        return gep;
    }
}