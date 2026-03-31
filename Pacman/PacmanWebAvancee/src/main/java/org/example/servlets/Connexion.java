package org.example.servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.example.beans.Utilisateur;
import org.example.dao.DAOFactory;
import org.example.dao.UtilisateurDao;
import org.example.forms.CredentialsValidator;

public class Connexion extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String ATT_SESSION_UTILISATEUR = "sessionUtilisateur";
    private static final String CONF_DAO_FACTORY = "daoFactory";
    private static final String ATT_FORM = "form";
    private static final String ATT_UTILISATEUR = "utilisateur";
    private static final String VUE = "/WEB-INF/connexion.jsp";

    private UtilisateurDao utilisateurDao;

    public void init() throws ServletException {
        this.utilisateurDao = ((DAOFactory) getServletContext().getAttribute(CONF_DAO_FACTORY)).getUtilisateurDao();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute(ATT_SESSION_UTILISATEUR) == null) {
            this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/accueil");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        CredentialsValidator form = new CredentialsValidator(utilisateurDao);
        Utilisateur utilisateur = form.connexionUtilisateur(request);
        HttpSession session = request.getSession();
        request.setAttribute(ATT_FORM, form);
        request.setAttribute(ATT_UTILISATEUR, utilisateur);

        if (form.getErreurs().isEmpty()) {
            session.setAttribute(ATT_SESSION_UTILISATEUR, utilisateur);
            response.sendRedirect(request.getContextPath() + "/accueil");
        } else {
            session.setAttribute(ATT_SESSION_UTILISATEUR, null);
            this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
        }
    }
}