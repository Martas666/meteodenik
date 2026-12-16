
# Cvičení 9.1 – Ověření main-safe korutiny

Během načítání historie bylo možné scrollovat seznamem měst. Uživatelské rozhraní nezamrzlo.

Tlačítko pro načtení historie bylo během načítání deaktivované a zobrazil se indikátor. Po dokončení se zobrazilo sedm hodnot, případně chybová hláška.

## Výpis z Logcatu

```text
ViewModel před: main
HistorieZdroj začátek (Zlín): DefaultDispatcher-worker-1
HistorieZdroj konec: DefaultDispatcher-worker-1
ViewModel po: main
```

Výpis potvrzuje, že ViewModel běží na hlavním vlákně a blokující operace ve třídě HistorieZdroj probíhá na pracovním vlákně díky `withContext(ioDispatcher)`.
