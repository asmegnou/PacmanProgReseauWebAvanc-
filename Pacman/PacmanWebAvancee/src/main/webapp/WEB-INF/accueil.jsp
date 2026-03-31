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
		.table>thead>tr>th { background-color: #4CAF50; color: white; }
		.btn-primary { background-color: #4CAF50; border-color: #4CAF50; }
	</style>
	<title>Accueil</title>
</head>
<body>
<div class="container">
	<nav class="navbar navbar-default">
		<div class="container-fluid">
			<div class="navbar-header">
				<a class="navbar-brand" href="${pageContext.request.contextPath}/index">Pacman</a>
			</div>
			<ul class="nav navbar-nav">
				<li><a href="${pageContext.request.contextPath}/index"><span class="glyphicon glyphicon-home"></span> Home</a></li>
			</ul>
			<c:if test="${!empty sessionScope.sessionUtilisateur}">
				<ul class="nav navbar-nav navbar-right">
					<li><a href="${pageContext.request.contextPath}/accueil"><span class="glyphicon glyphicon-user"></span> ${sessionScope.sessionUtilisateur.pseudo}</a></li>
					<li><a href="${pageContext.request.contextPath}/deconnexion"><span class="glyphicon glyphicon-log-out"></span> Déconnexion</a></li>
				</ul>
			</c:if>
		</div>
	</nav>

	<h2>Historique de mes parties jouées</h2><br/>
	<table class="table table-striped">
		<thead>
		<tr>
			<th>Joueur</th>
			<th>Score obtenu</th>
			<th>Date de la partie</th>
		</tr>
		</thead>
		<tbody>
		<c:forEach var="p" items="${partie}">
			<tr>
				<td><c:out value="${p.joueur}"/></td>
				<td><c:out value="${p.score}"/></td>
				<td><c:out value="${p.date}"/></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>

	<br/>
	<p>
		<a href="${pageContext.request.contextPath}/modification">
			<span class="glyphicon glyphicon-edit"></span> Modifier mes informations
		</a>
	</p>
	<p>
		<a href="${pageContext.request.contextPath}/supprimer"
		   class="btn btn-danger"
		   onclick="return confirm('Voulez-vous supprimer définitivement votre profil ?');">
			<span class="glyphicon glyphicon-remove"></span> Supprimer mon compte
		</a>
	</p>
</div>
</body>
</html>