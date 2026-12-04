package com.basic;

import java.util.LinkedList;


/**
 * Rappresenta una street di una mano, caratterizzata dall'identificativo della street (preflop, turn, flop 
 * o river) e dai giocatori che hanno preso parte alla street.
 * @author alex
 *
 */
public class Street {

	
	public static final int PREFLOP = 0;
	public static final int FLOP = 1;
	public static final int TURN = 2;
	public static final int RIVER = 3;
	
	
	private int street;
	private LinkedList<PlayerStreet> giocatori;
	
	
	/**
	 * 
	 * @param street una costante di tipo intero definita per la classe Street
	 * @param giocatori
	 */
	public Street(int street, LinkedList<PlayerStreet> giocatori) {
		this.street = street;
		if(giocatori == null)
			giocatori = new LinkedList<PlayerStreet>();
		else
			this.giocatori = giocatori;
	}
	
	
	/**
	 * Inizializza la street con una lista vuota di giocatori.
	 * @param street
	 */
	public Street(int street){
		this.street = street;
		giocatori = new LinkedList<PlayerStreet>();
	}
	
	
	/**
	 * Crea un oggetto Street inizializzando i GiocatoreStreet a partire dal parametro fornito giocatori.
	 * @param street
	 * @param giocatori
	 */
	public Street(int street, Player[] giocatori){
		this.street = street;
		this.giocatori = new LinkedList<PlayerStreet>();
		PlayerStreet temp;
		for(Player g : giocatori){
			temp = new PlayerStreet(g);
			this.giocatori.add(temp);
		}
	}
	
	
	public void addPlayer(Player giocatore){
		giocatori.add(new PlayerStreet(giocatore));
	}
	
	public void addPlayer(PlayerStreet giocatore){
		giocatori.add(giocatore);
	}
	
	
	public int getStreet() {
		return street;
	}
	public void setStreet(int street) {
		this.street = street;
	}
	public LinkedList<PlayerStreet> getGiocatori() {
		return giocatori;
	}
	public void setGiocatori(LinkedList<PlayerStreet> giocatori) {
		this.giocatori = giocatori;
	}
	
	
	
	public String toString(){

		String s = "\n	Street: ";
		
		switch(street){
			case(PREFLOP):
				s += "preflop";
				break;
			case(FLOP):
				s += "flop";
				break;
			case(TURN):
				s += "turn";
				break;
			case(RIVER):
				s += "river";
				break;
		}
		
		
		for(PlayerStreet g : giocatori){
			s += "\nGiocatore: " + g.toString();
		}
		
		return s;
		
	}
	
}
