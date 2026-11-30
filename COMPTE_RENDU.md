# Compte rendu — TP API REST sécurisée (Spring Boot)

> Modèle à compléter avant la remise. Masquez tous les secrets (mots de passe,
> clé JWT, tokens) dans les captures et les extraits de logs conservés ici.

## 1. Environnement de travail

- Java : (version, `java --version`)
- Maven : (version, `mvn --version`)
- PostgreSQL : (version)
- Système d'exploitation : (ex. Windows 11)

## 2. Choix de conception

- Organisation des couches (controller / service / repository / DTO)
- Stratégie de validation retenue (section IV.2 et `validation/FieldValidator.java`)
- Gestion du conflit d'email (409) et distinction avec les autres violations d'intégrité
- Choix de sécurité : HS256, TTL, absence de révocation (voir README section 8)

## 3. Difficultés rencontrées et solutions

(à completer : par ex. normalisation de l'email, précision du prix en `BigDecimal`, etc.)

## 4. Preuves de fonctionnement (captures à joindre, secrets masqués)

- [ ] Démarrage de l'application en profil `tp` (connexion PostgreSQL réussie)
- [ ] Initialisation du premier ADMIN (profil `bootstrap`) puis redémarrage en `tp` seul
- [ ] Inscription publique → rôle `USER` renvoyé
- [ ] Connexion → `accessToken` reçu (masqué dans la capture)
- [ ] Accès `GET /api/products` avec USER : 200 ; `POST /api/products` avec USER : 403
- [ ] CRUD produits complet avec ADMIN (201/200/200/204 puis 404 après suppression)
- [ ] CRUD utilisateurs complet avec ADMIN
- [ ] Erreur de validation (400 avec `errors`)
- [ ] Conflit d'email (409)
- [ ] Token absent / invalide / expiré (401)
- [ ] Rôle insuffisant (403)
- [ ] Swagger UI accessible sans token, bouton Authorize fonctionnel

## 5. Résultats des tests automatisés

```
(coller ici la sortie résumée de `mvn test`, sans secret)
```

## 6. Barème — auto-évaluation

| Domaine                       | Points max | Auto-évaluation |
|--------------------------------|-----------:|-----------------:|
| Authentification et sécurité   | 4          |                  |
| CRUD des produits               | 3          |                  |
| CRUD des utilisateurs           | 3          |                  |
| Swagger et authentification     | 3          |                  |
| PostgreSQL                      | 2          |                  |
| Architecture et qualité         | 1          |                  |
| Validation et erreurs           | 2          |                  |
| Tests et README                 | 2          |                  |
| **Total**                       | **20**     |                  |
