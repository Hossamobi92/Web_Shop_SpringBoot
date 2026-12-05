# Web-Shop – REST-API mit Spring Boot, Spring Security & JWT

Eine vollständige Produktverwaltung als REST-API mit Web-Oberfläche. Benutzer können sich registrieren und einloggen (JWT), alle sehen und durchsuchen die Produkte, **Admins** dürfen Produkte anlegen, bearbeiten und löschen.

Das Projekt startet **ohne Datenbank-Installation** (H2 im Arbeitsspeicher) und kann per Profil auf **MySQL** umgestellt werden.

<!-- Screenshot der Oberfläche hier einfügen, z. B.: ![Screenshot](docs/screenshot.png) -->

## Funktionen

- 🔐 **Registrierung & Login** mit JWT (JSON Web Token), Passwörter mit **BCrypt** gehasht
- 🔒 **Rollen** `USER` und `ADMIN` – Schreibzugriffe auf Produkte nur für Admins
- 📦 **CRUD für Produkte**: anzeigen, suchen, anlegen, ändern (PUT), löschen
- ✅ **Validierung** der Eingaben (z. B. Name nicht leer, Preis positiv, max. 2 Nachkommastellen)
- 🧩 **Einheitliche JSON-Fehler** (400, 401, 403, 404, 409) über `@RestControllerAdvice`
- 🌐 **Web-Oberfläche** (HTML/CSS/JavaScript) unter `http://localhost:8080`
- 🧪 **Integrationstests** mit JUnit 5 und MockMvc
- 🔑 **Keine Geheimnisse im Code**: JWT-Schlüssel und Passwörter kommen aus Umgebungsvariablen

## Technologien

| Bereich | Technik |
| --- | --- |
| Sprache | Java 17 |
| Framework | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Authentifizierung | JWT (jjwt 0.11.5), BCrypt |
| Datenbank | H2 (Standard) oder MySQL 8 |
| Tests | JUnit 5, Spring Boot Test, MockMvc |
| Build | Maven |

## Projektstruktur

```
src/main/java/com/projekt
├── ProjektApplication.java      Startklasse
├── config/DataInitializer.java  Admin-Benutzer und Beispielprodukte beim Start
├── controller/                  REST-Endpunkte (Auth, Produkte, Benutzer)
├── dto/                         Request-/Response-Objekte (Records)
├── exception/                   Eigene Exceptions und globale Fehlerbehandlung
├── model/                       JPA-Entities (Product, User, Role)
├── repository/                  Spring Data Repositories
├── security/                    SecurityConfig, UserDetailsService, JWT-Filter
└── service/                     Geschäftslogik
src/main/resources
├── application.properties       Standard-Konfiguration (H2)
├── application-mysql.properties MySQL-Profil
└── static/                      Web-Oberfläche (index.html, app.js, style.css)
```

## Schnellstart (ohne Datenbank)

Voraussetzungen: **Java 17+** und **Maven** (`java -version`, `mvn -v`).

```bash
git clone https://github.com/Hossamobi92/Web_Shop_SpringBoot.git
cd Web_Shop_SpringBoot
mvn spring-boot:run
```

Dann im Browser **http://localhost:8080** öffnen.

Beim ersten Start werden automatisch angelegt:
- ein Admin-Benutzer: **admin / admin123** (nur für die lokale Entwicklung!)
- vier Beispielprodukte

> Die H2-Datenbank liegt im Arbeitsspeicher – nach dem Beenden sind die Daten wieder im Ausgangszustand.

## Mit MySQL starten

1. Datenbank und Benutzer anlegen (eigenes Passwort wählen):

   ```sql
   CREATE DATABASE projektdb;
   CREATE USER 'projektuser'@'localhost' IDENTIFIED BY 'DEIN_PASSWORT';
   GRANT ALL PRIVILEGES ON projektdb.* TO 'projektuser'@'localhost';
   ```

2. Umgebungsvariablen setzen und mit dem Profil `mysql` starten:

   **Windows (PowerShell)**
   ```powershell
   $env:DB_PASSWORD="DEIN_PASSWORT"
   $env:JWT_SECRET="ein-langer-geheimer-schluessel-mit-mindestens-32-zeichen"
   $env:ADMIN_PASSWORD="ein-sicheres-admin-passwort"
   mvn spring-boot:run "-Dspring-boot.run.profiles=mysql"
   ```

   **Linux / macOS**
   ```bash
   export DB_PASSWORD="DEIN_PASSWORT"
   export JWT_SECRET="ein-langer-geheimer-schluessel-mit-mindestens-32-zeichen"
   export ADMIN_PASSWORD="ein-sicheres-admin-passwort"
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

### Umgebungsvariablen

| Variable | Bedeutung | Standard |
| --- | --- | --- |
| `JWT_SECRET` | Schlüssel zum Signieren der Tokens (mind. 32 Zeichen) | zufällig bei jedem Start |
| `ADMIN_USERNAME` | Name des Admin-Benutzers | `admin` |
| `ADMIN_PASSWORD` | Passwort des Admin-Benutzers | `admin123` (nur H2), im MySQL-Profil kein Admin ohne Angabe |
| `DB_URL` | JDBC-URL (MySQL-Profil) | `jdbc:mysql://localhost:3306/projektdb` |
| `DB_USERNAME` | Datenbank-Benutzer (MySQL-Profil) | `projektuser` |
| `DB_PASSWORD` | Datenbank-Passwort (MySQL-Profil) | – |
| `PORT` | Server-Port | `8080` |

## API-Übersicht

| Methode | Pfad | Zugriff | Beschreibung |
| --- | --- | --- | --- |
| POST | `/api/register` | öffentlich | Benutzer registrieren (Rolle immer `USER`) |
| POST | `/api/login` | öffentlich | Login, liefert JWT |
| GET | `/api/users/me` | eingeloggt | eigener Benutzer |
| GET | `/api/products` | öffentlich | alle Produkte |
| GET | `/api/products/search?name=maus` | öffentlich | Suche nach Namen |
| GET | `/api/products/{id}` | öffentlich | ein Produkt |
| POST | `/api/products` | Admin | Produkt anlegen |
| PUT | `/api/products/{id}` | Admin | Produkt ändern |
| DELETE | `/api/products/{id}` | Admin | Produkt löschen |

Geschützte Endpunkte erwarten den Header `Authorization: Bearer <token>`.

### Beispiele (curl)

```bash
# Login als Admin
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# Antwort: {"token":"eyJ...","username":"admin","role":"ADMIN"}

# Produkt anlegen (Token aus dem Login einsetzen)
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Maus","description":"Kabellos","price":19.99}'
```

Fehlerhafte Eingaben liefern eine einheitliche Antwort:

```json
{
  "status": 400,
  "error": "Bad Request",
  "errors": ["Name darf nicht leer sein.", "Preis muss positiv sein."],
  "timestamp": "2026-12-05T12:00:00Z"
}
```

## Tests ausführen

```bash
mvn test
```

Die Tests prüfen u. a. Registrierung und Login, Rollenrechte (401/403), Validierung, Suche und den kompletten Ablauf Anlegen → Ändern → Löschen.

## Mögliche Erweiterungen

- Warenkorb und Bestellungen
- Pagination und Sortierung der Produktliste
- Produktbilder hochladen
- Docker-Compose mit MySQL

## Autor

**Mohamed Hossam Obideen** – B.Sc. Wirtschaftsinformatik
[GitHub](https://github.com/Hossamobi92)

## Lizenz

MIT – siehe [LICENSE](LICENSE).
