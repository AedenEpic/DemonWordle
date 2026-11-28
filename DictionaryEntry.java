import java.util.Comparator;

public class DictionaryEntry implements Comparable<DictionaryEntry>{
	private String word;
	private String definition;
	private static Comparator<DictionaryEntry> comporator;
	public DictionaryEntry(String w, String d)
	{
		word = w;
		definition = d;
		
	}
	public int compareTo (DictionaryEntry other) {
		return comporator.compare(this,other);
	
	}
	
	public String getWord() {
		
		return word;
	}
	public String getDefinition() {
		return definition;
	}

	public void setWord(String w) {
		word = w ;
		}
	
	public void setDefinition(String d) {
		definition = d;
	}
	
	public static void setComparator(Comparator<DictionaryEntry> x) {
		comporator = x;
	}
	
	public String toString() {
		return word + definition;
	}
	

}
	


