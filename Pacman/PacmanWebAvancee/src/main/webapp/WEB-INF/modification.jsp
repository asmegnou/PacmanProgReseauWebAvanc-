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
		.btn-primary { background-color: #4CAF50; border-color: #4CAF50; }
	</style>
	<title>Modification</title>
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

	<h1>Modifier mon profil</h1><br/>
	<form action="modification" method="post">
		<div class="form-group">
			<label>Nom d'utilisateur</label>
			<input type="text" class="form-control" value="<c:out value="${sessionScope.sessionUtilisateur.pseudo}"/>" name="new_pseudo" required/>
			<span style="color:red;">${form.erreurs['new_pseudo']}</span>
		</div><br/>
		<div class="form-group">
			<label>E-mail</label>
			<input type="email" class="form-control" value="<c:out value="${sessionScope.sessionUtilisateur.email}"/>" name="new_email" required/>
			<span style="color:red;">${form.erreurs['new_email']}</span>
		</div><br/>
		<div class="form-group">
			<label>Nouveau mot de passe</label>
			<input type="password" class="form-control" name="new_password" required/>
			<span style="color:red;">${form.erreurs['new_password']}</span>
		</div><br/>
		<div class="form-group">
			<label>Confirmation nouveau mot de passe</label>
			<input type="password" class="form-control" name="conf_new_password" required/>
			<span style="color:red;">${form.erreurs['conf_new_password']}</span>
		</div><br/>
		<div class="form-group">
			<button class="btn btn-primary" type="submit"
					onclick="return confirm('Voulez-vous modifier votre profil ?');">Modifier</button>
		</div>
		<p class="${empty form.erreurs ? 'alert alert-success' : 'alert alert-danger'}" role="alert">${form.resultat}</p>
	</form>
</div>
</body>
</html>