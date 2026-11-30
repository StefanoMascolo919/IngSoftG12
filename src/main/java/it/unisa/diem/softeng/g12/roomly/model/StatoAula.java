package it.unisa.diem.softeng.g12.roomly.model;
/**
 * @brief Rappresenta lo stato operativo di sponibilita' di un'aula
 */

public enum StatoAula {
    /**L'aula e' attiva e puo' essere prenotata*/
    DISPONIBILE,
    /**L'aula e' temporaneamente inagibile ed usclusa dalle prenotazioni */
    NON_DISPONIBILE
}
