package org.example.servlets;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.example.beans.Partie;
import org.example.beans.Utilisateur;
import org.example.dao.DAOFactory;
import org.example.dao.PartieDao;

public class Accueil extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String ATT_SESSION_UTILISATEUR = "sessionUtilisateur";
    private static final String CONF_DAO_FACTORY = "daoFactory";
    private static final String ATT_PARTIES = "partie";
    private static final String VUE = "/WEB-INF/accueil.jsp";

    private PartieDao partieDao;

    public void init() throws ServletException {
        this.partieDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getPartieDao();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute(ATT_SESSION_UTILISATEUR) == null) {
            response.sendRedirect(request.getContextPath() + "/connexion");
        } else {
            String pseudo = ((Utilisateur) session.getAttribute(ATT_SESSION_UTILISATEUR)).getPseudo();
            List<Partie> parties = partieDao.getMesParties(pseudo);
            request.setAttribute(ATT_PARTIES, parties);
            this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {}
}