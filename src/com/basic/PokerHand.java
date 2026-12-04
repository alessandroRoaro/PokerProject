package com.basic;

import java.util.LinkedList;


/**
 * A PokerHand is composed by an integer representing the poker hand (see the constants defined in this class) 
 * and by a certain number of values. It may also have one or more {@link Draw}.
 * The values acquire different meanings, according to the poker hand:
 * <ul>
 * <li>High card: five values which represent the highest cards
 * <li>Pair: a value for the pair and three for the kickers
 * <li>Two pairs: two values for the pairs and one for the kickers
 * <li>Three of a kind: a value for the trips and two for the kickers
 * <li>Straight: a value corresponding to the highest card of the straight
 * <li>Flush: a values corresponding to the highest card of the flush
 * <li>Full house: a value for the trips and one for the pair
 * <li>Straight flush: a value corresponding to the highest card of the straight flush
 * <li>Four of a kind: a value for the poker and one for the kicker
 * <li>Royal flush: no value is used
 * </ul>
 * @version 1.2
 * 1.2 le costanti dei punteggi sono state inglobate nella classe
 * 1.1.1 modifica metodo compareTo e aggiunta compareValues
 * 1.1 aggiunta dei draw, modifica costruttore con 5 ValoriCarte e rimozione costruttore con 3 ValoriCarte
 * 1.0.1 aggiunta metodo: isStronger
 * @author alex
 *
 */
public class PokerHand {
	
	public static final int HIGH_CARD = 0;
	public static final int PAIR = 1;
	public static final int TWO_PAIRS = 2;
	public static final int THREE_OF_A_KIND = 3;
	public static final int STRAIGHT = 4;
	public static final int FLUSH = 5;
	public static final int FULL_HOUSE = 6;
	public static final int STRAIGHT_FLUSH = 7;
	public static final int FOUR_OF_A_KIND = 8;
	public static final int ROYAL_FLUSH = 9;
	
    private int pokerHand;
    private int[] values = new int[5];
    private LinkedList<Draw> draws;
    
    /**
     * Default constructor. If a value is not used, set its value to -1.
     * @param pokerHand the value of the pokerHand, must be one of the constants of this class
     * @param val1 the first value {@link CardValue}
     * @param val2 the second value...
     * @param val3
     * @param val4
     * @param val5
     * @param draws a list of draws
     */
    public PokerHand(int pokerHand, int val1, int val2, int val3, int val4, int val5, LinkedList<Draw> draws){
        this.pokerHand = pokerHand;
        values[0] = val1;
        values[1] = val2;
        values[2] = val3;
        values[3] = val4;
        values[4] = val5;
        
        if(draws == null)
        	draws = new LinkedList<Draw>();
        this.draws = draws;
    }
    
    public LinkedList<Draw> getDraws() {
		return draws;
	}

	public void setDraws(LinkedList<Draw> draws) {
		if(draws == null)
			draws = new LinkedList<>();
		else
			this.draws = draws;
	}
	
	public boolean hasDraws(){
		return draws.size() != 0;
	}

	public void setPokerHand(int pokerHand){
        this.pokerHand = pokerHand;
    }

    
    public int getPokerHand(){
        return this.pokerHand;
    }

    @Override
    public String toString(){
        String s = pokerHandToString(pokerHand) + " || " + CardValue.toString(values[0]) + " || " 
    + CardValue.toString(values[1]) + " || kicker: " + CardValue.toString(values[2])+"|| "+draws.toString();
        return s;

    }

    
    /**
     * Compares two PokerHands and returns <code>true</code> if and only if the poker hand of this
     * is stronger than the poker hand of other, or, if they are equal, if the values of this poker hand 
     * are higher than those of other.
     */
    public boolean isStronger(PokerHand other){
    	return this.compareTo(other) > 0;
    }
    
    
    /**
     * Compares the poker hands of this and other, and their values if the poker hands are equal.
     * @return 1 if this is stronger than other, 0 if they are equal, -1 otherwise
     */
    public int compareTo(PokerHand other){
    	
        int comparison = Integer.compare(pokerHand, other.pokerHand);
        
        //se il punto non è lo stesso ritorna 1 se è più forte di altro, else -1
        if(comparison != 0){
            return comparison;
        }
        //se i punti sono uguali valuta i valori del board
        else{
        	return compareValues(other, 0);
        }
    }
    
    
    
    private int compareValues(PokerHand altro, int pos){
    	
    	if(values[pos] != -1){
    		int res = Integer.compare(values[pos], altro.values[pos]);
    		
    		if(res == 0){
    			if(pos +1 == 5)
    				return 0;
    			
    			return compareValues(altro, pos + 1);
    		}
    		
    		return res;
    	}
    	else
    		return 0;
    }
    
    
    /**
     * Returns a string representing the poker hand which value is given as a parameter. For example, if the
     * value corresponds to a straight, the String returned is "straight".
     */
    public static String pokerHandToString(int pokerHand){
    	switch (pokerHand){
		case HIGH_CARD:
			return "high card";
		case PAIR:
			return "pair";
		case TWO_PAIRS:
			return "two pairs";
		case THREE_OF_A_KIND:
			return "three of a kind";
		case STRAIGHT:
			return "straight";
		case FLUSH:
			return "flush";
		case FULL_HOUSE:
			return "full house";
		case STRAIGHT_FLUSH:
			return "straight flush";
		case FOUR_OF_A_KIND:
			return "four of a kind";
		case ROYAL_FLUSH:
			return "royal flush";
    	}
    	throw new NullPointerException("Invalid value");
    }
}