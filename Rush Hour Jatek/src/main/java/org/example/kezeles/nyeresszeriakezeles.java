package org.example.kezeles;

import org.example.model.jarmutulajdonos;
import org.example.model.tabla;

/**
 * Eldonti, hogy egy jatekos nyert-e: akkor nyer, ha mar nincs a tablan
 * a hozza tartozo celjarmu.
 */
public class nyeresszeriakezeles {

    public boolean ellenoriz(tabla t, jarmutulajdonos jatekos) {
        if (t == null || jatekos == null) {
            throw new IllegalArgumentException("Ervenytelen bemenet!");
        }
        if (jatekos == jarmutulajdonos.SEMLEGES) {
            throw new IllegalArgumentException("Semleges jatekos nem nyerhet!");
        }

        boolean maradtCeljarmu = t.getjarmuvek().stream()
                .anyMatch(j -> j.celjarmu() && j.tulajdonos() == jatekos);

        return !maradtCeljarmu;
    }
}