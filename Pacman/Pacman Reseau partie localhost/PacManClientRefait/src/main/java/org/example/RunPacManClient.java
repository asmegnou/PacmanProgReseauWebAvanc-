package org.example;

import org.example.client.ChatUI;
import org.example.client.ClientEnvoi;
import org.example.client.ClientReception;
import org.example.configuration.PacManConf;
import org.example.securite.GestionnaireSSL;

import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import javax.net.ssl.SSLSocket;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class RunPacManClient {

    private static String adrIP = PacManConf.url;
    private static int port = PacManConf.port;

    public static void main(String[] args) {
        try {
            SSLSocket clientSocket = GestionnaireSSL.creerClientSSL(adrIP, port);
            ClientReception reception = new ClientReception(clientSocket);
            ClientEnvoi envoi = new ClientEnvoi(clientSocket);

            reception.start();
            envoi.start();
            
            ChatUI.createChat(envoi);
        } catch (Exception e) {
            System.err.println("[ERREUR] Connexion SSL échouée : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
