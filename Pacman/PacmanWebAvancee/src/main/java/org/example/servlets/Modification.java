package org.example.servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.example.beans.Utilisateur;
import org.example.dao.DAOFactory;
import org.example.dao.PartieDao;
import org.example.dao.UtilisateurDao;
import org.example.forms.UserUpdateValidator;
import org.example.forms.ValidatorException;

public class Modification extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String ATT_FORM = "form";
    private static final String VUE = "/WEB-INF/modification.jsp";
    private static final String ATT_SESSION_UTILISATEUR = "sessionUtilisateur";

    private UtilisateurDao utilisateurDao;
    private PartieDao partieDao;

    public void init() throws ServletException {
        DAOFactory daoFactory = (DAOFactory) getServletContext().getAttribute("daoFactory");
        this.utilisateurDao = daoFactory.getUtilisateurDao();
        this.partieDao = daoFactory.getPartieDao();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute(ATT_SESSION_UTILISATEUR) == null) {
            response.sendRedirect(request.getContextPath() + "/connexion");
        } else {
            this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        UserUpdateValidator form = new UserUpdateValidator(utilisateurDao);
        Utilisateur utilisateur = (Utilisateur) session.getAttribute(ATT_SESSION_UTILISATEUR);
        Utilisateur newUtilisateur = null;

        try {
            newUtilisateur = form.modificationCompte(utilisateur, request);
            if (!utilisateur.getPseudo().equals(newUtilisateur.getPseudo())) {
                partieDao.updatePseudo(utilisateur.getPseudo(), newUtilisateur.getPseudo());
            }
        } catch (ValidatorException e) {
            e.printStackTrace();
        }

        session.setAttribute(ATT_SESSION_UTILISATEUR, newUtilisateur);
        request.setAttribute(ATT_FORM, form);
        this.getServletContext().getRequestDispatcher(VUE).forward(request, response);
    }
}