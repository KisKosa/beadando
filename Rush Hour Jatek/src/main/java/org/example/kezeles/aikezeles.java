package org.example.kezeles;

import org.example.model.irany;
import org.example.model.jarmu;
import org.example.model.jarmutulajdonos;
import org.example.model.kijarat;
import org.example.model.tabla;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * A gep lepeseit donti el. Minden lehetseges lepest (az emberi jatekos
 * jarmuveit nem mozgatja) pontoz azzal, hogy mennyire viszi kozelebb a gepi
 * celjarmut a kijarathoz; a kilepes a legjobb lepes, az egyenlo lepesek kozul
 * veletlenszeruen valaszt.
 */
public class aikezeles {

    private static final int KILEPES_PONT = -1;
    private static final int AKADALY_SULY = 10;

    private final mozgaskezeles mozgaskezeles = new mozgaskezeles();
    private final Random veletlen = new Random();

    /** Egy lehetseges lepes a pontszamaval (kisebb = jobb). */
    private record javaslat(jarmu jarmu, int lepes, int pont) {
    }

    public void vegrehajtlepest(tabla t) {
        if (t == null) {
            throw new IllegalArgumentException("A tabla nem lehet null!");
        }

        List<javaslat> legjobbak = new ArrayList<>();
        int legjobbPont = Integer.MAX_VALUE;

        for (jarmu j : t.getjarmuvek()) {
            if (j.tulajdonos() == jarmutulajdonos.HUMAN) {
                continue;
            }
            for (int lepes : mozgaskezeles.lehetsegeslepesek(t, j)) {
                int pont = pontoz(t, j, lepes);

                if (pont < legjobbPont) {
                    legjobbPont = pont;
                    legjobbak.clear();
                }
                if (pont == legjobbPont) {
                    legjobbak.add(new javaslat(j, lepes, pont));
                }
            }
        }

        if (legjobbak.isEmpty()) {
            throw new IllegalStateException("A gepi jatekos nem talal ervenyes lepest!");
        }

        javaslat valasztott = legjobbak.get(veletlen.nextInt(legjobbak.size()));
        mozgaskezeles.mozgat(t, valasztott.jarmu().azonosito(), valasztott.lepes());
    }

    // ---------------------------------------------------------------
    // Pontozas
    // ---------------------------------------------------------------

    /** A tabla pontszama a lepes utan: kisebb = a gepi celjarmu kozelebb van a kijarathoz. */
    private int pontoz(tabla t, jarmu mozgatott, int lepes) {
        if (mozgatott.celjarmu()
                && mozgatott.tulajdonos() == jarmutulajdonos.GEPI
                && mozgaskezeles.kilepesilepes(t, mozgatott, lepes)) {
            return KILEPES_PONT;
        }

        List<jarmu> allapot = new ArrayList<>(t.getjarmuvek());
        allapot.replaceAll(j -> j.equals(mozgatott)
                ? j.athelyezve(mozgatott.iranya() == irany.VIZSZINTES
                ? j.pozicio().eltolva(0, lepes)
                : j.pozicio().eltolva(lepes, 0))
                : j);

        return allapotPont(t, allapot);
    }

    private int allapotPont(tabla t, List<jarmu> allapot) {
        kijarat k = t.getgepikijarat();
        if (k == null) {
            return 0;
        }

        int ossz = 0;
        for (jarmu cel : allapot) {
            if (cel.celjarmu()
                    && cel.tulajdonos() == jarmutulajdonos.GEPI
                    && cel.iranya() == k.iranya()) {
                ossz += utPont(t, allapot, cel, k);
            }
        }
        return ossz;
    }

    /** Az ut pontja: az akadalyok szama (sulyozva) + a megteendo mezok szama. */
    private int utPont(tabla t, List<jarmu> allapot, jarmu cel, kijarat k) {
        boolean vizszintes = cel.iranya() == irany.VIZSZINTES;
        int meret = vizszintes ? t.getoszlopok() : t.getsorok();
        int kezdo = vizszintes ? cel.pozicio().oszlop() : cel.pozicio().sor();
        int veg = vizszintes ? cel.utolsoOszlop() : cel.utolsoSor();

        int elso = k.kilepesirany() > 0 ? veg + 1 : 0;
        int utolso = k.kilepesirany() > 0 ? meret - 1 : kezdo - 1;

        Set<String> akadalyok = new HashSet<>();
        for (jarmu masik : allapot) {
            if (masik.equals(cel)) {
                continue;
            }
            for (var mezo : masik.foglaltMezok()) {
                boolean azonosSav = vizszintes
                        ? mezo.sor() == cel.pozicio().sor()
                        : mezo.oszlop() == cel.pozicio().oszlop();
                int tengely = vizszintes ? mezo.oszlop() : mezo.sor();

                if (azonosSav && tengely >= elso && tengely <= utolso) {
                    akadalyok.add(masik.azonosito());
                }
            }
        }

        int tavolsag = Math.max(0, utolso - elso + 1);
        return akadalyok.size() * AKADALY_SULY + tavolsag;
    }
}