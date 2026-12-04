package com.basic;

/**
 * La classe rappresenta la scala dei punteggi nel poker, dalla carta alta,
 * alla scala reale.
 * @author Alex
 */
public enum Punteggi{
	CARTA_ALTA, COPPIA, DOPPIA_COPPIA, TRIS, SCALA, COLORE, FULL, SCALA_COLORE, POKER, SCALA_REALE;

    @Override
	public String toString(){
		switch (this){
			case CARTA_ALTA:
				return "carta alta";
			case COPPIA:
				return "coppia";
			case DOPPIA_COPPIA:
				return "doppia coppia";
			case TRIS:
				return "tris";
			case SCALA:
				return "scala";
			case COLORE:
				return "colore";
			case FULL:
				return "full house";
			case SCALA_COLORE:
				return "scala colore";
			case POKER:
				return "poker";
			case SCALA_REALE:
				return "scala reale";
			default:
				return "";
			}
		}

	public boolean equals(Punteggi altro){
		return (this.ordinal() == altro.ordinal());
		}

	public boolean beats(Punteggi altro){
		return (this.ordinal() > altro.ordinal());
		}
	}