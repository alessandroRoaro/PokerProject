package test;

import com.basic.Card;
import com.basic.CardValue;
import com.basic.Range;
import com.basic.Suit;
import com.basic.WinOdds;
import com.calculator.OddsCalculator;

public class TestOddsCalculator2 {

	public static void main(String[] args) {
		long time = System.currentTimeMillis();
		/*
		 * Expected results:
		 * 
		 * AsKs: 61.04792139713509%
		 * Td9d: 38.48510544856521%
		 */
		/*
		WinningOdds odds = OddsCalculator.calculate(new Card[]{Card.parseCarta("As"), Card.parseCarta("Td")},
				new Card[]{Card.parseCarta("Ks"), Card.parseCarta("9d")}, 
				new Card[]{Card.parseCarta("Tc"), Card.parseCarta("3h"), Card.parseCarta("2c"), 
				Card.parseCarta("Ad"), null});
				
		WinOdds odds = OddsCalculator.calculateMonteCarlo(new Card[]{Card.parseCarta("As"), Card.parseCarta("Td")},
				new Card[]{Card.parseCarta("Ks"), Card.parseCarta("9d")}, 200000);
		float[] res = odds.getWinningOdds();
		*/
		
		Range r1 = Range.parseRange("6d5h");
		Range r2 = Range.parseRange("99+, KQs-KTs");
		//Range r3 = Range.parseRange("87");
		
		
		System.out.println(r1.debugRange());
		System.out.println(r2.debugRange());
		//System.out.println(r3.toString());
		
		System.out.println(r1.toString());
		System.out.println(r2.toString());
		
		Card[] board = {new Card(CardValue.ACE, Suit.CLUBS), new Card(CardValue.TEN, Suit.HEARTS), 
				new Card(CardValue.SEVEN, Suit.CLUBS), null, null};
		
		WinOdds odds = OddsCalculator.calculateRanges(new Range[]{r1, r2}, board);
		System.out.println(odds.toString());
		
        System.out.println("Time: "+(System.currentTimeMillis()-time)+"ms");
        
	}

}
