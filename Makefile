run:
	mvn spring-boot:run

db-up:
	docker compose up -d

db-down:
	docker compose down -v

db-logs:
	docker compose logs -f postgres

seed:
	docker compose exec -T postgres psql -U postgres -d furna_db < scripts/seed.sql

test:
	mvn test

