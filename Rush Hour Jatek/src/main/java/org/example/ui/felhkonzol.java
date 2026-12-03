package org.example.ui;

import org.example.model.helyzet;
import org.example.model.jarmu;
import org.example.model.tabla;

import java.util.Arrays;
import java.util.Scanner;

/**
 * A felhasznaloi konzol: a tabla kirajzolasa es a bemenet bekerese.
 */
public class felhkonzol {

    private static final char URES_MEZO = '.';

    /** Ha a felhasznalo nem ad meg azonositot, ezt a jarmut mozgatjuk. */
    private static final String ALAPERTELMEZETT_JARMU = "A";

    private final Scanner scanner = new Scanner(System.in);

    // ---------------------------------------------------------------
    // Kimenet
    // ---------------------------------------------------------------

    public void uzenet(String szoveg) {
        System.out.println(szoveg);
    }

    public void megjelenit(tabla t) {
        if (t == null) {
            throw new IllegalArgumentException("A tabla nem lehet null!");
        }

        char[][] mezok = racs(t);
        StringBuilder ki = new StringBuilder();

        ki.append(System.lineSeparator())
                .append("===== RUSH HOUR =====")
                .append(System.lineSeparator());

        for (int sor = 0; sor < mezok.length; sor++) {
            ki.append(sor).append(" | ");
            for (char mezo : mezok[sor]) {
                ki.append(mezo).append(' ');
            }
            ki.append(System.lineSeparator());
        }

        ki.append("    ").append("--".repeat(t.getoszlopok()))
                .append(System.lineSeparator());

        ki.append("    ");
        for (int oszlop = 0; oszlop < t.getoszlopok(); oszlop++) {
            ki.append(oszlop).append(' ');
        }

        System.out.println(ki);
    }

    /** A tablat karakterracsca alakitja: minden jarmu az azonositoja elso betujevel jelenik meg. */
    private static char[][] racs(tabla t) {
        char[][] mezok = new char[t.getsorok()][t.getoszlopok()];
        for (char[] sor : mezok) {
            Arrays.fill(sor, URES_MEZO);
        }

        for (jarmu j : t.getjarmuvek()) {
            char jel = j.azonosito().charAt(0);
            for (helyzet mezo : j.foglaltMezok()) {
                mezok[mezo.sor()][mezo.oszlop()] = jel;
            }
        }
        return mezok;
    }

    // ---------------------------------------------------------------
    // Bemenet
    // ---------------------------------------------------------------

    public String kerazonosito() {
        System.out.print("Add meg a jarmu azonositóját (Enter = "
                + ALAPERTELMEZETT_JARMU + "): ");

        String azonosito = scanner.nextLine().trim();
        return azonosito.isBlank() ? ALAPERTELMEZETT_JARMU : azonosito;
    }

    public int kerlepesszam() {
        System.out.print("Hany mezot szeretnel lepni? ");

        int lepesszam = egeszSzam(scanner.nextLine().trim());
        if (lepesszam == 0) {
            throw new IllegalArgumentException("A lepes nem lehet nulla!");
        }
        return lepesszam;
    }

    private static int egeszSzam(String bemenet) {
        try {
            return Integer.parseInt(bemenet);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kerlek, egy ervenyes egesz szamot adj meg!");
        }
    }
}