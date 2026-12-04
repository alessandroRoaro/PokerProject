package com.exceptions;

/**
 * @author Alex
 */
public class CardFormatException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = -2113581128190788214L;


	/**
     * Creates a new instance of <code>CardFormatException</code> without detail message.
     */
    public CardFormatException() {
    }


    /**
     * Constructs an instance of <code>CardFormatException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public CardFormatException(String msg) {
        super(msg);
    }
}
