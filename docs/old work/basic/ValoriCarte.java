package com.basic;

import com.exceptions.ValoriCarteFormatException;

public enum ValoriCarte implements Comparable<ValoriCarte> {
	DUE(2), TRE(3), QUATTRO(4), CINQUE(5), SEI(6), SETTE(7), OTTO(8), NOVE(9),
        DIECI(11), FANTE(12), DONNA(13), RE(15), ASSO(17);

private int valore;

private ValoriCarte(int valore){
	this.valore = valore;
	}

public int getValore(){
	return this.valore;
	}

public boolean isStronger(ValoriCarte altro){
    if(this!=null && altro!= null)
        return this.ordinal() > altro.ordinal();
    else{
        if(this==null)
            return false;
        else
            return true;

    }
}
public boolean equals(ValoriCarte altro){
    if(this!= null&&altro!=null)
        return this.compareTo(altro) == 0;
    else{
        if(this==null){
            return altro==null;
        }
        else{
            return false;
    }
}
}

public ValoriCarte successivo(){
	return ValoriCarte.values()[(this.ordinal() + 1) % 13];
	}

/**
 * Riceve come parametro un singolo carattere contenente il valore della carta, 
 * e restituisce il valore corrispondente. 
 * Input possibili: A,K,Q,J,T,9,8,7,6,5,4,3,2
 * @throws ValoriCarteFormatException se il carattere non è nel formato corretto.
 */
public static ValoriCarte parseValore(char c){
    if(Character.isDigit(c)){
        switch (c) {
            case('2'):
                return ValoriCarte.DUE;
            case('3'):
                return ValoriCarte.TRE;
            case('4'):
                return ValoriCarte.QUATTRO;
            case('5'):
                return ValoriCarte.CINQUE;
            case('6'):
                return ValoriCarte.SEI;
            case('7'):
                return ValoriCarte.SETTE;
            case('8'):
                return ValoriCarte.OTTO;
            case('9'):
                return ValoriCarte.NOVE;
        }}
    switch(c){
        case('A'):
            return ValoriCarte.ASSO;
        case('K'):
            return ValoriCarte.RE;
        case('Q'):
            return ValoriCarte.DONNA;
        case('J'):
            return ValoriCarte.FANTE;
        case('T'):
            return ValoriCarte.DIECI;
    }
    
    
    throw new ValoriCarteFormatException("Nessun valore corrispondente trovato "
            + "per "+c);
}


/**
 * Riceve come parametro una stringa contenente il valore scritto per esteso 
 * in lingua inglese, e restituisce un oggetto ValoriCarte con valore corrispondente.
 * Possibili input sono: Ace, King, Queen, Jack, Ten, Eight...
 * @throws ValoriCarteFormatException se la stringa non è nel formato corretto.
 * @return 
 */
public static ValoriCarte parseValore(String s){
        //se la stringa è più piccola di 2 lancia ValoriCarteFormatException
        if(s.length() < 2)
                throw (new ValoriCarteFormatException("La stringa è troppo piccola"));
        //una serie di rami if-else per trovare il corrispondente valore
        //procede valutando solo le prime uno o due lettere
        if(s.charAt(0) == 'A')
            return ValoriCarte.ASSO;
        else
            if(s.charAt(0) == 'K')
                return ValoriCarte.RE;
            else
                if(s.charAt(0) == 'Q')
                    return ValoriCarte.DONNA;
                else
                    if(s.charAt(0) == 'J')
                        return ValoriCarte.FANTE;
                    else
                        if(s.charAt(0) == 'T'){
                            if(s.charAt(1) == 'e')
                                return ValoriCarte.DIECI;
                            else
                                if(s.charAt(1) == 'w')
                                    return ValoriCarte.DUE;
                                else
                                    return ValoriCarte.TRE;}
                        else
                            if(s.charAt(0) == 'N')
                                return ValoriCarte.NOVE;
                            else
                                if(s.charAt(0) == 'E')
                                    return ValoriCarte.OTTO;
                                else
                                    if(s.charAt(0) == 'S'){
                                        if(s.charAt(1) == 'e')
                                            return ValoriCarte.SETTE;
                                        else
                                            return ValoriCarte.SEI;
                                    }

                                    else
                                        if(s.charAt(0) == 'F'){
                                            if(s.charAt(1) == 'i')
                                                return ValoriCarte.CINQUE;
                                            else
                                                return ValoriCarte.QUATTRO;
                                        }

        //se non ha trovato corrispondenze, lancia ValoriCarteFormatException
        throw new ValoriCarteFormatException("Nessun valore trovato per la stringa"
                + "di input: " + s);

}

    @Override
public String toString(){
	switch (this){
		case DUE:
			return "2";
		case TRE:
			return "3";
		case QUATTRO:
			return "4";
		case CINQUE:
			return "5";
		case SEI:
			return "6";
		case SETTE:
			return "7";
		case OTTO:
			return "8";
		case NOVE:
			return "9";
		case DIECI:
			return "T";
		case FANTE:
			return "J";
		case DONNA:
			return "Q";
		case RE:
			return "K";
		case ASSO:
			return "A";
		default:
			return "";
		}
	}
}	