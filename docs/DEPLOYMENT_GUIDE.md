# Cloud Deployment Guide (Supabase + Render + Vercel)

This guide explains how to deploy **CampusConnect** to production across **Supabase** (PostgreSQL), **Render** (Spring Boot Backend), and **Vercel** (AngularJS Frontend).

---

## Step 1: Create the Database on Supabase

1. Go to https://supabase.com and sign in → click **New Project**.
2. Name the project `campusconnect`, set a strong database password, and wait ~2 minutes for provisioning.
3. Open **Project Settings → Database → Connection String (Session Pooler / URI)** (Render free tier uses IPv4, so use the **Session Pooler** host `aws-0-<region>.pooler.supabase.com:5432` rather than IPv6-only direct `db.<ref>.supabase.co`).
4. Note your JDBC connection details:
   - `SPRING_DATASOURCE_URL`: `jdbc:postgresql://<pooler-host>:5432/postgres?sslmode=require`
   - `SPRING_DATASOURCE_USERNAME`: `postgres.<your-project-ref>`
   - `SPRING_DATASOURCE_PASSWORD`: `<your-supabase-db-password>`

*(Spring Boot's `hibernate.ddl-auto=update` and `DataInitializer` automatically create all 7 tables and seed sample data on first boot.)*

---

## Step 2: Deploy the Backend on Render

1. Push the repository to GitHub (already pushed to `main`).
2. Go to https://dashboard.render.com → **New + → Blueprint** (or **Web Service**).
3. Connect your GitHub repository `CampusConnect-College-Event-Management-System`.
   - If using Blueprint, Render detects [render.yaml](file:///Users/mukeshchoudhary/Desktop/untitled%20folder%202/render.yaml) automatically.
   - If creating a Web Service manually:
     - **Runtime:** `Docker`
     - **Root Directory:** `backend`
     - **Health Check Path:** `/api/health`
4. Set the Environment Variables on Render:
   - `SPRING_PROFILES_ACTIVE` = `prod`
   - `SPRING_DATASOURCE_URL` = `jdbc:postgresql://<pooler-host>:5432/postgres?sslmode=require`
   - `SPRING_DATASOURCE_USERNAME` = `postgres.<your-project-ref>`
   - `SPRING_DATASOURCE_PASSWORD` = `<your-supabase-db-password>`
   - `JWT_SECRET` = `<64+ char random secret>`
   - `QR_HMAC_SECRET` = `<32+ char random secret>`
   - `CORS_ORIGINS` = `https://*.vercel.app,http://localhost:3000`
   - `SEED_ENABLED` = `true`
5. Deploy and verify `https://<your-render-service>.onrender.com/api/health` returns `{"status":"UP","service":"CampusConnect"}`.

---

## Step 3: Deploy the Frontend on Vercel

1. If your Render URL differs from `https://campusconnect-backend.onrender.com`, update the `destination` in [frontend/vercel.json](file:///Users/mukeshchoudhary/Desktop/untitled%20folder%202/frontend/vercel.json) to `https://<your-render-service>.onrender.com/api/:path*` and push to GitHub.
2. Go to https://vercel.com/new → import `CampusConnect-College-Event-Management-System`.
3. Set **Root Directory** to `frontend`, Framework Preset to **Other** (no build command needed).
4. Click **Deploy**.
5. Open your live `https://<your-app>.vercel.app` URL! All `/api/*` requests proxy automatically to your Render Spring Boot backend.
