# Pact microservices example

Two Spring Boot services demonstrate consumer-driven contract testing: `consumer_library` (BooksCatalogue) calls `provider_courses` (CoursesCatalogue). The consumer's Pact test exercises its client against a mock provider and produces a contract; the provider test checks the real provider against that contract.

For the concepts and flow diagrams behind the example, see [CONCEPTS.md](CONCEPTS.md).

## Prerequisites

- JDK 8 (or a compatible JDK). Maven is downloaded by the included wrappers.
- Docker and Docker Compose, with the Docker daemon running and host port `3306` free.
- Network access to Docker Hub and Maven repositories.

## Set up the databases

From the repository root:

```sh
docker compose up -d --wait
```

MySQL runs in Docker; both Java services run on your machine. The first startup creates and seeds both databases using `docker/mysql/init.sql`. The `pact` / `pact-local` account and root password in `compose.yaml` are for local development only. Provider verification changes the Appium record, so do not use production data.

Data persists in a Docker volume. Stop the database with `docker compose down`; to **delete all its data** and reinitialize it, run `docker compose down -v` followed by `docker compose up -d --wait`. Initialization scripts run only on a fresh volume.

If your database was created with an older version of this project and `/allCourseDetails` returns an empty list, copy the old seed data into the lowercase tables Hibernate uses (existing records are preserved):

```sh
docker compose exec -T mysql mysql -upact -ppact-local < docker/mysql/migrate-table-names.sql
```

## Run the services

From the repository root, run these in separate terminals. The wrappers download Maven on first use; `sh` also works if the wrapper files are not executable:

```sh
cd provider_courses && sh mvnw spring-boot:run
cd consumer_library && sh mvnw spring-boot:run
```

The provider listens on `localhost:8181` and the consumer on `localhost:8080`. Try:

```sh
curl http://localhost:8181/allCourseDetails
curl http://localhost:8080/getProductPrices
curl http://localhost:8080/getProductDetails/Appium
```

The price endpoint combines a fixed book price with the sum of course prices. The product-details endpoint calls the provider for the named course; a missing course returns a 404 from the provider. Other endpoints include `/getBooks`, `/getBooks/{id}`, `/getCourseByName/{name}` and `/addBook`.

## Run the Pact tests

From the repository root, with MySQL and the seeded databases available (each command runs in its own subshell):

```sh
(cd consumer_library && sh mvnw -Dtest=PactConsumerTest test)
(cd provider_courses && sh mvnw -Dtest=PactProviderTest test)
```

The consumer test uses a Pact mock server on port `9999` and writes the generated contract to `consumer_library/target/pacts`. The provider test starts the provider on a random port and reads contracts from `provider_courses/src/main/java/pacts`; copy the generated JSON there to verify a changed contract. Its `courses exist` and `Course Appium exist` state handlers do not seed data, so keep at least three courses including Appium in the database. The absent-Appium state deletes and subsequently recreates that record.

A Pact Broker is not required for this local workflow. Publishing or fetching contracts through a broker requires additional configuration and your own credentials.