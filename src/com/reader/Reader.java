package com.reader;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.LinkedList;

import com.exceptions.NotaHHException;
import com.basic.Azione;
import com.basic.Player;
import com.basic.PlayerStreet;
import com.basic.Mano;
import com.basic.Street;
import com.basic.TipoAzione;

/**
 * @version 1.0.1
 * 1.0.1 da interfaccia a classe astratta, nuovo metodo addActionToPlayer
 * @author Alex
 */
public abstract class Reader {
    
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
    public abstract LinkedList<Mano> read() throws FileNotFoundException, IOException, NotaHHException;
    
    
    
    /**
     * Crea una nuova azione per il giocatore il cui nome corrisponde a quello fornito come parametro.
     * Se l'azione è la prima per il giocatore, viene aggiunto alla street un nuovo oggetto GiocatoreStreet.
     * @param nome il nome del giocatore
     * @param azione l'azione 
     * @param amount la quantità di chips coinvolte nell'azione
     * @param street 
     * @param listaPl i giocatori attivi nella mano
     * @return restituisce la posizione del giocatore nella lista dei giocatori per la Street fornita come 
     * parametro, oppure -1 se il giocatore non viene trovato.
     */
    protected static int addActionToPlayer(String nome, TipoAzione azione, double amount, 
    		Street street, Player[] listaPl) {
    	
    	//if(azione.equals(TipoAzione.BIG_BLIND))		DEBUGGING
    	//System.out.println("Add action to "+nome+" || "+azione+" || "+amount+" || "+street.getStreet());
		
    	LinkedList<PlayerStreet> giocatori = street.getGiocatori();
		
    	int ind = 0;
		for(PlayerStreet g : giocatori){
			if(g.getName().equals(nome)){
				g.addAction(new Azione(azione, amount));
				
				return ind;
			}
			ind++;
		}
		
		//non trovato
		Player g;
		for(int i = 0; i < listaPl.length; i++){
			g = listaPl[i];
			if(g.getName().equals(nome)){
				PlayerStreet temp = new PlayerStreet(g);
				temp.addAction(new Azione(azione, amount));
				street.addPlayer(temp);
				
				return i;
			}
		}
		
		return -1;
    }
    
    
}
