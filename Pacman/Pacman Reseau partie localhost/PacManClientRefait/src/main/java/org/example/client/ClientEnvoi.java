package org.example.client;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientEnvoi extends Thread {
    private Socket clientSocket;
    private static String message="", messageAncien="";

    public ClientEnvoi(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
        try {
            PrintWriter sortie = new PrintWriter(clientSocket.getOutputStream(),true);
            while(true) {
                if(!message.isEmpty() && !message.equals(messageAncien) && !message.equals("null")) {
                    sortie.println(message);
                    messageAncien = message;
                }
                sortie.flush();
            }

        } catch(NullPointerException e){
            System.out.println(e);
        } catch (IOException e) {
            System.out.println(e);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.out.println(e);
            }
        }
    }

    public static String getMessage() {
        return message;
    }

    public static void setMessage(String message) {
        ClientEnvoi.message = message;
    }

  public void envoyerChat(String texte) {
    if (texte != null && !texte.isEmpty()) {
        // Le message à envoyer via le thread
        setMessage("commande:chat;" + texte);
        System.out.println("ENVOI CHAT : " + texte);
    }
}
}
