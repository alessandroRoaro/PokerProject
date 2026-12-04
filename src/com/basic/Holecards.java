package com.basic;

import java.io.Serializable;


/**
 * The class represents a couple of {@link Card}.
 * @author alex
 *
 */
public class Holecards extends CardsCouple implements Serializable {

	private static final long serialVersionUID = 8109353602726793435L;
	private Card c1;
    private Card c2;
	
    /**
     * Default constructor
     * @param a the first card
     * @param b the second card
     */
	public Holecards(Card a, Card b){
		super(a.getValue(), b.getValue(), a.isSuited(b));
		if(a.compareTo(b) >= 0){
	        c1 = a;
	        c2 = b;
	    }
    	else{
    		c1 = b;
    		c2 = a;
    	}
	}
	
	public Card firstCard(){
		return c1;
	}
	
	public Card secondCard(){
		return c2;
	}
	
	/**
	 * Returns true if and only if the cards of this object are equal to the cards of <code>other</code>.
	 */
	public boolean equals(Object other){
		Holecards cc = (Holecards) other;
		
		return c1.equals(cc.c1) && c2.equals(cc.c2);
	}
	
	
	@Override
    public String toString(){
		return c1.toString() + c2.toString();
	}
	
	 /**
	    * Returns true if the cards of <code>this</code> have the same values as the ones of <code>other</code>, 
	    * and if they are both suited or offsuited.
	    */
	public boolean equalValues(Object other){
		return super.equals(other);
	}
	
	
	/**
	 * Builds an array of CardsCouple from two arrays containing the first and the second cards.
	 * @param firstCards
	 * @param secondCards
	 * @return
	 */
	public static Holecards[] buildHolecards(Card[] firstCards, Card[] secondCards){
		Holecards[] cards = new Holecards[firstCards.length];
		
		for(int i = 0; i < cards.length; i++){
			cards[i] = new Holecards(firstCards[i], secondCards[i]);
		}
		
		return cards;
	}
	
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((c1 == null) ? 0 : c1.hashCode());
		result = prime * result + ((c2 == null) ? 0 : c2.hashCode());
		return result;
	}
	
	
	public CardsCouple toCardsCouple(){
		return new CardsCouple(c1.getValue(), c2.getValue(), c1.isSuited(c2));
	}
}
