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

## Deployment

### Prerequisites
- Java 17+
- Maven
- Node.js 16+
- PostgreSQL (or use H2 for quick start)

### Backend Setup
1. Set up PostgreSQL database:
   - Create database: `or_scheduler`
   - Update `backend/src/main/resources/application.properties` with your credentials.
2. Build and run:
   ```
   cd backend
   mvn clean package
   mvn spring-boot:run
   ```
   - Runs on http://localhost:8080

### Frontend Setup
1. Install dependencies and run:
   ```
   cd frontend
   npm install
   npm run dev
   ```
   - Runs on http://localhost:3000

### Production Deployment
- Backend: Deploy to cloud (e.g., Heroku, AWS Elastic Beanstalk).
- Frontend: Build with `npm run build` and deploy to static hosting (e.g., Vercel, Netlify).
- Use a reverse proxy (e.g., Nginx) to serve both on the same domain.

## Usage
- Access the app at http://localhost:3000
- Use the dashboard to optimize schedules and allocate emergencies.
