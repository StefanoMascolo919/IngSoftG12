package it.unisa.diem.softeng.g12.roomly.model;
/**
 * @brief Rappresenta il ciclo di vita di una richiesta di prenotazione inviata
 */
public enum StatoRichiesta {
    /**Richiesta inviata dal docente, in attesa di valutazione dall'opereatore */
    IN_ATTESA,
    /**Richiesta approvata dall'operatore e convertita in prenotazione confermata */
    APPROVATA,
    /**Richiesta rifiutata manualmente, scaduta o annullata, */
    RIFIUTATA
}
