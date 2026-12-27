# Architecture

## Components

- **Spring Security/JWT**: role authentication for customer, restaurant, rider, and admin.
- **MongoDB**: users and orders.
- **Redis**: rate limiting, idempotency keys, rider GEO locations, silent-rider timestamps,
  dispatch offers, and dispatch locks.
- **Kafka/Redpanda**: order outbox events.
- **SSE**: live order snapshots to tracking subscribers.

## Package ownership

Feature code is grouped by package: `order`, `rider`, `dispatch`, `tracking`, `payment`, `support`,
and shared `config`, `exception`, `filter`, `repository`, and `service` packages. Controllers,
DTOs, services, repositories, and domain types live with their owning feature.

## Order lifecycle

The required canonical transitions are:

```text
PLACED -> ACCEPTED -> READY -> PICKED_UP -> DELIVERED
```

Legacy statuses remain temporarily for compatibility. Cancellation is allowed for customer,
restaurant, and admin according to the transition policy. Payment success moves a placed order
to accepted. Order creation accepts an `Idempotency-Key`.

## Dispatch

Ready orders are polled and offered to riders in Redis GEO radius. An order offer lock and TTL
limit one active offer; rider capacity keys limit concurrent accepted load. Acceptance deletes
the offer atomically enough for normal API use and assigns the rider. Parallel dispatch safety
should be strengthened with Lua/transactional Redis scripts for a production deployment.

## Rider locations

Pings are stored in Redis GEO and timestamps in a Redis sorted set. A scheduled reaper removes
riders whose most recent ping is older than 60 seconds.

## Tracking

Tracking exposes a current snapshot and SSE stream. The ETA is derived from rider position and
a route-distance integration point (the included demo uses fixed route distance).

## Payments

The webhook validates an HMAC-SHA256 signature, records events for idempotency, and marks an
order paid. Only a successful payment transitions PLACED to ACCEPTED.

## Support

Support calls an order lookup tool and responds only from persisted order data. It does not call
an external generative model, preventing invented statuses. Late classifications are rule-based
and exposed for operations.

## Reliability boundaries

Redis GEO is suitable for high-frequency location ingestion; MongoDB remains authoritative for
orders. Production hardening should add Redis Lua scripts, Mongo unique event indexes,
transactional/optimistic dispatch, route-provider ETA integration, and idempotent Kafka/outbox
processing.
