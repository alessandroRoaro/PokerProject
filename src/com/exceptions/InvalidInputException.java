package com.exceptions;

/**
 * @author Alex
 */
public class InvalidInputException extends RuntimeException {

	
	private static final long serialVersionUID = -3095475036390507736L;


	/**
     * Creates a new instance of <code>CardFormatException</code> without detail message.
     */
    public InvalidInputException() {
    }


    /**
     * Constructs an instance of <code>CardFormatException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public InvalidInputException(String msg) {
        super(msg);
    }
}
