package it.unisa.diem.softeng.g12.roomly.controller;

import it.unisa.diem.softeng.g12.roomly.model.Aula;
import it.unisa.diem.softeng.g12.roomly.model.Docente;
import it.unisa.diem.softeng.g12.roomly.model.RiepilogoImpatti;
import it.unisa.diem.softeng.g12.roomly.model.StatoAula;
import it.unisa.diem.softeng.g12.roomly.model.exception.RoomlyException;
import it.unisa.diem.softeng.g12.roomly.model.exception.ValidazioneException;
import it.unisa.diem.softeng.g12.roomly.service.SistemaRoomly;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Comandi delle sezioni Docenti e Aule, inclusa l'indisponibilità (RF01-RF04, RF14).
 *
 * Controlla il formato dei campi e chiama SistemaRoomly; non contiene regole del dominio.
 */
public class AnagraficheController {

    private final SistemaRoomly sistema;

    /**
     * @brief Crea il controller.
     * @param sistema facciata del package service
     */
    public AnagraficheController(SistemaRoomly sistema) {
        this.sistema = sistema;
    }

    /**
     * @brief Cerca i docenti; con testo vuoto restituisce l'elenco completo (RF02).
     * @param testo testo da cercare
     * @return i docenti in ordine di cognome e nome
     */
    public List<Docente> onCercaDocenti(String testo) {
        if (testo == null || testo.isBlank()) {
            return sistema.elencaDocenti();
        }
        return sistema.cercaDocenti(testo);
    }

    /**
     * @brief Cerca le aule; con campi vuoti restituisce l'elenco completo (RF04.a-b).
     * @param testo testo da cercare
     * @param capienzaMinima capienza minima come inserita, eventualmente vuota
     * @return le aule trovate
     * @throws ValidazioneException se la capienza non è un numero valido
     */
    public List<Aula> onCercaAule(String testo, String capienzaMinima) throws ValidazioneException {
        Integer capMin = (capienzaMinima == null || capienzaMinima.isBlank())
                ? null
                : FormatoCampi.intero(capienzaMinima, "Capienza minima");
        if ((testo == null || testo.isBlank()) && capMin == null) {
            return sistema.elencaAule();
        }
        return sistema.cercaAule(testo, capMin);
    }

    /**
     * @brief Inserisce un docente (RF01.a).
     * @param codice codice identificativo
     * @param nome nome
     * @param cognome cognome
     * @param email e-mail istituzionale
     * @param passwordProvvisoria password provvisoria
     * @throws RoomlyException se i dati non sono validi o duplicati, o il salvataggio non riesce
     */
    public void onInserisciDocente(String codice, String nome, String cognome, String email,
                                   String passwordProvvisoria) throws RoomlyException {
        sistema.inserisciDocente(codice, email, nome, cognome, passwordProvvisoria);
    }

    /**
     * @brief Modifica un docente (RF01.b).
     * @param codice codice del docente
     * @param nome nuovo nome
     * @param cognome nuovo cognome
     * @param email nuova e-mail
     * @throws RoomlyException se i dati non sono validi o il salvataggio non riesce
     */
    public void onModificaDocente(String codice, String nome, String cognome, String email)
            throws RoomlyException {
        sistema.modificaDocente(codice, email, nome, cognome);
    }

    /**
     * @brief Inserisce un'aula (RF03.a, UC08).
     * @param codice codice identificativo
     * @param nome nome
     * @param edificio edificio
     * @param piano piano
     * @param capienza capienza come inserita
     * @param noteDotazioni note sulle dotazioni
     * @param stato stato iniziale scelto
     * @param dataRipristino data di ripristino come inserita, eventualmente vuota
     * @throws RoomlyException se i dati non sono validi o duplicati, o il salvataggio non riesce
     */
    public void onInserisciAula(String codice, String nome, String edificio, String piano, String capienza,
                                String noteDotazioni, StatoAula stato, String dataRipristino)
            throws RoomlyException {
        if (capienza == null || capienza.isBlank()) {
            throw new ValidazioneException("Il campo 'Capienza' è obbligatorio.");
        }
        int cap = FormatoCampi.intero(capienza, "Capienza");
        LocalDate ripristino = FormatoCampi.dataFacoltativa(dataRipristino, "Data di ripristino");
        sistema.inserisciAula(codice, nome, edificio, piano, cap, noteDotazioni, stato, ripristino);
    }

    /**
     * @brief Modifica un'aula (RF03.b).
     * @param codice codice dell'aula
     * @param nome nuovo nome
     * @param edificio nuovo edificio
     * @param piano nuovo piano
     * @param capienza nuova capienza come inserita
     * @param noteDotazioni nuove note
     * @throws RoomlyException se i dati non sono validi o il salvataggio non riesce
     */
    public void onModificaAula(String codice, String nome, String edificio, String piano, String capienza,
                               String noteDotazioni) throws RoomlyException {
        if (capienza == null || capienza.isBlank()) {
            throw new ValidazioneException("Il campo 'Capienza' è obbligatorio.");
        }
        int cap = FormatoCampi.intero(capienza, "Capienza");
        sistema.modificaAula(codice, nome, edificio, piano, cap, noteDotazioni);
    }

    /**
     * @brief Calcola gli impatti della cancellazione di un docente, per il messaggio di conferma.
     * @param codice codice del docente
     * @return il riepilogo degli impatti
     * @throws RoomlyException se il docente non esiste
     */
    public RiepilogoImpatti onImpattiDocente(String codice) throws RoomlyException {
        return sistema.calcolaImpattiDocente(codice);
    }

    /**
     * @brief Calcola gli impatti della cancellazione di un'aula, per il messaggio di conferma.
     * @param codice codice dell'aula
     * @return il riepilogo degli impatti
     * @throws RoomlyException se l'aula non esiste
     */
    public RiepilogoImpatti onImpattiAula(String codice) throws RoomlyException {
        return sistema.calcolaImpattiAula(codice);
    }

    /**
     * @brief Cancella un docente dopo la conferma (RF01.c, UC07).
     * @param codice codice del docente
     * @throws RoomlyException se il docente non esiste o il salvataggio non riesce
     */
    public void onCancellaDocente(String codice) throws RoomlyException {
        sistema.cancellaDocente(codice);
    }

    /**
     * @brief Cancella un'aula dopo la conferma (RF03.c, UC10).
     * @param codice codice dell'aula
     * @throws RoomlyException se l'aula non esiste o il salvataggio non riesce
     */
    public void onCancellaAula(String codice) throws RoomlyException {
        sistema.cancellaAula(codice);
    }

    /**
     * @brief Calcola gli impatti dell'indisponibilità di un'aula (SD03).
     * @param codice codice dell'aula
     * @param dataRipristino data di ripristino come inserita, eventualmente vuota
     * @return il riepilogo degli impatti
     * @throws RoomlyException se l'aula non esiste o la data non è valida
     */
    public RiepilogoImpatti onImpattiIndisponibilita(String codice, String dataRipristino)
            throws RoomlyException {
        LocalDate ripristino = FormatoCampi.dataFacoltativa(dataRipristino, "Data di ripristino");
        return sistema.calcolaImpattiIndisponibilita(codice, ripristino);
    }

    /**
     * @brief Rende un'aula non disponibile dopo l'eventuale conferma (RF14.a, SD03).
     * @param codice codice dell'aula
     * @param dataRipristino data di ripristino come inserita, eventualmente vuota
     * @throws RoomlyException se i dati non sono validi o il salvataggio non riesce
     */
    public void onImpostaIndisponibilita(String codice, String dataRipristino) throws RoomlyException {
        LocalDate ripristino = FormatoCampi.dataFacoltativa(dataRipristino, "Data di ripristino");
        sistema.impostaIndisponibilitaAula(codice, ripristino);
    }

    /**
     * @brief Ripristina subito la disponibilità di un'aula (RF14.b).
     * @param codice codice dell'aula
     * @throws RoomlyException se l'aula non esiste o il salvataggio non riesce
     */
    public void onRipristinaDisponibilita(String codice) throws RoomlyException {
        sistema.ripristinaDisponibilitaAula(codice);
    }
}