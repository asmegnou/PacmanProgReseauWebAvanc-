USE Pacman;

-- Ajouter une colonne pour indiquer si le mdp est haché
ALTER TABLE utilisateur
    ADD COLUMN mdp_hache BOOLEAN DEFAULT FALSE;

-- Les anciens mots de passe en clair sont marqués FALSE
-- Lors de la première connexion, le serveur les migrera
-- automatiquement grâce à HashMotDePasse.verifier()
-- qui gère les deux formats (clair et haché).

-- Vérifier
SELECT id, pseudo, password, mdp_hache FROM utilisateur;
