# AI Tracker

Application web générique de suivi du temps : activités quotidiennes, catégories, statistiques, historique et analyse IA facultative avec Groq.

## Fonctionnalités

- Journal par date avec création, modification et suppression d’activités
- Durées en minutes, notes facultatives, importance et type positif/négatif
- Catégories personnalisables avec couleurs
- Statistiques sur 7 jours, 30 jours ou 12 mois
- Graphiques d’évolution et de répartition par catégorie
- Historique avec recherche et filtres
- Analyse IA standard : résumé, observations, recommandations et prochaines actions
- Aucun écran de connexion ni identifiant codé en dur
- Aucun système de score, bonus, sanction ou règle métier cachée

L’analyse IA utilise uniquement les noms, dates, durées, types et catégories. Les notes ne sont pas envoyées à Groq. Une erreur du service IA est affichée clairement, sans générer de faux résultat de secours.

## Stack

- **Frontend :** Next.js, React, TypeScript, Tailwind CSS, Recharts
- **Backend :** Java 17, Spring Boot, Spring Data JPA
- **Base de données :** PostgreSQL 16
- **IA :** Groq, appelé exclusivement depuis une route serveur Next.js
- **Exécution :** Docker Compose avec healthchecks et volume PostgreSQL persistant

## Démarrage rapide avec Docker

### Prérequis

- Docker Desktop ou Docker Engine avec Docker Compose v2

### 1. Configurer l’environnement

```bash
cp .env.example .env
```

Sous Windows PowerShell :

```powershell
Copy-Item .env.example .env
```

Renseigner au minimum dans `.env` :

```dotenv
POSTGRES_PASSWORD=un-mot-de-passe-local-unique
GROQ_API_KEY=votre-cle-groq
```

Le fichier `.env` est ignoré par Git. La clé Groq n’est jamais exposée au navigateur.

### 2. Construire et démarrer

```bash
docker compose up --build -d
```

### 3. Ouvrir l’application

- Application : http://localhost:3000
- API backend : http://localhost:8080/api
- Documentation Swagger : http://localhost:8080/swagger-ui.html
- Santé du backend : http://localhost:8080/actuator/health
- Santé du frontend : http://localhost:3000/api/health

### Commandes utiles

```bash
# Voir l’état des conteneurs
docker compose ps

# Suivre les journaux
docker compose logs -f

# Arrêter les services sans supprimer les données
docker compose down

# Arrêter et supprimer aussi le volume de données (action destructive)
docker compose down -v
```

## Structure

```text
AI-Tracker/
├── frontend/                 # Interface Next.js et route serveur Groq
├── src/main/java/            # API Spring Boot
├── src/main/resources/       # Configuration du backend
├── src/test/                 # Tests du backend
├── docker-compose.yml        # PostgreSQL + backend + frontend
├── Dockerfile                # Image backend multi-étapes
└── .env.example              # Configuration à copier, sans secret
```

## Variables d’environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `POSTGRES_DB` | Nom de la base | `ai_tracker` |
| `POSTGRES_USER` | Utilisateur PostgreSQL | `ai_tracker` |
| `POSTGRES_PASSWORD` | Mot de passe PostgreSQL | obligatoire |
| `GROQ_API_KEY` | Clé serveur pour l’analyse IA | facultative (active l’IA) |
| `GROQ_MODEL` | Modèle Groq | `openai/gpt-oss-120b` |
| `FRONTEND_PORT` | Port HTTP du frontend | `3000` |
| `BACKEND_PORT` | Port HTTP du backend | `8080` |
| `CORS_ALLOWED_ORIGINS` | Origines autorisées pour l’API directe | `http://localhost:3000` |
| `APP_TIMEZONE` | Fuseau de l’application | `Europe/Paris` |

## API principale

- `GET/POST /api/groups`
- `PUT/DELETE /api/groups/{id}`
- `GET/POST /api/activities`
- `PUT/DELETE /api/activities/{id}`
- `GET /api/activities/date/{date}`
- `GET /api/activities/stats/custom?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`
- `GET /api/activities/history?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`

L’import texte accepte notamment `90min Lecture`, `1h30 Réunion` et `2h Sport` via `POST /api/activities/parse` avec le type de contenu `text/plain`. Les activités importées utilisent la catégorie `Divers` si elle existe, sinon la première catégorie disponible.

## Vérifications locales

```bash
# Frontend
cd frontend
npm ci
npm run typecheck
npm run build

# Backend (Docker doit être disponible pour Testcontainers)
./mvnw test
```

Sous Windows, utiliser `./mvnw.cmd test`.

## Sécurité et utilisation

Cette version est prévue pour une utilisation locale ou sur un réseau de confiance. Elle ne contient volontairement pas de faux mécanisme de connexion. Avant une exposition publique ou un usage multi-utilisateur, ajouter une authentification réelle côté serveur, une isolation des données par utilisateur et des restrictions réseau adaptées.

Les données PostgreSQL sont conservées dans le volume `postgres_data`. La configuration JPA utilise `update`, et non `create-drop`, afin de ne pas recréer la base à chaque redémarrage.
