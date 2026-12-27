# MS Dairy - Deployment Guide

The project uses three free services:

| Part | Service | Notes |
| --- | --- | --- |
| Frontend (HTML/CSS/JS) | Netlify | Static site, no build step |
| Backend (Spring Boot) | Render | Docker web service, free plan |
| Database (MySQL) | TiDB Cloud Starter | MySQL-compatible, free, no card |

GitHub repo: <https://github.com/sjnivas777/ms-dairy>

Trade-offs of the free plans:

- Render free services sleep after 15 minutes without traffic. The next request takes about 1 minute.
- Render free services have a temporary disk. Images uploaded by admin later are lost on restart or redeploy. The seed images inside the Docker image stay.
- TiDB Cloud Starter is MySQL-compatible but not Oracle MySQL. The app uses standard SQL only.
- TiDB Cloud requires TLS. Add `sslMode=REQUIRED` to the JDBC URL.

## Step 1 - Create the cloud database (TiDB Cloud Starter)

1. Go to <https://tidbcloud.com> and sign up (GitHub sign-in works).
2. Create a cluster: plan **Starter**, compatibility **MySQL**.
3. Open the cluster, click **Connect**, and copy:
   - Host (for example `gateway01.ap-southeast-1.prod.aws.tidbcloud.com`)
   - Port (`4000`)
   - User (for example `xxxxx.root`)
   - Password (click **Generate password**)
4. In **SQL Editor**, run `database/schema.sql`, then `database/seed-cloud.sql`.
   - `seed-cloud.sql` has no user accounts. The backend creates the admin user from `ADMIN_PASSWORD`.
5. Build the JDBC URL:

   ```
   jdbc:mysql://HOST:4000/ms_dairy_db?sslMode=REQUIRED&serverTimezone=UTC&useSSL=true&allowPublicKeyRetrieval=true
   ```

## Step 2 - Deploy the backend (Render)

1. Go to <https://dashboard.render.com> and sign in with GitHub.
2. Choose **New -> Blueprint**, connect the repo `sjnivas777/ms-dairy`.
   Render reads `render.yaml`. The service name is `ms-dairy-api` and the region is Singapore.
3. Fill the environment variables (all are required except `JWT_SECRET`, which Render generates):

   | Key | Value |
   | --- | --- |
   | `DB_URL` | JDBC URL from Step 1 |
   | `DB_USERNAME` | TiDB user |
   | `DB_PASSWORD` | TiDB password |
   | `ADMIN_EMAIL` | your admin email (default login name: `admin@msdairy.com`) |
   | `ADMIN_PASSWORD` | a strong admin password (do NOT use `Admin@123` online) |
   | `CORS_ALLOWED_ORIGINS` | `https://YOUR-SITE.netlify.app` (add more later, comma separated) |
   | `APP_BASE_URL` | `https://ms-dairy-api.onrender.com` |

4. Click **Apply**. Wait for the build (Maven build inside Docker, about 3-5 minutes).
5. Test:

   ```
   https://ms-dairy-api.onrender.com/api/products
   ```

   Expected: a JSON list of 10 products.

If the service name `ms-dairy-api` is already taken, Render gives your service another
URL. Update `PROD_API_BASE` in `frontend/js/config.js` and `CORS_ALLOWED_ORIGINS` to match.

## Step 3 - Deploy the frontend (Netlify)

1. Go to <https://app.netlify.com> and sign in with GitHub.
2. Choose **Add new project -> Import an existing project -> GitHub -> `sjnivas777/ms-dairy`**.
3. Netlify reads `netlify.toml`:
   - Publish directory: `frontend`
   - Build command: empty (no build)
4. Click **Deploy**. You get a URL like `https://ms-dairy-xyz.netlify.app`.
5. In Render, set `CORS_ALLOWED_ORIGINS` to that Netlify URL and save (the service redeploys).
6. Confirm `PROD_API_BASE` in `frontend/js/config.js` equals your Render URL. If you change it,
   commit and push; Netlify redeploys automatically.

## Step 4 - Verify online

- Open the Netlify URL. Products should load with images.
- Test customer register and login.
- Test admin login at `/pages/admin-login.html` with `ADMIN_EMAIL` / `ADMIN_PASSWORD`.
- Check the browser console for errors.

## Never commit

- `.env` files, database passwords, `JWT_SECRET`, or personal access tokens.
- Use the hosting dashboards for secrets. The repo has only `.env.example` with placeholders.
