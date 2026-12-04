package com.basic;




public class Punto {
    //CAMPI
    private Punteggi pt;
    private ValoriCarte val1, val2, val3, val4, val5;
    //COSTRUTTORE per hand reader
    public Punto(Punteggi p, ValoriCarte a, ValoriCarte b, ValoriCarte c){
        pt = p;
        val1 = a;
        val2 = b;
        val3 = c;
    }

    //COSTRUTTORE per valutare il punto, ha 5 campi ValoriCarte uno per ogni carta
    //del board
    public Punto(Punteggi p, ValoriCarte a, ValoriCarte b, ValoriCarte c, ValoriCarte d,
            ValoriCarte e){
        pt = p;
        val1 = a;
        val2 = b;
        val3 = c;
        val4 = d;
        val5 = e;
    }
    //METODI PER SETTARE I CAMPI
    public void setPunteggio(Punteggi po){
        this.pt = po;
    }
    //3 segnature diverse per il metodo setValori, una che permette di settare
    //solo un campo, un altra che ne setta due, un'altra infine che setta anche
    //il kicker. Per settare il kicker è previsto inoltre il metodo setKicker
    public void setValori(ValoriCarte a, ValoriCarte b, ValoriCarte c){
        this.val1 = a;
        this.val2 = b;
        this.val3 = c;
    }
    public void setValori (ValoriCarte a, ValoriCarte b){
        this.val1 = a;
        this.val2 = b;
    }
    public void setValori (ValoriCarte a){
        this.val1 = a;
    }
    public void setKicker (ValoriCarte c){
        this.val3 = c;
    }

    public Punteggi getPunteggio(){
        return this.pt;
    }

    @Override
    public String toString(){
        String s = pt.toString() + "\n|| val1: " + val1 + " || val2: " + val2
                + "\n|| kicker: " + val3;
        return s;

    }

    /**
     * Compara due punti, a seconda del valore del punto nella scala dei punteggi 
     * {@link Punteggi} e al singolo valore delle carte.
     * @param altro - il Punto con cui confrontare this.
     * @return 1 se this è più forte di altro, 0 se sono uguali, -1 altrimenti
     */
    public int compareTo(Punto altro){
        if(altro == null)
            return 1;
        //se il punto non è lo stesso ritorna 1 se è più forte di altro, else -1
        if(!this.getPunteggio().equals(altro.getPunteggio())){
            if (this.getPunteggio().beats(altro.getPunteggio()))
                return 1;
            else
                return -1;}
        //se i punti sono uguali valuta i valori del board
        else{
            if(val1!=null)
            if(this.val1.equals(altro.val1)){
                if(val2!=null)
                if(this.val2.equals(altro.val2)){
                    if(val3!=null)
                    if(this.val3.equals(altro.val3)){
                        if(val4!=null)
                        if(this.val4.equals(altro.val4)){
                            if(val5!=null)
                            if(this.val5.equals(altro.val5)){
                                return 0;
        }
                            
                            else{
                                if(this.val5.isStronger(altro.val5))
                                    return 1;
                                else
                                    return -1;}
                        }

                        else{
                            if(this.val4.isStronger(altro.val4))
                                return 1;
                            else
                                return -1;}
                    }

                    else{
                        if(this.val3.isStronger(altro.val3))
                            return 1;
                        else
                            return -1;}
                }

                else{
                    if(this.val2.isStronger(altro.val2))
                        return 1;
                    else
                        return -1;}
            }
            else{
                if(this.val1.isStronger(altro.val1))
                    return 1;
                else
                    return -1;}
            }
        return 0;
        }


    }