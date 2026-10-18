# ProductivityTracker Backend

Backend REST de suivi de productivité développé avec Java et Spring Boot.

## Technologies

- Java et Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Swagger / OpenAPI
- Docker (construction de l'image via le Dockerfile fourni)

## Fonctionnalités

- Gestion des groupes d'activités
- Création, consultation, modification et suppression d'activités
- Analyse d'activités à partir de texte libre
- Statistiques quotidiennes, hebdomadaires et mensuelles
- Documentation interactive de l'API avec Swagger

## Architecture

Le backend suit une architecture en couches :

- `controller` : endpoints REST
- `service` : logique métier
- `repository` : accès aux données
- `model` : entités métier
- `dto` : objets d'échange avec l'API
- `config` : configuration de l'application

## Configuration

La configuration de la base de données utilise des variables d'environnement :

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

Aucun identifiant de base de données ne doit être enregistré dans le dépôt.

## API

Les endpoints principaux concernent les groupes et les activités :

- `/api/groups`
- `/api/activities`

La disponibilité de Swagger dépend de la configuration effective du projet.

## Sécurité

Ce dépôt de portfolio ne doit contenir aucun secret, identifiant privé, donnée personnelle ou configuration confidentielle d'un environnement de production.

Les configurations d'infrastructure et de déploiement seront ajoutées séparément sous forme de fichiers de démonstration, après vérification.

---

Backend Java / Spring Boot — projet de portfolio.
