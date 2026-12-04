package com.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import com.exceptions.NotaHHException;
import com.basic.Mano;

/**
 *
 * @author Alex
 */
public interface Reader {
    
    /**
     * Il metodo <code>read</code> riceve in input una hand history
     * e ritorna una array di {@link Mano}. Legge il numero di giocatori attivi,
     * nome, chips, hole cards, punto di ogni giocatore e se questo ha vinto la mano.
     * Inoltre per hero (posizione 0 nell'array di giocatori della mano) legge
     * anche l'azione compiuta (cioè se ha foldato o se è andato all in e
    * quando) e la posizione rispetto al bottone (campo di Mano). Calcola il profitto 
     * di ogni mano, e memorizza l'azione che si è svolta in una coda.
     * @return una lista di mani contenente tutte le mani della hand history.
     * @throws FileNotFoundException
     * @throws IOException
     * @throws NotaHHException se il file non contiene mani e qunidi non è una
     * hand history.
     */
    public Mano[] read() throws FileNotFoundException, IOException, NotaHHException;
}
