package org.example.client;


public class GestionMsgRecu {

    // Constructeur
    public GestionMsgRecu () {}

    public static void gestionMsgServeur (String message) {

        if(message.startsWith("authentification:")) {
            Reaction.authentification();

        } else if(message.startsWith("choix:")) {
            Reaction.choixPartie();

        } else if(message.startsWith("chemin:")) {
            Reaction.cheminMaze(message);

        }else if (message.startsWith("actualiser:")) {
            Reaction.changerMaze(message.substring(10));

        }else if(message.startsWith("update;")) {
            Reaction.miseAjour(message);
        }else if( message.startsWith("chat:")) {
            String contenu = message.substring(5);
            String[] data = contenu.split(";");
            String pseudo = data[0];
            String msg = data[1];

            ChatUI.addMessage("[" + pseudo + "] > " + msg);
            return;
        }
    }

}
