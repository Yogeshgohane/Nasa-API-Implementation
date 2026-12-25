# NASA API Implementation 🚀

[![Java](https://img.shields.io/badge/Java-17%2F20-orange?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)](https://www.mysql.com/)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6-6DB33F?logo=springsecurity)](https://spring.io/projects/spring-security)
[![Swagger](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger)](https://swagger.io/)

Full-stack **Spring Boot 3** web application by **Yogesh Gohane** ([github.com/Yogeshgohane](https://github.com/Yogeshgohane)) for exploring NASA's **Astronomy Picture of the Day (APOD)** and **Mars Rover Photos**, complete with role-based **Spring Security** authentication (Form Login, HTTP Basic & JWT/OAuth2 Resource Server), **MySQL** persistence, **Admin CRUD Dashboard**, and interactive **OpenAPI / Swagger UI** documentation.

📄 **Project Proof Report (PDF):** [`docs/Nasa-API-Project-Proof.pdf`](docs/Nasa-API-Project-Proof.pdf)

---

## ✨ Features

- **Astronomy Picture of the Day (APOD):** Fetches NASA's daily featured space image, title, and cleaned explanation via NASA's current official endpoint (`https://science.nasa.gov/wp-json/wp/v2/apod-basic`).
- **Mars Rover Photos Explorer:** Query **Curiosity**, **Opportunity**, and **Spirit** rover imagery by **Earth Date** (`YYYY-MM-DD`) and **camera** (`FHAZ`, `RHAZ`, `MAST`, `CHEMCAM`, `MAHLI`, `MARDI`, `NAVCAM`, `PANCAM`, `MINITES`).
- **Spring Security & JWT:** Custom Mars-themed login page backed by MySQL (`nasa_members` & `nasa_roles`), plus HTTP Basic and JWT Bearer token support (`/authenticate`, `/get-token`).
- **Role-Based Admin Directory:** Admins (`ROLE_ADMIN`) can save, update, and delete APOD entries stored in MySQL; non-admin users receive a custom 403 Access Denied page.
- **REST API & Swagger UI:** Fully documented REST endpoints accessible at `http://localhost:5000/swaggerdoc.html`.
- **Global Exception Handling:** Clean JSON error responses for REST APIs and friendly error handling for web views.

---

## 📸 Live Project Proof Screenshots

### Mars Rover Photos (Proof on Mars — Curiosity, Sol 1004, `2015-06-03`)
![Mars Rover Results](img/proof/06-mars-rover-results.png)

<details>
<summary><b>View Direct NASA/JPL Curiosity Surface Photo (`FHAZ_RIGHT_B`)</b></summary>
<br>

![Curiosity Mars Surface Photo](img/proof/mars-curiosity-2015-06-03-fhaz.jpg)

</details>

### Login Page
![Login Page](img/proof/01-login.png)

### Home Dashboard
![Home Page](img/proof/02-home.png)

### Astronomy Picture of the Day (APOD — `2026-12-25`)
![APOD Page](img/proof/04-apod-image.png)

![NASA APOD Star Forming Region S106](img/proof/nasa-apod-2026-12-25.jpg)

### Mars Rover Search Form
![Mars Rover Form](img/proof/05-mars-rover-form.png)

### Admin APOD Directory
![Admin APOD Directory](img/proof/07-admin-apods.png)

### Swagger UI / OpenAPI 3.0 Documentation
![Swagger UI](img/proof/08-swagger-ui.png)

---

## 🛠️ Technology Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 17/20, Spring Boot 3.2.1, Spring MVC, Spring Data JPA, Hibernate |
| Security | Spring Security 6, Form Login, HTTP Basic, OAuth2 Resource Server (JWT) |
| Frontend | Thymeleaf, HTML5, CSS3, Bootstrap 4/5 |
| Database | MySQL 8 (`nasa-db`) |
| API Docs | Springdoc OpenAPI / Swagger UI 2.3.0 |
| Build & Test | Maven Wrapper (`mvnw`), JUnit 5, Mockito, Testcontainers |

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17+** (tested with Java 20)
- **MySQL 8** running on `localhost:3306`

### 1. Database Setup
Create the `nasa-db` database and execute [`nasaSqlScripts/01.sql`](nasaSqlScripts/01.sql):

```sql
CREATE DATABASE IF NOT EXISTS `nasa-db`;
```

### 2. Configure `application.properties`
Copy the example config file and fill in your local credentials:

```powershell
Copy-Item src\main\resources\application.properties.example src\main\resources\application.properties
```

Edit `src/main/resources/application.properties`:
```properties
nasa.api.key=YOUR_NASA_API_KEY
spring.datasource.url=jdbc:mysql://localhost:3306/nasa-db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.jpa.hibernate.ddl-auto=update
springdoc.swagger-ui.path=/swaggerdoc.html
server.port=5000
```

### 3. Build & Run
```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\j2sdk'
.\mvnw.cmd -DskipTests package
java -jar target\nasa-0.0.1-SNAPSHOT.jar
```

Open **http://localhost:5000** in your browser.

---

## 🔐 Demo Login Credentials

Configured by `nasaSqlScripts/01.sql`:

| Username | Password | Roles | Access |
| --- | --- | --- | --- |
| `admin` | `123` | `ROLE_EMPLOYEE`, `ROLE_MANAGER`, `ROLE_ADMIN` | Full access including Admin APOD Directory |
| `guest` | `guest` | `ROLE_EMPLOYEE`, `ROLE_MANAGER` | Home, APOD, Mars Rover Photos (Admin denied) |

---

## 🌐 Key Routes & REST API Endpoints

### Web Pages (MVC)
- `/` → redirects to `/nasa/home-page` (or `/show-login-page` when logged out)
- `/show-login-page` → Custom login page
- `/nasa/home-page` → Home dashboard
- `/nasa/mars-apod` → Astronomy Picture of the Day
- `/nasa/mars-rover` → Mars Rover photo search form
- `/nasa/list-apods` → Admin APOD CRUD directory (`ROLE_ADMIN` only)
- `/swaggerdoc.html` → Swagger UI

### REST API (`/api`)
- `GET /api/apod` — Fetch latest APOD
- `GET /api/apods` — List saved APODs from MySQL
- `GET /api/save-apod` — Save latest APOD to MySQL
- `GET /api/apod/{apodId}` — Get saved APOD by ID
- `PUT /api/apod/{apodId}` — Update APOD (`ROLE_ADMIN`)
- `DELETE /api/apod/{apodId}` — Delete APOD (`ROLE_ADMIN`)
- `GET /api/rover/{roverName}/{earthDate}/{roverCamera}` — Fetch Mars Rover photos (example: `/api/rover/curiosity/2015-06-03/fhaz`)
- `POST /authenticate` or `GET /get-token` — Issue a JWT Bearer token

---

## 🔧 Recent Bug Fixes & Upgrades

- **Fixed Login Redirect Loop:** Added `@GetMapping("/")` redirect, `defaultSuccessUrl("/nasa/home-page", true)`, and removed the auto-submit script from `custom-login-2.html`.
- **Migrated APOD Endpoint:** Switched from the failing legacy `api.nasa.gov/planetary/apod` endpoint (HTTP 503) to NASA's current official `science.nasa.gov/wp-json/wp/v2/apod-basic` endpoint with HTML stripping and safe DB column truncation.
- **Migrated Mars Rover Endpoint:** Switched from the retired `api.nasa.gov/mars-photos` endpoint (HTTP 404) to `https://rovers.nebulum.one/api/v1/rovers/` with prefix-based camera matching (`FHAZ_LEFT_B`, `FHAZ_RIGHT_B`, etc.) and added a no-arg constructor to `MarsRoverCamera`.
- **Fixed Camera Validation & OpenAPI Config:** Replaced the mutable static flag in `NasaApiController` with a stateless helper so invalid cameras always return `404`, and fixed the trailing space in `OpenApiConfig`'s `bearerAuth` name.

---

## ☁️ Free Cloud Deployment (Render + TiDB Cloud — \$0, No Credit Card)

This project is pre-configured with [`Dockerfile`](Dockerfile), [`render.yaml`](render.yaml), [`application-prod.properties`](src/main/resources/application-prod.properties), and automatic database seeding (`src/main/resources/db/schema.sql` & `data.sql`).

### Why Render + TiDB Cloud instead of Vercel?
Vercel only supports static sites and short-lived serverless functions, so it cannot run a stateful **Spring Boot 3 + Tomcat + Thymeleaf + JDBC** application with a MySQL database. **Render (Free Docker Web Service)** + **TiDB Cloud Starter (Free MySQL-compatible Serverless DB)** both require **no credit card** and give you one shareable HTTPS URL.

### Quick Deploy Steps
1. **Create a free MySQL database on [TiDB Cloud](https://tidbcloud.com/):**
   - Sign in → Create Cluster → Choose **Starter (Free)** → click **Connect** → copy your Host, Port (`4000`), Username, Password, and Database name (`test` or `nasa-db`).
2. **Deploy the app on [Render](https://render.com/):**
   - Sign in with GitHub → **New** → **Blueprint** (or **Web Service**) → select **`Yogeshgohane/Nasa-API-Implementation`**.
   - Render auto-detects `render.yaml` and `Dockerfile`. Set these 3 environment variables:
     - `SPRING_DATASOURCE_URL` = `jdbc:mysql://<TIDB_HOST>:4000/<DB_NAME>?sslMode=VERIFY_IDENTITY`
     - `SPRING_DATASOURCE_USERNAME` = `<TIDB_USERNAME>`
     - `SPRING_DATASOURCE_PASSWORD` = `<TIDB_PASSWORD>`
   - Click **Apply / Create Web Service**. On first boot, tables and demo users (`admin`/`123`, `guest`/`guest`) are created automatically!
   - *(Note: Render's free tier sleeps after 15 minutes of inactivity; the first visit takes ~50–90 seconds to wake up.)*

---

## 👤 Author

**Yogesh Gohane**
- GitHub: [github.com/Yogeshgohane](https://github.com/Yogeshgohane)
- Email: [yogeshgohane2021@gmail.com](mailto:yogeshgohane2021@gmail.com)
- LinkedIn: [linkedin.com/in/yogesh-gohane-638875251](https://www.linkedin.com/in/yogesh-gohane-638875251/)
