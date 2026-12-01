package edu_info0502_tp2;

import java.util.List;

public class App {
    public static void main(String[] args) {
        Talon talon = new Talon(2);
        System.out.println("Cartes dans le talon : " + talon.taille());

        // 2. Test d'évaluation d'une main (As + Roi = Blackjack, puis dépassement)
        Main mainTest = new Main();
        mainTest.addCarte(new Carte(CouleurCarte.PIQUE, ValeurCarte.AS));
        mainTest.addCarte(new Carte(CouleurCarte.COEUR, ValeurCarte.ROI));
        System.out.println("Main test : " + mainTest + " | Blackjack ? " + mainTest.estBlackjack());

        // 3. Simulation d'une partie : 3 joueurs et 1 croupier
        Joueur croupier = new Joueur("Croupier");
        List<Joueur> joueurs = List.of(
            new Joueur("Alice"),
            new Joueur("Bob"),
            new Joueur("Charlie")
        );

        for (int i = 0; i < 2; i++) {
            for (Joueur j : joueurs) {
                j.recevoirCarte(talon.tirer());
            }
            croupier.recevoirCarte(talon.tirer());
        }

        System.out.println("\n--- Résultat de la distribution ---");
        System.out.println(croupier);
        int scoreBanque = croupier.getMain().calculerNbPoints();

        for (Joueur j : joueurs) {
            int scoreJoueur = j.getMain().calculerNbPoints();
            String verdict = (!j.getMain().estBrule() && (scoreJoueur > scoreBanque || croupier.getMain().estBrule()))
                    ? "GAGNE" : "PERD";
            System.out.println(j + " => " + verdict);
        }
    }
}