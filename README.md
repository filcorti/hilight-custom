<img src="docs/media/hilight-studio-logo.png" alt="HiLight Studio logo" width="112" align="right">

# HiLight Custom

Fork personalizzato di **HiLight Studio** per controllare la barra a otto LED HiLight sui dispositivi **Pixel 11 Pro**.

[![Android checks](https://github.com/filcorti/hilight-custom/actions/workflows/android.yml/badge.svg)](https://github.com/filcorti/hilight-custom/actions/workflows/android.yml)
[![Latest release](https://img.shields.io/github/v/release/filcorti/hilight-custom?include_prereleases&label=release)](https://github.com/filcorti/hilight-custom/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-2f81f7.svg)](LICENSE)

> [!IMPORTANT]
> **HiLight Custom** è sperimentale e supporta esclusivamente **Pixel 11 Pro**, **Pixel 11 Pro XL** e **Pixel 11 Pro Fold** con **Android 17 (API 37)**. Non è affiliato né approvato da Google.

<p align="center">
  <img src="docs/media/screen-live.png" alt="Scheda Live di HiLight Custom" width="320">
</p>

## Screenshot

<table>
<tr>
<td width="25%"><img src="docs/media/screen-apps.png" alt="Scheda App con regole per app, badge parola chiave e anteprima LED"></td>
<td width="25%"><img src="docs/media/screen-editor.png" alt="Editor regola con selettore pattern Material 3 e selettore colore"></td>
<td width="25%"><img src="docs/media/screen-setup.png" alt="Impostazioni Comportamento con Spegnimento automatico e Breathe Reminder"></td>
<td width="25%"><img src="docs/media/screen-setup-rest.png" alt="Impostazioni Riposo con Ore di silenzio, DND e limiti batteria"></td>
</tr>
<tr>
<td align="center"><sub><b>Regole App</b></sub></td>
<td align="center"><sub><b>Editor Regola</b></sub></td>
<td align="center"><sub><b>Comportamento</b></sub></td>
<td align="center"><sub><b>Riposo &amp; Pause</b></sub></td>
</tr>
</table>

---

## Panoramica delle funzioni

L'interfaccia Material 3 Expressive è organizzata in **3 schede principali** (**Live**, **App**, **Impostazioni**) pensate per gestire rapidamente notifiche, segnali di sistema e sicurezza hardware, con pieno supporto per **Italiano**, **Inglese** e **Giapponese** (selezionabili anche per singola app dalle impostazioni lingua di Android).

---

### 1. Scheda **Live** & Quick Settings Tile

- **Anteprima interattiva in tempo reale**: mostra il modello del telefono e la barra a 8 LED animata dallo stesso motore [Renderer.java](core/src/com/hilight/core/Renderer.java) usato sui LED fisici, garantendo fedeltà matematica tra anteprima e hardware.
- **Interruttore generale On/Off**: prende o rilascia il controllo della barra LED al sistema, con spiegazione chiara quando un'impostazione sta mettendo in pausa i LED (Ore di silenzio, Batteria scarica, Risparmio energetico, Schermo acceso, A faccia in giù).
- **Stato protezioni hardware live**: mostra il countdown di spegnimento automatico, la percentuale di duty cycle utilizzata negli ultimi 10 minuti, il PID del renderer e lo stato della sessione.
- **Prova rapida effetti (5 pattern)**: lancia un test di 4 secondi direttamente sui LED fisici scegliendo tra **Lampeggio**, **Inseguimento**, **Arcobaleno**, **Barra (Meter)** e **Fuoco**.
- **Riepilogo regole app**: vista immediata delle regole configurate e di quante sono attive.
- **Quick Settings Tile**: riquadro rapido nella tendina di Android per attivare/disattivare HiLight senza aprire l'app (pressione prolungata per aprire direttamente l'app).

---

### 2. Scheda **App** (Regole per app, chat, contatti e parole chiave)

- **Regole per singola app o "Qualsiasi app"**:
  - **Su notifica**: attiva un effetto luminoso all'arrivo di una notifica.
  - **Mentre aperta (Foreground)**: mantiene un effetto finché l'app scelta resta in primo piano (il monitoraggio si sospende automaticamente a schermo spento per risparmiare batteria).
  - **Regola generica "Qualsiasi app"** con elenco personalizzabile di **app escluse**.
  - **Colore automatico dall'icona**: alla creazione di una nuova regola viene estratto automaticamente il colore dominante dall'icona dell'app.
- **Regole per singolo contatto o chat**:
  - Dedica un colore ed effetto specifico a una persona o chat (WhatsApp, Telegram, Discord, ecc.).
  - Tre modalità di selezione senza chiedere il permesso Contatti: scelta dalle **chat viste di recente**, **Apprendi il prossimo messaggio** oppure **selettore contatti di sistema**.
  - **Abbinamento con ID chat stabile**: continua a funzionare anche se la chat viene rinominata (con opzione *Ri-apprendi questa chat* in caso di cambio ID).
  - Opzione **Anche quando scrive in un gruppo** per distinguere le chat dirette dai messaggi nei gruppi.
- **Personalizzazione visiva completa**:
  - **Selettore pattern Material 3 (`ChipSelector`)**: *Lampeggio*, *Inseguimento*, *Arcobaleno*, *Barra*, *Fuoco*, *Fisso* (oltre al supporto ai preset salvati).
  - **Color Picker avanzato**: colori calibrati rapidi, slider Tonalità/Saturazione/Intensità, **Colore casuale ogni volta** e codice **HEX** con copia/incolla.
  - **Durata personalizzabile** (da 2s a 30s, estendibile fino a 1 minuto con doppia conferma) e tasto **Prova sui LED** direttamente nell'editor.
  - **Copia impostazioni su un'altra app** e indicatore **Ultima corrispondenza** su ogni card.
- **Opzioni avanzate per notifiche**:
  - **Filtro tipo evento**: scegli tra **Tutti**, **Solo Messaggi** o **Solo Chiamate** (rileva notifiche di chiamata `CallStyle` / `CATEGORY_CALL`).
  - **Doppia bussata (Double Knock)**: se arrivano più messaggi consecutivi dalla stessa chat entro **15 secondi**, l'effetto scala automaticamente per attirare l'attenzione (2° messaggio → *Battito* rapido; 3°+ messaggio → *Rimbalzo* dinamico).
  - **Filtro parola chiave**: attiva la regola solo se titolo, testo o mittente contengono una parola specifica (es. *Urgente*, *Bonifico*, *OTP*). È possibile creare più regole con parole chiave diverse per la stessa app senza sovrascriverle.
  - **Ignora notifiche silenziose**, **Solo a schermo spento** e **Solo a faccia in giù** configurabili per singola regola.

---

### 3. Scheda **Impostazioni** (Comportamento, Riposo, Sistema)

#### Comportamento
- **Spegnimento automatico**: limite di durata per gli effetti continui (default 30s, estendibile fino a 5 minuti con doppia conferma).
- **Breathe Reminder (Promemoria notifiche a schermo spento)**: emette un delicato impulso *Respiro* verde a basso consumo (15% luminosità) ogni **15s / 30s / 60s** finché restano notifiche non lette che hanno attivato una regola utente. Si interrompe subito all'accensione dello schermo o alla rimozione della notifica e rispetta DND, Ore di silenzio e Pocket Guard.
- **Condizioni di accensione**:
  - **Solo a schermo spento** (globale).
  - **Solo a faccia in giù** (globale) con avviso di primo utilizzo e stato del sensore in tempo reale.
- **Aspetto**: supporto **Material You (Colori dallo sfondo)**.

#### Riposo & Segnali dispositivo
- **Ore di silenzio (unificate)**:
  - Programmazione giornaliera oppure **per singolo giorno della settimana** (supporta fasce notturne a cavallo della mezzanotte) con selettore orario Material 3.
  - Opzione **Attenua invece di spegnere** (riduce la luminosità tra 2% e 40% invece di spegnere i LED).
- **Protezioni energetiche e DND**:
  - **Rispetta Non Disturbare (DND)**.
  - **Pausa con Risparmio energetico** di Android.
  - **Pausa con batteria scarica** sotto una soglia personalizzabile (ignorata durante la ricarica).
- **Pocket Guard (In tasca)**:
  - Usa **sensore di prossimità + accelerometro** in modo non bloccante per bloccare i LED quando il telefono è in tasca o in borsa, evitando falsi positivi quando il telefono è appoggiato in piano a faccia in giù su un tavolo.
- **Indicatore di ricarica**:
  - Mentre è collegato al caricabatterie, lampeggia per 2 secondi ogni 15 secondi nel colore di ricarica; raggiunta la percentuale configurata (1%–100%), mostra luce fissa nel colore di carica completa.
- **Indicatore Batteria all'attivazione DND**:
  - Quando si attiva **Non Disturbare** (incluso *Capovolgi per non disturbare*), mostra per 2 secondi lo stato della batteria sugli 8 LED (anche se *Rispetta DND* è attivo):
    - `< 25%`: **2 LED Rossi**
    - `25% – 49%`: **4 LED Arancioni**
    - `50% – 74%`: **6 LED Ciano**
    - `75% – 100%`: **8 LED Verdi**
- **Segnale chiamata in arrivo**:
  - Colore e animazione personalizzabili (*Lampeggio*, *Inseguimento*, *Arcobaleno*, *Barra*, *Fuoco*) per le chiamate in arrivo segnalate da Android.

#### Sistema & Manutenzione
- **Stato Demone HiLight**: stato live della connessione (`Connesso` / `Offline`) e trasporto attivo.
- **Backup e Ripristino JSON**: esporta e reimporta tutte le regole app e le impostazioni su file JSON tramite il selettore file di Android.
- **Permessi di accesso & Ispettore notifiche**:
  - Collegamenti rapidi con stato live per **Accesso alle notifiche** e **Accesso ai dati di utilizzo**.
  - **Ispettore notifiche** (esportabile/condivisibile in JSON senza mai includere il testo dei messaggi) per capire perché una regola è scattata o meno.
  - **Dimentica chat memorizzate** per cancellare in qualsiasi momento l'elenco locale dei nomi chat.
- **Renderer privilegiato (Root / Shizuku / ADB)**:
  - Rilevamento automatico di **Root** se presente.
  - Supporto **Shizuku** (v12+) con opzione **Avvisa quando Shizuku si ferma** (anche dopo il riavvio del telefono).
  - Supporto **ADB** con comando pronto da copiare (bash/PowerShell e `cmd.exe`) o inviare al PC.
- **Diagnostica LED & Test**:
  - **Test completo** con invio notifica di prova immediata o ritardata di 5 secondi (avvisa subito se bloccata da DND/guardie).
  - **Copia diagnostica LED** (privacy-safe) per segnalazioni bug.
  - **Riprova pulizia LED**: invia tre passaggi solo nero per spegnere eventuali LED rimasti accesi quando HiLight è spento.
  - **Priorità sessione** (`-10` .. `+10`) per decidere se prevalere o cedere agli effetti di sistema.
- **Controllo aggiornamenti integrato**: controlla direttamente le release pubblicate su `filcorti/hilight-custom` e apre la pagina di download, con link rapido a GitHub Actions CI.

---

## Installazione e configurazione

### 1. Scarica l'APK

Scarica l'ultimo APK dalla pagina **[GitHub Releases](https://github.com/filcorti/hilight-custom/releases)** (oppure controlla direttamente da **Impostazioni → Sistema → Verifica aggiornamenti** se hai già installato l'app).

Puoi installarlo direttamente sul dispositivo oppure tramite ADB:

```bash
adb install -r app-release.apk
```

### 2. Configura il renderer privilegiato

HiLight richiede accesso privilegiato al servizio luci di Android. Dopo ogni riavvio del telefono il renderer va riavviato:

- **Root**: se il Pixel ha il root, apri l'app, attiva HiLight e approva la richiesta del tuo gestore root (Magisk / KernelSU). Nessun altro passaggio richiesto.
- **Shizuku** (senza PC):
  1. Installa [Shizuku](https://shizuku.rikka.app/) v12 o successivo e avvialo tramite *Debug wireless*.
  2. In HiLight vai su **Impostazioni → Sistema → Renderer Privilegiato**, tocca **Richiedi accesso** e approva.
  3. (Opzionale) Attiva **Avvisa quando Shizuku si ferma** per ricevere un promemoria dopo i riavvii.
- **ADB** (da computer):
  1. Collega il Pixel con *Debug USB* attivo.
  2. Copia il comando da **Impostazioni → Sistema → Renderer Privilegiato → ADB** ed eseguilo da terminale (usa **Copia per cmd.exe** sul Prompt di Windows).

### 3. Concedi i permessi opzionali

In **Impostazioni → Sistema → Permessi di Accesso**:
- **Notifiche**: necessario per regole notifiche, contatti, parole chiave, DND, chiamate e Breathe Reminder.
- **Uso App**: necessario solo per le regole *Mentre aperta*.

---

## Limiti di sicurezza hardware

Il renderer applica comunque questi limiti di protezione a basso livello:

- Effetti continui limitati a 30 secondi di default (massimo 5 minuti).
- Effetti di notifica limitati a 1 minuto.
- Riduzione automatica della luminosità dopo 10 secondi di luce continua.
- Duty cycle massimo del 50% su qualsiasi finestra mobile di 10 minuti (oltre il limite i LED entrano in pausa di sicurezza).
- Risparmio energetico, batteria scarica, Ore di silenzio, Pocket Guard, stato schermo e DND possono mettere in pausa l'output.

> L'uso continuo prolungato dei LED HiLight non è stato testato a lungo termine dal produttore. L'uso di build personalizzate è sotto la responsabilità dell'utente.

---

## Privacy

- **Nessuna telemetria, nessun account, nessuna pubblicità.**
- L'accesso a Internet è usato **solo** quando tocchi **Verifica aggiornamenti** (interroga l'API pubblica di GitHub per `filcorti/hilight-custom`).
- Tutte le regole, le impostazioni e la lista delle chat viste restano **esclusivamente sul dispositivo** e possono essere cancellate in qualsiasi momento.
- Il testo dei messaggi non viene mai salvato, mai scritto nei log e mai incluso nell'Ispettore notifiche o nella Diagnostica LED.
- **Copia diagnostica LED** esporta solo metadati tecnici (versione app/Android, trasporto, stato sessione/cleanup) escludendo notifiche, pacchetti, account, seriale, Android ID e logcat.

---

## Compilazione da sorgente

Requisiti:
- **JDK 21** (o toolchain configurata da Gradle)
- **Android SDK Platform 37.0**

```bash
git clone https://github.com/filcorti/hilight-custom.git
cd hilight-custom
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Per compilare la release ottimizzata con R8:

```bash
./gradlew :app:assembleRelease
```

---

## Documentazione e Crediti

- [Changelog](CHANGELOG.md)
- [Dettagli tecnici del renderer](docs/TECHNICAL.md)
- Basato sul progetto open source **[HiLight Studio](https://github.com/DhananjayBhosale/hilight-studio)** di Dhananjay Bhosale.

## Licenza

Distribuito con licenza **[MIT](LICENSE)**.
