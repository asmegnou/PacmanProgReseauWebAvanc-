package org.example.dao;

import org.example.constants.BaseDeDonnesConf;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class DAOFactory {




    public abstract Connection getConnection() throws SQLException;

    public abstract UtilisateurDao getUtilisateurDao();
    public abstract PartieDao getPartieDao();
}