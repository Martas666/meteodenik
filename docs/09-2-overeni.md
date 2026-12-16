# Cvičení 9.2 – Periodická aktualizace historie

HistorieWorker je naplánován jako periodická úloha s intervalem 15 minut, značkou meteo a podmínkami na dostupnost sítě a nevybitou baterii.

Vynucení systémové úlohy přes ADB proběhlo, ale WorkManager další běh nespustil. Funkčnost byla následně ověřena opětovným naplánováním úlohy.

## Výpis z Logcatu

- 19:11:32 – Načtení historie selhalo.
- 19:12:04 – Načtení historie selhalo.
- 19:13:06 – Historie načtena: Zlín, počet dnů: 7, pokus 3.

Výpis potvrzuje úspěšné načtení historie a správné fungování exponenciálního backoffu při chybě.
