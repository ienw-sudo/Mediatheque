package edu_info0502_tp2;

public class Joueur {
    private String id;
    private Main main;

    public Joueur(String id) {
        this.id = id;
        this.main = new Main();
    }

    public void recevoirCarte(Carte c) {
        this.main.addCarte(c);
    }

    public String getId() {
        return id;
    }

    public Main getMain() {
        return main;
    }

    @Override
    public String toString() {
        return id + " -> " + main;
    }
}
