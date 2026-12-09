---
name: implement-with-tdd
description: Implementuje issue z GitHuba metodą TDD (czerwony-zielony-refaktoryzacja). Użyj, gdy użytkownik prosi o implementację issue lub zmiany w logice.
---

# Implementacja issue metodą TDD

1. Przeczytaj issue: `gh issue view <nr>`. Kryteria akceptacji to lista testów do napisania.
2. Jeśli nie jesteś jeszcze na gałęzi `ticket/<nr>-...` (np. w worktree), utwórz ją z `main`:
   `git switch -c ticket/<nr>-<krótki-opis>`.
3. Dla każdego kryterium akceptacji po kolei:
    1. **Czerwony:** dopisz jeden test dla tego kryterium. Uruchom testy (`.\mvnw.cmd -q test`) i sprawdź,
       że nowy test **nie przechodzi** z właściwego powodu: niespełniona asercja, a nie błąd kompilacji.
    2. **Zielony:** napisz najprostszy kod, który sprawia, że wszystkie testy przechodzą.
    3. **Refaktoryzacja:** popraw czytelność bez zmiany zachowania; testy nadal zielone.
4. Zrób commit: `git commit -am "<opis zmiany> (#<nr>)"` (nowe pliki dodaj wcześniej przez `git add`).
5. Podsumuj: które kryteria są pokryte którymi testami.

Zasady: nie zmieniaj istniejących testów, żeby przeszły. Nie pisz kodu produkcyjnego bez testu, który go wymaga.