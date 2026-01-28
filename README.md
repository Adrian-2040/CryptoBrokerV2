# CryptoBroker

## Spis Treści
- [Funkcjonalności](#funkcjonalności)
- [Architektura](#architektura)
- [Instalacja i uruchomienie](#instalacja-i-uruchomienie)
- [Testowanie](#testowanie---krok-po-kroku)
---



## Funkcjonalności

### Główne możliwości:

1. **Obsługa transakcji kryptowalutowych**
    - Kupno kryptowalut (BTC)
    - Sprzedaż kryptowalut (BTC)
    - Automatyczne obliczanie kosztów transakcji

2. **Integracja z API**
    - Pobieranie aktualnej ceny Bitcoin z CoinGecko API
    - Fallback - ręczne podanie ceny w przypadku błędu API

3. **Ocena ryzyka (DMN)**
    - Automatyczna ocena poziomu ryzyka transakcji (LOW/MEDIUM/HIGH)
    - Bazuje na: kwocie transakcji, poziomie użytkownika, zmienności rynku

4. **Dynamiczne obliczanie prowizji (DMN)**
    - Prowizja zależy od: kwoty, poziomu użytkownika, typu transakcji
    - Zakres prowizji: 0.3% - 2.0%

5. **Error Handling**
    - Boundary Events na błędy walidacji, API, braku środków
    - Kompensacja i rollback transakcji
    - Zgłaszanie incydentów do zespołu supportu

6. **Subprocess**
    - Embedded subprocess dla wykonania transakcji
    - Izolacja logiki biznesowej

7. **Message Events**
    - Komunikacja między procesami po zakończeniu transakcji

8. **User Tasks z formularzami**
    - Potwierdzenie transakcji wysokiego ryzyka
    - Ręczne podanie ceny przy błędzie API

---

## Architektura

### Proces BPMN - Główny flow:

```
Start 
  → Waliduj użytkownika (+ Error Boundary)
  → Pobierz cenę z API (+ Error Boundary → User Task: Podaj cenę ręcznie)
  → Oceń ryzyko (DMN Table)
  → Gateway: HIGH risk? 
      → TAK: User Task: Zatwierdź transakcję
      → NIE: Przejdź dalej
  → SUBPROCESS: Wykonaj transakcję
      → Sprawdź portfel
      → Gateway: KUP/SPRZEDAJ?
          → KUP: Sprawdź środki (+ Error Boundary) → Wykonaj kupno
          → SPRZEDAJ: Sprawdź posiadanie → Wykonaj sprzedaż
      → Oblicz prowizję (DMN Table)
  → Wyślij email z potwierdzeniem
  → Message Event
  → Zapisz transakcję w bazie
  → End: Success
```

### DMN Tables:

**1. cryptoRiskAssessment.dmn**
- Input: kwota, userLevel, volatility
- Output: riskLevel (LOW/MEDIUM/HIGH)
- 5 reguł decyzyjnych

**2. cryptoFeeCalculation.dmn**
- Input: kwota, userLevel, akcja
- Output: prowizja (%)
- 5 reguł decyzyjnych

---

## Instalacja i uruchomienie

- Znajdź klasę `CryptoBrokerApplication.java`
- Kliknij prawym przyciskiem myszy
- Wybierz **Run 'CryptoBrokerApplication'**

---

## Testowanie

### SCENARIUSZ 1: Podstawowa transakcja KUPNA

#### 1.1. Uruchom proces

W przeglądarce wklej:
```
http://localhost:8080/api/process/start?akcja=KUP&userId=user123
```

**Oczekiwany rezultat:**
```
Proces CryptoBroker uruchomiony z akcją: KUP dla usera: user123
```

#### 1.2. Sprawdź Dashboard w Cockpit

Wklej w przeglądarce:
```
http://localhost:8080/camunda/app/cockpit/default/#/dashboard
```

**Co sprawdzić:**
- **Running Process Instances**: powinno być **1** (lub więcej)
- **Open Human Tasks**: powinno być **0** (proces przejdzie automatycznie)
- **Process Definitions**: **1** (cryptoMainProcess)

#### 1.3. Sprawdź logi w konsoli IntelliJ

Powinieneś zobaczyć:
```
✓ Użytkownik user123 zwalidowany (poziom: ADVANCED)
Pobrano cenę BTC z API: $XXXXX
✓ Środki wystarczające
✓ KUPNO WYKONANE:
  - Kupiono: 0.5 BTC
  - Cena: $XXXXX
  - Koszt: $XXXXX
  ...
📧 WYSYŁAM EMAIL DO: user123@crypto.com
📨 Wysłano message event
Transakcja zapisana w systemie
```

#### 1.4. Sprawdź zakończony proces (History)

Po ~5 sekundach proces się zakończy.

**Opcja A - H2 Console:**
```
http://localhost:8080/h2-console
```
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **User**: `sa`
- **Password**: (zostaw puste)
- Kliknij **Connect**

**Wykonaj SQL:**
```sql
SELECT * FROM ACT_HI_PROCINST ORDER BY START_TIME_ DESC;
```

Zobaczysz wszystkie procesy z kolumną `END_TIME_` (czas zakończenia).

---

### SCENARIUSZ 2: Transakcja SPRZEDAŻY

#### 2.1. Uruchom proces sprzedaży

```
http://localhost:8080/api/process/start?akcja=SPRZEDAJ&userId=user456
```

#### 2.2. Sprawdź w Cockpit

```
http://localhost:8080/camunda/app/cockpit/default/#/dashboard
```
---

### SCENARIUSZ 3: Transakcja WYSOKIEGO RYZYKA (User Task)

#### 3.1. Uruchom proces z wysokim ryzykiem

**Opcja A - przez przeglądarkę (symulacja):**
```
http://localhost:8080/api/process/start?akcja=KUP&userId=beginner_user
```

#### 3.2. Sprawdź Dashboard

```
http://localhost:8080/camunda/app/cockpit/default/#/dashboard
```

#### 3.3. Idź do Tasklist

```
http://localhost:8080/camunda/app/tasklist/default/
```

**Co zobaczysz:**
1. Kliknij **"Add a simple filter"** (jeśli nie ma filtra)
2. Zobaczysz task
3. **Kliknij** na task
4. **Kliknij "Claim"** (przejmij task)
5. Zobaczysz formularz:
    - ☑️ **"Zatwierdź?"** checkbox
    - Zaznacz lub odznacz
6. **Kliknij "Complete"**

**Jeśli zaznaczyłeś:**
- Proces pójdzie dalej (do subprocesu transakcji)

**Jeśli odznaczyłeś:**
- Proces zakończy się na **End Event: "Rejected"**

---

### SCENARIUSZ 4: Błąd API - Manual Price (User Task)

#### 4.1. Symuluj błąd API

Aby wywołać błąd API, możesz:
- Tymczasowo wyłączyć internet
- Lub zmienić URL w `PobierzCeneKrypto.java` na nieprawidłowy

Uruchom proces:
```
http://localhost:8080/api/process/start?akcja=KUP
```

#### 4.2. Sprawdź Tasklist

```
http://localhost:8080/camunda/app/tasklist/default/
```

Zobaczysz task: **"Podaj cenę ręcznie"**

#### 4.3. Wypełnij formularz

1. Kliknij na task
2. Kliknij **"Claim"**
3. Wpisz cenę np. `50000`
4. Kliknij **"Complete"**

Proces pójdzie dalej z ręcznie podaną ceną!

---

### SCENARIUSZ 5: Błąd - Brak środków (Error Boundary)

#### 5.1. Uruchom proces z małym saldem

#### 5.2. Sprawdź logi

W konsoli zobaczysz:
```
✗ BRAK ŚRODKÓW! Potrzeba: $500000, Dostępne: $1000
🚨 INCYDENT ZGŁOSZONY!
```

#### 5.3. Sprawdź Cockpit

Proces zakończył się **Error End Event: "Brak środków"**

---


### 🎯 SCENARIUSZ 6: Pełny przegląd wszystkich funkcjonalności

#### 6.1. Uruchom kilka procesów jednocześnie

```
http://localhost:8080/api/process/start?akcja=KUP
http://localhost:8080/api/process/start?akcja=SPRZEDAJ
http://localhost:8080/api/process/start?akcja=KUP
```

#### 6.2. Zobacz wszystkie na diagramie

```
http://localhost:8080/camunda/app/cockpit/default/#/processes
```
---

## Elementy BPMN

### Service Tasks (8):
- Waliduj użytkownika
- Pobierz cenę API
- Sprawdź portfel
- Sprawdź środki
- Sprawdź posiadanie
- Wykonaj kupno
- Wykonaj sprzedaż
- Wyślij email
- Zapisz DB
- Zgłoś incydent

### User Tasks (2):
- Podaj cenę ręcznie (z formularzem)
- Zatwierdź HIGH risk (z formularzem)

### Business Rule Tasks (2):
- Oceń ryzyko (DMN)
- Oblicz prowizję (DMN)

### Gateways (4):
- Exclusive Gateway: Merge ceny API/Manual
- Exclusive Gateway: Ocena ryzyka (LOW/MED/HIGH)
- Exclusive Gateway: Zatwierdzenie/Odrzucenie
- Exclusive Gateway: KUP/SPRZEDAJ
- Exclusive Gateway: Merge po transakcji

### Events:
- Start Event (1)
- End Events (5): Success, Rejected, Error, ValidationError, InsufficientFunds
- Message Throw Event (1)
- Timer Event (w subprocessie, 5 sekund)
- Boundary Events (3): ValidationError, ApiError, InsufficientFunds

### Subprocess:
- Embedded Subprocess: "Wykonaj transakcję"

### Error Handling:
- 3 typy błędów: VALIDATION_ERROR, API_FAILURE, INSUFFICIENT_FUNDS
- Boundary Events na Service Tasks
- Error End Events
- Kompensacja i rollback

---

## Koncepty BPMN zaimplementowane

1. **Error Boundary Events** - obsługa błędów na poziomie BPMN
2. **Embedded Subprocess** - izolacja logiki biznesowej
3. **DMN Integration** - Business Rule Tasks z tabelami decyzyjnymi
4. **Message Events** - komunikacja między procesami
5. **Exclusive Gateways** - rozgałęzienia z warunkami
6. **User Tasks z formularzami** - interakcja z użytkownikiem
7. **API Integration** - wywołanie zewnętrznego REST API
8. **Compensation** - rollback i wycofywanie transakcji
9. **Multiple End Events** - różne zakończenia procesu
10. **Process Variables** - przekazywanie danych między taskami

---

## Przydatne linki

### Aplikacja (po uruchomieniu):
- **Cockpit Dashboard**: http://localhost:8080/camunda/app/cockpit/default/#/dashboard
- **Tasklist**: http://localhost:8080/camunda/app/tasklist/default/
- **H2 Console**: http://localhost:8080/h2-console
- **Start procesu (GET)**: http://localhost:8080/api/process/start?akcja=KUP

### H2 Database:
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **User**: `sa`
- **Password**: (puste)

---