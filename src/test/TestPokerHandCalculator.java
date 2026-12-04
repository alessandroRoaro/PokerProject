package test;

import com.basic.Card;
import com.basic.Holecards;
import com.calculator.HandCalculatorForOdds;

public class TestPokerHandCalculator {

	
	
	public static void main(String[] args) {
		
		System.out.println("///////////FLOP\\\\\\\\\\\\");
		out("2h", "Ad", new String[]{"4c", "3h", "As"});
		out("Kh", "Qd", new String[]{"Kc", "Qh", "2s"});
		out("Kh", "Qd", new String[]{"2c", "Qh", "2s"});
		out("Kh", "Qd", new String[]{"Qc", "Qh", "2s"});
		out("2h", "Qd", new String[]{"Qc", "Qh", "2s"});
		out("Kh", "Kd", new String[]{"Qc", "Qh", "Qs"});
		out("Kh", "Qd", new String[]{"Qc", "Qh", "Qs"});
		out("Kh", "Ad", new String[]{"Jc", "Th", "Qs"});
		out("2h", "Ad", new String[]{"4c", "3h", "5s"});
		out("Kh", "Ah", new String[]{"Jh", "Th", "Qh"});
		out("Kh", "Qh", new String[]{"5h", "Ah", "3h"});
		out("2h", "Ah", new String[]{"4h", "3h", "5h"});
		/*
		System.out.println("\n///////////TURN\\\\\\\\\\\\");
		out("2h", "Ad", new String[]{"8c", "3h", "Js", "9h"});
		out("2h", "Ad", new String[]{"4c", "3h", "As", "9h"});
		out("2h", "Ad", new String[]{"4c", "3h", "As", "2d"});
		out("2h", "Ad", new String[]{"4c", "3h", "As", "Ah"});
		out("2h", "Ad", new String[]{"2c", "3h", "As", "Ah"});
		out("2h", "2d", new String[]{"2c", "3h", "As", "Ah"});
		out("2h", "6d", new String[]{"2c", "2s", "As", "2d"});
		
		out("Kh", "Ad", new String[]{"Jc", "Th", "Qs", "6d"});
		out("Kh", "Td", new String[]{"Jc", "7h", "Qs", "9d"});
		out("2h", "3d", new String[]{"4c", "5h", "Qs", "9d"});
		out("Kh", "Td", new String[]{"Jc", "9h", "Qs", "9d"});
		out("2h", "Ad", new String[]{"4c", "3h", "5s", "2d"});
		out("2h", "Ad", new String[]{"4c", "3h", "5s", "Ah"});
		out("Kh", "Qh", new String[]{"5h", "Ah", "3h", "9h"});
		out("Kh", "Th", new String[]{"Jh", "7h", "Qs", "9h"});
		out("Kh", "Qh", new String[]{"5h", "Ad", "3h", "9h"});
		//scala colore
		
		out("2h", "6h", new String[]{"4h", "3h", "5h", "Jd"});
		out("2h", "Ah", new String[]{"4h", "3h", "5h", "9d"});
		out("2h", "Ah", new String[]{"4h", "3h", "5h", "4d"});
		out("2h", "Ah", new String[]{"4h", "3h", "5h", "2d"});
		out("Ad", "Ah", new String[]{"4h", "3h", "5h", "2h"});
		out("Kh", "Td", new String[]{"Jd", "8d", "Qd", "9d"});
		out("8h", "Td", new String[]{"Jd", "8d", "Qd", "9d"});
		*/
		/*
		System.out.println("\n///////////RIVER\\\\\\\\\\\\");
		out("2h", "Ad", new String[]{"8c", "3h", "Js", "8h", "9c"});
		out("2h", "3d", new String[]{"8c", "3h", "Js", "8h", "9c"});
		out("2h", "3d", new String[]{"8c", "3h", "3s", "Jh", "9c"});
		out("2h", "3d", new String[]{"8c", "3h", "3s", "8h", "9c"});
		out("2h", "3d", new String[]{"3c", "3h", "3s", "8h", "9c"});
		out("Kh", "Td", new String[]{"Jc", "7h", "Qs", "9d", "3h"});
		out("Kh", "Td", new String[]{"Jc", "7h", "Qs", "9d", "Kc"});
		out("Kh", "Td", new String[]{"Jc", "Ks", "Qs", "9d", "Kc"});
		out("Kh", "Td", new String[]{"Jc", "9s", "Qs", "9d", "Kc"});
		out("Ah", "2d", new String[]{"Jc", "3s", "4s", "5d", "Kc"});
		out("Ah", "2d", new String[]{"Ac", "3s", "4s", "5d", "5c"});
		out("Ah", "2d", new String[]{"Ac", "3s", "4s", "5d", "Ac"});
		out("Ah", "2d", new String[]{"2c", "3s", "4s", "5d", "2s"});
		out("Kh", "Th", new String[]{"Jh", "9s", "Qs", "9h", "2h"});
		System.out.println("\nSCALA\n");
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "3c", "2h"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "3c", "Kc"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "3c", "9h"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "3c", "Qh"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "Qc", "Qh"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "Ks", "Kc"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "9c", "9d"});
		out("Kh", "Td", new String[]{"Jd", "9s", "Qs", "9c", "Qh"});
		out("Kh", "Ad", new String[]{"2d", "3s", "4s", "5c", "6h"});
		
		//scala colore
		out("Ad", "2d", new String[]{"Jc", "3d", "4d", "5d", "Kc"});
		out("Ad", "2d", new String[]{"Jc", "3d", "4d", "5d", "Ac"});
		out("Ad", "2d", new String[]{"As", "3d", "4d", "5d", "Ac"});
		out("Ad", "2d", new String[]{"Jc", "3d", "4d", "5d", "Jc"});
		out("Ad", "2d", new String[]{"Jc", "3d", "4d", "5d", "4c"});
		out("Ad", "2d", new String[]{"2c", "3d", "4d", "5d", "Ac"});
		out("Ad", "2d", new String[]{"2c", "3d", "4d", "5d", "8c"});
		out("Ad", "2d", new String[]{"2c", "3d", "4d", "5d", "2s"});
		out("Kh", "Th", new String[]{"Jh", "5s", "Qh", "9h", "3c"});
		out("Kc", "Th", new String[]{"Jh", "5s", "Qh", "9h", "8h"});
		out("Kc", "Th", new String[]{"Jh", "7h", "Qc", "9h", "8h"});
		out("Kh", "Th", new String[]{"Jh", "5c", "Qh", "9h", "Kc"});
		out("Kh", "Th", new String[]{"Jh", "Ks", "Qh", "9h", "Kc"});
		out("Kh", "Th", new String[]{"Jh", "9c", "Qh", "9h", "Kc"});
		out("Ks", "Th", new String[]{"Jh", "8h", "Qh", "9h", "Kc"});
		
		//DRAWS
		/*
		out("8h", "Ac", new String[]{"Jd", "8d", "Qd", "9d"});
		out("3d", "Ac", new String[]{"Jd", "8d", "Qd", "Ah"});
		out("8d", "Ac", new String[]{"Jd", "Th", "Qd", "9d"});
		out("3d", "4c", new String[]{"8c", "Th", "Qd", "9d"});
		out("Jd", "4c", new String[]{"3c", "Th", "Qd", "9d"});
		out("Ad", "4c", new String[]{"3c", "5h", "Qd", "9d"});
		out("Ad", "4c", new String[]{"3c", "2h", "Qd", "9d"});
		*/
	/*
		out("Td", "Jc", new String[]{"Ad", "7d", "8h"});
		out("3d", "Ac", new String[]{"Jd", "8d", "Qd"});
		out("3d", "Ac", new String[]{"Jd", "8d", "Qh"});
		out("3h", "Ac", new String[]{"Jd", "8d", "Qd"});
		out("3h", "4c", new String[]{"Jd", "5d", "6d"});
		out("3h", "4c", new String[]{"4d", "5d", "6d"});
		out("3h", "4c", new String[]{"4d", "5d", "Ad"});
		out("Ad", "4c", new String[]{"4d", "5d", "2h"});
		out("Td", "8c", new String[]{"4d", "5d", "2h"});
		out("Td", "2c", new String[]{"4d", "5d", "8h"});
		out("Td", "2c", new String[]{"Ad", "5d", "8h"});
		out("3d", "Ac", new String[]{"Ad", "Ah", "4h"});
		out("9h", "Jh", new String[]{"2d", "3h", "4c"});
		out("3d", "2c", new String[]{"Ad", "Ah", "4h"});
		out("3d", "2c", new String[]{"Ad", "Ah", "4h"});*/
		//out("As", "Ks", new String[]{"Qs", "Js", "Ts", "Th", "2h"});
		out("Td", "9d", new String[]{"Ad", "Kd", "Qd", "Jd", "Ts"});
		out("9d", "8d", new String[]{"Kd", "Qd", "Jd", "Td", "9h"});
		out("Td", "9d", new String[]{"Ac", "Ad", "Kc", "Qs", "Js"});
		out("As", "Ks", new String[]{"Ad", "Qd", "4d", "3d", "2d"});
		out("As", "Ks", new String[]{"Ac", "Kc", "Qh", "Jd", "Th"});
		out("2d", "2h", new String[]{"7h", "6d", "5d", "4d", "3d"});
		
	}
	
	private static void out(String a, String b, String[] arr){
		Card c1 = Card.parseCarta(a);
		Card c2 = Card.parseCarta(b);
		Card[] board = new Card[5];
		for(int i = 0; i < arr.length; i++){
			board[i] = Card.parseCarta(arr[i]);
		}
		
		System.out.println(HandCalculatorForOdds.test(new Holecards(c1,c2), board));
		//System.out.println(HandCalculator.calculateDirectly(c1, c2, board));
	}

}
