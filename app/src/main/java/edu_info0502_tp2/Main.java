package edu_info0502_tp2;

import java.util.ArrayList;
import java.util.List;

public class Main {
    private final List<Carte> cartes;

    public Main() {
        this.cartes = new ArrayList<>();
    }

    public List<Carte> getCartes() {
        return cartes;
    }

    public void addCarte(Carte c) {
        cartes.add(c);
    }

    public int calculerNbPoints() {
        int total = 0;
        int nbAs = 0;

        for (Carte c : cartes) {
            if (c.getValeur() == ValeurCarte.AS) {
                nbAs++;
                total += c.getPoints();
            }
        }

        while (total > 21 && nbAs > 0) {
            total -= 10;
            nbAs--;
        }

        return total;
    }

    public boolean estBlackjack() {
        return cartes.size() == 2 && calculerNbPoints() == 21;
    }

    public boolean estBrule() {
        return calculerNbPoints() > 21;
    }

    @Override
    public String toString() {
        return cartes + " (Score : " + calculerNbPoints() + ")";
    }

}
