# Audit du projet E-commerce_project par rapport au sujet ISI

## Etat du ZIP initial

Le ZIP contenait deja une implementation avancee et les principaux livrables techniques :

- Spring Boot 3.3.5, Java 21, Maven, Spring Web, Spring Security, Spring Data JPA, Validation, PostgreSQL, JJWT 0.12.6 et springdoc 2.6.0.
- Entites `User` et `Product`, enum `Role`, DTO de requete/reponse, repositories, services et controleurs.
- Routes `/api/auth/register`, `/api/auth/login`, CRUD `/api/users` et `/api/products`.
- BCrypt, JWT HS256, filtre stateless, relecture du role courant depuis PostgreSQL, handlers JSON 401/403.
- Profil `tp` avec `ddl-auto: update`, profil `bootstrap`, Swagger bearerAuth.
- Tests unitaires et tests d'integration, dont une suite PostgreSQL distincte via `TEST_DB_*`.

## Corrections apportees dans cette version

1. **Chargement de l'environnement** : ajout de `.env` sans secret et de `scripts/load-env.ps1`. Le README explique comment copier puis charger le fichier. Spring Boot ne charge pas `.env` de lui-meme.
2. **Protection des secrets** : suppression du `.env` local qui etait present dans l'archive initiale. Correction de `.gitignore` pour ignorer `.env` et tous les fichiers `.env.*`, sauf `.env`.
3. **Cle JWT** : correction de la commande PowerShell du README pour utiliser `RandomNumberGenerator` et non `Get-Random`, qui n'est pas un generateur cryptographique adapte.
4. **PUT utilisateur** : le DTO distingue maintenant `password` omis (conserver le hash) de `password: null` (400). Un test unitaire couvre ce cas et verifie qu'aucune donnee n'est modifiee.
5. **Bootstrap ADMIN** : si l'email choisi est deja pris alors qu'aucun ADMIN n'existe, ou si les donnees bootstrap sont invalides, l'initialisation echoue maintenant explicitement au lieu de laisser le serveur continuer silencieusement.

## Fonctionnalites presentes dans le code

| Exigence du sujet | Constat dans le code |
|---|---|
| Inscription publique, role USER impose | Presente |
| Connexion email/mot de passe et JWT | Presente |
| BCrypt a la creation / modification | Presente |
| JWT HS256, sujet ID, iat, exp, cle externe >= 32 octets | Presente |
| Session stateless, CSRF desactive, pas de Basic/form login | Presente |
| Role actuel recharge depuis la base a chaque requete | Presente |
| CRUD produits USER lecture / ADMIN ecriture | Present |
| CRUD utilisateurs ADMIN uniquement | Present |
| DTO sans mot de passe ni hash | Present |
| Validation noms, emails, password, role, description, prix | Presente |
| Contrainte unique email et conflit 409 cible | Presente |
| Erreurs JSON 400/401/403/404/409 | Presente |
| Swagger public avec bearerAuth | Present |
| Bootstrap du premier ADMIN sans endpoint public | Present |
| Tests unitaires et integration PostgreSQL | Presents dans les sources |

## Points a verifier sur la machine de demonstration

- Creer `tp_rest` et `tp_rest_test`, avec `tp_api` proprietaire et non-superutilisateur.
- Charger `.env` dans le terminal avant `mvn spring-boot:run`.
- Verifier que `DB_URL` commence par `jdbc:postgresql://` et pointe vers `tp_rest`.
- Executer les tests avec `TEST_DB_URL` pointant vers `tp_rest_test` (jamais vers la base de demonstration).
- Executer le parcours Swagger du sujet avec un compte USER puis ADMIN.
- Verifier le schema PostgreSQL reel : `ddl-auto=update` conserve les donnees mais ne remplace pas des migrations et ne corrige pas necessairement les contraintes existantes.

## Limite de validation de cette livraison

Le code a ete audite et corrige statiquement. La compilation Maven et les tests ne sont pas declares comme executes ici : l'environnement de travail ne dispose pas de la commande `mvn` et ne contient pas de serveur PostgreSQL. Sur votre PC, lancez `mvn clean test` apres avoir configure les variables `TEST_DB_*`, puis `mvn spring-boot:run` apres avoir charge les variables de demonstration.
