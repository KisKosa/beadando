package org.example.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A jatektabla: meretet, a rajta levo jarmuveket es a kijaratokat tartalmazza.
 */
public class tabla {

    private final int sorok;
    private final int oszlopok;
    private final List<jarmu> jarmuvek = new ArrayList<>();

    private kijarat humankijarat;
    private kijarat gepikijarat;

    public tabla(int sorok, int oszlopok) {
        if (sorok <= 0 || oszlopok <= 0) {
            throw new IllegalArgumentException(
                    "A tabla merete nem lehet nulla vagy negativ!");
        }
        this.sorok = sorok;
        this.oszlopok = oszlopok;
    }

    public int getsorok() {
        return sorok;
    }

    public int getoszlopok() {
        return oszlopok;
    }

    public List<jarmu> getjarmuvek() {
        return Collections.unmodifiableList(jarmuvek);
    }

    // ---------------------------------------------------------------
    // Jarmuvek kezelese
    // ---------------------------------------------------------------

    public void hozzaadjarmu(jarmu uj) {
        if (uj == null) {
            throw new IllegalArgumentException("A jarmu nem lehet null!");
        }
        ellenorizElhelyezest(uj, null);
        jarmuvek.add(uj);
    }

    /** Azonosito alapjan megkeresi a tablan levo jarmut. */
    public Optional<jarmu> keresjarmu(String azonosito) {
        return jarmuvek.stream()
                .filter(j -> j.azonosito().equals(azonosito))
                .findFirst();
    }

    public void eltavolitjarmu(jarmu jarmu) {
        if (jarmu == null || !jarmuvek.remove(jarmu)) {
            throw new IllegalArgumentException("A jarmu nem talalhato a tablan!");
        }
    }

    /**
     * A tablan levo jarmut athelyezi az uj pozicioba, es visszaadja
     * az uj (athelyezett) peldanyt.
     */
    public jarmu athelyezjarmu(jarmu regi, helyzet ujPozicio) {
        int index = (regi == null) ? -1 : jarmuvek.indexOf(regi);
        if (index < 0) {
            throw new IllegalArgumentException("A jarmu nem talalhato a tablan!");
        }

        jarmu uj = regi.athelyezve(ujPozicio);
        ellenorizElhelyezest(uj, regi);
        jarmuvek.set(index, uj);
        return uj;
    }

    // ---------------------------------------------------------------
    // Segedmetodusok
    // ---------------------------------------------------------------

    /** Ellenorzi, hogy a jarmu a tablan belul van es nem fed masikat (a kihagyottat leszamitva). */
    private void ellenorizElhelyezest(jarmu j, jarmu kihagyott) {
        if (!palyaelhataronbelul(j)) {
            throw new IllegalArgumentException("A jarmu kivul esik a tablan!");
        }
        for (jarmu masik : jarmuvek) {
            if (!masik.equals(kihagyott) && utkozik(j, masik)) {
                throw new IllegalArgumentException("A jarmuvek nem fedhetik egymast!");
            }
        }
    }

    private boolean palyaelhataronbelul(jarmu j) {
        return j.utolsoSor() < sorok && j.utolsoOszlop() < oszlopok;
    }

    /** Ket jarmu utkozik, ha van kozos mezojuk. */
    private static boolean utkozik(jarmu elso, jarmu masodik) {
        return !Collections.disjoint(elso.foglaltMezok(), masodik.foglaltMezok());
    }

    // ---------------------------------------------------------------
    // Kijaratok
    // ---------------------------------------------------------------

    public void beallitkijarat(kijarat uj) {
        if (uj == null) {
            throw new IllegalArgumentException("A kijarat nem lehet null!");
        }

        switch (uj.tulajdonos()) {
            case HUMAN:
                if (humankijarat != null) {
                    throw new IllegalStateException("Az emberi kijarat mar be van allitva!");
                }
                humankijarat = uj;
                break;

            case GEPI:
                if (gepikijarat != null) {
                    throw new IllegalStateException("A gepi kijarat mar be van allitva!");
                }
                gepikijarat = uj;
                break;

            default:
                throw new IllegalArgumentException("Semleges jarmuhoz nem tartozhat kijarat!");
        }
    }

    public kijarat gethumankijarat() {
        return humankijarat;
    }

    public kijarat getgepikijarat() {
        return gepikijarat;
    }
}