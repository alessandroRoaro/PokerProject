package com.basic;

import java.io.Serializable;

import com.exceptions.CardFormatException;

/**
 * A representation of a card, defined by its value and suit.
 * @author Alex
 * @version 1.1
 * 1.1 updated to conform with the modifications made at CardValue and Suit
 */
public class Card implements Serializable, Comparable<Card>{
	
	private static final long serialVersionUID = -3711290618947899191L;
	
	private int value;
	private int suit;

	
    /**
     * Create a new card with the given value and suit.
     */
	public Card(int value, int suit){
		this.value = value;
		this.suit = suit;
	}

    @Override
	public String toString(){
		return CardValue.toString(value) + Suit.toString(suit);
	}

	public int getSuit(){
		return suit;
	}

    /**
     * Returns the card with the highest value between this and the one given as a parameter
     */
    public Card highest(Card c){
        if(this.value > c.value)
            return this;
        else
            return c;
    }

    /**
     * Compares <code>this</code> with the card given as a parameter.
     * @return <code>true</code> if this is stronger, <code>false</code> otherwise.
     */
    public boolean isStronger(Card c){
        return this.value > c.value;
    }

	public int getValue(){
		return value;
	}


	/**
	 * Returns <code>true</code> if <code>this</code> and <code>other</code> are of the same suit.
	 */
     public boolean isSuited(Card other){
         return this.suit == other.suit;
     }
         
	/**
     * Returns true if and only if this and the card given as a parameter have the same value and suit.
    */
	public boolean equals(Card other){
		return this.value == other.value && this.suit == other.suit;
	}



    /**
     * The method can parse a Card from a String containing its value and suit. For example "Qc" or "Ad"
     */
    public static Card parseCarta(String s) throws CardFormatException{

        if(s.length() < 2)
            throw (new CardFormatException("The string is too short."));
        
        int value = CardValue.parseValue(s.charAt(0));
        int suit = Suit.parseSuit(s.charAt(1));
        
        return new Card(value, suit);
     }

	@Override
	public int compareTo(Card other) {
		
		if(this.value > other.value)
			return 1;
		else if(this.value < other.value)
			return -1;
		
		return 0;
	}

	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + suit;
		result = prime * result + value;
		return result;
	}

	/**
     * Returns true if and only if this and the card given as a parameter have the same value and suit.
    */
	@Override
	public boolean equals(Object obj) {
		return this.value == ((Card) obj).value && this.suit == ((Card) obj).suit;
	}

}