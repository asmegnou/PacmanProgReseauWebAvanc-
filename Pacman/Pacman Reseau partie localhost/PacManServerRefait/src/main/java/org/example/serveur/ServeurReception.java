package org.example.serveur;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

import org.example.RunPacManServeur;
import org.example.baseDeDonnee.BaseDeDonnee;
import org.example.controleur.ControleurServeur;
import org.example.modele.*;

public class ServeurReception extends Thread {
    private Socket clientSocket;                         //  pas static
    private ServeurEnvoi serveurEnvoi;                   //  référence privée
    private int indexPacman;                             //  index de CE joueur
    private static int prochainIndex = 0;                //  compteur global
    private static PacmanGame pacmanGame;                //  partagé
    private static ControleurServeur controleurServeur;  //  partagé
    private String pseudo;
    private static String[] pseudosJoueurs = new String[10];
    public ServeurReception(Socket clientSocket, ServeurEnvoi serveurEnvoi) {
        this.clientSocket = clientSocket;
        this.serveurEnvoi = serveurEnvoi;
        this.indexPacman  = prochainIndex++;
        System.out.println("Joueur " + indexPacman + " assigné");

        if (pacmanGame == null) {
            pacmanGame = new PacmanGame(1000, RunPacManServeur.chemin);
        }
    }

    public void traitementMsgClient(String msgClient) {
        String[] parseGenerale = msgClient.split(":");

        if (parseGenerale[0].equals("authentification")) {
            String[] auth = parseGenerale[1].split(";");
            String username = auth[0];
            String password = auth[1];
            int id = BaseDeDonnee.verificationID(username, password);

            if (id == -1) {
                System.out.println("Authentification échouée");
            } else {
                System.out.println("Authentification de " + username + " réussie");
                Game.setIdentifiantUser(id);
                this.pseudo = username; 
                //  Message privé uniquement à CE client
                pseudosJoueurs[indexPacman] = username; // stocke le pseudo de CE joueur

                serveurEnvoi.envoyerMessage("choix:");
            }

        } else if (parseGenerale[0].equals("choix")) {
            int choix = Integer.parseInt(parseGenerale[1]);
            pacmanGame.choiceUser(choix);
            if (controleurServeur == null) {
                controleurServeur = new ControleurServeur(pacmanGame);
            }
            //  Message privé uniquement à CE client
            serveurEnvoi.envoyerMessage("chemin:" + RunPacManServeur.chemin);

        } else if (parseGenerale[0].equals("commande")) {
            String[] commande = parseGenerale[1].split(";");
            switch (commande[0]) {
                case "init":
                    controleurServeur.init();
                    break;
                case "start":
                    pacmanGame.start();
                    break;
                case "step":
                    pacmanGame.step();
                    break;
                case "stop":
                    pacmanGame.stop();
                    break;
                case "nb_tour_sec":
                    int nb = Integer.parseInt(commande[1]);
                    pacmanGame.nb_tour_sec(nb);
                    break;
                case "actualiser":
                    pacmanGame.stop(); //ajouter recemment
                    pacmanGame.actualiser(commande[1]); // change la map côté serveur
                    controleurServeur = new ControleurServeur(pacmanGame); // recrée le contrôleur
                    //  Broadcast à TOUS les clients
                    controleurServeur.init(); //ajouter recemments
                    ServeurEnvoi.broadcast("actualiser:" + commande[1]);
                    break;
                case "chat":
                     String message = commande[1];
                    System.out.println("CHAT " + pseudo + " > " + message);
                            
                    // Broadcast à tous les clients
                    ServeurEnvoi.broadcast("chat:" + pseudo + ";" + message);
                    break;
                default:
                    break;
            }

        } else if (parseGenerale[0].equals("direction")) {
            int touche = Integer.parseInt(parseGenerale[1]);
            //  CE client contrôle SON pacman
            ControleurServeur.setTouchePacmanIndex(indexPacman, touche);
        }
    }

    public static String[] getPseudosJoueurs() {
        return pseudosJoueurs;
    }


    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream())
            );
            String msg_client;
            while ((msg_client = in.readLine()) != null) {
                System.out.println("Client[" + indexPacman + "] > " + msg_client);
                this.traitementMsgClient(msg_client);
            }
            System.out.println("Client[" + indexPacman + "] déconnecté !");
            pseudosJoueurs[indexPacman] = null; // nettoie le pseudo à la déconnexion
            prochainIndex--;

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
