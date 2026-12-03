package org.example.kezeles;

import org.example.model.tabla;

/**
 * Ellenorzi, hogy a tabla osszes jarmuve teljes egeszeben a palyan belul van-e.
 */
public class palyaellenorzo {

    public boolean ellenoriz(tabla t) {
        if (t == null) {
            return false;
        }
        return t.getjarmuvek().stream()
                .allMatch(j -> j.utolsoSor() < t.getsorok()
                        && j.utolsoOszlop() < t.getoszlopok());
    }
}