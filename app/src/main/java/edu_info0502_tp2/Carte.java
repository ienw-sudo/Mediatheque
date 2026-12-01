package edu_info0502_tp2;
import java.util.HashMap;
import java.util.Map;



public class Carte {
    private final CouleurCarte couleur;
    private final ValeurCarte valeur;
    private static final Map<ValeurCarte, Integer> VALUES = new HashMap<>();

    static {
        for (int i = 0; i <= 8; i++) {
            VALUES.put(ValeurCarte.values()[i], i + 2);
        }
        VALUES.put(ValeurCarte.VALET, 10);
        VALUES.put(ValeurCarte.DAME, 10);
        VALUES.put(ValeurCarte.ROI, 10);
        VALUES.put(ValeurCarte.AS, 11);
    }

    public Carte(CouleurCarte c, ValeurCarte v) {
        this.couleur = c;
        this.valeur = v;
    }

    public CouleurCarte getCouleur() {
        return couleur;
    }

    public ValeurCarte getValeur() {
        return valeur;
    }

    public int getPoints() {
        return VALUES.get(this.valeur);
    }

    @Override
    public String toString() {
        return valeur + " de " + couleur;
    }
}