GitHub Inspector
GitHub Inspector to aplikacja łącząca Spring Boot (backend REST) i JavaFX (frontend desktop). Pozwala wpisać nazwę użytkownika GitHub i pobrać listę jego publicznych repozytoriów (bez forków) wraz z listą gałęzi i SHA ostatnich commitów.
Funkcjonalności
- Wyszukiwanie repozytoriów dla dowolnego użytkownika GitHub.
- Pobieranie tylko repozytoriów niebędących forkami.
- Wyświetlanie listy gałęzi wraz z SHA ostatniego commita.
- Obsługa błędów (np. gdy użytkownik nie istnieje).
- Backend w Spring Boot – frontend w JavaFX.
  Struktura projektu
  src/
  ├─ main/
  │   ├─ java/com/example/githubinspectorbackend/
  │   │   ├─ backend/        # Logika backendu, kontrolery, serwisy, klient GitHub API
  │   │   ├─ github/         # Klasy modelu danych GitHuba (repo, branch)
  │   │   ├─ domain/         # Klasy domenowe (ApiError, RepoInfo, BranchInfo)
  │   │   └─ client/         # JavaFX – MainApp, MainController
  │   └─ resources/
  │       ├─ application.properties  # Konfiguracja Spring Boot
  │       └─ main.fxml               # Widok JavaFX
  Wymagania
- Java 17 (np. Corretto 17)
- Maven 3.8+
- JavaFX SDK 21
- Dostęp do internetu (API GitHub)
  Konfiguracja
  Plik src/main/resources/application.properties:

server.port=8080
github.base-url=https://api.github.com
# github.token=ghp_...

Jeśli nie ustawisz tokena, GitHub pozwoli tylko na 60 zapytań na godzinę z jednego IP.
Uruchomienie
1. Backend (Spring Boot):
   mvn spring-boot:run -Dspring-boot.run.main-class=com.example.githubinspectorbackend.backend.BackendApplication

2. Frontend (JavaFX):
   mvn javafx:run

Lub w IntelliJ dodać VM options:
--module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml
API Backend
GET /api/users/{username}/repos
Zwraca listę repozytoriów danego użytkownika z gałęziami i SHA commitów.

