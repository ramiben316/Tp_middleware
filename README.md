# TP1 Spring Boot : API d'annonces (Listings)

Ce projet est une API de petites annonces. On peut créer un compte, publier des annonces, les consulter, les modifier et les supprimer.

Il sert aussi de base aux TP2 (Keycloak, Monitoring, IA, Messaging). Son fichier `docker-compose.yml` crée le réseau `middleware`, que les TP2 utilisent.

L'énoncé complet se trouve dans [`exercise.md`](exercise.md) et les commandes de vérification dans [`docs/verification.md`](docs/verification.md).

## Ce qui est fait

Toute la partie obligatoire est réalisée :

- les comptes utilisateurs ;
- la création, la lecture, la modification et la suppression des annonces ;
- la recherche avec filtres et pagination ;
- les règles d'accès ;
- l'évolution de la base de données (version V2) ;
- le versionnement de l'API et sa documentation ;
- le comptage des annonces créées.

Les étapes bonus (4, 7 et 9) ne sont pas faites.

## Les routes de l'API

| Méthode et route | À quoi elle sert |
|---|---|
| `POST /auth/register` | Créer un compte |
| `GET /auth/me` | Voir l'utilisateur connecté |
| `POST /listings` | Créer une annonce (réponse `201` avec `Location`) |
| `GET /listings/{id}` | Lire une annonce visible |
| `GET /listings?category=SPORTS&maxPrice=400&page=0&size=20` | Chercher des annonces |
| `PUT /listings/{id}` | Remplacer les champs publics V1 d'une annonce |
| `DELETE /listings/{id}` | Supprimer son annonce (réponse `204`) |
| `GET /actuator/metrics/listings.creations` | Voir le nombre d'annonces créées |

Lors d'une modification, le champ `active` est facultatif : s'il est absent, il ne change pas.

### Versions V1 et V2

On choisit la version avec `?version=V1` ou `?version=V2`. Sans précision, c'est la V1.

La V2 ajoute le champ `negotiable`, l'adresse et les coordonnées. Les champs privés ne sont visibles que par le propriétaire de l'annonce.

## Sécurité et règles

- La connexion utilise HTTP Basic, sans session.
- Tout le monde peut lire les annonces visibles.
- Il faut le rôle `SELLER` pour écrire, et seul le propriétaire peut modifier ou supprimer son annonce.
- Un JSON mal écrit ou une valeur d'énumération inconnue donne une erreur `400`.
- Un champ non valide donne une erreur `422`.

## Choix techniques

- Les règles métier sont dans les services. Les contrôleurs s'occupent des requêtes et des réponses HTTP.
- La V1 et la V2 ont des objets de réponse séparés, pour ne pas montrer les données privées.
- Les dates sont arrondies à la microseconde, comme dans PostgreSQL.

## Lancer le projet

Le projet utilise **Spring Boot 4.1.1**, **Java 27** et **PostgreSQL 16**. Les commandes sont prévues pour Linux ou WSL2, avec Bash.

Choisissez une seule des deux méthodes, car elles utilisent le même port (`8080`).

### Avec Docker (recommandé)

Il faut seulement Docker et Docker Compose.

```bash
cd springboot/
docker compose up -d --build
docker compose ps        # attendre l'état "healthy"
curl -fsS http://localhost:8080/actuator/health
```

Après une modification du code, il faut reconstruire l'image (un simple redémarrage ne suffit pas) :

```bash
docker compose up -d --build listings-api
```

Commandes utiles :

```bash
docker compose logs -f listings-api   # voir les logs
docker compose down                   # arrêter
docker compose down -v                # arrêter et effacer la base
```

### Avec Maven sur sa machine

Il faut le JDK 27, Maven 3.9 ou plus, et Docker pour la base de données.

```bash
cd springboot/
docker compose up -d listings-postgres
mvn spring-boot:run
```

## Adresses utiles

| Adresse | Contenu |
|---|---|
| <http://localhost:8080/swagger-ui.html> | Tester l'API dans le navigateur |
| <http://localhost:8080/actuator/health> | Vérifier que l'application fonctionne |
| <http://localhost:8080/v3/api-docs/listings-v1> | Documentation de la V1 |
| <http://localhost:8080/v3/api-docs/listings-v2> | Documentation de la V2 |
| <http://localhost:8082/?pgsql=listings-postgres&username=listings&db=listings> | Voir la base avec Adminer |

La base PostgreSQL est accessible sur `localhost:5435`. Le nom de la base, l'utilisateur et le mot de passe sont `listings` (réglages locaux pour le TP).

Dans Adminer, le serveur est `listings-postgres`, et non `localhost`.

## Vérifier avec Bruno

1. Ouvrir la collection du dossier `bruno/`.
2. Choisir l'environnement `local`.
3. Lancer `Setup - accounts` (une fois pour chaque nouvelle base).
4. Lancer le dossier de l'étape à vérifier : tous les tests doivent être verts.

Si toutes les requêtes répondent `401`, vérifiez l'étape 3. Si Bruno signale un problème avec `{{baseUrl}}`, vérifiez l'étape 2.

## Compiler et tester

La base de données doit être démarrée.

```bash
mvn clean verify
```

Sans Java sur sa machine, on peut lancer Maven dans un conteneur :

```bash
docker compose up -d listings-postgres
docker run --rm --network middleware \
  -e DB_HOST=listings-postgres -e DB_PORT=5432 \
  -v "$PWD":/app -v listings-m2:/root/.m2 -w /app \
  maven:3-eclipse-temurin-27 mvn -B clean verify
```

## Modifier la base de données

La base est gérée par **Liquibase**, qui applique les changements au démarrage.

- Ne jamais modifier un changement déjà appliqué : en ajouter un nouveau.
- Ajouter seulement des tables ou des colonnes, sans renommer ni supprimer.
- Déclarer chaque nouveau fichier dans `db.changelog-master.yaml`, dans le bon ordre.
