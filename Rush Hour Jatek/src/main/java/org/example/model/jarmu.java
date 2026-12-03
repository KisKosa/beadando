package org.example.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A tablan elhelyezett jarmu. Valtozhatatlan: mozgatas eseten
 * {@link #athelyezve(helyzet)} uj peldanyt ad vissza.
 */
public record jarmu(
        String azonosito,
        int hossz,
        helyzet pozicio,
        irany iranya,
        jarmutulajdonos tulajdonos,
        boolean celjarmu) {

    private static final int MIN_HOSSZ = 2;
    private static final int MAX_HOSSZ = 3;

    public jarmu {
        if (azonosito == null || azonosito.isBlank()) {
            throw new IllegalArgumentException("Az azonosito nem lehet ures!");
        }
        if (hossz < MIN_HOSSZ || hossz > MAX_HOSSZ) {
            throw new IllegalArgumentException("A jarmu hossza csak 2 vagy 3 lehet!");
        }
        if (pozicio == null) {
            throw new IllegalArgumentException("A pozicio nem lehet null!");
        }
        if (iranya == null) {
            throw new IllegalArgumentException("Az irany nem lehet null!");
        }
        if (tulajdonos == null) {
            throw new IllegalArgumentException("A tulajdonos nem lehet null!");
        }
    }

    /** Ugyanez a jarmu, de masik helyen. */
    public jarmu athelyezve(helyzet ujPozicio) {
        return new jarmu(azonosito, hossz, ujPozicio, iranya, tulajdonos, celjarmu);
    }

    /** A jarmu altal foglalt osszes mezo. */
    public List<helyzet> foglaltMezok() {
        List<helyzet> mezok = new ArrayList<>();
        for (int i = 0; i < hossz; i++) {
            mezok.add(iranya == irany.VIZSZINTES
                    ? pozicio.eltolva(0, i)
                    : pozicio.eltolva(i, 0));
        }
        return mezok;
    }

    /** A jarmu utolso mezojenek sora. */
    public int utolsoSor() {
        return iranya == irany.FUGGOLEGES
                ? pozicio.sor() + hossz - 1
                : pozicio.sor();
    }

    /** A jarmu utolso mezojenek oszlopa. */
    public int utolsoOszlop() {
        return iranya == irany.VIZSZINTES
                ? pozicio.oszlop() + hossz - 1
                : pozicio.oszlop();
    }
}