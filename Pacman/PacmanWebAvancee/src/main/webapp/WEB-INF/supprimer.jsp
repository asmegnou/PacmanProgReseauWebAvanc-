<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<link rel="stylesheet" href="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.1/css/bootstrap.min.css">
	<style>
		body { padding-top: 70px; }
	</style>
	<title>Suppression compte</title>
</head>
<body>
<div class="container">
	<nav class="navbar navbar-default">
		<div class="container-fluid">
			<div class="navbar-header">
				<a class="navbar-brand" href="${pageContext.request.contextPath}/index">Pacman</a>
			</div>
			<ul class="nav navbar-nav navbar-right">
				<li><a href="${pageContext.request.contextPath}/connexion"><span class="glyphicon glyphicon-log-in"></span> Connexion</a></li>
				<li><a href="${pageContext.request.contextPath}/inscription"><span class="glyphicon glyphicon-menu-hamburger"></span> Inscription</a></li>
			</ul>
		</div>
	</nav>

	<br/><br/>
	<p class="alert alert-success" role="alert">Compte supprimé avec succès !</p>
	<a href="${pageContext.request.contextPath}/index">Retour à l'accueil</a>
</div>
</body>
</html>