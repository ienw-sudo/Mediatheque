package edu_info0502_tp3;

import edu_info0502_tp2.Carte;
import edu_info0502_tp2.Main;
import edu_info0502_tp2.Talon;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

enum ClientType {
    JOUEUR, CROUPIER
}

public class ServeurBlackJack {
    public static final int PORT = 4000;
    public static final int MAX_JOUEUR = 5;

    private final HashMap<String, ClientHandler> listeNomJoueurs;
    private final List<ClientHandler> file_d_attente = new ArrayList<>();
    private ClientHandler croupier = null;
    private boolean isStarted = false;

    public ServeurBlackJack() {
        this.listeNomJoueurs = new HashMap<>();
    }

    public void start() {
        System.out.println("Serveur en écoute sur le port : " + PORT);
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                while (!isStarted) {
                    Socket client = serverSocket.accept();
                    gererConnexionClient(client);
                }

                executerPartie();
                isStarted = false;
                integrerFileAttente();
            }
        } catch (Exception e) {
            System.err.println("Erreur serveur : " + e.getMessage());
        }
    }

    boolean isAvailableNickName(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            return false;
        }
        boolean prisSurTable = listeNomJoueurs.containsKey(nickname);
        boolean prisEnAttente = file_d_attente.stream().anyMatch(c -> nickname.equals(c.nickname));
        return !prisSurTable && !prisEnAttente;
    }

    public void retirerClient(String nickname, ClientType ct) {
        if (ct == ClientType.CROUPIER) {
            System.out.println("Croupier déconnecté");
            if (croupier != null) {
                croupier.close();
                croupier = null;
            }
        } else if (nickname != null) {
            System.out.println("Joueur déconnecté : " + nickname);
            ClientHandler c = listeNomJoueurs.remove(nickname);
            if (c != null) {
                c.close();
            }
            file_d_attente.removeIf(attente -> {
                if (nickname.equals(attente.nickname)) {
                    attente.close();
                    return true;
                }
                return false;
            });
        }
    }

    public BlackJackMessage demarrerPartie() {
        if (isStarted) {
            return new BlackJackMessage(BlackjackMsgTypes.ERR_ACTION, "La partie est déjà lancée");
        }
        if (listeNomJoueurs.size() < 2) {
            return new BlackJackMessage(BlackjackMsgTypes.ERR_ACTION, "Nombre de joueurs inférieur à 2");
        }

        isStarted = true;
        return new BlackJackMessage(BlackjackMsgTypes.ACK_OK, "Partie lancée avec succès");
    }

    public void gererConnexionClient(Socket s) throws IOException, ClassNotFoundException {
        ClientHandler client = new ClientHandler(s);
        BlackJackMessage msg = client.receiveMessage();

        if (msg.getType() == BlackjackMsgTypes.CONNECT_CROUPIER) {
            if (croupier != null) {
                client.sendMessage(new BlackJackMessage(BlackjackMsgTypes.ERR_ACTION, "Le croupier est déjà connecté"));
                client.close();
                return;
            }
            croupier = client;
            System.out.println("Croupier connecté avec succès");
            client.sendMessage(new BlackJackMessage(BlackjackMsgTypes.ACK_OK, "Croupier connecté avec succès"));
            attendreOrdreCroupier();
            return;
        }

        if (msg.getType() == BlackjackMsgTypes.CONNECT_JOUEUR) {
            if (listeNomJoueurs.size() + file_d_attente.size() >= MAX_JOUEUR) {
                client.sendMessage(
                        new BlackJackMessage(BlackjackMsgTypes.ERR_TABLE_PLEINE, "Table pleine (5 joueurs max)."));
                client.close();
                return;
            }

            while (!isAvailableNickName(msg.getText())) {
                client.sendMessage(
                        new BlackJackMessage(BlackjackMsgTypes.ERR_NICKNAME_PRIS, "Nom d'utilisateur indisponible"));
                msg = client.receiveMessage();
            }

            String pseudo = msg.getText();
            client.nickname = pseudo;

            if (isStarted) {
                file_d_attente.add(client);
                client.sendMessage(new BlackJackMessage(BlackjackMsgTypes.INFO_ATTENTE,
                        "Partie déjà commencée, en attente de la prochaine partie"));
                return;
            }

            listeNomJoueurs.put(pseudo, client);
            client.sendMessage(new BlackJackMessage(BlackjackMsgTypes.ACK_OK,
                    "Bienvenue " + pseudo + " (" + listeNomJoueurs.size() + "/5 joueurs)."));
            System.out.println("Joueur inscrit : " + pseudo);

            if (croupier != null && listeNomJoueurs.size() >= 2) {
                attendreOrdreCroupier();
            }
        }
    }

    private void attendreOrdreCroupier() throws IOException, ClassNotFoundException {
        croupier.sendMessage(new BlackJackMessage(BlackjackMsgTypes.DEMANDE_ACTION,
                "Joueurs connectés : " + listeNomJoueurs.size() + ". Lancer la partie ?"));
        BlackJackMessage ordre = croupier.receiveMessage();

        if (ordre.getType() == BlackjackMsgTypes.LANCER_PARTIE) {
            BlackJackMessage verdict = demarrerPartie();
            croupier.sendMessage(verdict);
        } else if (ordre.getType() == BlackjackMsgTypes.DECONNEXION) {
            retirerClient(null, ClientType.CROUPIER);
        }
    }

    private void executerPartie() throws IOException, ClassNotFoundException {
        Talon talon = new Talon(4);
        Main mainCroupier = new Main();
        Map<String, Main> mainsJoueurs = new LinkedHashMap<>();
        List<String> participants = new ArrayList<>(listeNomJoueurs.keySet());

        for (String pseudo : participants) {
            Main m = new Main();
            m.addCarte(talon.tirer());
            m.addCarte(talon.tirer());
            mainsJoueurs.put(pseudo, m);
        }
        mainCroupier.addCarte(talon.tirer());
        mainCroupier.addCarte(talon.tirer());
        Carte carteVisible = mainCroupier.getCartes().get(0);

        for (String pseudo : participants) {
            BlackJackMessage dist = new BlackJackMessage(BlackjackMsgTypes.DISTRIBUTION_INITIALE, "");
            dist.setMain(mainsJoueurs.get(pseudo));
            dist.setCarte(carteVisible);
            listeNomJoueurs.get(pseudo).sendMessage(dist);
        }

        // 2. Demande de cartes supplémentaires joueur par joueur
        for (String pseudo : participants) {
            ClientHandler joueur = listeNomJoueurs.get(pseudo);
            Main m = mainsJoueurs.get(pseudo);

            while (m.calculerNbPoints() < 21) {
                joueur.sendMessage(new BlackJackMessage(BlackjackMsgTypes.DEMANDE_ACTION, ""));
                BlackJackMessage choix = joueur.receiveMessage();

                if (choix.getType() == BlackjackMsgTypes.DECONNEXION) {
                    retirerClient(pseudo, ClientType.JOUEUR);
                    break;
                } else if (choix.getType() == BlackjackMsgTypes.TIRER_CARTE) {
                    Carte tiree = talon.tirer();
                    m.addCarte(tiree);
                    BlackJackMessage rep = new BlackJackMessage(BlackjackMsgTypes.NOUVELLE_CARTE, "");
                    rep.setCarte(tiree);
                    rep.setMain(m);
                    joueur.sendMessage(rep);
                } else {
                    break;
                }
            }
        }

        while (mainCroupier.calculerNbPoints() <= 16) {
            mainCroupier.addCarte(talon.tirer());
        }
        int scoreBanque = mainCroupier.calculerNbPoints();
        boolean banqueBrulee = scoreBanque > 21;

        for (String pseudo : participants) {
            ClientHandler joueur = listeNomJoueurs.get(pseudo);
            if (joueur == null)
                continue;

            int scoreJ = mainsJoueurs.get(pseudo).calculerNbPoints();
            int point = (scoreJ <= 21 && (banqueBrulee || scoreJ > scoreBanque)) ? 1 : 0;

            BlackJackMessage res = new BlackJackMessage(BlackjackMsgTypes.RESULTAT_PARTIE, "");
            res.setMain(mainCroupier);
            res.setScore(point);
            res.setText("Votre score : " + scoreJ + " | Score croupier : " + scoreBanque);
            joueur.sendMessage(res);

            BlackJackMessage suite = joueur.receiveMessage();
            if (suite.getType() == BlackjackMsgTypes.DECONNEXION) {
                retirerClient(pseudo, ClientType.JOUEUR);
            }
        }

        if (croupier != null) {
            BlackJackMessage fin = new BlackJackMessage(BlackjackMsgTypes.RESULTAT_PARTIE, "Résultat de la partie");
            fin.setMain(mainCroupier);
            fin.setScore(scoreBanque);
            croupier.sendMessage(fin);
            if (listeNomJoueurs.size() >= 2) {
                attendreOrdreCroupier();
            }
        }
    }

    private void integrerFileAttente() throws IOException {
        Iterator<ClientHandler> it = file_d_attente.iterator();
        while (it.hasNext() && listeNomJoueurs.size() < MAX_JOUEUR) {
            ClientHandler enAttente = it.next();
            listeNomJoueurs.put(enAttente.nickname, enAttente);
            it.remove();
            enAttente.sendMessage(new BlackJackMessage(BlackjackMsgTypes.ACK_OK,
                    "Vous intégrez la table (" + listeNomJoueurs.size() + "/5 joueurs)."));
        }
    }

    public static void main(String[] args) {
        new ServeurBlackJack().start();
    }
}