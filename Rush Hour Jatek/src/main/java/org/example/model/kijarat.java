package org.example.model;

/**
 * A tabla egy kijarata: hely, irany, kilepesi irany (-1 vagy 1)
 * es az a tulajdonos, akihez tartozik.
 */
public record kijarat(
        helyzet pozicio,
        irany iranya,
        int kilepesirany,
        jarmutulajdonos tulajdonos) {

    public kijarat {
        if (pozicio == null) {
            throw new IllegalArgumentException("A kijarat pozicioja nem lehet null!");
        }
        if (iranya == null || tulajdonos == null) {
            throw new IllegalArgumentException("Az irany es a tulajdonos nem lehet null!");
        }
        if (Math.abs(kilepesirany) != 1) {
            throw new IllegalArgumentException("A kilepesirany csak -1 vagy 1 lehet!");
        }
    }
}