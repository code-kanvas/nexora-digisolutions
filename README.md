# Nexora DigiSolutions

Spring Boot 3.5 / Java 21 application for Nexora DigiSolutions Private Limited.

## Run locally

```powershell
.\mvnw.cmd spring-boot:run
```

The default configuration uses a local H2 database for immediate startup. Open `http://localhost:8080`.

Default admin credentials are configurable with `ADMIN_USERNAME` and `ADMIN_PASSWORD`. The application creates the initial admin account at startup; no public registration endpoint exists.

## MySQL

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, for example:

`DB_URL=jdbc:mysql://localhost:3306/nexora_digisolutions?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC`

Create the database if needed:

```sql
CREATE DATABASE nexora_digisolutions CHARACTER SET utf8mb4;
```

Hibernate updates the schema automatically.

## External integrations

### SMTP

Set `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `NOTIFICATION_EMAIL`. Gmail requires an App Password; normal account passwords may not work.

### Google Sheets

Create a Google Cloud service account, enable Google Sheets API, download its JSON key, share the target spreadsheet with the service account email, and set:

- `GOOGLE_CREDENTIALS_PATH`
- `GOOGLE_SPREADSHEET_ID`
- `GOOGLE_SHEET_NAME`

The spreadsheet must contain a sheet named by `GOOGLE_SHEET_NAME`.

### WhatsApp Business Cloud API

Register an approved Meta WhatsApp Business app and obtain:

- a permanent or managed access token
- phone-number ID
- webhook verify token

Set `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID`, and `WHATSAPP_VERIFY_TOKEN`. Configure `https://your-domain/api/whatsapp/webhook` in Meta with the same verify token and subscribe to messages.

### Website chat

Set `OPENAI_API_KEY` in the server environment to enable the website chat. `OPENAI_MODEL` is optional and defaults to `gpt-4.1-mini`. The API key must never be placed in frontend code. If the key is not configured, the chat directs visitors to the contact page or WhatsApp.

### Excel

The report is generated at `EXCEL_REPORT_PATH` and can be downloaded by authenticated admins.

## Security

Admin routes use Spring Security form login and BCrypt password hashing. CSRF is enabled for browser forms and disabled only for the documented JSON and webhook API endpoints.
