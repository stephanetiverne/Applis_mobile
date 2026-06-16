# Backend Express / PostgreSQL

## Installation

1. Installer Node.js si nécessaire.
2. Dans le dossier `backend/`, lancer :
   ```bash
   npm install
   ```
3. Copier `.env.example` en `.env` et compléter `DATABASE_URL`.

## Configuration

### Utiliser Neon / Render avec PostgreSQL

1. Créer une base de données PostgreSQL sur Neon.
2. Récupérer l'URL de connexion :
   ```env
   DATABASE_URL=postgres://username:password@host:5432/mobilefront
   ```
3. Déployer ce backend sur Render :
   - Créer un service web Node.
   - Définir le répertoire de déploiement sur `backend/`.
   - Build command : `npm install`
   - Start command : `node server.js`
   - Ajouter la variable d'environnement `DATABASE_URL`.

## Création de la base de données locale

1. Créer une base PostgreSQL locale si nécessaire.
2. Exécuter le fichier `init.sql` dans la base `mobilefront`.

## Démarrage du serveur

Dans `backend/` :
```bash
node server.js
```

Le serveur démarre sur `http://localhost:3000`.

## Connexion depuis l'application Android

Dans `app/src/main/java/com/example/mobilefront/MainActivity.kt`, remplacez :
```kotlin
private const val BASE_URL = "https://VOTRE_BACKEND.onrender.com"
```

Installez l'app sur votre téléphone et utilisez l'URL publique du backend.
