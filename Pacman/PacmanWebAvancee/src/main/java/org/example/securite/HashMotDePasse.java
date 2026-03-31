package org.example.securite;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class HashMotDePasse {

    private static final String ALGORITHME = "SHA-256";
    private static final int TAILLE_SALT   = 16;

    public static String genererSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[TAILLE_SALT];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hacher(String motDePasse, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHME);
            md.update(Base64.getDecoder().decode(salt));
            byte[] hash = md.digest(motDePasse.getBytes("UTF-8"));
            return salt + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erreur de hachage SHA-256", e);
        }
    }

    public static String hacherNouveauMotDePasse(String motDePasse) {
        String salt = genererSalt();
        return hacher(motDePasse, salt);
    }

    public static boolean verifier(String motDePasse, String hashStocke) {
        try {
            String[] parties = hashStocke.split(":", 2);
            if (parties.length != 2) {
                return hashStocke.equals(motDePasse);
            }
            String salt = parties[0];
            String hashAttendu = hacher(motDePasse, salt);
            return MessageDigest.isEqual(
                    Base64.getDecoder().decode(parties[1]),
                    Base64.getDecoder().decode(hashAttendu.split(":")[1])
            );
        } catch (Exception e) {
            return false;
        }
    }
}