package com.basic;

import java.util.Date;
import java.util.LinkedList;

/**
 * La classe definisce i metodi di base per gli oggetti {@link ManoCash} e {@link ManoTour}.
 * @version 1.0.1 
 * Aggiunta campo numeroMano
 * @author Alex
 */
public abstract class Mano implements Comparable<Mano> {

	protected Card[] board;
	protected Player[] players;
	protected CardsCouple holecards;
	protected int posizioneHero;
	protected Date date;
	protected int azioneHero;
	protected LinkedList<Street> streets;
	protected double profitto;
	protected long numMano;
	
	
	
	public long getNumeroMano(){
		return numMano;
	}
	
	public void setNumeroMano(long numMano){
		this.numMano = numMano;
	}
	
	
    public double getProfitto() {
		return profitto;
	}

	public void setProfitto(double profitto) {
		this.profitto = profitto;
	}

	/**
     * Compara le hole cards della mano <code>this</code> con quelle di un altra 
     * mano. Restituisce 1 se le carte di <code>this</code> sono più alte, 0 se sono 
     * uguali, -1 altrimenti.
     * @see Comparable
     * @see CardsCouple
     * @param altra
     * @return 
     */
    public int compareTo(Mano altra){
        return holecards.compareTo(altra.holecards);
    }
    
    /**
     * Restituisce un array di carte di dimensione 5 contenente le carte del board.
     */
    public Card[] getBoard(){
    	return board;
    }

    /**
     * Restituisce un array di giocatori contenente i giocatori attivi nella mano.
     * Hero si trova nella posizione 0.
     */
    public Player[] getPlayers(){
    	return players;
    }
    
    /**
     * Restituisce le holecards di hero.
     */
    public CardsCouple getHolecards(){
    	return holecards;
    }
    
    /**
     * Restituisce la posizione di hero rispetto al bottone.
     * Se hero si trova sul grande o piccolo buio, il valore sarà  rispettivamente -2 o
     *  -1, se hero è sul bottone il valore sarà  0.
     */
    public int getPosizioneHero(){
    	return posizioneHero;
    }
    
    
    /**
     * Restituisce la data in cui si è svolta la mano. 
     */
    public Date getDate(){
    	return date;
    }
    
    /**
     * Restuisce la lista delle street presenti nella mano.
     * @return
     */
    public LinkedList<Street> getStreets(){
    	return streets;
    }
    

	public void setHolecards(CardsCouple holecards) {
		this.holecards = holecards;
	}

	/**
	 * Restituisce l'azione intrapresa da hero nella mano.
	 *  Di standard e se hero arriva allo showdown è 0.
	 *  Se hero va all-in preflop è 1, al flop è 2, al turn è 3 e al river è 4.
	 *  Viceversa, con il segno negativo, se hero folda.
	 * @return
	 */
	public int getAzioneHero() {
		return azioneHero;
	}

	public void setAzioneHero(int azioneHero) {
		this.azioneHero = azioneHero;
	}

	public void setBoard(Card[] board) {
		this.board = board;
	}

	public void setPlayers(Player[] players) {
		this.players = players;
	}

	public void setPosizioneHero(int posizioneHero) {
		this.posizioneHero = posizioneHero;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public void setStreets(LinkedList<Street> streets) {
		this.streets = streets;
	}

	public Player getHero(){
    	return players[0];
    }
	
	
	
	
}
