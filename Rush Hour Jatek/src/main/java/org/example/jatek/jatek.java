package org.example.jatek;

import org.example.kezeles.jatekkezeles;
import org.example.model.jarmutulajdonos;
import org.example.ui.felhkonzol;

/**
 * A konzolos jatek fo ciklusa: kirajzol, majd az emberi vagy a gepi kor kovetkezik.
 */
public class jatek {

    private final jatekkezeles jatekkezeles;
    private final felhkonzol konzol = new felhkonzol();

    public jatek(jatekkezeles jatekkezeles) {
        if (jatekkezeles == null) {
            throw new IllegalArgumentException("A jatekkezeles nem lehet null!");
        }
        this.jatekkezeles = jatekkezeles;
    }

    public void start() {
        konzol.uzenet("Udvozol a Rush Hour jatek!");

        while (!jatekkezeles.isjatekvege()) {
            konzol.megjelenit(jatekkezeles.gettabla());

            if (jatekkezeles.isemberikorkovetkezik()) {
                emberikorkezelese();
            } else {
                gepikorkezelese();
            }
        }

        konzol.megjelenit(jatekkezeles.gettabla());
        eredmenykiirasa();
    }

    private void emberikorkezelese() {
        try {
            konzol.uzenet("Te kovetkezel!");

            String azonosito = konzol.kerazonosito();
            int lepesszam = konzol.kerlepesszam();

            jatekkezeles.emberilepes(azonosito, lepesszam);

        } catch (IllegalArgumentException | IllegalStateException e) {
            konzol.uzenet("Hibas lepes: " + e.getMessage());
        }
    }

    private void gepikorkezelese() {
        konzol.uzenet("A gep kovetkezik...");

        try {
            jatekkezeles.gepilepes();

        } catch (IllegalStateException e) {
            konzol.uzenet("A gep nem tud lepni: " + e.getMessage());
            throw e;
        }
    }

    private void eredmenykiirasa() {
        jarmutulajdonos gyoztes = jatekkezeles.getgyoztes();

        if (gyoztes == jarmutulajdonos.HUMAN) {
            konzol.uzenet("Gratulalok! Nyertel!");
        } else if (gyoztes == jarmutulajdonos.GEPI) {
            konzol.uzenet("A gep nyert!");
        } else {
            konzol.uzenet("A jatek veget ert.");
        }
    }
}