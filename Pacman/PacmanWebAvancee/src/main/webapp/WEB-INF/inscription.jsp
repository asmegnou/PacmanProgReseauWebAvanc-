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
	<title>Inscription</title>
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
			<ul class="nav navbar-nav navbar-right">
				<li><a href="${pageContext.request.contextPath}/connexion"><span class="glyphicon glyphicon-log-in"></span> Connexion</a></li>
				<li><a href="${pageContext.request.contextPath}/inscription"><span class="glyphicon glyphicon-menu-hamburger"></span> Inscription</a></li>
			</ul>
		</div>
	</nav>

	<h1>Inscription</h1><br/>
	<form action="inscription" method="post">
		<div class="form-group">
			<label>Nom d'utilisateur*</label>
			<input type="text" class="form-control" value="<c:out value="${utilisateur.pseudo}"/>" name="pseudo" placeholder="Pseudo ..." required/>
			<span style="color:red;">${form.erreurs['pseudo']}</span>
		</div><br/>
		<div class="form-group">
			<label>Email*</label>
			<input type="email" class="form-control" value="<c:out value="${utilisateur.email}"/>" name="email" placeholder="Adresse mail" required/>
			<span style="color:red;">${form.erreurs['email']}</span>
		</div><br/>
		<div class="form-group">
			<label>Mot de passe*</label>
			<input type="password" class="form-control" name="password" required/>
			<span style="color:red;">${form.erreurs['password']}</span>
		</div><br/>
		<div class="form-group">
			<label>Confirmation mot de passe*</label>
			<input type="password" class="form-control" name="conf_password" required/>
			<span style="color:red;">${form.erreurs['conf_password']}</span>
		</div><br/>
		<div class="form-group">
			<button class="btn btn-primary" type="submit">Inscription</button>
		</div>
		<p class="${empty form.erreurs ? 'alert alert-success' : 'alert alert-danger'}" role="alert">${form.resultat}</p>
		<div class="form-group">
			<label>Vous avez déjà un compte ?</label>
			<a href="${pageContext.request.contextPath}/connexion"><label>Connectez-vous maintenant</label></a>
		</div>
	</form>
</div>
</body>
</html>