# SNR Dental – website, booking and clinic management
Spring Boot 3 (Java 25) + PostgreSQL + a multi-page static website.

## Run with Docker
1. Copy `.env.example` to `.env` and fill in strong values.
2. `docker compose up --build` -> http://localhost:8080 (admin login: ADMIN_EMAIL / ADMIN_PASSWORD)

## Run in IntelliJ
Create an empty database `snr_dental`. Add environment variables in the Run Configuration:
`DB_USER=postgres;DB_PASSWORD=...;JWT_SECRET=<40+ chars>;ADMIN_PASSWORD=<12+ chars>`, then run `SnrDentalApplication`. Tests: `mvn test`.

## First setup (admin panel -> /portal.html)
- Staff tab: add Dr. Sunhera Nikhil Raj as DOCTOR (exact name), plus receptionist and assistant.
- Services tab: edit the service names and prices shown on the website.

## Pages
index, services, about, gallery, faq, contact, book, portal (dashboard for every role).
Roles: ADMIN, DOCTOR, RECEPTIONIST, ASSISTANT, PATIENT. Invoices can be printed or saved as PDF from the Billing tab.

## Before going live
HTTPS on your own domain (Caddy / Nginx / cloud load balancer), daily PostgreSQL backups, privacy policy and patient consent text.
