package org.example.forms;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.example.beans.Utilisateur;
import org.example.dao.UtilisateurDao;

public class UserUpdateValidator {
    private static final String CHAMP_NEW_PSEUDO = "new_pseudo";
    public static final String CHAMP_NEW_EMAIL = "new_email";
    public static final String CHAMP_NEW_PASSWORD = "new_password";
    public static final String CHAMP_CONF_NEW_PASSWORD = "conf_new_password";

    private String resultat;
    private Map<String, String> erreurs = new HashMap<>();
    private UtilisateurDao utilisateurDao;
    private Utilisateur utilisateurCourant; // ajout

    public UserUpdateValidator(UtilisateurDao utilisateurDao) {
        this.utilisateurDao = utilisateurDao;
    }

    public Utilisateur modificationCompte(Utilisateur utilisateur, HttpServletRequest request) throws ValidatorException {
        this.utilisateurCourant = utilisateur; // sauvegarde l'utilisateur courant

        String new_pseudo = getValeurChamp(request, CHAMP_NEW_PSEUDO);
        String new_email = getValeurChamp(request, CHAMP_NEW_EMAIL);
        String new_password = getValeurChamp(request, CHAMP_NEW_PASSWORD);
        String new_conf_password = getValeurChamp(request, CHAMP_CONF_NEW_PASSWORD);

        Utilisateur newUtilisateur = new Utilisateur();
        newUtilisateur.setId(utilisateur.getId());
        newUtilisateur.setPseudo(utilisateur.getPseudo());
        newUtilisateur.setEmail(utilisateur.getEmail());
        newUtilisateur.setPassword(utilisateur.getPassword());
        newUtilisateur.setMdp_hache(utilisateur.isMdp_hache());

        if (new_pseudo != null && !new_pseudo.isEmpty()) {
            try {
                validationNewPseudo(new_pseudo);
            } catch (ValidatorException e) {
                erreurs.put(CHAMP_NEW_PSEUDO, e.getMessage());
            }
            newUtilisateur.setPseudo(new_pseudo);
        }

        if (new_email != null && !new_email.isEmpty()) {
            try {
                validationNewEmail(new_email);
            } catch (ValidatorException e) {
                erreurs.put(CHAMP_NEW_EMAIL, e.getMessage());
            }
            newUtilisateur.setEmail(new_email);
        }

        if (new_password != null && new_conf_password != null) {
            try {
                validation_new_password(new_password);
            } catch (ValidatorException e) {
                erreurs.put(CHAMP_NEW_PASSWORD, e.getMessage());
            }
            try {
                validation_conf_new_password(new_conf_password, new_password);
            } catch (ValidatorException e) {
                erreurs.put(CHAMP_CONF_NEW_PASSWORD, e.getMessage());
            }
            // ✅ Mot de passe en clair — modifierCompte() le hachera
            newUtilisateur.setPassword(new_password);
            newUtilisateur.setMdp_hache(false);
        }

        if (erreurs.isEmpty()) {
            utilisateurDao.modifierCompte(newUtilisateur);
            resultat = "Modification effectuée avec succès";
            return newUtilisateur;
        }

        resultat = "Modification échouée, merci de réessayer";
        return utilisateur;
    }

    private void validationNewEmail(String new_email) throws ValidatorException {
        if (new_email != null) {
            if (!new_email.matches("([^.@]+)(\\.[^.@]+)*@([^.@]+\\.)+([^.@]+)")) {
                throw new ValidatorException("Merci de saisir une adresse mail valide");
            }
            // Vérifier que l'email n'est pas utilisé par un AUTRE utilisateur
            Utilisateur existant = utilisateurDao.trouver(new_email);
            if (existant != null && !existant.getId().equals(utilisateurCourant.getId())) {
                throw new ValidatorException("Cette adresse mail est déjà utilisée");
            }
        } else {
            throw new ValidatorException("Merci de saisir une adresse mail");
        }
    }

    private void validation_conf_new_password(String conf, String password) throws ValidatorException {
        if (!conf.contentEquals(password)) {
            throw new ValidatorException("La confirmation doit être identique au nouveau mot de passe");
        }
    }

    private void validation_new_password(String password) throws ValidatorException {
        if (password.length() < 4) {
            throw new ValidatorException("Le nouveau mot de passe doit contenir au moins 4 caractères");
        }
    }

    private void validationNewPseudo(String new_pseudo) throws ValidatorException {
        if (new_pseudo.length() < 3) {
            throw new ValidatorException("Le pseudo doit contenir au moins 3 caractères");
        }
        Utilisateur existant = utilisateurDao.trouver(new_pseudo);
        // Pas d'erreur si c'est le même utilisateur qui garde son pseudo
        if (existant != null && !existant.getId().equals(utilisateurCourant.getId())) {
            throw new ValidatorException("Ce pseudo est déjà utilisé");
        }
    }

    private static String getValeurChamp(HttpServletRequest request, String nomChamp) {
        String valeur = request.getParameter(nomChamp);
        return (valeur == null || valeur.trim().length() == 0) ? null : valeur;
    }

    public String getResultat() { return resultat; }
    public Map<String, String> getErreurs() { return erreurs; }
}