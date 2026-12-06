# Atelier 3 - Communication synchrone (microservice canditature)

Microservice **canditature** (port 8085) : il gère les candidatures d'un candidat
à une offre d'emploi. Il appelle de façon synchrone les microservices **CANDIDAT**
et **JOB** avec **OpenFeign**, en les trouvant par leur nom grâce à **Eureka**.

## Architecture

| Service | Port | Rôle |
|---|---|---|
| Discovery (Eureka) | 8761 | Annuaire des services |
| CANDIDAT | 8081 | Candidats (base H2 en mémoire) |
| JOB | 8082 | Offres d'emploi (MySQL `job_db`) |
| CANDITATURE | 8085 | Candidatures (MySQL `candidature_db`) |

## Démarrage

1. Démarrer MySQL (XAMPP).
2. Lancer dans l'ordre : Discovery, CANDIDAT, JOB, CANDITATURE.
3. Vérifier que les 3 services sont UP sur http://localhost:8761.
4. Créer un candidat : `POST http://localhost:8081/mic1/candidates`.

## Endpoints (`/mic3/candidature/applications`)

| Méthode | URI | Succès |
|---|---|---|
| GET | `/applications?candidateId=&jobId=` | 200 |
| GET | `/applications/{id}` | 200 (candidature + candidat + job) |
| POST | `/applications` | 201 + en-tête Location |
| PUT | `/applications/{id}` | 200 |
| DELETE | `/applications/{id}` | 204 |

## Règles du POST

1. Le candidat doit exister, sinon 404.
2. Le job doit exister, sinon 404.
3. Le job doit être disponible, sinon 409.
4. Une seule candidature par candidat et par job, sinon 409.
5. La date ne peut pas être dans le futur, sinon 400.

## Gestion des erreurs

Toutes les erreurs sont renvoyées au format Problem Details (`application/problem+json`) :
400 (requête invalide), 404, 409, 502 (réponse distante illisible)
et 503 (microservice indisponible).

## Captures

Les captures des scénarios (Eureka, appels Feign, 201, 409, 503) sont dans le dossier `captures/`.