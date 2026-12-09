---
name: develop-feature
description: Prowadzi nową funkcjonalność od wymagania do pull requesta z review. Użyj, gdy użytkownik prosi o zrealizowanie wymagania od A do Z.
---

# Funkcjonalność od A do Z

Wykonaj po kolei, każdy krok według wskazanego skilla. Po każdym kroku napisz jednym zdaniem, co zrobiłeś.

1. `write-issue`: załóż issue z wymagania. Jeśli wymaganie jest niejasne, zatrzymaj się i zapytaj.
2. `implement-with-tdd`: zaimplementuj issue na gałęzi `ticket/<nr>-...`.
3. `open-pr`: otwórz PR i uzyskaj review od podagenta `reviewer`.
4. Jeśli review zgłasza błędy (nie sugestie), popraw je skillem `implement-with-tdd`, wypchnij zmiany i poproś
   o ponowne review. Najwyżej 1 runda poprawek; potem zatrzymaj się i przekaż użytkownikowi pozostałe uwagi.
   Sugestii nie wprowadzaj bez zgody użytkownika.
5. Zakończ podsumowaniem: numer issue, adres PR, wynik review.