package org.example.baseDeDonnee;

import org.example.constants.BaseDeDonnesConf;
import org.example.securite.HashMotDePasse;

import java.io.IOException;
import java.sql.*;

/**
 * ======================================================
 * COUCHE SÉCURITÉ 2 — Protection injection SQL
 * ======================================================
 * Remplace tous les Statement par PreparedStatement.
 *
 * AVANT (dangereux) :
 *   "SELECT * FROM utilisateur WHERE pseudo = '" + username + "'"
 *   → Si username = "' OR '1'='1" → accès sans mot de passe !
 *
 * APRÈS (sécurisé) :
 *   "SELECT * FROM utilisateur WHERE pseudo = ?"
 *   ps.setString(1, username);
 *   → Le "?" est échappé automatiquement → injection impossible
 *
 * COUCHE SÉCURITÉ 1 — Vérification SHA-256
 * Le mot de passe est vérifié avec HashMotDePasse.verifier()
 * qui compare les hashs au lieu des mots de passe en clair.
 */
public class BaseDeDonnee {

    /**
     * Ouvre une connexion JDBC.
     */
    public static Connection connexion() throws ClassNotFoundException, SQLException {
        Class.forName(BaseDeDonnesConf.className);
        String url = BaseDeDonnesConf.url + "/" + BaseDeDonnesConf.dataBaseName;
        return DriverManager.getConnection(url, BaseDeDonnesConf.login, BaseDeDonnesConf.password);
    }

    /**
     * Vérifie les credentials d'un utilisateur.
     *
     * SÉCURITÉ 1 : PreparedStatement → pas d'injection SQL
     * SÉCURITÉ 2 : SHA-256 → mot de passe jamais comparé en clair
     *
     * @return l'id de l'utilisateur, ou -1 si invalide
     */
    public static int verificationID(String username, String password) {
        //  SÉCURITÉ : PreparedStatement avec "?" au lieu de concaténation
        String sql = "SELECT id, password, mdp_hache FROM utilisateur WHERE pseudo = ?";

        try (Connection conn = connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username); //  username échappé automatiquement

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("[Sécurité] Utilisateur inconnu : " + username);
                    return -1;
                }

                String passwordBDD = rs.getString("password");
                boolean estHache   = rs.getBoolean("mdp_hache");
                int id             = rs.getInt("id");

                if (estHache) {
                    //  SÉCURITÉ : Vérification SHA-256
                    if (HashMotDePasse.verifier(password, passwordBDD)) {
                        System.out.println("[Sécurité] Auth réussie (SHA-256) : " + username);
                        return id;
                    }
                } else {
                    // Ancien compte en clair → migration automatique
                    if (passwordBDD.equals(password)) {
                        migrerMotDePasse(conn, id, password);
                        System.out.println("[Sécurité] Mdp migré vers SHA-256 : " + username);
                        return id;
                    }
                }

                System.out.println("[Sécurité] Mot de passe incorrect : " + username);
                return -1;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    /**
     * Migration automatique : hache le mot de passe en clair lors
     * de la première connexion réussie.
     */
    private static void migrerMotDePasse(Connection conn, int id, String motDePasseClair)
            throws SQLException {
        String hash = HashMotDePasse.hacherNouveauMotDePasse(motDePasseClair);
        //  PreparedStatement pour la mise à jour aussi
        String sql = "UPDATE utilisateur SET password = ?, mdp_hache = TRUE WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Enregistre un score pour un utilisateur.
     *  SÉCURITÉ : PreparedStatement → pas d'injection SQL
     */
    public static void enregistrerScore(int id, int score) {
        // Étape 1 : récupérer le pseudo
        String sqlPseudo = "SELECT pseudo FROM utilisateur WHERE id = ?";
        String sqlScore  = "INSERT INTO partie (score, pseudo) VALUES (?, ?)";

        try (Connection conn = connexion()) {

            // PreparedStatement pour SELECT
            String pseudo;
            try (PreparedStatement ps = conn.prepareStatement(sqlPseudo)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    pseudo = rs.getString("pseudo");
                }
            }

            // PreparedStatement pour INSERT
            try (PreparedStatement ps = conn.prepareStatement(sqlScore)) {
                ps.setInt(1, score);
                ps.setString(2, pseudo);
                ps.executeUpdate();
                System.out.println("[BDD] Score " + score + " enregistré pour " + pseudo);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //pour plusieurs utilisateur la fonction davant sert a enregistrer le dernier User qui a connecter donc elle est mal faite peut etre utille pour solo player en decomentant dans pacmanGame partie BaseDonnee.enregistrerScore


    public static void enregistrerScoreParPseudo(String pseudo, int score) {
        String sql = "INSERT INTO partie (score, pseudo) VALUES (?, ?)";

        try (Connection conn = connexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, score);
            ps.setString(2, pseudo);
            ps.executeUpdate();
            System.out.println("[BDD] Score " + score + " enregistré pour " + pseudo);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
