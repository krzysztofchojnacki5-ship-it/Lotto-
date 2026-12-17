# LOTTO ANALYZER

Polska aplikacja Android do analizy historycznych wyników Lotto 6/49.

## Funkcje
- statystyki częstości dla pełnej historii oraz ostatnich 100/500/1000 losowań
- ranking liczb, par i trójek
- generator losowych zestawów i generator ważony statystykami (wyłącznie rozrywkowy)
- import CSV i synchronizacja przez adapter źródła danych
- lokalny zapis historii, działanie offline
- walidacja losowań i wykresy

## Budowanie APK
Projekt używa Gradle i Jetpack Compose. GitHub Actions buduje debug APK po każdym pushu do `main` oraz na żądanie. APK jest publikowany jako artefakt workflow.

## Dane i ograniczenia
Wyniki należy pobierać z oficjalnych danych Totalizatora Sportowego lub importować z pliku CSV. Aplikacja nie zakłada istnienia publicznego, anonimowego API. Statystyki historyczne nie przewidują przyszłych losowań i nie zwiększają szans na wygraną.

## Build lokalny
`gradle assembleDebug`


## Build status
Initial Android build is configured in GitHub Actions.
