# Watchdog Selenium App

Una applicazione Java che utilizza Selenium WebDriver per monitorare e controllare automaticamente un browser Chrome, con un'interfaccia utente Swing per gestire l'automazione.

## Scarica e avvia

[Note di rilascio di Watchdog 1.0.0](https://github.com/Dario-dev-fe/Watchdog/releases/tag/v1.0.0)

[![Scarica Watchdog.jar](https://img.shields.io/badge/Scarica-Watchdog.jar-84F5FA?style=for-the-badge&logo=github)](https://raw.githubusercontent.com/Dario-dev-fe/Watchdog/263f7f7c88d0180ab30fd7ca89df18e27140fd7c/Watchdog.jar)

Per usare Watchdog servono **Java 25 o superiore** e **Google Chrome** aggiornato.
Scarica [Watchdog.jar](https://raw.githubusercontent.com/Dario-dev-fe/Watchdog/263f7f7c88d0180ab30fd7ca89df18e27140fd7c/Watchdog.jar), apri il terminale nella cartella del download ed esegui

```bash
java -jar Watchdog.jar
```

Inserisci l'indirizzo e premi **Avvia monitoraggio**. Watchdog chiude tutte le schede e le finestre secondarie nella sessione di Chrome che avvia.

## Funzionalità

- **Automazione Web**: Avvia un'istanza di Chrome e naviga a un URL specificato
- **Watchdog**: Monitora continuamente la pagina e chiude automaticamente popup e finestre indesiderate
- **Interfaccia Utente**: UI Swing con tema scuro personalizzato per controllare start/stop dell'automazione
- **Thread Sicuro**: Gestione thread-safe delle operazioni di automazione

## Prerequisiti per compilare dai sorgenti

Per compilare il progetto installa i seguenti strumenti.

- **Java JDK 25** o superiore
- **Apache Maven 3.6+**
- **Google Chrome** (versione recente)

## Compilazione dai sorgenti

1. **Clona il repository**:
   ```bash
   git clone https://github.com/Dario-dev-fe/Watchdog.git
   cd Watchdog/Selenium
   ```

2. **Compila il progetto**:
   ```bash
   mvn clean compile
   ```

3. **Crea il JAR eseguibile**:
   ```bash
   mvn package
   ```

## Come Usare

1. **Esegui l'applicazione**:
   ```bash
   java -jar target/SeleniumApp.jar
   ```

2. **Interfaccia Utente**:
   - Inserisci un indirizzo HTTP o HTTPS nel campo vuoto. Se ometti il protocollo, Watchdog usa HTTPS.
   - Premi **Avvia monitoraggio** o Invio.
   - Chrome si aprirà automaticamente e inizierà il monitoraggio
   - Premi **Ferma monitoraggio** per fermare l'automazione e chiudere il browser

## Come Funziona

L'applicazione è strutturata in tre componenti principali:

### DriverService
- Gestisce l'istanza di WebDriver Chrome
- Avvia e ferma l'automazione
- Coordina il thread watchdog

### UserInterfaceController
- Crea e gestisce l'interfaccia Swing
- Gestisce gli eventi dei pulsanti start/stop
- Applica lo styling personalizzato con font e colori

### App (Main)
- Punto di ingresso dell'applicazione
- Istanzia i servizi e avvia l'UI

### Thread Watchdog
Il thread di monitoraggio:
- Identifica la finestra principale del browser
- Chiude automaticamente nuove finestre/popup che si aprono
- Continua a monitorare finché l'automazione è attiva
- È configurato come daemon thread per una chiusura pulita

## Note Tecniche

- Utilizza Selenium WebDriver 4.35.0
- Supporta solo Chrome come browser
- L'automazione è thread-safe con AtomicBoolean
- Interfaccia scura con messaggi di stato ed errori in italiano
- Timeout di 30 secondi per il caricamento della pagina

## Troubleshooting

- **Errore "ChromeDriver not found"**: Assicurati che Chrome sia installato e aggiornato
- **Porta già in uso**: Chiudi eventuali istanze di Chrome esistenti
- **Problemi di compilazione**: Verifica che JDK 25 sia correttamente installato e configurato

