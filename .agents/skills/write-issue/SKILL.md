---
name: write-issue
description: Zamienia wymaganie użytkownika na issue w repozytorium GitHub. Użyj, gdy użytkownik podaje nowe wymaganie lub prosi o założenie zgłoszenia.
---

# Wymaganie → issue

1. Przeczytaj wymaganie. Jeśli brakuje w nim liczb, granic albo zachowania w przypadkach brzegowych, zapytaj
   użytkownika, zanim założysz issue. Nie zgaduj.
2. Sprawdź w kodzie, których klas dotyczy zmiana (bez ich modyfikowania).
3. Załóż issue poleceniem `gh issue create --title "<tytuł>" --body-file <plik>` z treścią według szablonu.
4. Podaj użytkownikowi numer i adres issue.

## Szablon treści

```markdown
## Cel
<jedno, dwa zdania: co i po co, z perspektywy wypożyczalni>

## Kryteria akceptacji
- [ ] <warunek z konkretnymi liczbami: dane wejściowe → oczekiwany wynik>
- [ ] <przypadek brzegowy: wartość dokładnie na granicy reguły>

## Zakres
<klasy, których dotyczy zmiana; czego NIE zmieniamy>
```

Tytuł: krótki, w trybie rozkazującym, po polsku, np. „Nalicz karę za spóźniony zwrot”.