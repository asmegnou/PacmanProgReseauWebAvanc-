package org.example.serveur;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ServeurEnvoi extends Thread {
    private Socket socket_client;
    private PrintWriter out;
    private static List<ServeurEnvoi> clients = new ArrayList<>();

    public ServeurEnvoi(Socket socket_client) {
        this.socket_client = socket_client;
        // Initialiser out ICI dans le constructeur, pas dans run()
        try {
            this.out = new PrintWriter(socket_client.getOutputStream(), true);
        } catch (IOException e) {
            System.out.println(e);
        }
        clients.add(this);
    }

    @Override
    public void run() {
        try {
            while (!socket_client.isClosed()) {
                Thread.sleep(50);
            }
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            clients.remove(this);
            try { socket_client.close(); } catch (IOException e) { System.out.println(e); }
        }
    }

    //  Envoie à CE client uniquement
    public void envoyerMessage(String msg) {
        if (out != null) {
            out.println(msg);
            out.flush();
        }
    }

    //  Broadcast à TOUS les clients
    public static void broadcast(String msg) {
        for (ServeurEnvoi client : new ArrayList<>(clients)) {
            client.envoyerMessage(msg);
        }
    }

    public static void setMessage(String msg) {
        broadcast(msg);
    }
}