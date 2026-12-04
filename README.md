# ROOMLY

Applicazione desktop per la gestione e la prenotazione delle aule universitarie.
Progetto di Ingegneria del Software, Gruppo 12.

## Struttura del repository

| Cartella | Contenuto |
|---|---|
| `documenti/requisiti` | Specifica dei requisiti (SRS) e diagramma dei casi d'uso |
| `documenti/design` | Documento di design |
| `documenti/doxygen` | Documentazione delle classi generata con Doxygen |
| `src/main/java/it/unisa/diem/softeng/g12/roomly` | Codice sorgente: `model`, `model/exception`, `persistence`, `service`, `controller`, `view` |
| `src/test/java/it/unisa/diem/softeng/g12/roomly` | Test JUnit 5 |

## Requisiti

- JDK 17
- Maven 3.9 o successivo
- Doxygen (solo per generare la documentazione)

## Comandi

```
mvn clean compile     # compila
mvn test              # esegue i test JUnit
mvn javafx:run        # avvia l'applicazione
cd documenti/doxygen
doxygen Doxyfile      # genera la documentazione in documenti/doxygen/html
```

## Gruppo 12

Mascolo Stefano, Sica Gennaro, Ronca Gabriele, Sorrentino Dario