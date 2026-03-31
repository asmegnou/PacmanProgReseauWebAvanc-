package org.example.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DAOFactoryImpl extends  DAOFactory{
    private String url;
    private String username;
    private String password;

    public DAOFactoryImpl(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DAOConfigurationException(e);
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    @Override
    public UtilisateurDao getUtilisateurDao() {
        return new UtilisateurDaoImpl(this);
    }


    @Override
    public PartieDao getPartieDao() {
        return new PartieDaoImpl(this);
    }

}
