# NFL Team Database

A Java Swing desktop application for searching and managing NFL team and player data backed by a MySQL database. Built as a four-person team project with daily GitHub commits and code reviews.

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?logo=mysql&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-lightgrey)
![License](https://img.shields.io/badge/license-MIT-green)

## Features

- **Search teams** by name, city, conference (AFC/NFC), and division with live filtering
- **Search players** by name and position
- **Add teams** via form with validation — stored immediately to MySQL
- **Add players** and associate them with any team via dropdown
- Tabbed GUI with four views: Search Teams, Search Players, Add Team, Add Player
- All SQL queries written from scratch — no ORM
- Credentials loaded from environment variables (never hardcoded)
- All 32 NFL teams and sample players pre-loaded via `schema.sql`

## Tech Stack

- Java 17+
- Java Swing (GUI)
- MySQL 8.x (database)
- JDBC / MySQL Connector/J (database driver)

## Setup

### 1. Initialize the database

```bash
mysql -u root -p < schema.sql
```

This creates the `nfl_db` database, both tables, and loads all 32 NFL teams plus sample players.

### 2. Download MySQL Connector/J

Download `mysql-connector-j-*.jar` from [dev.mysql.com/downloads/connector/j/](https://dev.mysql.com/downloads/connector/j/) and place it in the project directory.

### 3. Set credentials

```bash
export DB_USER=your_mysql_user
export DB_PASS=your_mysql_password
```

### 4. Compile and run

```bash
javac -cp .:mysql-connector-j-*.jar NFLDatabase.java
java  -cp .:mysql-connector-j-*.jar NFLDatabase
```

On Windows, replace `:` with `;` in the classpath.

## Database Schema

```
teams   (team_id, name, city, conference, division, stadium, head_coach, founded)
players (player_id, team_id, first_name, last_name, position, jersey_num, age, years_exp)
```

Foreign key: `players.team_id → teams.team_id` (CASCADE DELETE)

## Project Structure

```
nfl-team-database/
├── NFLDatabase.java   # Full Swing GUI + JDBC logic
├── schema.sql         # Database schema + all 32 teams + sample players
└── README.md
```

## Team

Built as a four-person collaborative project. Responsibilities: schema design, SQL query writing, Swing UI layout, and JDBC integration. Used GitHub for version control with daily commits and peer code reviews.
