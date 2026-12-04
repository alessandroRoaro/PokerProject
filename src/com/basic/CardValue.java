package com.basic;


import com.exceptions.CardFormatException;

/**
 * A class containing constants representing card values and useful methods.
 * @author alex
 * @version 1.1
 * 1.1 the constants are no longer definied as Enum, but as integers
 *
 */
public class CardValue{
	
	public static final int TWO = 0;
	public static final int THREE = 1;
	public static final int FOUR = 2;
	public static final int FIVE = 3;
	public static final int SIX = 4;
	public static final int SEVEN = 5;
	public static final int EIGHT = 6;
	public static final int NINE = 7;
	public static final int TEN = 8;
	public static final int JACK = 9;
	public static final int QUEEN = 10;
	public static final int KING = 11;
	public static final int ACE = 12;
	
	
	/**
	 * Return the next (higher) value to the one given as a parameter. If the value is an ace, the next value
	 * is a two.
	 */
	public static int nextValue(int value){
		return (value + 1) % 13;
		}
	
	/**
	 * Receives as a parameter a single character, and returns the corresponding card value.
	 */
	public static int parseValue(char c){
	    if(Character.isDigit(c)){
	        switch (c) {
	            case('2'):
	                return CardValue.TWO;
	            case('3'):
	                return CardValue.THREE;
	            case('4'):
	                return CardValue.FOUR;
	            case('5'):
	                return CardValue.FIVE;
	            case('6'):
	                return CardValue.SIX;
	            case('7'):
	                return CardValue.SEVEN;
	            case('8'):
	                return CardValue.EIGHT;
	            case('9'):
	                return CardValue.NINE;
	        }
        }
	    
	    switch(c){
	        case('A'):
	            return CardValue.ACE;
	        case('K'):
	            return CardValue.KING;
	        case('Q'):
	            return CardValue.QUEEN;
	        case('J'):
	            return CardValue.JACK;
	        case('T'):
	            return CardValue.TEN;
	    }
	    
	    throw new CardFormatException("Parsin error for "+c);
	}
	
	
	/**
	 * Receives as a paramter a string containing the value of a card in an extended form (example: Ace, King...)
	 * and returns the corresponding card value.
	 * @return 
	 */
	public static int parseValue(String s){

	        if(s.length() < 2)
	                throw (new CardFormatException("The string is too short."));

	        if(s.charAt(0) == 'A')
	            return CardValue.ACE;
	        else if(s.charAt(0) == 'K')
                return CardValue.KING;
            else if(s.charAt(0) == 'Q')
                return CardValue.QUEEN;
            else if(s.charAt(0) == 'J')
                return CardValue.JACK;
            else if(s.charAt(0) == 'T'){
                if(s.charAt(1) == 'e')
                    return CardValue.TEN;
                else if(s.charAt(1) == 'w')
                    return CardValue.TWO;
                else
                    return CardValue.THREE;
            }
            else if(s.charAt(0) == 'N')
                    return CardValue.NINE;
            else if(s.charAt(0) == 'E')
                    return CardValue.EIGHT;
            else if(s.charAt(0) == 'S'){
                if(s.charAt(1) == 'e')
                    return CardValue.SEVEN;
                else
                    return CardValue.SIX;
            }

            else if(s.charAt(0) == 'F'){
                if(s.charAt(1) == 'i')
                    return CardValue.FIVE;
                else
                    return CardValue.FOUR;
            }
	
	        throw new CardFormatException("Parsing error for: " + s);
	
	}
	
	
	public static String toString(int value){
		switch(value){
			case TWO:
				return "2";
			case THREE:
				return "3";
			case FOUR:
				return "4";
			case FIVE:
				return "5";
			case SIX:
				return "6";
			case SEVEN:
				return "7";
			case EIGHT:
				return "8";
			case NINE:
				return "9";
			case TEN:
				return "T";
			case JACK:
				return "J";
			case QUEEN:
				return "Q";
			case KING:
				return "K";
			case ACE:
				return "A";
			}
		
		return null;
		}
	
		
}	