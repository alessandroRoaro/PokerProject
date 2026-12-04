package com.basic;

import java.util.Date;
import java.util.LinkedList;

/**
 * @version 1.0.1 
 * Modifica costruttore per aggiunta campo numMano
 * @author alex
 *
 */
public class ManoCash extends Mano{
    
	private double rake;
	private Alias alias;
	private double bb;//il big bling: ad es. per NL50 --> bb = 0.50
    private int seats;
	
	
	/**
	 *  L'oggetto ManoCash rappresenta una mano di una hand history di una partita
     * cash di NLHE.
	 * @param board - un array di {@link Card}, grande da 0 a 5
	 * @param players - un array di {@link Player}, che contiene i giocatori attivi
	 * @param bb - il big blind (es. NL50 -> 0.50)
	 * @param posizioneHero - la posizione di hero rispetto al bottone. Se hero si trova sul grande 
	 * o piccolo buio, il valore sarà  rispettivamente -2 o -1, se hero è sul bottone il valore sarà  0.
	 * @param azioneHero - l'azione intrapresa da hero nella mano. Di standard e se hero arriva 
	 * allo showdown è 0. Se hero va all-in preflop è 1, al flop è 2, al turn è 3 e al river è 4.
	 * Viceversa, con il segno negativo, se hero folda.
	 * @param streets - le streets giocate nella mano
	 * @param date - la data in cui si è svolta la mano
	 * @param rake - la rake della mano
	 * @param alias - l'alias dell'utente
	 * @param profitto - il profitto monetario della mano
	 * @param seats - il numero di posti a sedere del tavolo
	 * @param numMano - l'id della mano
	 */
    public ManoCash(Card[] board, 
                    Player[] players,
                    double bb,
                    int posizioneHero,
                    int azioneHero,
                    LinkedList<Street> streets,
                    Date date,
                    double rake,
                    Alias alias,
                    double profitto,
                    int seats,
                    long numMano){
        
        this.board = board;
        this.players = players;
        this.posizioneHero = posizioneHero;
        this.azioneHero = azioneHero;
        this.date = date;
        this.streets = streets; 
        this.holecards = players[0].getCards();
        this.bb = bb;
        this.profitto = profitto;
        this.rake = rake;
        this.alias = alias;
        this.seats = seats;
        this.numMano = numMano;
        
    }
    
    
    
    
    
    public int getSeats() {
		return seats;
	}





	public void setSeats(int seats) {
		this.seats = seats;
	}





	public double getRake() {
		return rake;
	}





	public void setRake(double rake) {
		this.rake = rake;
	}





	public Alias getAlias() {
		return alias;
	}





	public void setAlias(Alias alias) {
		this.alias = alias;
	}





	public double getBb() {
		return bb;
	}





	public void setBb(double bb) {
		this.bb = bb;
	}





	@Override
    public String toString(){
        String s = "\nMano: "+ numMano + " || Board: ";
        for(int i = 0; (i < board.length) && (board[i] != null); i++)
            s += board[i].toString() + " ";
        
        s += "\nGiocatori: ";
        
        CardsCouple carte;
        Player g;
        for(int i = 0; (i < players.length); i++){
        	g = players[i];
        	carte = g.getCards();
        	
        	if(carte == null)
        		s += "\n" +  g.getName() +" | seat: "+g.getSeat()+  " (" + g.getChips() + ") Won: " + g.isWinner();
        	else
        		s += "\n" + g.getName() + " | seat: "+g.getSeat()+ " (" + g.getChips() + ") Won: " + 
        				g.isWinner() + " Holecards: "+carte.toString();
            }
        
        s += "\nBB: "+bb;
        
        s+="   Bottone: "+posizioneHero;
        
        s += "   Azione hero: "+azioneHero;
        
        s += "\nData: " + date;
        
        s += "    Rake: " + rake;
        
        if(alias != null)
        	s += "\nAlias: " + alias.toString();
        
        s += "   Seats: " + seats; 
        
        s += "    Profitto : "+ profitto;
        
        for(Street st : streets)
        	s += st.toString();

        return s;

    }
	
}
