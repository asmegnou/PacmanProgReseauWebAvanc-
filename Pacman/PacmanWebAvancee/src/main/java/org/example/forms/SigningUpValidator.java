package org.example.forms;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.example.beans.Utilisateur;
import org.example.dao.DAOException;
import org.example.dao.UtilisateurDao;

public class SigningUpValidator {
    public static final String CHAMP_PSEUDO = "pseudo";
    public static final String CHAMP_EMAIL = "email";
    public static final String CHAMP_PASSWORD = "password";
    public static final String CHAMP_CONF_PASSWORD = "conf_password";

    private String resultat;
    private Map<String, String> erreurs = new HashMap<>();
    private UtilisateurDao utilisateurDao;

    public SigningUpValidator(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur inscriptionUtilisateur(HttpServletRequest request) {
        String pseudo = getValeurChamp(request, CHAMP_PSEUDO);
        String email = getValeurChamp(request, CHAMP_EMAIL);
        String password = getValeurChamp(request, CHAMP_PASSWORD);
        String conf_password = getValeurChamp(request, CHAMP_CONF_PASSWORD);

        Utilisateur utilisateur = new Utilisateur();

        try {
            traiterEmail(email, utilisateur);
            traiterPseudo(pseudo, utilisateur);
            traiterPassword(password, conf_password, utilisateur);

            if (erreurs.isEmpty()) {
                // inserer() hache automatiquement le mot de passe
                utilisateurDao.inserer(utilisateur);
                resultat = "Inscription effectuée avec succès";
            } else {
                resultat = "Échec de l'inscription";
            }
        } catch (DAOException e) {
            resultat = "Une erreur est survenue, merci de réessayer";
            e.printStackTrace();
        }

        return utilisateur;
    }

    private void traiterEmail(String email, Utilisateur utilisateur) {
        try {
            validationEmail(email);
        } catch (ValidatorException e) {
            setErreur(CHAMP_EMAIL, e.getMessage());
        }
        utilisateur.setEmail(email);
    }

    private void traiterPseudo(String pseudo, Utilisateur utilisateur) {
        try {
            validationPseudo(pseudo);
        } catch (ValidatorException e) {
            setErreur(CHAMP_PSEUDO, e.getMessage());
        }
        utilisateur.setPseudo(pseudo);
    }

    private void traiterPassword(String password, String conf_password, Utilisateur utilisateur) {
        try {
            validationPassword(password, conf_password);
        } catch (ValidatorException e) {
            setErreur(CHAMP_PASSWORD, e.getMessage());
            setErreur(CHAMP_CONF_PASSWORD, null);
        }
        //  On stocke le mot de passe en clair ici
        // inserer() dans UtilisateurDaoImpl se chargera de le hacher
        utilisateur.setPassword(password);
    }

    private void validationEmail(String email) throws ValidatorException {
        if (email != null) {
            if (!email.matches("([^.@]+)(\\.[^.@]+)*@([^.@]+\\.)+([^.@]+)")) {
                throw new ValidatorException("Merci de saisir une adresse mail valide");
            }
        } else {
            throw new ValidatorException("Merci de saisir une adresse mail");
        }
    }

    private void validationPassword(String password, String conf_password) throws ValidatorException {
        if (password != null && conf_password != null) {
            if (!password.equals(conf_password)) {
                throw new ValidatorException("Les mots de passe entrés sont différents");
            } else if (password.length() < 4) {
                throw new ValidatorException("Les mots de passe doivent contenir au moins 4 caractères");
            }
        } else {
            throw new ValidatorException("Merci de saisir et confirmer votre mot de passe");
        }
    }

    private void validationPseudo(String pseudo) throws ValidatorException {
        if (pseudo != null && pseudo.length() < 3) {
            throw new ValidatorException("Le nom d'utilisateur doit contenir au moins 3 caractères");
        }
    }

    private void setErreur(String champ, String message) {
        erreurs.put(champ, message);
    }

    private static String getValeurChamp(HttpServletRequest request, String nomChamp) {
        String valeur = request.getParameter(nomChamp);
        return (valeur == null || valeur.trim().length() == 0) ? null : valeur;
    }

    public String getResultat() { return resultat; }
    public Map<String, String> getErreurs() { return erreurs; }
}