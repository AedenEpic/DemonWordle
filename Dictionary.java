import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

public class Dictionary {
    private ArrayList<DictionaryEntry> dictionary;
    private StopWatch clock;
    private char currentLetter = (char) 65;

    public Dictionary() {
        this.dictionary = new ArrayList();
    }

    public void add(DictionaryEntry e) {
        this.dictionary.add(e);
    }

    public ArrayList<DictionaryEntry> getEntries() {
        return this.dictionary;
    }

    public String get(int index) {
        return this.dictionary.get(index).getWord();
    }

    public int size() {
        return this.dictionary.size();
    }

    public boolean contains(String word) {
        for (DictionaryEntry entry : this.dictionary) {
            if (!entry.getWord().equalsIgnoreCase(word))
                continue;
            return true;
        }
        return false;
    }

    public Dictionary(Dictionary other) {
        this();
        ArrayList<DictionaryEntry> list = other.getEntries();
        for (DictionaryEntry de : list) {
            this.add(de);
        }
    }

    public Dictionary(ArrayList<DictionaryEntry> dictionary2) {
        dictionary2 = this.dictionary;
    }

    public void loadDictionary() {
        File file = new File("CS/src/Oxford English Dictionary.txt");
        if (!file.isFile()) {
            file = new File("Oxford English Dictionary.txt");
        }
        if (!file.isFile()) {
            file = new File("src/Oxford English Dictionary.txt");
        }
        try (Scanner scan = new Scanner(file);) {
            String currentWord = " ";
            StringBuilder definition = new StringBuilder();
            while (scan.hasNextLine()) {
                String word;
                String line = scan.nextLine().trim();
                if (line.isEmpty())
                    continue;
                if (line.matches("[A-Z]") && line.length() == 1) {
                    this.currentLetter = line.charAt(0);
                    continue;
                }
                int spaceIdx = line.indexOf(32);
                String string = word = spaceIdx == -1 ? line : line.substring(0, spaceIdx);
                if (word.length() > 0 && Character.toUpperCase(word.charAt(0)) == this.currentLetter) {
                    String definitionPart = spaceIdx == -1 ? "" : line.substring(spaceIdx + 1).trim();
                    this.add(new DictionaryEntry(word, definitionPart));
                    currentWord = word;
                    definition = new StringBuilder(definitionPart);
                    continue;
                }
                if (currentWord == null || this.dictionary.isEmpty())
                    continue;
                if (definition.length() > 0) {
                    definition.append("\n");
                }
                definition.append(line);
                DictionaryEntry lastEntry = this.dictionary.get(this.dictionary.size() - 1);
                lastEntry.setDefinition(definition.toString());
            }
        } catch (FileNotFoundException e) {
            throw new IllegalStateException("Could not load dictionary file: " + file.getAbsolutePath(), e);
        }
        if (this.dictionary.isEmpty()) {
            throw new IllegalStateException("Dictionary contains no words: " + file.getAbsolutePath());
        }
    }

    public void shuffle() {
        int sizevalue = this.dictionary.size();
        for (int i = 0; i < sizevalue; ++i) {
            int local = (int) ((double) sizevalue * Math.random());
            DictionaryEntry temp = this.dictionary.get(i);
            this.dictionary.set(i, this.dictionary.get(local));
            this.dictionary.set(local, temp);
        }
    }

    private int partition(ArrayList<DictionaryEntry> list, int low, int high) {
        DictionaryEntry pivot = list.get(high);
        int left = low;
        int right = high - 1;
        while (left < right) {
            while (left < right && list.get(left).compareTo(pivot) < 0) {
                ++left;
            }
            while (left < right && list.get(right).compareTo(pivot) >= 0) {
                --right;
            }
            DictionaryEntry temp = list.get(left);
            list.set(left, list.get(right));
            list.set(right, temp);
        }
        list.set(high, list.get(left));
        list.set(left, pivot);
        return left;
    }

    private void quickSort(ArrayList<DictionaryEntry> list1, int low, int high) {
        int mid = this.partition(list1, low, high);
        if (low < mid) {
            this.quickSort(list1, low, mid - 1);
        }
        if (high > mid) {
            this.quickSort(list1, mid + 1, high);
        }
    }

    public void quickSort() {
        this.quickSort(this.dictionary, 0, this.dictionary.size() - 1);
    }

    public void selectionSort() {
        for (int i = 0; i < this.dictionary.size() - 1; ++i) {
            int minlo = i;
            for (int k = i + 1; k < this.dictionary.size(); ++k) {
                if (this.dictionary.get(k).compareTo(this.dictionary.get(minlo)) >= 0)
                    continue;
                minlo = k;
            }
            DictionaryEntry temp = this.dictionary.get(i);
            this.dictionary.set(i, this.dictionary.get(minlo));
            this.dictionary.set(minlo, temp);
        }
    }

    public ArrayList<DictionaryEntry> getDictionaryList() {
        ArrayList<DictionaryEntry> result = new ArrayList<DictionaryEntry>();
        for (DictionaryEntry de : this.dictionary) {
            result.add(de);
        }
        return result;
    }

    public static void main(String[] args) {
        int start;
        int i;
        Dictionary dict = new Dictionary();
        dict.loadDictionary();
        dict.shuffle();
        ArrayList<DictionaryEntry> dictionary2 = dict.getDictionaryList();
        Dictionary prevDict = new Dictionary(dict);
        StopWatch clock = new StopWatch(0);
        EntryComparatorAlpha comp1 = new EntryComparatorAlpha();
        DictionaryEntry.setComparator(comp1);
        clock.start();
        prevDict.quickSort();
        for (i = start = dict.getDictionaryList().size() - 10; i < dict.getDictionaryList().size(); ++i) {
            System.out.println(dict.getDictionaryList().get(i).getWord());
        }
        System.out.print("QuickSort took: " + clock.stop() + " Miliseconds");
        clock.reset();
        clock.start();
        for (i = start; i < prevDict.getDictionaryList().size(); ++i) {
            System.out.println(prevDict.getDictionaryList().get(i).getWord());
        }
        System.out.println("Selection Sort took: " + clock.stop() + " Miliseconds");
    }
}
