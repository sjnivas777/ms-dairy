# MS DAIRY - Dairy Products E-Commerce Website

A full-stack e-commerce site for dairy products.

- Frontend: pure HTML5, CSS3 and vanilla JavaScript (no build step) in `frontend/`
- Backend: Java 17, Spring Boot 3.2, Spring Security (JWT), Spring Data JPA in `backend/`
- Database: MySQL 8
- Payments: UPI QR + payment screenshot upload (admin verifies manually)

## Project structure

```
ms-dairy/
  backend/          Spring Boot API (port 8080)
    uploads/        product images, category images, UPI QR image
    Dockerfile      used for Render deployment
  frontend/         static site (index.html, pages/, css/, js/, assets/)
  database/         schema.sql and sample-data.sql
  render.yaml       Render Blueprint for the backend
  netlify.toml      Netlify config for the frontend
  .env.example      list of environment variables (no real secrets)
```

## Requirements

- Java JDK 17
- Maven 3.9+
- MySQL 8 running on `localhost:3306`
- Python 3 (only to serve the static frontend locally)

## 1. Database setup (first time only)

```powershell
mysql -u root -p < database/schema.sql
mysql -u root -p ms_dairy_db < database/sample-data.sql
```

The backend also creates missing tables and seed data (roles, admin, categories, payment settings) on start.

## 2. Run the backend

```powershell
cd backend
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`. Check: `http://localhost:8080/api/products`

Uploaded images are served from `/uploads/**`.

Default local logins (for development only):

- Admin: `admin@msdairy.com` / `Admin@123`
- Customer: `customer@msdairy.com` / `Customer@123`

> Change the admin password and `JWT_SECRET` in production with environment variables.

## 3. Run the frontend

```powershell
cd frontend
python -m http.server 5173 --bind 127.0.0.1
```

Open `http://127.0.0.1:5173/index.html`

The frontend finds the backend through `frontend/js/config.js`:

- localhost / 127.0.0.1 -> `http://localhost:8080`
- any other host -> `PROD_API_BASE` (your Render URL)

## Environment variables

Copy `.env.example` and set values in your hosting dashboard. Main variables:

| Variable | Purpose | Local default |
| --- | --- | --- |
| `PORT` | Server port | `8080` |
| `DB_URL` | JDBC URL of MySQL | local `ms_dairy_db` |
| `DB_USERNAME` | Database user | `root` |
| `DB_PASSWORD` | Database password | `root` |
| `JWT_SECRET` | JWT signing key (32+ chars) | dev value |
| `ADMIN_EMAIL` | Owner admin email | `admin@msdairy.com` |
| `ADMIN_PASSWORD` | Password used when the admin user is first created | `Admin@123` |
| `CORS_ALLOWED_ORIGINS` | Frontend origins, comma separated | localhost origins |
| `APP_BASE_URL` | Public backend URL | `http://localhost:8080` |
| `UPLOAD_DIR` | Folder for uploaded images | `uploads` |

Never commit a real `.env` file. It is already in `.gitignore`.

## Deployment

- Backend: Render free web service (Docker), deployed from `backend/Dockerfile` using `render.yaml`.
- Database: MySQL-compatible cloud database. Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` in Render.
- Frontend: Netlify static site, publish directory `frontend` (see `netlify.toml`). No build command.

After the backend is live, set `PROD_API_BASE` in `frontend/js/config.js` to the Render URL, and set `CORS_ALLOWED_ORIGINS` in Render to the Netlify URL.

Notes for the free Render plan:

- The service sleeps after 15 minutes without traffic. The next request takes about one minute.
- The disk is temporary. Images uploaded by admin later are lost on restart. Seed images inside `backend/uploads` stay because they are in the Docker image.
- For permanent uploads, use a paid Render persistent disk (set `UPLOAD_DIR` to the mount path) or external file storage.

## Features

- Customer: browse products, cart, checkout, UPI QR payment with screenshot upload, order tracking, profile.
- Admin: dashboard with chart, product/category management, order management, payment verification, customer management, delivery locations, report export.
