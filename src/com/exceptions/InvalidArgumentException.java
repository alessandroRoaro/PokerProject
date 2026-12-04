package com.exceptions;

/**
 * @author Alex
 */
public class InvalidArgumentException extends RuntimeException {

	
	private static final long serialVersionUID = -3095475036390507736L;


	/**
     * Creates a new instance of <code>CardFormatException</code> without detail message.
     */
    public InvalidArgumentException() {
    }


    /**
     * Constructs an instance of <code>CardFormatException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public InvalidArgumentException(String msg) {
        super(msg);
    }
}
