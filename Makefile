run:
	mvn spring-boot:run

db-up:
	docker compose up -d

db-down:
	docker compose down -v

db-logs:
	docker compose logs -f postgres

test:
	mvn test

