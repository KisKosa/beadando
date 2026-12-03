package org.example.model;

/**
 * Egy mezo helye a tablan (sor, oszlop). Ervenyes hely nem lehet negativ.
 */
public record helyzet(int sor, int oszlop) {

    public helyzet {
        if (sor < 0 || oszlop < 0) {
            throw new IllegalArgumentException("A pozicio nem lehet negativ!");
        }
    }

    /** Uj helyzetet ad vissza, a megadott sor- es oszlopeltolassal. */
    public helyzet eltolva(int sorEltolas, int oszlopEltolas) {
        return new helyzet(sor + sorEltolas, oszlop + oszlopEltolas);
    }
}