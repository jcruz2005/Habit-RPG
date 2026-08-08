# Habit Tracker RPG

A gamified habit tracking web application with RPG mechanics, built as a portfolio project.

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 21 | Backend language |
| Spring Boot 3.3 | Web framework |
| Spring Security | Authentication & authorization |
| Spring Data JPA | Database ORM |
| PostgreSQL | Production database |
| Flyway | Database migrations |
| Thymeleaf | Server-side rendering |
| HTMX | Dynamic UI interactions |
| Chart.js | Data visualization |
| CSS | Retro pixel art styling (NES/Gameboy aesthetic) |

## Features

### Habit Management
- Create, edit, and delete habits
- Toggle daily completion with HTMX (no page reload)
- Track streaks and completion history
- Categorize habits (study, exercise, health, etc.)

### RPG Gamification System
- **Player Profile**: Level, XP, gems, and custom titles
- **XP & Leveling**: Earn XP by completing habits
- **Streaks**: Combo system that multiplies rewards
- **Achievements**: Unlock badges for milestones (first habit, 7-day streak, etc.)
- **Weekly Boss**: Defeat a boss each week by earning enough XP
- **Shop**: Spend gems on cosmetic titles (Aprendiz, Guerrero, Maestro, etc.)

### Dashboard
- Doughnut chart for habit completion rates
- Line chart for XP progression over time
- Bar chart for weekly activity
- Streak calendar heatmap

### UI/UX
- Retro NES/Gameboy pixel art aesthetic
- Custom pixel art SVG sprites
- Responsive layout
- HTMX-powered dynamic updates
- Dark pixel art theme

## Project Structure

```
habit-tracker/
├── src/main/java/com/habittracker/
│   ├── config/
│   │   ├── SecurityConfig.java      # Spring Security config
│   │   └── WebConfig.java           # HTTP method filter
│   ├── model/
│   │   ├── User.java                # User entity
│   │   ├── Habit.java               # Habit entity
│   │   ├── Completion.java          # Completion record
│   │   ├── PlayerProfile.java       # RPG profile (level, xp, gems)
│   │   ├── Achievement.java         # Achievement definitions
│   │   ├── UserAchievement.java     # User-achievement relation
│   │   └── WeeklyBoss.java          # Weekly boss entity
│   ├── repository/                  # JPA repositories
│   ├── service/
│   │   ├── UserService.java         # User management
│   │   ├── HabitService.java        # Habit CRUD + completion logic
│   │   └── GamificationService.java # XP, levels, achievements, boss
│   ├── controller/
│   │   ├── AuthController.java      # Login & registration
│   │   ├── HomeController.java      # Main dashboard
│   │   ├── HabitController.java     # Habit CRUD
│   │   ├── ApiController.java       # HTMX API endpoints
│   │   ├── DashboardController.java # Charts & stats
│   │   └── GamificationController.java # Profile, achievements, boss, shop
│   └── dto/
│       └── RegisterDTO.java         # Registration form DTO
├── src/main/resources/
│   ├── templates/                   # Thymeleaf HTML templates
│   ├── static/
│   │   ├── css/gameboy.css          # Retro pixel art CSS
│   │   ├── img/pixel/               # Pixel art SVG icons
│   │   └── img/sprites/             # Game sprites ( hearts, buttons, etc.)
│   └── db/migration/                # Flyway SQL migrations
├── Dockerfile                       # Docker image (JRE 21 Alpine)
├── docker-compose.yml               # PostgreSQL + app
└── pom.xml                          # Maven dependencies
```

## Prerequisites

- Java 21 (JDK)
- PostgreSQL 16+ (or use Docker)
- Maven 3.9+ (or use included `mvnw`)

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/Jcruz2005/habit-rpg.git
cd habit-rpg
```

### 2. Set up the database

**Option A: Using Docker (recommended)**

```bash
docker-compose up -d postgres
```

This starts PostgreSQL on port 5432 with:
- Database: `habitdb`
- User: `habituser`
- Password: `habitpass`

**Option B: Local PostgreSQL**

Create a database and user manually, then update `application.properties`.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The app will be available at **http://localhost:8080**

### 4. Create an account

Navigate to `/register` and create your first account. You'll start at Level 1 with 100 gems.

## Docker Deployment

### Build and run everything

```bash
# Build the JAR
./mvnw clean package -DskipTests

# Start PostgreSQL + App
docker-compose up -d
```

### Build the Docker image

```bash
docker build -t habit-rpg .
docker run -p 8080:8080 \
  --network host \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/habitdb \
  -e SPRING_DATASOURCE_USERNAME=habituser \
  -e SPRING_DATASOURCE_PASSWORD=habitpass \
  habit-rpg
```

## Database Schema

```
┌─────────────┐     ┌─────────────┐     ┌──────────────┐
│    users     │────<│    habits    │────<│  completions  │
└─────────────┘     └─────────────┘     └──────────────┘
       │
       ├──── 1:1 ────< player_profiles
       │
       ├──── 1:N ────< user_achievements >──── achievements
       │
       └──── 1:N ────< weekly_bosses
```

## Gamification Rules

| Action | Reward |
|--------|--------|
| Complete a habit | +10 XP, +1 gem |
| 3-day streak | +5 bonus XP |
| 7-day streak | +10 bonus XP |
| 30-day streak | +25 bonus XP |
| Level up | +10 gems |
| Defeat weekly boss | +50 gems |
| Unlock achievement | XP + gems (varies) |

### Titles (Shop)

| Title | Cost | Level Required |
|-------|------|----------------|
| Aprendiz | 50 gems | Level 5 |
| Guerrero | 150 gems | Level 10 |
| Maestro | 300 gems | Level 20 |
| Leyenda | 500 gems | Level 30 |
| Dragon | 1000 gems | Level 50 |

## Author

**Jcruz2005** - [GitHub](https://github.com/Jcruz2005)

## License

This project is open source and available under the [MIT License](LICENSE).
