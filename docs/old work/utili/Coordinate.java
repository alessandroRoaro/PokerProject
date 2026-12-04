package com.utili;

import java.io.Serializable;

/**
 * La rappresentazione di una coppia di coordinate di un piano cartesiano.
 * @author Alex
 */
public class Coordinate implements Serializable {

	private static final long serialVersionUID = 1838832257121133572L;
	
	private int x;
    private int y;
    
    public Coordinate(int x, int y){
        this.x = x;
        this.y = y;
    }
    
    public int getX(){
        return x;
    }
    
    public int getY(){
        return y;
    }
    
    @Override
    public String toString(){
        return "("+x+","+y+")";
    }
    
    public boolean equals(Coordinate altre){
        return this.x == altre.x && this.y == altre.y;
    }
}
