package com.basic;

import com.exceptions.CardFormatException;

/**
 * A class containing constant which represent different suits.
 * @author alex
 * @version 1.1
 * 1.1 the constants are no longer defined as enum, but as integers
 *
 */
public class Suit{
	
	public static final int HEARTS = 0;
	public static final int DIAMONDS = 2;
	public static final int CLUBS = 1;
	public static final int SPADES = 3;
	

    public static String toString(int suit) {
    	switch(suit){
    	case(HEARTS):
    		return "h";
    	case(DIAMONDS):
    		return "d";
    	case(CLUBS):
    		return "c";
    	case(SPADES):
    		return "s";
    	}
    	
    	throw new NullPointerException("Incorrect value");
	}
    
    public static int parseSuit(char c){

        if(c == 'h')
            return Suit.HEARTS;
        else if(c == 'd')
            return Suit.DIAMONDS;
        else if(c == 's')
            return Suit.SPADES;
        else if(c == 'c')
            return Suit.CLUBS;
        else
            throw (new CardFormatException("Parsing error for "+c));
    }

	public static int next(int value) {
		return (value + 1) % 4;
	}
}