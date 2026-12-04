package com.exceptions;

/**
 * L'eccezione viene lanciata quando si tenta di fare operazioni riservate a una 
 * partita cash, su di una partita torneo, e viceversa.
 * Ad esempio, l'invocazione del metodo getBB(), proprio di {@link ManoCash}.
 * @see Mano
 * @author Alex
 */
public class GameTypeException extends Exception {

    /**
	 * 
	 */
	private static final long serialVersionUID = 6281581576922467112L;

	/**
     * Creates a new instance of <code>GameTypeException</code> without detail message.
     */
    public GameTypeException() {
    }

    /**
     * Constructs an instance of <code>GameTypeException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public GameTypeException(String msg) {
        super(msg);
    }
}
