package com.exceptions;

/**
 *
 * @author Alex
 */
public class ValoriCarteFormatException extends RuntimeException {

    /**
	 * 
	 */
	private static final long serialVersionUID = -1477963430764532139L;


	/**
     * Creates a new instance of <code>ValoriCarteFormatException</code> without detail message.
     */
    public ValoriCarteFormatException() {
    }


    /**
     * Constructs an instance of <code>ValoriCarteFormatException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public ValoriCarteFormatException(String msg) {
        super(msg);
    }
}
