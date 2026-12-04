package com.utili;

import java.util.Comparator;

import com.basic.Mano;

public class HandDateComparator implements Comparator<Mano> {

	private static HandDateComparator singleton;
	
	private HandDateComparator(){}
	
	
	public static HandDateComparator getInstance(){
		
		if(singleton == null)
			singleton = new HandDateComparator();
		
		return singleton;
	}
	
	@Override
	public int compare(Mano m1, Mano m2) {
		
		long firstDate = m1.getDate().getTime();
		long secondDate = m2.getDate().getTime();
		
		if(firstDate > secondDate)
			return 1;
		
		if(firstDate < secondDate)
			return -1;
		
		return 0;
	}

}
