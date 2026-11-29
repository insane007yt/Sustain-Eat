# Sustain Eat

Sustain Eat is a Java Swing desktop application for analyzing food ingredients. It can classify ingredients locally and optionally use the Gemini API for AI-assisted analysis.

## Requirements

- JDK 11 or later
- Maven 3.8 or later
- MySQL is optional for database-backed history and ingredient/configuration data

## Build and run

From the project root:

```powershell
mvn clean package
mvn compile exec:exec
```

On Windows, `RUN.bat` and `RUN.ps1` run the application through Maven.

On first launch, the application creates a local `config.properties` with default settings. To customize settings beforehand, copy `config.example.properties` to `config.properties` and edit the copy. The local configuration file is ignored by Git.

The app's local analysis fallback works without MySQL. To use database-backed features, configure a MySQL connection in `config.properties` and provide the database tables expected by the application (`analyses`, `ingredients`, and `app_config`).

## Optional Gemini setup

Set `gemini.enabled=true` and provide your `gemini.api.key` in the local `config.properties` file. Do not commit API keys or database passwords.

## Project layout

```text
src/
  main/
    java/
      com/foodanalyzer/
        app/       Application entry point
        db/        Database connection management
        model/     Domain models and enums
        services/  Ingredient analysis and scoring
        ui/        Swing screens and components
        util/      Configuration and text utilities
pom.xml           Maven build and dependency definitions
config.example.properties
RUN.bat
RUN.ps1
```
