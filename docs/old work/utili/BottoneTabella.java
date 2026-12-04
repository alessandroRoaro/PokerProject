package com.utili;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;


/**
 * I bottoni costruiti dalla classe sono una versione superleggera di un Toggle
 * Button. Sono utilizzati da MainFrame per la tabella di bottoni 13x13.
 * Hanno una dimensione predefinita di 30x30, non implementano focus, e non lanciano
 * events.
 * @see MainFrame
 * @author Alex
 */
public final class BottoneTabella extends JComponent{
    
	private static final long serialVersionUID = -3592478638672627022L;
	
	private Dimension size = new Dimension(30,30);
    private String text;
    private boolean selected = false;
    private boolean enabled = false;
    
    public final static Color DEFAULT_BACKGROUND = new Color(244, 244, 244);
    public final static Color SELECTED_BACKGROUND = new Color(249, 214, 72);
    
    /**
     * Colore del bottone per profitto minimo.
     */
    public final static Color PROFIT_POS1 = new Color(160, 245, 156);
    /**
     * Colore del bottone per profitto medio.
     */
    public final static Color PROFIT_POS2 = new Color(100, 230, 77);
    /**
     * Colore del bottone per profitto alto.
     */
    public final static  Color PROFIT_POS3 = new Color(47,173,24);
    /**
     * Colore del bottone per perdita minima.
     */
    public final static Color PROFIT_NEG1 = new Color(245, 156, 156);
    /**
     * Colore del bottone per perdita media.
     */
    public final static Color PROFIT_NEG2 = new Color(247, 60, 60);
    /**
     * Colore del bottone per perdita alta.
     */
    public final static Color PROFIT_NEG3 = new Color(200,0,0);
    
    /**
     * Colore del bottone per frequenza molto bassa.
     */
    public final static Color FREQ_VERYLOW = new Color(121, 146, 255);
    /**
     * Colore del bottone per frequenza bassa.
     */
    public final static Color FREQ_LOW = new Color(64, 100, 255);
    /**
     * Colore del bottone per frequenza normale.
     */
    public final static Color FREQ_NORMAL = new Color(0, 48, 255);
    /**
     * Colore del bottone per frequenza alta.
     */
    public final static Color FREQ_HIGH = new Color(0, 39, 198);
    /**
     * Colore del bottone per frequenza molto alta.
     */
    public final static Color FREQ_VERYHIGH = new Color(0, 25, 133);
    
    private Color background = DEFAULT_BACKGROUND;
    private static Color textColor = Color.BLACK;//il colore del testo
    
    /**
     * Costruisce un nuovo bottone con il testo indicato, centrato nel bottone.
     * @param text 
     */
    public BottoneTabella(String text){
        
        this.text = text;
        enableInputMethods(true);   
        setSize(size);
        setFocusable(false);
        setSelected(false);
    }

    /**
     * La dimensione predefinita e' 30x30.
     */
    @Override
    public Dimension getPreferredSize(){
        return size;
    } 
    
    /**
     * La dimensione predefinita e' 30x30.
     */
    @Override
    public Dimension getMinimumSize(){
        return size;
    }
    
    /**
     * La dimensione predefinita e' 30x30.
     */
    @Override
    public Dimension getMaximumSize(){
        return size;
    }
    
    
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        //imposta anti aliasing
        Graphics2D antiAlias = (Graphics2D)g;
        antiAlias.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
              
        //colora il bottone
        if(this.isSelected())
            g.setColor(SELECTED_BACKGROUND);
        else
            g.setColor(background);
        g.fillRoundRect(0,0,getWidth()-2,getHeight()-2,10,10);
        
        //disegna il bordo
        if(this.isEnabled()){
            if(this.isSelected())
                g.setColor(Color.BLACK);
            else
                g.setColor(new Color(100, 100, 100));
        }
            
        else
            g.setColor(new Color(173,178,181));
        g.drawRoundRect(0,0,getWidth()-2,getHeight()-2,10,10);
        
        //disegna il bordo interno
//        g.setColor(Color.LIGHT_GRAY);
//        g.drawRoundRect(1,1,getWidth()-4,getHeight()-4,10,10);
        
        //disegna il testo, centrandolo nel bottone
        if(this.isEnabled())
            g.setColor(textColor);
        else
            g.setColor(new Color(125,134,138));
        g.setFont(new Font("Tahoma", 0, 11));
        if(text.length() == 2){
            if(text.charAt(0)== 'Q' || text.charAt(1) == 'Q')
                g.drawString(text,  getWidth()/2-7, (getHeight()+8)/2);
            else
                g.drawString(text,  getWidth()/2-6, (getHeight()+8)/2);}
        else{
            if(text.charAt(0)== 'Q' || text.charAt(1) == 'Q')
                g.drawString(text,  getWidth()/2-9, (getHeight()+8)/2);
            else
                g.drawString(text, getWidth()/2-8, (getHeight()+8)/2);}
    }
    
    /**
     * Se il bottone è selezionato oppure no.
     */
    public boolean isSelected(){
        return selected;
    }
    
    /**
     * Se il bottone è abilitato oppure no.
     */
    @Override
    public boolean isEnabled(){
        return enabled;
    }
    /**
     * Imposta la selezione del bottone. Nel metodo viene invocato repaint(), che 
     * modifica il colore del bottone a seconda della selezione.
     */
    public void setSelected(boolean sel){
            selected = sel;
            repaint();}
    
    /**
     * Abilita o disabilita il bottone. Nel metodo viene invocato repaint(), che 
     * modifica il colore del bottone a seconda se sia abilitato o meno.
     */
    @Override
    public void setEnabled(boolean en){
        enabled = en;
        repaint();
    }
    
    public void setText(String text){
        this.text = text;
        repaint();
    }
    
    public static void setTextColor(Color color){
        textColor = color;
    }
    
    public static Color getTextColor(){
        return textColor;
    }
    
    public String getText(){
        return text;
    }
    
    /**
     * Imposta un nuovo colore per lo sfondo.
     */
    @Override
    public void setBackground(Color c){
        background = c;
        repaint();
    }
}

