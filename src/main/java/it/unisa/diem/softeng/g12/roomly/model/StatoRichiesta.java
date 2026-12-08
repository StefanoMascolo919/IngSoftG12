package it.unisa.diem.softeng.g12.roomly.model;
/**
 * @brief Stati di una richiesta di prenotazione (diagramma degli stati STM01).
 */
public enum StatoRichiesta {
    /** Richiesta inviata dal Docente, in attesa di valutazione da parte dell'Operatore. */
    IN_ATTESA,
    /** Richiesta approvata dall'Operatore e convertita in prenotazione confermata. */
    APPROVATA,
    /** Richiesta rifiutata dall'Operatore, scaduta o annullata. */
    RIFIUTATA
}
