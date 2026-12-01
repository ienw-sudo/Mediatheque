package edu_info0502_tp2;

import java.util.ArrayList;
import java.util.List;

public class Paquet {
    private final List<Carte> cartes;

    public Paquet() {
        this.cartes = new ArrayList<>(52);

        for (CouleurCarte cc : CouleurCarte.values()) {
            for (ValeurCarte vc : ValeurCarte.values()) {
                cartes.add(new Carte(cc, vc));
            }
        }
    }

    public List<Carte> getCartes() {
        return new ArrayList<>(cartes);
    }

    @Override
    public String toString() {
        return "Paquet de : " + cartes.size() + " cartes";
    }
}