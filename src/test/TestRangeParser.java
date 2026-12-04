package test;


import com.basic.Range;

public class TestRangeParser {

	public static void main(String[] args) {
		//String s = "QQ+";
		//String s = "T7s+";
		//String s = "T7o+";
		//String s = "T7+";
		//String s = "QQ-99";
		//String s = "T7s-T3s";
		//String s = "T7o-T3o";
		//String s = "T7-T3";
		//String s = "T9s-87s";
		//String s = "T9o-87o";
		//String s = "T9-87";
		//String s = "8d7c";
		//String s = "KQs";
		//String s = "KQo";
		//tring s = "QQ-99, AKs-AJs, AQ-A8, JJ, Ad3d, Ah3h, As3s, 55, KJs-K9s, 98s-54s, J9o-J8o";
		//String s = "1%";
		String s = "3%";
		Range range = null;
		range = Range.parseRange(s);
		System.out.println(range.debugRange());
	}

}
