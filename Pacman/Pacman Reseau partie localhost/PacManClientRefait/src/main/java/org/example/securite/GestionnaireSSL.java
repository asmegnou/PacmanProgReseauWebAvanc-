package org.example.securite;

import javax.net.ssl.*;
import java.io.*;
import java.security.*;

public class GestionnaireSSL {

    private static final String TRUSTSTORE_PATH = "src/main/resources/ssl/truststore.jks";
    private static final String MOT_DE_PASSE    = "pacman123";

    public static SSLSocket creerClientSSL(String host, int port) throws Exception {
        KeyStore trustStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(TRUSTSTORE_PATH)) {
            trustStore.load(fis, MOT_DE_PASSE.toCharArray());
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(
            TrustManagerFactory.getDefaultAlgorithm()
        );
        tmf.init(trustStore);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), new SecureRandom());

        SSLSocketFactory factory = sslContext.getSocketFactory();
        SSLSocket socket = (SSLSocket) factory.createSocket(host, port);
        socket.setEnabledProtocols(new String[]{"TLSv1.2", "TLSv1.3"});
        socket.startHandshake();

        System.out.println("[SSL] Connexion chiffrée établie avec " + host + ":" + port);
        return socket;
    }
}
