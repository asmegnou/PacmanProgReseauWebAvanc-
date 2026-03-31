#!/bin/bash
# ======================================================
# GÉNÉRATION DES CERTIFICATS SSL POUR PACMAN
# ======================================================
# À exécuter UNE SEULE FOIS avant de lancer le serveur.
# Lance ce script depuis la racine du projet SERVEUR :
#   chmod +x generer_ssl.sh
#   ./generer_ssl.sh

set -e

MOT_DE_PASSE="pacman123"
DOSSIER="src/main/resources/ssl"

echo "=== Génération des certificats SSL PacMan ==="

# Créer le dossier ssl si nécessaire
mkdir -p $DOSSIER

# -----------------------------------------------
# 1. Générer le certificat du SERVEUR (keystore)
# -----------------------------------------------
echo "[1/4] Génération du keystore serveur..."
keytool -genkeypair \
  -alias pacman \
  -keyalg RSA \
  -keysize 2048 \
  -validity 365 \
  -keystore $DOSSIER/keystore.jks \
  -storepass $MOT_DE_PASSE \
  -keypass $MOT_DE_PASSE \
  -dname "CN=localhost, OU=PacMan, O=IUT, L=Angers, C=FR" \
  -noprompt

echo "✅ keystore.jks créé"

# -----------------------------------------------
# 2. Exporter le certificat public
# -----------------------------------------------
echo "[2/4] Export du certificat public..."
keytool -exportcert \
  -alias pacman \
  -keystore $DOSSIER/keystore.jks \
  -storepass $MOT_DE_PASSE \
  -file $DOSSIER/pacman.cer

echo "✅ pacman.cer exporté"

# -----------------------------------------------
# 3. Créer le truststore CLIENT
# -----------------------------------------------
echo "[3/4] Création du truststore client..."
keytool -importcert \
  -alias pacman \
  -file $DOSSIER/pacman.cer \
  -keystore $DOSSIER/truststore.jks \
  -storepass $MOT_DE_PASSE \
  -noprompt

echo "✅ truststore.jks créé"

# -----------------------------------------------
# 4. Copier le truststore dans le projet CLIENT
# -----------------------------------------------
echo "[4/4] Copie vers le projet client..."
mkdir -p ../PacManClientRefait/src/main/resources/ssl/
cp $DOSSIER/truststore.jks ../PacManClientRefait/src/main/resources/ssl/

echo ""
echo "=== ✅ Certificats générés avec succès ! ==="
echo ""
echo "Fichiers créés :"
echo "  SERVEUR : $DOSSIER/keystore.jks"
echo "  CLIENT  : ../PacManClientRefait/src/main/resources/ssl/truststore.jks"
echo ""
echo "Mot de passe : $MOT_DE_PASSE"
echo ""
echo "Vous pouvez maintenant lancer le serveur et le client."
