package com.calculator;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Random;

import com.basic.Card;
import com.basic.Holecards;
import com.basic.Range;
import com.utili.Deck;

public class FlopEquityCalculator {

	
	public static void main(String[] args){
		
		Holecards[] startingHands = new Holecards[1326];
		Card[] deck = Deck.getDefaultDeck();
		Card a, b;
		int cont = 0;
		
		for(int i = 51; i > 0; i--){
			a = deck[i];
			for(int j = i-1; j >= 0; j--){
				b = deck[j];
				
				if(!a.equals(b)){
					startingHands[cont] = new Holecards(a, b);
					cont++;
				}
			}
		}
		
		try{
			
			int files = 1;
			
			while(true){
				File file = new File("flop_equity"+(files++)+".txt");
				FileWriter fw = new FileWriter(file);
				BufferedWriter out = new BufferedWriter(fw);
				
				Random random = new Random();
				Holecards hand = startingHands[random.nextInt(1325)];
				Card[] board = new Card[5];
				Card[] flopCopy;
				Range[] ranges = {new Range(hand), Range.parseRange("100%")};
				float equity;
				FlopResult res;
				LinkedList<FlopResult> results = new LinkedList<>();
				
				for(int n = 51; n > 3; n--){
	                board[0] = deck[n];
	                for(int i = n-1; i > 2; i--){
	                    board[1] = deck[i];
	                    for(int j = i-1; j > 1; j--){
	                        board[2] = deck[j];
	                        
	                        if(allCardsDifferent(hand, board)){
		                        equity = OddsCalculator.calculateRanges(ranges, board).equity(hand);
		                        flopCopy = new Card[5];
		                        System.arraycopy(board, 0, flopCopy, 0, 5);
		                        res = new FlopResult(flopCopy, equity);
		                        results.add(res);
	                        }
	                    }
	                }
				}
				
				Collections.sort(results);
				out.append("\n\n\n\n\n\n\n_____________________________"+"\n"+hand);
				
				for(FlopResult flop : results){
					out.append("\n"+flop.toString());
				}
				out.close();
				
			}
			
			
		}catch(IOException e){
			e.printStackTrace();
			
		}
		
	}
	
	
	
	
	
	private static boolean allCardsDifferent(Holecards hand, Card[] flop){
		
		Card[] cards = {hand.firstCard(), hand.secondCard(), flop[0], flop[1], flop[2]};
		
		Card c;
		
		for(int i = 0; i < cards.length - 1; i++){
			c = cards[i];
			for(int j = i + 1; j < cards.length; j++){
				if(c.equals(cards[j]))
					return false;
			}
		}
		
		return true;
		
	}
	
	
	
	
	static class FlopResult implements Comparable<FlopResult>{

		Card[] flop;
		float equity;
		
		FlopResult(Card[] flop, float equity){
			this.flop = flop;
			this.equity = equity;
		}
		
		
		
		@Override
		public int compareTo(FlopResult o) {
			return Float.compare(equity, o.equity);
		}
		
		public String toString(){
			return flop[0].toString()+flop[1]+flop[2]+"       "+equity;
		}

		
	}
		
}
