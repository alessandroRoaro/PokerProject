package com.basic;

import java.io.Serializable;

import com.exceptions.InvalidArgumentException;

/**
 * An object containing the results of the calculation of the winning odds between two or more hands.
 * @author alex
 *
 */
public class WinOdds implements Serializable {

	private static final long serialVersionUID = -2071959448267287193L;
	
	private float[] sparePerc;
	private float[] winPerc;
	private Holecards[] cards;
	
	/**
	 * 
	 * @param winCount an array with the count of wins for each player
	 * @param spareCount an array with the spare count for each player
	 * @param iterations the number of iterations through which the odds have been calculated
	 * @param cards the holecards
	 */
	public WinOdds(int[] winCount, double[] spareCount, int iterations, Holecards[] cards){
		
		this.cards = cards;
		int numPlayers = winCount.length;
		winPerc = new float[numPlayers];
		sparePerc = new float[numPlayers];

        if(numPlayers == 2){
        	for(int i = 0; i < numPlayers; i++)
            	winPerc[i] = (float) ((100.0 * winCount[i]) / iterations);
            	
        	float spare = 100;
    		for(int i = 0; i < winPerc.length; i++){
    			spare -= winPerc[i];
    		}
    		
    		if(spare < 0.00)
    			sparePerc[0] = sparePerc[1] = 0;
    		else
    			sparePerc[0] = sparePerc[1] = spare / 2;
        }
        else{
        	for(int i = 0; i < numPlayers; i++){
            	winPerc[i] = (float) ((100.0 * winCount[i]) / iterations);
            	sparePerc[i] = (float) ((100.0 * spareCount[i]) / iterations);
        	}
        }
	}
	
	
	/**
	 * 
	 * @param odds the winning odds
	 * @param spareOdds the spare odds
	 * @param holecards the holecards related to the odds
	 */
	public WinOdds(float[] odds, float[] spareOdds, Holecards[] holecards){
		winPerc = odds;
		sparePerc = spareOdds;
		cards = holecards;
	}
	
	
	/**
	 * This constructor can be called only for 2 players. The spare odds are calculated starting from the
	 * winning odds.
	 * @param odds the winning odds
	 * @param holecards the holecards related to the odds
	 */
	public WinOdds(float[] odds, Holecards[] holecards){
		if(odds.length != 2)
			throw new InvalidArgumentException("This constructor can be called only with 2 players.");
		
		winPerc = odds;
		cards = holecards;
		
    	float spare = 100;
    	spare -= winPerc[0];
    	spare -= winPerc[1];
    	
    	sparePerc = new float[2];
    	
		if(spare < 0.00)
			sparePerc[0] = sparePerc[1] = 0;
		else
			sparePerc[0] = sparePerc[1] = spare / 2;
	}
	
	
	public Holecards[] getCards(){
		return cards;
	}
	
	
	/**
	 * Returns the percentage of times that there has been no winner.
	 * @return
	 */
	public float[] getSparePerc(){
		return sparePerc;
	}
	
	/**
	 * Returns an array containing the winning percentage for each player.
	 * @return
	 */
	public float[] getWinningOdds(){
		return winPerc;
	}
	
	/**
	 * Returns the winning odds for the given cards.
	 * @param holecards
	 * @return
	 */
	public float getWinningOdds(Holecards holecards){
		if(cards.length == 2){
			if(cards[0].equals(holecards))
				return winPerc[0];
			else
				return winPerc[1];
		}
		
		for(int i = 0; i < cards.length; i++){
			if(cards[i].equals(holecards))
				return winPerc[i];
		}
		
		throw new NullPointerException("No winning odds found for "+holecards);
	}
	
	/**
	 * Returns the spare odds for the given cards.
	 * @param holecards
	 * @return
	 */
	public float getSpareOdds(Holecards holecards){
		if(cards.length == 2){
			if(cards[0].equals(holecards))
				return sparePerc[0];
			else
				return sparePerc[1];
		}
		
		for(int i = 0; i < cards.length; i++){
			if(cards[i].equals(holecards))
				return sparePerc[i];
		}
		
		throw new NullPointerException("No spare odds found for "+holecards);
	}
	
	
	public String toString(){
		
		String s = "";
		
		for(int i = 0; i < winPerc.length; i++){
			s += cards[i]+":  "+winPerc[i] + "   spare: "+sparePerc[i]+"\n";
		}

		return s;
	}
	
	
	/**
	 * Returns the equity for the player with the given holecards.
	 * The equity is calculated as the winning odds for a player + the spare percentage divided for the number
	 * of players.
	 * @return
	 */
	public float equity(Holecards holecards){
		if(cards.length == 2){
			if(cards[0].equals(holecards))
				return winPerc[0] + (sparePerc[0] / winPerc.length);
			else
				return winPerc[1] + (sparePerc[1] / winPerc.length);
		}
		
		for(int i = 0; i < cards.length; i++){
			if(cards[i].equals(holecards))
				return winPerc[i] + (sparePerc[i] / winPerc.length);
		}
		
		throw new NullPointerException("No equity found for "+holecards);
	}
	
	

}
