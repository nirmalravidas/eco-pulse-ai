.PHONY: build up down backend test ai

build:
	docker compose build

up:
	docker compose up --build

down:
	docker compose down

backend:
	cd backend && mvn -DskipTests package

test:
	cd backend && mvn test

ai:
	cd ai-service && uvicorn main:app --reload
