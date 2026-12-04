package test;

import java.util.LinkedList;

import com.basic.Card;
import com.basic.CardValue;
import com.basic.CardsCouple;
import com.basic.Holecards;
import com.basic.Suit;
import com.basic.WinOdds;
import com.calculator.OddsCalculator;
import com.calculator.WinningOddsTree;

public class TestOddsCalculator3 {

	private static LinkedList<WinOdds> listRes = new LinkedList<>();
	private static LinkedList<CardsCouple> listCards = new LinkedList<>();
	
	public static void main(String[] args) {
		
		Holecards a = new Holecards(new Card(CardValue.	ACE, Suit.CLUBS), 
				new Card(CardValue.TEN, Suit.DIAMONDS));
		Holecards b = new Holecards(new Card(CardValue.NINE, Suit.SPADES), 
				new Card(CardValue.EIGHT, Suit.DIAMONDS));
		Holecards c = new Holecards(new Card(CardValue.FIVE, Suit.SPADES), 
				new Card(CardValue.EIGHT, Suit.CLUBS));
		Holecards d = new Holecards(new Card(CardValue.KING, Suit.CLUBS), 
				new Card(CardValue.TEN, Suit.SPADES));
		
		//Card[] board = {new Card(CardValue.ACE, Suit.SPADES), new Card(CardValue.TEN, Suit.HEARTS), 
			//	new Card(CardValue.SEVEN, Suit.CLUBS), null, null};
		
		System.out.println(OddsCalculator.calculate(new Holecards[]{a, b, c, d}, null));
		
		
		/*
		//calcola tutte le combinazioni di AK e 87 e ragruppa i risultati uguali
		Card a, b, c, d;
		WinOdds res;
		CardsCouple[] holecards;
		int cont = 0;
		
		for(int i = 0; i < 4; i++){
			a = new Card(CardValue.ACE, i);
			for(int j = 0; j < 4; j++){
				b = new Card(CardValue.KING, j);
				for(int h = 0; h < 4; h++){
					c = new Card(CardValue.EIGHT, h);
					for(int k = 0; k < 4; k++){
						d = new Card(CardValue.SEVEN, k);
						holecards = (new CardsCouple[]
								{new CardsCouple(a, b), new CardsCouple(c, d)});
						res = OddsCalculator.calculate(holecards, null, 0, 0);
						matchRes(res, holecards);
						cont++;
					}
				}
			}
		}
		
		System.out.println("contatore: "+cont+ "   gruppi: "+listRes.size());
		
		
	}
	
	
	private static void matchRes(WinOdds res, CardsCouple[] holecards){
		boolean found = false;
		float[] perc;
		float[] percArg = res.getWinningOdds();
		
		for(WinOdds odds : listRes){
			perc = odds.getWinningOdds();
			
			float diff = perc[0] - percArg[0];
			
			if(diff == 0){
				 diff = perc[1] - percArg[1];
				 
				 if(diff == 0){
					 found = true;
					 break;
				 }
			}
			if((diff > 0 && diff <= 0.001) || (diff < 0 && diff >= -0.001)){
				 diff = perc[1] - percArg[1];
				 
				 if((diff > 0 && diff <= 0.001) || (diff < 0 && diff >= -0.001)){
					 found = true;
					 break;
				 }
			}
		}
		
		if(found == false){
			listRes.add(res);
			System.out.println("______________\n");
			System.out.println("holecards: "+holecards[0].toString()+" vs "+holecards[1].toString());
			System.out.println(res);
		}*/
	}

}
