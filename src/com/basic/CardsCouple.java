package com.basic;

import java.io.Serializable;

import com.exceptions.CardFormatException;

/**
 * The class represents a couple of cards, identified by their values. 
 * <br>
 * The subclass {@link Holecards} must be used for representing a couple of {@link Card} objects.
 * @author Alex
 * @version 1.1
 * 1.1 modified because of modifications to CardValue and Suit classes
 */
public class CardsCouple implements Comparable<CardsCouple>, Serializable{

	private static final long serialVersionUID = -3224508671014496548L;
	
	private int val1;
    private int val2;
    private boolean suited;
    
    /**
     * Creates an object which represent a set of hands for the specified values. For example, a hand like
     * 87o represents 12 different combinations of hands.
     * @param val1 the value of the first card
     * @param val2 the value of the second card
     * @param bo <code>true</code> if the cards are suited, <code>false</code> otherwise
     */
    public CardsCouple(int val1, int val2, boolean suited){
    	if(val1 > val2){
	        this.val1=val1;
	        this.val2=val2;
	    }
    	else{
    		this.val1 = val2;
    		this.val2 = val1;
    	}
    	
    	this.suited = suited;
    }
    
    /**
     * @return true if the cards are paired
     */
    public boolean isPair(){
        return val1 == val2;
    }


    public boolean isSuited(){
        return suited;
    }

    public int getFirstValue(){
        return val1;
    }

    public int getSecondValue(){
        return val2;
    }


    /**
     * Given a string, the method can read a couple of cards.
     * The string must be something like 88, 78s, TT, AJ..
     */
    public static CardsCouple parseCoppiaCarte(String s){
        int a, b;
        boolean suited = false;
        if(s.length() > 3)
            throw new CardFormatException("The string is too long.");
        a = CardValue.parseValue(s.charAt(0));
        b = CardValue.parseValue(s.charAt(1));
        if(s.length() == 3){
            if(s.charAt(2) == 's')
                suited = true;
        }
        return new CardsCouple(a, b, suited);
    }
    
    
    
    @Override
    public String toString(){
    	
        if(suited == false){
        	if(val1 != val2)
        		return CardValue.toString(val1) +CardValue.toString(val2)+"o";
        	else
        		return CardValue.toString(val1) +CardValue.toString(val2);
        }
        else
            return CardValue.toString(val1) +CardValue.toString(val2)+"s";
    }

    
    
    /**
     * Compara i valori delle due coppie di carte. Il valore intero restituito è = 0 sse i valori di tutte le 4
     * carte sono uguali; restituisce un valore > 0 se la coppia this è più alta di quella fornita come parametro,
     * un valore < 0 altrimenti.
     */
	@Override
	public int compareTo(CardsCouple other) {
		if(val1 == other.val1){
			return Integer.compare(val2, other.val2);
        }
		
		return val1 > other.val1 ? 1 : -1;
		
	}

	/**
	 * Returns true if and only if <code>this</code> couple of cards is stronger than <code>other</code>.
	 * @param other
	 */
	public boolean isStronger(CardsCouple other){
		return this.compareTo(other) > 0;
	}



	 /**
    * Returns true if the cards of <code>this</code> have the same values as the ones of <code>other</code>, 
    * and if they are both suited or offsuited.
    */
	public boolean equals(Object other){
		CardsCouple cc = (CardsCouple) other;
		
		return (this.val1 == cc.val1) && (this.val2 == cc.val2) && 
               (this.suited == cc.suited);
	}

}
