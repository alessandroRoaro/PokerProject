package com.basic;


/**
 * La classe rappresenta le possibili puntate che avvengono durante la partita,
 * e che vengono lette dalla hand history mediante un {@link Reader}. Nella classe
 * vengono compresi anche la distribuzione del flop, del turn e del river.
 * @author Alex
 */
public enum TipoAzione {
    SMALL_BLIND,
    BIG_BLIND,
    ANTE,
    FOLD,
    CHECK,
    CALL,
    RAISE,
    BET,
    ALLIN, 
    FLOP,
    TURN,
    RIVER;
    
    @Override
    public String toString(){
        switch (this){
            case SMALL_BLIND:
                return "small blind";
            case BIG_BLIND:
                return "big blind";
            case ANTE:
                return "ante";
            case FOLD:
                return "fold";
            case CHECK:
                return "check";
            case CALL:
                return "call";
            case RAISE:
                return "raise";
            case BET:
                return "bet";
            case ALLIN:
                return "all-in";
            case FLOP:
                return "flop";
            case TURN:
                return "turn";
            case RIVER:
                return "river";
            default:
                return null;
        }
    }
    
    public boolean equals(TipoAzione altro){
		return (this.ordinal() == altro.ordinal());
		}
}
