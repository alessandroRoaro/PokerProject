package com.basic;

import java.util.Date;
import java.util.LinkedList;

/**
 * @ version 1.0.2
 * 1.0.2 modifica al costruttore per aggiunta campo numMano
 * 1.0.1 aggiunta metodo toString()
 * @author alex
 *
 */
public class ManoTour extends Mano {
   
	private int avg;//la media di chips al tavolo
	private int bb;
	private int sb;
	private int ante;
	private int blinds;//bb+sb+ ante * numero_giocatori


	/**
	 * L'oggetto ManoTour rappresenta una mano di una hand history di un torneo NLHE.
	 * @param board - un array di {@link Card}, grande da 0 a 5
	 * @param players - un array di {@link Player}, che contiene i giocatori attivi
	 * @param bb - il big blind
	 * @param sb - lo small blind
	 * @param ante - la singola ante piazzata da un giocatore
	 * @param posizioneHero - la posizione di hero rispetto al bottone. Se hero si trova sul grande 
	 * o piccolo buio, il valore sarà  rispettivamente -2 o -1, se hero è sul bottone il valore sarà  0.
	 * @param azioneHero - l'azione intrapresa da hero nella mano. Di standard e se hero arriva 
	 * allo showdown è 0. Se hero va all-in preflop è 1, al flop è 2, al turn è 3 e al river è 4.
	 * Viceversa, con il segno negativo, se hero folda.
	 * @param streets - le streets giocate nella mano
	 * @param date - la data in cui si è svolta la mano
	 * @param profitto - il profitto della mano in bb
	 * @param numMano - l'id della mano
	 */
    public ManoTour(Card[] board, 
                    Player[] players,
                    int bb,
                    int sb,
                    int ante,
                    int posizioneHero,
                    int azioneHero,
                    LinkedList<Street> streets,
                    Date date,
                    double profitto,
                    long numMano){
        
        this.board = board;
        this.players = players;
        this.posizioneHero = posizioneHero;
        this.azioneHero = azioneHero;
        this.date = date;
        this.streets = streets; 
        this.holecards = players[0].getCards();
        this.bb = bb;
        this.sb = sb;
        this.ante = ante;
        this.blinds = bb + sb + (ante * players.length);
        this.profitto = profitto;
        this.numMano = numMano;
        
        double sum = 0;
        for(Player g : players){
        	sum += g.getChips();
        }
        this.avg = (int) (sum / players.length);
    }
    
    /**
     * Restituisce la media di chips al tavolo.
     * @return
     */
    public int getAverage(){
        return avg;
    }

	public void setAverage(int avg) {
		this.avg = avg;
	}

	public int getBb() {
		return bb;
	}

	public void setBb(int bb) {
		this.bb = bb;
	}

	public int getSb() {
		return sb;
	}

	public void setSb(int sb) {
		this.sb = sb;
	}

	public int getAnte() {
		return ante;
	}

	public void setAnte(int ante) {
		this.ante = ante;
	}

	public int getBlinds() {
		return blinds;
	}

	public void setBlinds(int blinds) {
		this.blinds = blinds;
	}

	
	@Override
    public String toString(){
        String s = "\nMano: " + numMano + " || Board: ";
        for(int i = 0; (i < board.length) && (board[i] != null); i++)
            s += board[i].toString() + " ";
        
        s += "\nGiocatori: ";
        
        CardsCouple carte;
        Player g;
        for(int i = 0; (i < players.length); i++){
        	g = players[i];
        	carte = g.getCards();
        	
        	if(carte == null)
        		s += "\n" + g.getName() +" | seat: "+g.getSeat()+ 
        		" (" + g.getChips() + ") Won: " + g.isWinner();
        	else
        		s += "\n" + g.getName() +" | seat: "+g.getSeat()+  " (" + g.getChips() + ") Won: " + 
        				g.isWinner() + " Holecards: "+carte.toString();
        }
        
        s += "\nBlinds: "+bb+"+"+sb+"-"+ante;
        
        s+="   Bottone: "+posizioneHero;
        
        s += "   Azione hero: "+azioneHero;
        
        s += "\nData: " + date;
        
        s += "    Profitto : "+ profitto;
        
        for(Street st : streets)
        	s += st.toString();

        return s;

    }



    
}
