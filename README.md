markdown
🛠️ Spring Boot Projekt – Produktverwaltung mit MySQL & JWT

Dies ist ein Lernprojekt, das mit Spring Boot erstellt wurde, um eine einfache REST-API für die Verwaltung von Produkten und Benutzern bereitzustellen. Es unterstützt JWT-Authentifizierung, Rollenüberprüfung, MySQL-Datenbankintegration und Validierung.

 ✅ Funktionen

- 🔐 Benutzer-Authentifizierung mit JWT
- 🔒 Rollenprüfung (Admin vs. Nicht-Admin)
- 📦 CRUD-Funktionen für Produkte (Erstellen, Anzeigen, Löschen, Suchen)
- ✅ Datenvalidierung mit @Valid (z. B. Name nicht leer, Preis positiv)
- 🧩 MySQL-Anbindung über Spring Data JPA
- 📄 Fehlerbehandlung mit @RestControllerAdvice
- 🌐 API-Endpunkte testbar über Postman

---
🧱 Technologien
- Java 17+
- Spring Boot
- Spring Web, Spring Security
- Spring Data JPA
- MySQL
- Jakarta Bean Validation (@NotBlank, @Positive usw.)
- JWT (JSON Web Token)

---
🚀 Projekt starten

✅ Voraussetzungen
- Java 17 oder höher
- Maven installiert (mvn -v prüfen)
- MySQL-Server läuft

📁 MySQL-Datenbank vorbereiten
sql
CREATE DATABASE projektdb;
CREATE USER 'projektuser'@'localhost' IDENTIFIED BY '123456';
GRANT ALL PRIVILEGES ON projektdb.* TO 'projektuser'@'localhost';

⚙️ application.properties
properties
spring.datasource.url=jdbc:mysql://localhost:3306/projektdb
spring.datasource.username=projektuser
spring.datasource.password=123456
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
server.port=8080

▶️ Starten mit Maven

bash
mvn spring-boot:run

🔍 Beispiel-API-Calls (Postman)

➕ Produkt anlegen (POST /api/products)

json
{
  "name": "Maus",
  "description": "Kabellos",
  "price": 19.99
}

❌ Bei ungültigen Daten
json
{
  "errors": [
    "Name darf nicht leer sein.",
    "Preis muss positiv sein."
  ]
}

---
📌 ToDo / Erweiterungen

* 🔄 Update-Funktion (PUT)
* 🧪 Tests (JUnit + MockMvc)
* 🖼️ Produktbilder hochladen



👨‍💻 Autor
Dieses Projekt wurde von mir erstellt, um Spring Boot und Webentwicklung mit Datenbank, Security und REST-API zu lernen.


Hossam Obideen 



