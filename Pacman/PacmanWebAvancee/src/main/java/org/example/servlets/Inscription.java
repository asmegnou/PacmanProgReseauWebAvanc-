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
import org.example.forms.SigningUpValidator;

public class Inscription extends HttpServlet {
    private static final long serialVersionUID = 1L;
    public static final String ATT_UTILISATEUR = "utilisateur";
    public static final String ATT_SESSION_UTILISATEUR = "sessionUtilisateur";
    public static final String ATT_FORM = "form";
    private static final String VUE = "/WEB-INF/inscription.jsp";

    private UtilisateurDao utilisateurDao;

    public void init() throws ServletException {
        this.utilisateurDao = ((DAOFactory) getServletContext().getAttribute("daoFactory")).getUtilisateurDao();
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
        SigningUpValidator form = new SigningUpValidator(utilisateurDao);
        Utilisateur utilisateur = form.inscriptionUtilisateur(request);
        request.setAttribute(ATT_FORM, form);
        request.setAttribute(ATT_UTILISATEUR, utilisateur);
        this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
    }
}