<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.1/css/bootstrap.min.css">
    <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.5.1/jquery.min.js"></script>
    <script src="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.1/js/bootstrap.min.js"></script>
    <style>
        body { padding-top: 70px; }
        table.table th { background-color: #4CAF50; color: white; }
    </style>
    <title>Pacman</title>
</head>
<body>
<div class="container">

    <nav class="navbar navbar-default">
        <div class="container-fluid">
            <div class="navbar-header">
                <a class="navbar-brand" href="${pageContext.request.contextPath}/index">Pacman</a>
            </div>
            <c:if test="${empty sessionScope.sessionUtilisateur}">
                <ul class="nav navbar-nav navbar-right">
                    <li><a href="${pageContext.request.contextPath}/connexion"><span class="glyphicon glyphicon-log-in"></span> Connexion</a></li>
                    <li><a href="${pageContext.request.contextPath}/inscription"><span class="glyphicon glyphicon-menu-hamburger"></span> Inscription</a></li>
                </ul>
            </c:if>
            <c:if test="${!empty sessionScope.sessionUtilisateur}">
                <ul class="nav navbar-nav navbar-right">
                    <li><a href="${pageContext.request.contextPath}/accueil"><span class="glyphicon glyphicon-user"></span> ${sessionScope.sessionUtilisateur.pseudo}</a></li>
                    <li><a href="${pageContext.request.contextPath}/deconnexion"><span class="glyphicon glyphicon-log-out"></span> Déconnexion</a></li>
                </ul>
            </c:if>
        </div>
    </nav>

    <h1>Top 10 parties jouées</h1>
    <table class="table table-striped">
        <thead>
        <tr>
            <th>Classement</th>
            <th>Joueur</th>
            <th>Score obtenu</th>
            <th>Date de la partie</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="part" items="${partie}" varStatus="status">
            <tr>
                <td>N° <c:out value="${status.count}"/></td>
                <td><c:out value="${part.joueur}"/></td>
                <td><c:out value="${part.score}"/></td>
                <td><c:out value="${part.date}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</body>
</html>