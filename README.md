# Intelligent Hospital Operating Room (OR) Scheduling Optimizer

Java-based backend + React/Tailwind frontend.

## Backend (Java/Spring Boot)

Path: `backend`

Requirements: Java 17+, Maven, PostgreSQL (or H2 fallback)

1. Configure `backend/src/main/resources/application.properties` with your PostgreSQL credentials.
2. Run:
   - `mvn -f backend/pom.xml clean install`
   - `mvn -f backend/pom.xml spring-boot:run`

API endpoints:
- `POST /api/case` - create surgery case (duration estimation)
- `POST /api/optimize?date=YYYY-MM-DD` - run schedule optimizer
- `POST /api/emergency` - insert emergency case + reschedule
- `GET /api/analytics?date=YYYY-MM-DD` - report analytics

## Frontend (React + Vite + Tailwind)

Path: `frontend`

1. `cd frontend`
2. `npm install`
3. `npm run dev`

Access: `http://localhost:3000`

## Features implemented
- OR database model with entities and constraints in service layer
- Duration estimator based on historical data
- Optimization engine (priority greedy schedule)
- Emergency rescheduling logic
- Analytics + dashboard with Recharts
- Sample data loader for 5 ORs, 12 surgeons, 20 staff, 50 historical cases

## Notes
- Full OR-Tools / MIP and advanced respect of equipment/staff availability is stubbed for demonstration.
- You can extend `OptimizationService` to use OptaPlanner with constraints for production readiness.
