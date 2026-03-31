package org.example.dao;

import org.example.beans.Partie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PartieDaoImpl implements PartieDao {

    private DAOFactory daoFactory;
    private static final String SQL_GET_PARTIES = "SELECT * FROM partie WHERE pseudo=? ORDER BY date DESC";
    private static final String SQL_SELECTTOP10 = "SELECT pseudo, id, score, date FROM utilisateur NATURAL JOIN partie ORDER BY score DESC LIMIT 10";
    private static final String SQL_DELETE_PARTI_BY_PSEUDO = "DELETE FROM partie WHERE pseudo=?";
    private static final String SQL_UPDATE_PSEUDO = "UPDATE partie SET pseudo=? WHERE pseudo=?";

    public PartieDaoImpl(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    @Override
    public ArrayList<Partie> getMesParties(String pseudo) {
        Connection connexion = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Partie> parties = new ArrayList<>();

        try {
            connexion = daoFactory.getConnection();
            preparedStatement = DAOUtils.initRequetePreparee(connexion, SQL_GET_PARTIES, false, pseudo);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                parties.add(map(resultSet));
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        } finally {
            DAOUtils.fermeturesSilencieuses(resultSet, preparedStatement, connexion);
        }
        return parties;
    }

    @Override
    public ArrayList<Partie> getTop10Parties() throws DAOException {
        Connection connexion = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        ArrayList<Partie> top10 = new ArrayList<>();

        try {
            connexion = daoFactory.getConnection();
            preparedStatement = DAOUtils.initRequetePreparee(connexion, SQL_SELECTTOP10, false);
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                top10.add(map(resultSet));
            }
        } catch (SQLException e) {
            throw new DAOException(e);
        } finally {
            DAOUtils.fermeturesSilencieuses(resultSet, preparedStatement, connexion);
        }
        return top10;
    }

    @Override
    public void deleteByPseudo(String pseudo) throws DAOException {
        Connection connexion = null;
        PreparedStatement preparedStatement = null;

        try {
            connexion = daoFactory.getConnection();
            preparedStatement = DAOUtils.initRequetePreparee(connexion, SQL_DELETE_PARTI_BY_PSEUDO, false, pseudo);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(e);
        } finally {
            DAOUtils.fermeturesSilencieuses(preparedStatement, connexion);
        }
    }

    @Override
    public void updatePseudo(String pseudo, String newPseudo) throws DAOException {
        Connection connexion = null;
        PreparedStatement preparedStatement = null;

        try {
            connexion = daoFactory.getConnection();
            preparedStatement = DAOUtils.initRequetePreparee(connexion, SQL_UPDATE_PSEUDO, false, newPseudo, pseudo);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException(e);
        } finally {
            DAOUtils.fermeturesSilencieuses(preparedStatement, connexion);
        }
    }

    private Partie map(ResultSet resultSet) throws SQLException {
        Partie partie = new Partie();
        partie.setId(resultSet.getLong(COLONNE_ID));
        partie.setScore(resultSet.getInt(COLONNE_SCORE));
        partie.setJoueur(resultSet.getString(COLONNE_JOUEUR));
        partie.setDate(resultSet.getTimestamp(COLONNE_DATE));
        return partie;
    }
}