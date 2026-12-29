# Delivery slots

A small REST service for booking grocery delivery slots. Each slot has a limited number of places. The interesting part is keeping that limit when many customers book at the same moment.

Built with Java 21, Spring Boot 4, Spring Data JPA, H2, JUnit 5 and Mockito. I used an AI coding assistant (Claude Code) to help write it.

## Run it

You need JDK 21 or newer and Maven 3.6.3 or newer.

```bash
mvn verify
```

```bash
mvn spring-boot:run
```

The app starts with three demo slots in an in-memory database, so data is lost when it stops.

## API

| Request | What it does | Errors |
|---|---|---|
| `GET /slots?area=AMS` | Lists future slots that still have space | 400 if `area` is missing |
| `POST /slots/{id}/bookings` | Books a place for a customer | 404, or 409 if the slot is full, has started, or is already booked by this customer |
| `DELETE /bookings/{id}` | Cancels a booking and frees the place | 404, or 409 if the slot has started |

```bash
curl -X POST localhost:8080/slots/1/bookings -H 'Content-Type: application/json' -d '{"customerId": "anna"}'
```

## How overbooking is prevented

Reading the number of bookings first and updating it afterwards is not safe: two customers can both see the last free place. Instead, one SQL statement checks and takes the place:

```sql
update slot set booked = booked + 1 where id = ? and booked < capacity
```

If it changes no rows, the slot is full. Two database rules back this up: a check that `booked` never goes above `capacity`, and a unique rule for one booking per customer per slot.

`BookingServiceTest` sends 50 customers to a slot with 10 places at the same time and checks that exactly 10 succeed.

## Limits

- There is no login, so anyone can cancel any booking.
- All bookings for one slot wait for the same database row. That is fine for a delivery slot, but would be slow for something with thousands of bookings per second.
- H2 keeps the example easy to run. A real service would use a database such as PostgreSQL, with migrations.
