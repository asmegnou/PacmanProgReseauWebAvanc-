package org.example.dao;

import org.example.beans.Partie;
import java.util.ArrayList;

public interface PartieDao {
    String TABLE_PARTIE = "partie";
    String COLONNE_ID = "id";
    String COLONNE_SCORE = "score";
    String COLONNE_DATE = "date";
    String COLONNE_JOUEUR = "pseudo";

    ArrayList<Partie> getTop10Parties() throws DAOException;
    ArrayList<Partie> getMesParties(String pseudo) throws DAOException;
    void deleteByPseudo(String pseudo) throws DAOException;
    void updatePseudo(String pseudo, String newPseudo) throws DAOException;
}