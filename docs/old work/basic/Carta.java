package com.basic;

import com.exceptions.CardFormatException;

/**
 * La classe rappresenta delle carte, con un valore (da 2 ad asso) e un seme 
 * (picche, cuori, quadri, fiori).
 * @author Alex
 */
public class Carta{
	private ValoriCarte valore;
	private Seme seme;

/*COSTRUTTORE*/
        /**
         * @param valore il valore della carta (da 2 ad asso)
         * @param seme il seme della carta (fiori, cuori, quadri o picche)
         */
	public Carta(ValoriCarte valore, Seme seme){
		this.valore = valore;
		this.seme = seme;
	}

    @Override
	public String toString(){
		return valore.toString() + seme.toString();
		}

	public Seme getSeme(){
		return seme;
		}

        /**
         * Ritorna la carta con il valore più alto tra le due.
         * @param c la carta con cui confrontare <code> this </code>
         * @return 
         */
        public Carta highest(Carta c){//ritorna la carta più alta delle due
            if(this.getValore().isStronger(c.getValore()))
                return this;
            else
                return c;
        }

        /**
         * Confronta <code>this</code> con la carta fornita come argomento.
         * @param c
         * @return <code>true</code> se this è più forte, <code>false</code> altrimenti.
         */
        public boolean isStronger(Carta c){
            return this.valore.isStronger(c.valore);
        }

	public ValoriCarte getValore(){
		return valore;
		}


         public boolean isSuited(Carta altra){
             return (this.getSeme().equals(altra.getSeme()));
         }
         
	/**
          * Ritorna true se le carte hanno lo stesso valore e lo stesso seme.
          * @param altro la carta con cui confrontare <code>this</code>
          */
	public boolean equals(Carta altro){
		return this.getValore().equals(altro.getValore()) && this.getSeme().equals
                        (altro.getSeme());
		}



        /**
         * Il metodo riceve come argomento una stringa, contenente il valore della
         * carta e il suo seme (in inglese, quindi c = clubs, d = diamonds, s = spades,
         * h = hearts), e ritorna Carta.
         * Es: Qc, Th, 2d...
         * @throws CardFormatException se non è possibile leggere alcuna Carta
         * dalla stringa fornita.
         */
        public static Carta parseCarta(String s){
            char c;
            ValoriCarte valore;
            Seme seme;

            //lancia CardFormatException se la stringa è più piccola di 2
            if(s.length() < 2)
                throw (new CardFormatException("La stringa è troppo piccola"));
            //una serie di rami if-else per valutare il valore della mano.
            //se alla fine dell'ultimo else non ha trovato nessuna corrispondenza,
            //lancia CardFormatException.
            if((c = s.charAt(0)) == '2')
                valore = ValoriCarte.DUE;
            else
                if((c = s.charAt(0)) == '3')
                valore = ValoriCarte.TRE;
                else
                    if((c = s.charAt(0)) == '4')
                     valore = ValoriCarte.QUATTRO;
                    else
                        if((c = s.charAt(0)) == '5')
                         valore = ValoriCarte.CINQUE;
                        else
                            if((c = s.charAt(0)) == '6')
                             valore = ValoriCarte.SEI;
                            else
                                if((c = s.charAt(0)) == '7')
                                valore = ValoriCarte.SETTE;
                                else
                                    if((c = s.charAt(0)) == '8')
                                    valore = ValoriCarte.OTTO;
                                    else
                                        if((c = s.charAt(0)) == '9')
                                        valore = ValoriCarte.NOVE;
                                        else
                                            if((c = s.charAt(0)) == 'T')
                                            valore = ValoriCarte.DIECI;
                                            else
                                                if((c = s.charAt(0)) == 'J')
                                                 valore = ValoriCarte.FANTE;
                                                else
                                                    if((c = s.charAt(0)) == 'Q')
                                                    valore = ValoriCarte.DONNA;
                                                    else
                                                    if((c = s.charAt(0)) == 'K')
                                                    valore = ValoriCarte.RE;
                                                    else
                                                    if((c = s.charAt(0)) == 'A')
                                                    valore = ValoriCarte.ASSO;
                                                    else{
                throw (new CardFormatException("Nessun valore trovato per "+c));
                                                    }
           //guarda il secondo carattere della stringa e cerca corrispondenze
           if((c = s.charAt(1)) == 'h')
               seme = Seme.CUORI;
           else
               if((c = s.charAt(1)) == 'd')
               seme = Seme.QUADRI;
               else
                   if((c = s.charAt(1)) == 's')
                   seme = Seme.PICCHE;
                   else
                       if((c = s.charAt(1)) == 'c')
                         seme = Seme.FIORI;
                       else
                           throw (new CardFormatException("Nessun seme trovato per "+c));
         return new Carta(valore, seme);
        }

}