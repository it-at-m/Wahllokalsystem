# Auslagerung von Authoritystrings

## Status

<adr-status status='accepted'></adr-status>

## Kontext

Bisher wurden die in den Services verwendeten Autorisierungs-Ausdrücke nicht als Konstanten ausgelagert.
Eine Auslagerung bot zunächst keinen wesentlichen Vorteil, da die meisten Ausdrücke nur an einer Stelle verwendet wurden.
Der Aufwand für die Anpassung des bestehenden Codes stand daher in keinem angemessenen Verhältnis zum erwarteten Nutzen.

Beispiel:

```java
// Code bisher:
@PreAuthorize("hasAuthority('WLS_WAHLVORSTAND')")

// Vorschlag:
String AUTHORITY_WLS_WAHLVORSTAND = "hasAuthority('WLS_WAHLVORSTAND')";

@PreAuthorize(AUTHORITY_WLS_WAHLVORSTAND)
```

Im Rahmen der Umstellung des Security-Konzepts von einer direkten Berechtigungsprüfung auf eine rollenbasierte Prüfung ändern sich die Rahmenbedingungen:

- Die Anzahl der zu prüfenden Berechtigungen reduziert sich.
- Einzelne Autorisierungs-Ausdrücke werden künftig häufiger wiederverwendet.
- Eine zentrale Definition verbessert die Wartbarkeit und Lesbarkeit.
- Das Risiko von Inkonsistenzen und Tippfehlern wird reduziert.

Unter diesen Voraussetzungen überwiegen die Vorteile der Auslagerung den zusätzlichen Aufwand und die geringfügig erhöhte Komplexität

## Entscheidung

Durch die geänderten Umstände wird die Auslagerung im Zuge des Refactoring des Rechte-und Rollenkonzepts mit umgesetzt.

## Konsequenzen

### positiv

- Wiederverwendung identischer Autorisierungs-Ausdrücke
- Verbesserte Lesbarkeit an den Verwendungsstellen
- Zentrale Pflege der verwendeten Ausdrücke
- Geringeres Risiko von Tippfehlern und inkonsistenten Schreibweisen

### negativ

- Einführung zusätzlicher Konstanten und einer zentralen Klasse
- Leicht erhöhte strukturelle Komplexität
