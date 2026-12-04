package com.utili;


public class Mat {
    public static double fattoriale(double n){
        if (n == 0)
            return 1;
        return n*fattoriale(n-1);
    }
}