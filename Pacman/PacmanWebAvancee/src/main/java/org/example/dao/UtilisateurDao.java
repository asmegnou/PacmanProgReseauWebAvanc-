package org.example.dao;

import org.example.beans.Utilisateur;

public interface UtilisateurDao {
    String TABLE_UTILISATEUR = "utilisateur";
    String COLONNE_ID = "id";
    String COLONNE_EMAIL = "email";
    String COLONNE_PASSWORD = "password";
    String COLONNE_PSEUDO = "pseudo";
    String COLONNE_DATE_INS = "date_inscription";
    String COLONNE_MDP_HACHE = "mdp_hache"; // ✅ hashage

    void inserer(Utilisateur utilisateur) throws DAOException;
    Utilisateur trouver(String identifiant) throws DAOException;
    void supprimerCompte(String identifiant) throws DAOException;
    void modifierCompte(Utilisateur utilisateur) throws DAOException;
    Utilisateur verifier(String pseudo, String motDePasse) throws DAOException;
}