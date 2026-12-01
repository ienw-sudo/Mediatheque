package edu_info0502_tp3;

import edu_info0502_tp2.Carte;
import edu_info0502_tp2.Main;

public class BlackJackMessage {
    private BlackjackMsgTypes type;
    private String text;
    private Main main;
    private int score;
    private Carte carte;

    public BlackJackMessage(BlackjackMsgTypes type, String text) {
        this.text = text;
        this.type = type;
    }

    public void setCarte(Carte carte) {
        this.carte = carte;
    }

    public void setMain(Main main) {
        this.main = main;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setType(BlackjackMsgTypes type) {
        this.type = type;
    }

    public Main getMain() {
        return main;
    }

    public int getScore() {
        return score;
    }

    public String getText() {
        return text;
    }

    public BlackjackMsgTypes getType() {
        return type;
    }

    public Carte getCarte() {
        return carte;
    }
}
