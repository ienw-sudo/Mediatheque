package edu_info0502_tp2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Talon {
    private List<Carte> paquets;

    public Talon(int nbPaquet) {
        if (nbPaquet < 1) {
            throw new IllegalArgumentException("Nombre de paquet invalid");
        }

        this.paquets = new ArrayList<>(nbPaquet);

        for (int i = 0; i < nbPaquet; i++) {
            this.paquets.addAll(new Paquet().getCartes());
        }

        melanger();
    }

    void melanger() {
        Collections.shuffle(paquets);
    }

    public Carte tirer() {
        Carte c = paquets.get(0);
        paquets.remove(0);
        return c;
    }

    int taille() {
        return paquets.size();
    }

    void afficher_talon() {
        for (Carte carte : paquets) {
            System.out.println(carte);
        }
    }
}
