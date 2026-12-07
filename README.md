# Étude de cas — Scalabilité / performance des APIs modernes (gestion d'hôtel)

Un même domaine métier (**réservations d'hôtel**) exposé simultanément en **REST**, **SOAP**,
**GraphQL** et **gRPC** sur une seule application Spring Boot (H2 en mémoire), puis comparé
sous charge identique.

## Endpoints exposés

| Style | Endpoint |
|---|---|
| REST | `GET/POST/PUT/DELETE /api/reservations` |
| SOAP | `POST /soap` + WSDL `GET /soap/reservations.wsdl` |
| GraphQL | `POST /graphql` (schéma `reservations`, `createReservation`, …) |
| gRPC | `ReservationService` sur le port **9095** |

## Mesures réelles (50 requêtes, concurrence 10)

| API | Succès | Erreurs | Charge utile | Latence moy. | p50 | p95 | Débit |
|---|---|---|---|---|---|---|---|
| REST (JSON) | 50 | 0 | 126 o | 42.73 ms | 15.14 ms | 275.49 ms | 23.4 req/s |
| SOAP (XML) | 50 | 0 | 405 o | 28.71 ms | 24.59 ms | 58.95 ms | 34.8 req/s |
| GraphQL | 50 | 0 | 101 o | 21.90 ms | 18.82 ms | 35.66 ms | 45.7 req/s |

## Exécution

![Comparaison](screenshots/01-apis-comparison.png)

## Recommandations tirées des mesures

- **GraphQL** : meilleur débit ici et charge utile minimale → idéal quand le client veut choisir les champs.
- **SOAP** : messages plus volumineux (enveloppe XML) mais contrat formel et interopérabilité forte.
- **REST** : simple et universel ; pics de latence dus au premier appel / sérialisation froide.
- **gRPC** : binaire protobuf, destiné aux échanges internes haut débit (voir TP 18).

## Structure

```text
etude-cas-hotel-api
├── src/main/java/ma/emsi/hotel/
│   ├── api/        # RestController, SoapEndpoint, GrpcService
│   ├── graphql/    # Query/Mutation GraphQL
│   └── domain/     # Reservation, repository, service
├── src/main/proto/reservation.proto
├── src/main/resources/{graphql/schema.graphqls,reservation.xsd,application.yml}
├── benchmark_apis.py
└── screenshots/
```

## Exécution

```bash
mvn clean package -DskipTests
java -jar target/hotel-api-1.0.0.jar
python benchmark_apis.py
curl "http://localhost:8281/api/reservations"
curl "http://localhost:8281/soap/reservations.wsdl"
```