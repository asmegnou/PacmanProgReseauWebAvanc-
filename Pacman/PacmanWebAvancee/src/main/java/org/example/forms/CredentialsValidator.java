package org.example.forms;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.example.beans.Utilisateur;
import org.example.dao.UtilisateurDao;
import org.example.securite.HashMotDePasse;

public class CredentialsValidator {
    private static final String CHAMP_PSEUDO = "pseudo";
    private static final String CHAMP_PASSWORD = "password";

    private String resultat;
    private Map<String, String> erreurs = new HashMap<>();
    private UtilisateurDao utilisateurDao;

    public CredentialsValidator(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur connexionUtilisateur(HttpServletRequest request) {
        String pseudo = getValeurChamp(request, CHAMP_PSEUDO);
        String password = getValeurChamp(request, CHAMP_PASSWORD);

        //  verifier() gère maintenant le hashage
        Utilisateur utilisateur = utilisateurDao.verifier(pseudo, password);

        if (utilisateur == null) {
            setErreur(CHAMP_PSEUDO, "Identifiant ou mot de passe incorrect");
        }

        if (erreurs.isEmpty()) {
            resultat = "Connexion réussie";
        } else {
            resultat = "Échec de connexion. Veuillez réessayer";
        }

        return utilisateur;
    }

    private void setErreur(String champ, String message) {
        erreurs.put(champ, message);
    }

    private static String getValeurChamp(HttpServletRequest request, String nomChamp) {
        String valeur = request.getParameter(nomChamp);
        return (valeur == null || valeur.trim().length() == 0) ? null : valeur;
    }

    public Map<String, String> getErreurs() { return erreurs; }
    public String getResultat() { return resultat; }
    public static String getChampPseudo() { return CHAMP_PSEUDO; }
    public static String getChampPassword() { return CHAMP_PASSWORD; }
}