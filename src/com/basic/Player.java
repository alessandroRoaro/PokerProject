package com.basic;

/**
 * The class represents instances of players.
 * 
 * @version 1.0.2
 * 1.0.2: Aggiunta costruttore per OddsCalculator
 * 1.0.1: Aggiunta campo seat
 * @author Alex
 */
public class Player{
	
	
	private double chips;
	private Holecards cards;
	private String nome;
	private PokerHand punto;
    private boolean won;
    private int seat;
    //TODO Holecard invece che cards
    
    
    /**
     * Default constructor.
     * @param cc the chip stack
     * @param a the first of the holecards, can be null
     * @param b the second of the holecards, can be null
     * @param pt the poker hand of the player, can be null
     * @param won <code>true</code> if the player has won the hand
     * @param name the name
     * @param seat the position of the player at the table, as read from hand history
     */
	public Player(double cc, Card a, Card b, PokerHand pt, boolean won, String nome, int seat){
		chips = cc;
		punto = pt;
        this.won = won;
        this.nome = nome;
        this.seat = seat;
        if(a != null)
        	cards = new Holecards(a, b);
	}

	

    @Override
	public String toString(){
    	String s = this.nome + "|| chips: " + this.chips + " || seat "+seat;
    	
    	if(cards != null)
    		s += " || dealt: " + cards;
    	if(punto != null)
    		s += "\n"+punto.toString();
    	
		return s;
	}
    
    

    public String getName(){
        return this.nome;
    }

    public double getChips(){
        return this.chips;
    }

    public PokerHand getPokerHand(){
        return this.punto;
    }

    public Holecards getCards(){
        return cards;
    }
    
    public boolean isWinner(){
        return (this.won);
    }


	public void setName(String nuovonome){
		this.nome = nuovonome;
		}

	public void setChips(double cc){
		this.chips = cc;
		}
        
	public void setCards(Card a, Card b){
		cards = new Holecards(a, b);
	}

    public void setPokerHand(PokerHand pt){
            this.punto = pt;
    }

    public void setWinner(boolean isWinner){
            this.won = isWinner;
    }
    
    public int getSeat(){
    	return seat;
    }

    public void setSeat(int newSeat){
    	seat = newSeat;
    }
    
    
	/**
     * Modifica il campo chips di <code>this</code> e <code>altro</code>
     * spostando le chips da this ad altro.
     * @param cc le chips da spostare.
     *//*
	public void versaChips(double cc, Giocatore altro){
		if(this.chips < cc){
			altro.setChips(this.chips);
			this.setChips(0);
			}

		else{
			altro.setChips(altro.chips + cc);
			this.setChips(this.chips - cc);
			}
	}*/


}