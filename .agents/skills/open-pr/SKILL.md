---
name: open-pr
description: Wypycha gałąź ticket/* i otwiera pull request na GitHubie, a potem zleca review podagentowi reviewer. Użyj, gdy implementacja issue jest gotowa.
---

# Pull request i review

1. Sprawdź, że jesteś na gałęzi `ticket/<nr>-...`, wszystko jest zacommitowane, a testy (`.\mvnw.cmd -q test`) przechodzą.
2. Wypchnij gałąź: `git push -u origin HEAD`.
3. Otwórz PR: `gh pr create --base main --title "<tytuł issue>" --body "Closes #<nr>"`
   i dopisz w treści krótką listę zmian.
4. Uruchom podagenta `reviewer` i przekaż mu numer PR. Poczekaj na jego wynik.
5. Przekaż użytkownikowi adres PR i podsumowanie review. **Nie scalaj PR** - to decyzja człowieka.