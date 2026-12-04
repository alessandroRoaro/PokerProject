package com.utili;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;

import com.basic.Card;
import com.basic.Suit;
import com.basic.CardValue;


/**
 * Represents a deck as an array of {@link Card}. To create a new deck, use the method createNewDeck.
 * @author alex
 * @version 1.1
 * 1.1 the deck is no longer implemented as a stack, but as an array.
 *
 */
public class Deck{

	private static Card[] defaultDeck;
	
	//inizializza il mazzo
	private Deck(){
		int suit = Suit.SPADES;
		int value = CardValue.ACE;
		defaultDeck = new Card[52];
		int cont = 0;
		
        //due cicli, uno per il seme l'altro per il valore
		for(int i = 0; i < 13; i++){
			value = CardValue.nextValue(value);
			for(int j = 0; j < 4; j++){
				defaultDeck[cont++] = new Card(value, suit = Suit.next(suit));
				
			}
		}
	}

	
	/**
	 * Returns a default deck, made of 52 cards.
	 */
	public static Card[] getDefaultDeck(){
		if(defaultDeck == null)
			new Deck();
		
		return Arrays.copyOf(defaultDeck, 52);
	}
	
	
	/**
	 * Create a new deck, excluding a set of cards.
	 * @param cardsRemoved the cards to be excluded in the deck. If no card must be excluded, use the method
	 * getDefaultDeck instead.
	 * @return an array of Card representing the deck
	 */
	public static Card[] createNewDeck(LinkedList<Card> cardsRemoved){
		if(defaultDeck == null)
			new Deck();
		
		Collections.sort(cardsRemoved);
		Card[] deck = new Card[52 - cardsRemoved.size()];
		boolean valid;
		int removed = 0;
		int cardIndex;
		
		for(int i = 0; i < 52; i++){
			valid = true;
			cardIndex = 0;
			for(Card c : cardsRemoved){
				if(defaultDeck[i].getValue() < c.getValue())
					break;
				if(defaultDeck[i].equals(c)){
					valid = false;
					removed++;
					break;
				}
				cardIndex++;
			}
			if(valid == true)
				deck[i - removed] = defaultDeck[i];
			else
				cardsRemoved.remove(cardIndex);
		}
		
		return deck;
	}

	
    /**
     * Mischia il mazzo in modo casuale.
     */
    /*
	public void mescola(){
        Card c;
        Card[] arr = new Card[52];
        arr = this.toArray(arr);
        int sel;
        //RIPETE TUTTO 500 VOLTE
        for(int j = 0; j < 500; j++){
	        //primo ciclo: divide il mazzo in due e mischia
	        for(int i = 0; i < 26; i++){
	            c = arr[i];
	            sel = (int)(26*Math.random()+26);
	            arr[i] = arr[sel];
	            arr[sel] = c;
	            }
	        //secondo ciclo: divide il mazzo in quattro e mischia
	        for(int i = 0; i < 26; i++){
	            if(i < 13){
	                c = arr[i];
	                sel = (int)(13*Math.random()+13);
	                arr[i] = arr[sel];
	                arr[sel] = c;
	            }
	            else{
	                c = arr[i+13];
	                sel = (int)(13*Math.random()+13);
	                arr[i+13] = arr[sel];
	                arr[sel] = c;
	            }
	        }
        }
        //converto array in stack
        for(int i = 0; i < 52; i++){
            this.push(arr[i]);
        }
	}*/
}