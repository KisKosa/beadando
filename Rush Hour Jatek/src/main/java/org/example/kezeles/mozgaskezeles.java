package org.example.kezeles;

import org.example.model.helyzet;
import org.example.model.irany;
import org.example.model.jarmu;
import org.example.model.jarmutulajdonos;
import org.example.model.kijarat;
import org.example.model.tabla;

import java.util.ArrayList;
import java.util.List;

/**
 * A jarmuvek mozgatasanak szabalyai: lepes vegrehajtasa, ervenyesseg,
 * kilepes a kijaraton es a lehetseges lepesek felsorolasa.
 */
public class mozgaskezeles {

    /** Legfeljebb ennyi mezot vizsgalunk egy iranyban a lehetseges lepeseknel. */
    private static final int MAX_LEPES = 20;

    // ---------------------------------------------------------------
    // Nyilvanos muveletek
    // ---------------------------------------------------------------

    public void mozgat(tabla t, String azonosito, int lepesszam) {
        if (t == null || azonosito == null || azonosito.isBlank()) {
            throw new IllegalArgumentException("Ervenytelen bemenet!");
        }
        if (lepesszam == 0) {
            throw new IllegalArgumentException("A lepes nem lehet nulla!");
        }

        jarmu mozgatott = t.keresjarmu(azonosito)
                .orElseThrow(() -> new IllegalArgumentException("Nem talalhato ilyen jarmu!"));

        if (kilephet(t, mozgatott, lepesszam)) {
            if (!szabadazut(t, mozgatott, lepesszam)) {
                throw new IllegalArgumentException("Az ut foglalt!");
            }
            t.eltavolitjarmu(mozgatott);
            return;
        }

        if (!ervenyeslepes(t, mozgatott, lepesszam)) {
            throw new IllegalArgumentException("Ervenytelen lepes!");
        }

        t.athelyezjarmu(mozgatott, ujPozicio(mozgatott, lepesszam));
    }

    public List<Integer> lehetsegeslepesek(tabla t, jarmu j) {
        List<Integer> lepesek = new ArrayList<>();
        if (t == null || j == null) {
            return lepesek;
        }

        for (int lepes = 1; lepes < MAX_LEPES; lepes++) {
            if (lephet(t, j, lepes)) {
                lepesek.add(lepes);
            }
            if (lephet(t, j, -lepes)) {
                lepesek.add(-lepes);
            }
        }
        return lepesek;
    }

    public boolean ervenyeslepes(tabla t, jarmu j, int lepesszam) {
        if (t == null || j == null || lepesszam == 0) {
            return false;
        }
        if (!t.getjarmuvek().contains(j)) {
            return false;
        }

        boolean vizszintes = vizszintes(j);
        int ujSor = j.pozicio().sor() + (vizszintes ? 0 : lepesszam);
        int ujOszlop = j.pozicio().oszlop() + (vizszintes ? lepesszam : 0);

        return tablanBelul(t, j, ujSor, ujOszlop) && szabadazut(t, j, lepesszam);
    }

    /** Igaz, ha a lepessel a jarmu kilep a tablarol a kijaraton. */
    public boolean kilepesilepes(tabla t, jarmu j, int lepesszam) {
        return t != null && j != null
                && kilephet(t, j, lepesszam)
                && szabadazut(t, j, lepesszam);
    }

    // ---------------------------------------------------------------
    // Segedmetodusok
    // ---------------------------------------------------------------

    /** A lepes vagy sima lepes, vagy kilepes a kijaraton. */
    private boolean lephet(tabla t, jarmu j, int lepesszam) {
        return ervenyeslepes(t, j, lepesszam)
                || (kilephet(t, j, lepesszam) && szabadazut(t, j, lepesszam));
    }

    private static boolean vizszintes(jarmu j) {
        return j.iranya() == irany.VIZSZINTES;
    }

    private static helyzet ujPozicio(jarmu j, int lepesszam) {
        return vizszintes(j)
                ? j.pozicio().eltolva(0, lepesszam)
                : j.pozicio().eltolva(lepesszam, 0);
    }

    /** Az adott kezdopozicioval a jarmu teljes egeszeben a tablan lenne-e. */
    private static boolean tablanBelul(tabla t, jarmu j, int sor, int oszlop) {
        if (sor < 0 || oszlop < 0) {
            return false;
        }
        if (vizszintes(j)) {
            return sor < t.getsorok() && oszlop + j.hossz() <= t.getoszlopok();
        }
        return oszlop < t.getoszlopok() && sor + j.hossz() <= t.getsorok();
    }

    private boolean kilephet(tabla t, jarmu j, int lepesszam) {
        if (!j.celjarmu() || lepesszam == 0) {
            return false;
        }
        if (j.tulajdonos() == jarmutulajdonos.SEMLEGES) {
            return false;
        }

        kijarat k = (j.tulajdonos() == jarmutulajdonos.HUMAN)
                ? t.gethumankijarat()
                : t.getgepikijarat();

        if (k == null
                || k.tulajdonos() != j.tulajdonos()
                || k.iranya() != j.iranya()) {
            return false;
        }
        if (Integer.signum(lepesszam) != k.kilepesirany()) {
            return false;
        }

        // A mozgas "tengelye": vizszintesnel az oszlop, fuggolegesnel a sor.
        boolean vizszintes = vizszintes(j);
        int keresztJarmu = vizszintes ? j.pozicio().sor() : j.pozicio().oszlop();
        int keresztKijarat = vizszintes ? k.pozicio().sor() : k.pozicio().oszlop();
        if (keresztJarmu != keresztKijarat) {
            return false;
        }

        int tengelyKijarat = vizszintes ? k.pozicio().oszlop() : k.pozicio().sor();
        int meret = vizszintes ? t.getoszlopok() : t.getsorok();
        int ujTengely = (vizszintes ? j.pozicio().oszlop() : j.pozicio().sor()) + lepesszam;

        if (lepesszam > 0) {
            return tengelyKijarat == meret - 1 && ujTengely >= meret;
        }
        return tengelyKijarat == 0 && ujTengely + j.hossz() <= 0;
    }

    /** Szabad-e az ut: a tablan belul eso vizsgalt mezokon nincs masik jarmu. */
    private boolean szabadazut(tabla t, jarmu mozgatott, int lepesszam) {
        boolean vizszintes = vizszintes(mozgatott);
        int tavolsag = Math.abs(lepesszam);

        for (int lepes = 1; lepes <= tavolsag; lepes++) {
            int eltolas = lepesszam > 0
                    ? mozgatott.hossz() - 1 + lepes
                    : -lepes;

            int sor = mozgatott.pozicio().sor() + (vizszintes ? 0 : eltolas);
            int oszlop = mozgatott.pozicio().oszlop() + (vizszintes ? eltolas : 0);

            if (sor < 0 || oszlop < 0
                    || sor >= t.getsorok() || oszlop >= t.getoszlopok()) {
                continue;
            }

            helyzet vizsgalt = new helyzet(sor, oszlop);
            for (jarmu masik : t.getjarmuvek()) {
                if (!masik.equals(mozgatott) && masik.foglaltMezok().contains(vizsgalt)) {
                    return false;
                }
            }
        }
        return true;
    }
}