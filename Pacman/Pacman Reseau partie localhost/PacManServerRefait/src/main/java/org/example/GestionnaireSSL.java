package org.example;

import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.SecureRandom;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManagerFactory;

//couche securité : chiffrement ssl/tls : remplace les socket normal par des SLLScoket
public class GestionnaireSSL {
    private static final String KEYSTORE_PATH   = "src/main/resources/ssl/keystore.jks";
    private static final String TRUSTSTORE_PATH = "src/main/resources/ssl/truststore.jks";
    private static final String MOT_DE_PASSE    = "pacman123";

    //creer des ssl socket pour le serveur 
     public static SSLServerSocket creerServeurSSL(int port) throws Exception {
        // Charger le keystore (certificat serveur)
        KeyStore keyStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(KEYSTORE_PATH)) {
            keyStore.load(fis, MOT_DE_PASSE.toCharArray());
        }

        // Initialiser le KeyManager
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(
            KeyManagerFactory.getDefaultAlgorithm()
        );
        kmf.init(keyStore, MOT_DE_PASSE.toCharArray());

        // Créer le contexte SSL
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, new SecureRandom());

        // Créer le ServerSocket SSL
        SSLServerSocketFactory factory = sslContext.getServerSocketFactory();
        SSLServerSocket serverSocket = (SSLServerSocket) factory.createServerSocket(port);

        // Forcer TLS 1.2 minimum (désactiver SSLv3, TLS 1.0, TLS 1.1)
        serverSocket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

        System.out.println("[SSL] Serveur SSL démarré sur le port " + port);
        System.out.println("[SSL] Protocoles activés : TLSv1.2, TLSv1.3");
        return serverSocket;
    }
    //creer ssl socket pour le client preque le  meme code que serveur avec une diffence startHandshake
    //handshake sert a forcer la verification de certificat et la negociation avant d'envoyer les donnees
    public static SSLSocket creerClientSSL(String host, int port) throws Exception {
        // Charger le truststore (certificat du serveur)
        KeyStore trustStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(TRUSTSTORE_PATH)) {
            trustStore.load(fis, MOT_DE_PASSE.toCharArray());
        }

        // Initialiser le TrustManager
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(
            TrustManagerFactory.getDefaultAlgorithm()
        );
        tmf.init(trustStore);

        // Créer le contexte SSL
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), new SecureRandom());

        // Créer le Socket SSL
        SSLSocketFactory factory = sslContext.getSocketFactory();
        SSLSocket socket = (SSLSocket) factory.createSocket(host, port);

        // Forcer TLS 1.2 minimum
        socket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});

        // Lancer le handshake TLS
        socket.startHandshake();
        System.out.println("[SSL] Connexion SSL établie avec " + host + ":" + port);
        System.out.println("[SSL] Protocole : " + socket.getSession().getProtocol());
        System.out.println("[SSL] Cipher    : " + socket.getSession().getCipherSuite());
        return socket;
    }
}