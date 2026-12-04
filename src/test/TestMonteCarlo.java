package test;

import com.basic.Card;
import com.basic.CardValue;
import com.basic.Holecards;
import com.basic.Range;
import com.basic.Suit;
import com.basic.WinOdds;
import com.calculator.OddsCalculator;

public class TestMonteCarlo {

	public static void main(String[] args) {
		
		/*
		Holecards a = new Holecards(new Card(CardValue.	ACE, Suit.CLUBS), 
				new Card(CardValue.TEN, Suit.DIAMONDS));
		Holecards b = new Holecards(new Card(CardValue.NINE, Suit.SPADES), 
				new Card(CardValue.EIGHT, Suit.DIAMONDS));
		
		Holecards[] holecards = {a, b};
		
		*/
		
		Range r1 = Range.parseRange("QQ-99, ATo+, A9s+, 55, T9s, 6d5h");
		Range r2 = Range.parseRange("AQ+, TT+, 98");
		Range r3 = Range.parseRange("87");
		
		Range[] ranges = new Range[]{r1, r2, r3};
		
		Card[] board = {new Card(CardValue.ACE, Suit.SPADES), new Card(CardValue.TEN, Suit.HEARTS), 
				new Card(CardValue.SEVEN, Suit.CLUBS), null, null};
		
		OddsCalculator.calculateRangesMonteCarlo(ranges, null, new OddsCalculator.MonteCarloListener(){
			
			public void onResultsReceived(WinOdds winningOdds){
				System.out.println(winningOdds);
			}
			
		});
		
	}

}
