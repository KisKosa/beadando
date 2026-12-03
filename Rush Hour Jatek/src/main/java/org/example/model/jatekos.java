package org.example.model;

/**
 * Egy jatekos: nev, tipus (ember vagy gep) es gyozelmek szama.
 */
public class jatekos {

    private final String nev;
    private final boolean gepi;
    private int gyozelmek = 0;

    public jatekos(String nev, boolean gepi) {
        this.nev = ervenyesNev(nev);
        this.gepi = gepi;
    }

    private static String ervenyesNev(String nev) {
        if (nev == null || nev.isBlank()) {
            throw new IllegalArgumentException("A jatekos neve nem lehet ures!");
        }
        return nev;
    }

    public String getnev() {
        return nev;
    }

    public boolean isgepi() {
        return gepi;
    }

    public int getgyozelmek() {
        return gyozelmek;
    }

    public void novelgyozelmek() {
        gyozelmek += 1;
    }
}