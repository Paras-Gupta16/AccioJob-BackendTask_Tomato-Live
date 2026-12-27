# Local Redis and Kafka

Docker Desktop must be running. From the repository root:

```powershell
docker compose up -d
docker compose ps
docker compose logs -f
```

Services:

- Redis: `localhost:6379`
- Kafka-compatible Redpanda API: `localhost:9092`
- Redpanda admin API: `localhost:9644`

Stop services:

```powershell
docker compose down
```

Reset local data volumes:

```powershell
docker compose down -v
```

The application reads infrastructure settings from `MONGODB_URI`, `REDIS_HOST`, `REDIS_PORT`, `KAFKA_BOOTSTRAP_SERVERS`, and `ORDER_EVENTS_TOPIC`. Copy `.env.example` to `.env`, replace secrets, and provide those variables to the application process.
