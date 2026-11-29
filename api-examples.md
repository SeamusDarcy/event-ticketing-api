# API examples

Numbers use `:=`. Keep `startsAt` in the future.
Ids below assume a fresh database. Swap in your own if they differ.

## Setup
Start Postgres with `docker compose up -d`, then run the app. Create a venue before any events.

psql: `docker compose exec postgres psql -U tixdub -d tixdub`

## Venues
Create (201 + Location)
```bash
http POST :8080/api/venues name="Croke Park" city="Dublin" latitude:=53.3609 longitude:=-6.2511
```
Get one (200)
```bash
http :8080/api/venues/1
```
List (200)
```bash
http :8080/api/venues
```

## Venue errors
Missing venue (404)
```bash
http :8080/api/venues/999
```
Missing latitude (400 + errors list)
```bash
http POST :8080/api/venues name="X" city="Dublin" longitude:=-6.2511
```
Out of range (400 + errors list)
```bash
http POST :8080/api/venues name="X" city="Dublin" latitude:=91 longitude:=181
```
Blank name and city (400 + errors list)
```bash
http POST :8080/api/venues name="" city="" latitude:=53.3609 longitude:=-6.2511
```

## Events
Create (201 + Location, remaining = capacity)
```bash
http POST :8080/api/events name="Winter Gig" venueId:=1 startsAt="2026-12-20T19:00:00Z" capacity:=100 priceCents:=2500
```
Get one (200)
```bash
http :8080/api/events/1
```
List (200)
```bash
http :8080/api/events
```
Update (200)
```bash
http PUT :8080/api/events/1 name="Winter Gig" venueId:=1 startsAt="2026-12-20T19:00:00Z" capacity:=150 priceCents:=2500
```
Delete (204, then GET = 404)
```bash
http DELETE :8080/api/events/1
```

## Event errors
Bad venue (404)
```bash
http POST :8080/api/events name="X" venueId:=99 startsAt="2026-12-20T19:00:00Z" capacity:=100 priceCents:=2500
```
Missing event (404)
```bash
http :8080/api/events/999
```
Missing name (400 + errors list)
```bash
http POST :8080/api/events venueId:=1 startsAt="2026-12-20T19:00:00Z" capacity:=100 priceCents:=2500
```
Bad body (400)
```bash
http POST :8080/api/events startsAt="not-a-date"
```

## Capacity below sold (409)
Create a new event with capacity 100 (the Create command above) and note its id. The examples use 2.

Fake 70 sold tickets in psql:
```sql
UPDATE events SET remaining = 30 WHERE id = 2;
```
Lower capacity below sold (409)
```bash
http PUT :8080/api/events/2 name="Winter Gig" venueId:=1 startsAt="2026-12-20T19:00:00Z" capacity:=50 priceCents:=2500
```
Lower capacity to exactly sold (200, remaining = 0)
```bash
http PUT :8080/api/events/2 name="Winter Gig" venueId:=1 startsAt="2026-12-20T19:00:00Z" capacity:=70 priceCents:=2500
```

## Check DB
```sql
SELECT id, name, city, latitude, longitude FROM venues;
SELECT id, name, venue_id, capacity, remaining FROM events;
```

## Persistence
Create an event, restart app, list again. Event still there.