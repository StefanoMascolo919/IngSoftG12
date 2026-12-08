package it.unisa.diem.softeng.g12.roomly.model;
/**
 * @brief Rappresenta lo stato di disponibilità di un'aula (diagramma degli stati STM02).
 */

public enum StatoAula {
    /** L'aula è attiva e può essere prenotata. */
    DISPONIBILE,
    /** L'aula è temporaneamente inagibile ed esclusa dalle prenotazioni. */
    NON_DISPONIBILE
}
