# SmartAssurance - Tests fonctionnels Selenium

Tests de bout en bout du site SmartAssurance (React + Spring Boot).
Java 17, JUnit 5, Selenium 4.29, Page Object Model.

## Prérequis

- JDK 17 ou plus, Google Chrome. Selenium Manager télécharge le bon chromedriver (accès Internet au premier lancement).
- Ollama démarré avec le modèle `llama3.1:8b` : le backend l'interroge à chaque création de demande.
- Le backend et le frontend démarrés, chacun dans son terminal.

**Backend** (http://localhost:8080), dans `SmartAssurance-PFA-Backend` :

```powershell
# Recommandé : base H2 en mémoire, vide à chaque démarrage
.\mvnw.cmd spring-boot:test-run
```

**Frontend** (http://localhost:5173), dans `SmartAssurance-PFA-Frontend` :

```powershell
npm run dev
```

> **Attention avec `spring-boot:run`** : le backend utilise alors la base Railway partagée. Chaque exécution y
> laisse des factures, demandes et comptes de test (`SEL-...`, `sel_...`), car l'API n'a pas de suppression.

## Lancement

```powershell
.\mvnw.cmd test                      # toute la suite, sans fenêtre
.\mvnw.cmd test "-Dheadless=false"   # avec les navigateurs visibles
.\mvnw.cmd test "-Dtest=LoginTest"   # une seule classe
```

| Option | Défaut | Rôle |
|---|---|---|
| `-DbaseUrl` | `http://localhost:5173` | adresse du frontend |
| `-DapiUrl` | `http://localhost:8080/api` | API utilisée pour préparer les données |
| `-Dheadless` | `true` | masquer les navigateurs |
| `-DdemandeTimeout` | `300` | attente maximale (s) d'une création de demande |

En cas d'échec, une capture d'écran est enregistrée dans `target/screenshots`.

Les classes s'exécutent en parallèle (3 navigateurs). Surefire peut alors répartir les tests sous le mauvais nom
de classe dans la console ; le total, lui, est exact.

## Comptes de démonstration

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| admin | admin123 | ADMIN |
| gestionnaire | gestion123 | GESTIONNAIRE |
| client | client123 | CLIENT |

## Parcours couverts (43 tests)

| # | Fonctionnalité | Classe |
|---|---|---|
| 1 | Connexion des 3 rôles et redirection | LoginTest |
| 2 | Mauvais mot de passe : message d'erreur | LoginTest |
| 3 | Déconnexion et session vidée | LoginTest |
| 4 | Accueil : bouton principal selon la session | LoginTest |
| 5 | Routes protégées (visiteur et mauvais rôle) | LoginTest |
| 6 | Inscription, et nom d'utilisateur déjà pris | LoginTest |
| 7 | Dashboard admin | AdminTest |
| 8 | Liste des utilisateurs | AdminTest |
| 9 | Création d'un compte Client, Gestionnaire ou Admin par l'admin | AdminTest |
| 10 | Modification d'un utilisateur (email, rôle) | AdminTest |
| 11 | Désactivation, puis connexion refusée | AdminTest |
| 12 | Dashboard gestionnaire et compteurs | DemandesTest |
| 13 | Liste des demandes | DemandesTest |
| 14 | Création d'une demande, champ obligatoire, abandon | DemandesTest |
| 15 | Validation d'une demande | DemandesTest |
| 16 | Rejet d'une demande, avec refus de la modale | DemandesTest |
| 17 | Détail d'une demande, et demande inexistante | DemandesTest |
| 18 | Liste des factures (gestionnaire et admin) | FacturesTest, AdminTest |
| 19 | Création d'une facture, et référence en double | FacturesTest |
| 20 | Émission d'une facture | FacturesTest |
| 21 | Paiement d'une facture | FacturesTest |
| 22 | Annulation via la modale | FacturesTest |
| 23 | Export Excel : Toast et fichier téléchargé | FacturesTest |
| 24 | Dashboard client, avec et sans demande | ClientTest |
| 25 | Création d'une demande par le client | ClientTest |
| 26 | Détail d'une demande côté client, et demande inexistante | ClientTest |

Les 26 fonctionnalités recensées sont couvertes. C'est un inventaire fonctionnel, pas une mesure de code.

## Structure

- `pages/` : une classe par page. `BasePage` gère les attentes, le Toast et la modale ; `TableauPage`, les tableaux.
- `tests/` : `BaseTest` ouvre un navigateur par classe et vide cookies et localStorage avant chaque test.
- `utils/` : configuration, création du navigateur, et `ApiClient` pour préparer les données.

## Hypothèses et sélecteurs fragiles

- **Connexion et formulaire utilisateur** : champs sans `id` ni `name`, repérés par type ou `placeholder`.
- **Toast** : repéré par son bouton « × ». **Modale** : par son titre « Confirmation ».
- **Erreurs de connexion et d'inscription** : bloc sans classe, repéré par sa position avant le formulaire.
- **Boutons** : repérés par leur libellé ; changer un texte dans l'interface casse le test concerné.
- **Valider / Rejeter** : ces boutons sont dans la liste `/demandes`, pas sur la page `/demandes/{id}`.

Ajouter des attributs `data-testid` dans le frontend rendrait ces sélecteurs stables.
