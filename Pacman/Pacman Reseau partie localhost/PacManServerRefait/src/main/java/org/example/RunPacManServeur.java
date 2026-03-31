package org.example;



import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import javax.net.ssl.SSLServerSocket;

import org.example.constants.PacmanConf;
import org.example.serveur.ServeurEnvoi;
import org.example.serveur.ServeurReception;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class RunPacManServeur {
    public static PrintWriter out;
    public static String chemin = "src/main/resources/layouts/mediumClassic_twoPacmans.lay";
    public static int port = PacmanConf.SERVEUR_PORT;

    public static void main(String[] args) throws IOException{
        try {
            
            @SuppressWarnings("resource")
            // Creation d'un socket serveur en ecoute du port (port)
            SSLServerSocket serveurSocket = GestionnaireSSL.creerServeurSSL(port);
            System.out.println("Serveur "+InetAddress.getLocalHost()+" lancé");
            System.out.println("Port écouté :"+port);
            // Tant qu'il y a des clients qui demandent de se connecter
            while (true) {
                Socket clientSocket = serveurSocket.accept();
                System.out.println("********** Un client vient de se connecter **********");
                System.out.println("IP et port client : " + clientSocket.getRemoteSocketAddress());

                //  Créer d'abord ServeurEnvoi
                ServeurEnvoi serveurEnvoi = new ServeurEnvoi(clientSocket);
                serveurEnvoi.start();

                // Envoyer auth uniquement à CE nouveau client
                serveurEnvoi.envoyerMessage("authentification:");

                // Passer serveurEnvoi à ServeurReception
                new ServeurReception(clientSocket, serveurEnvoi).start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}