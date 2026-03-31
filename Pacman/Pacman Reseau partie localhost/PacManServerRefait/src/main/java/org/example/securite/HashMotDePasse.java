package org.example.securite;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * ======================================================
 * COUCHE SÉCURITÉ 1 — Chiffrement des mots de passe
 * ======================================================
 * Utilise SHA-256 + SALT pour stocker les mots de passe.
 *
 * Pourquoi un SALT ?
 * - Sans salt : "assia" → toujours le même hash → attaque par dictionnaire possible
 * - Avec salt : "assia" + "aX9k..." → hash unique → impossible à deviner
 *
 * Format stocké en BDD : "SALT:HASH"
 * Exemple : "aX9kPq==:8f4a2b3c..."
 */
public class HashMotDePasse {

    private static final String ALGORITHME = "SHA-256";
    private static final int TAILLE_SALT   = 16; // bytes

    /**
     * Génère un salt aléatoire unique.
     */
    public static String genererSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[TAILLE_SALT];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hache un mot de passe avec un salt.
     * @return "SALT:HASH" à stocker en BDD
     */
    public static String hacher(String motDePasse, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHME);
            md.update(Base64.getDecoder().decode(salt)); // ajoute le salt
            byte[] hash = md.digest(motDePasse.getBytes("UTF-8"));
            return salt + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erreur de hachage SHA-256", e);
        }
    }

    /**
     * Crée un hash complet (salt généré automatiquement).
     * À utiliser lors de l'inscription.
     * @return "SALT:HASH" à stocker en BDD
     */
    public static String hacherNouveauMotDePasse(String motDePasse) {
        String salt = genererSalt();
        return hacher(motDePasse, salt);
    }

    /**
     * Vérifie un mot de passe contre un hash stocké en BDD.
     * @param motDePasse   mot de passe saisi par l'utilisateur
     * @param hashStocke   "SALT:HASH" stocké en BDD
     * @return true si le mot de passe est correct
     */
    public static boolean verifier(String motDePasse, String hashStocke) {
        try {
            // Sépare le salt du hash
            String[] parties = hashStocke.split(":", 2);
            if (parties.length != 2) {
                // Ancien mot de passe en clair (migration) → comparaison directe
                return hashStocke.equals(motDePasse);
            }
            String salt = parties[0];
            String hashAttendu = hacher(motDePasse, salt);
            // Comparaison à temps constant (évite timing attack)
            return MessageDigest.isEqual(
                Base64.getDecoder().decode(parties[1]),
                Base64.getDecoder().decode(hashAttendu.split(":")[1])
            );
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Script de migration : hache tous les mots de passe en clair en BDD.
     * À appeler UNE SEULE FOIS après déploiement.
     */
    public static void main(String[] args) {
        // Test
        String mdp = "assia";
        String hash = hacherNouveauMotDePasse(mdp);
        System.out.println("Mot de passe : " + mdp);
        System.out.println("Hash stocké  : " + hash);
        System.out.println("Vérification : " + verifier(mdp, hash));
        System.out.println("Mauvais mdp  : " + verifier("mauvais", hash));
    }
}
