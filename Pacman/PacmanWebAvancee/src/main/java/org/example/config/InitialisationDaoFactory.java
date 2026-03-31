package org.example.config;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import org.example.constants.BaseDeDonnesConf;
import org.example.dao.DAOFactory;
import org.example.dao.DAOFactoryImpl;

public class InitialisationDaoFactory implements ServletContextListener {
    private static final String ATT_DAO_FACTORY = "daoFactory";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String url = BaseDeDonnesConf.url + "/" + BaseDeDonnesConf.dataBaseName;
        String username = BaseDeDonnesConf.login;
        String password = BaseDeDonnesConf.password;

        // Crée la DAOFactoryImpl et la met dans le ServletContext
        DAOFactory daoFactory = new DAOFactoryImpl(url, username, password);
        event.getServletContext().setAttribute(ATT_DAO_FACTORY, daoFactory);

        System.out.println("[InitialisationDaoFactory] DAOFactory initialisée !");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
    }
}