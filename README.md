# Project RPG
A web application serving as an admin panel for managing RPG players. It provides a simple interface
for viewing and editing player accounts.

### Tech Stack
* **Language:** Java 21
* **Application Server:** Apache Tomcat 10
* **Database:** PostgreSQL 18
* **ORM & Migrations:** Hibernate 6, Liquibase
* **Build & Containerization:** Maven, Docker, Docker Compose
* **Templating & Frontend:** JSP, JavaScript, jQuery

## Build and Run Options
### Option 1: Docker Compose (Recommended)
This is the primary method. It automatically builds the application image and starts both the database
and web application containers.

#### Prerequisites
* **Docker Engine** `23.0+` (with `buildx`) or **Docker Desktop** `4.17+` 
* **Docker Compose** `v2`
* Ports **8080** and **5432** available on your host machine

#### Steps to Run
1. Clone the repository and navigate to the project root directory.
2. Build and start the containers:
   ```bash
   docker compose up -d --build
   ```
3. Once started, access the application in your browser at: `http://localhost:8080`


### Option 2: Local Run (Maven + Tomcat / IDE)
Suitable for local development and debugging when running the application locally alongside a standalone
database container.

#### Prerequisites
* **JDK 21**
* **Docker**
* **Apache Maven**
* **Apache Tomcat 10** (installed locally or configured in your IDE)
* Ports **8080** and **5432** available on your host machine

#### Steps to Run
1. **Start PostgreSQL:** By default, the application connects to `localhost:5432` using database `rpg`,
username `postgres`, and password `postgres`. Run a container with matching parameters:
   ```bash
   docker run -d \
     --name rpg_postgres \
     -p 5432:5432 \
     -v rpg_data:/var/lib/postgresql \
     -e POSTGRES_DB=rpg \
     -e POSTGRES_USER=postgres \
     -e POSTGRES_PASSWORD=postgres \
     postgres:18
   ```
   *(Optional)* If you use a different port or credentials, override the defaults via environment variables:
   `DB_URL`, `DB_USER`, and `DB_PASSWORD`.

2. **Build and Deploy:**
    * **Via IDE:** Configure a Run Configuration for your local Tomcat 10 instance (add the environment variables 
    above if using custom DB settings) and start the project.
    * **Via Maven:** Package the `.war` archive with `mvn clean package`, copy it from `target/` to your local 
    Tomcat's `webapps/` directory, and start the server.

3. Once deployed, access the application in your browser at: `http://localhost:8080`
