package com.basic;

import java.util.LinkedList;


/**
 * A player in a certain {@link Street}, represented by an object {@link Player}, by its {@link PokerHand} in 
 * that street, and from a list of {@link Action} made from the player in that street.
 * <br>
 * If the poker hand is unknown, its value must be null.
 * @author alex
 *
 */
public class PlayerStreet {

	private Player player;
	private PokerHand pokerHand;
	private LinkedList<Azione> actions;
	
	
	
	
	public PlayerStreet(Player player){
		this.player = player;
		actions = new LinkedList<>();
		pokerHand = null;
	}
	
	
	
	public PlayerStreet(Player player, PokerHand pokerHand) {
		super();
		this.player = player;
		this.pokerHand = pokerHand;
		actions = new LinkedList<>();
	}
	
	
	public PlayerStreet(Player player, PokerHand pokerHand,
			LinkedList<Azione> actions) {
		this.player = player;
		this.pokerHand = pokerHand;
		
		if(actions == null)
			actions = new LinkedList<Azione>();
		else
			this.actions = actions;
	}
	
	/**
	 * Returns the holecards of the player.
	 * @return
	 */
	public Holecards getHolecards(){
		return player.getCards();
	}
	
	
	public String getName(){
		return player.getName();
	}
	
	/**
	 * Add the given action to the list of the actions of the player.
	 * @param azione
	 */
	public void addAction(Azione action){
		actions.add(action);
	}
	
	
	public String toString(){
		
		return player.getName() + "    " + pokerHand + "    " + actions.toString();
		
	}



	public Player getPlayer() {
		return player;
	}



	public void setPlayer(Player player) {
		this.player = player;
	}



	public PokerHand getPokerHand() {
		return pokerHand;
	}



	public void setPokerHand(PokerHand pokerHand) {
		this.pokerHand = pokerHand;
	}



	public LinkedList<Azione> getActions() {
		return actions;
	}



	public void setActions(LinkedList<Azione> actions) {
		this.actions = actions;
	}
	
	
	
	
}
