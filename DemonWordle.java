import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class DemonWordle {
    private DemonDictionary dict = new DemonDictionary();
    private String white = "\u001b[37m";
    private String reset = "\u001b[0m";
    private String red = "\u001b[31m";
    private String green = "\u001b[32m";
    private String yellow = "\u001b[33m";
    private String black = "\u001b[30m";
    private String[] validscrambledLetterscorrect = new String[22];
    private String[] validscrambledLettersincorrect = new String[22];
    private String[] validscrambledLetterspartcorrect = new String[22];
    private String emergencyword;
    private int lastScrambleCount = 0;
    private Character[] greenPositions = new Character[5];
    private HashMap<Character, List<Integer>> yellowLetters = new HashMap();
    private StringBuilder invalidLetters = new StringBuilder();

    private void load() throws IOException {
        this.dict.loadDictionary();
    }

    public DemonWordle() throws IOException {
        this.load();
        int wordgen = (int) (Math.random() * this.dict.size());
        String solveword = this.dict.get(wordgen).toLowerCase();
        //System.out.println(solveword);
        System.out.print("\n"+"Please Enter Guess for word: ");
        Scanner scanner = new Scanner(System.in);
        String word = scanner.next().toLowerCase();
        Boolean wordfound = false;
        Object result = "";
        this.emergencyword = solveword;
        while (!wordfound.booleanValue()) {
            result = "";
            for (int i = 0; i < word.length(); ++i) {
                String currentletter = word.substring(i, i + 1);
                if (word.equals(solveword)) {
                    System.out.println("Correct!");
                    wordfound = true;
                    break;
                }
                if (solveword.substring(i, i + 1).equals(currentletter)) {
                    this.greenPositions[i] = Character.valueOf(currentletter.charAt(0));
                    this.validscrambledLetterscorrect[i] = currentletter;
                    result = (String) result + this.green + currentletter + this.reset;
                    continue;
                }
                if (solveword.contains(currentletter)) {
                    Character letter = Character.valueOf(currentletter.charAt(0));
                    int countInTarget = 0;
                    for (char c : solveword.toCharArray()) {
                        if (c != letter.charValue())
                            continue;
                        ++countInTarget;
                    }
                    int countInGuessUpToI = 0;
                    for (int j = 0; j <= i; ++j) {
                        if (word.charAt(j) != letter.charValue())
                            continue;
                        ++countInGuessUpToI;
                    }
                    if (countInTarget == 1 && countInGuessUpToI == 1) {
                        if (!this.yellowLetters.containsKey(letter)) {
                            this.validscrambledLetterspartcorrect[i] = currentletter;
                            this.yellowLetters.put(letter, new ArrayList());
                        }
                        this.yellowLetters.get(letter).add(i);
                        result = (String) result + this.yellow + currentletter + this.reset;
                        continue;
                    }
                    if (countInTarget > 1 || countInGuessUpToI > 1) {
                        if (!this.yellowLetters.containsKey(letter)) {
                            this.validscrambledLetterspartcorrect[i] = currentletter;
                            this.yellowLetters.put(letter, new ArrayList());
                            this.yellowLetters.get(letter).add(i);
                            result = (String) result + this.yellow + currentletter + this.reset;
                            continue;
                        }
                        result = (String) result + this.black + currentletter + this.reset;
                        continue;
                    }
                    result = (String) result + this.black + currentletter + this.reset;
                    continue;
                }
                this.validscrambledLettersincorrect[i] = currentletter;
                if (this.invalidLetters.indexOf(currentletter) == -1) {
                    this.invalidLetters.append(currentletter);
                }
                result = (String) result + this.black + currentletter + this.reset;
            }
            System.out.println((String) result + " result of guess");
            if (wordfound.booleanValue()) {
                System.out.print("Would you like to play again? :");
                scanner = new Scanner(System.in);
                word = scanner.next().toLowerCase();
                if (!word.contains("y"))
                    break;
                this.dict = new DemonDictionary();
                this.load();
                wordgen = (int) (Math.random() * this.dict.size());
                solveword = this.dict.get(wordgen).toLowerCase();
                System.out.print("Please Enter Guess for word: ");
                scanner = new Scanner(System.in);
                word = scanner.next().toLowerCase();
                this.greenPositions = new Character[5];
                this.yellowLetters = new HashMap();
                this.invalidLetters = new StringBuilder();
                wordfound = false;
                continue;
            }
            this.emergencyword = solveword = this.findWordWithMostScrambles();
            this.displayWordLadderHint(solveword);
            System.out.print("Please Enter Guess for word: ");
            scanner = new Scanner(System.in);
            word = scanner.next().toLowerCase();
            if (word.length() <= 5)
                continue;
            System.out.println("WORD TOO LONG");
            System.out.print("Please Enter Guess for word: ");
            scanner = new Scanner(System.in);
            word = scanner.next().toLowerCase();
        }
    }

    public List<String> findValidCandidates() {
        ArrayList<String> validWords = new ArrayList<String>();
        for (int k = 0; k < this.dict.size(); ++k) {
            String dictWord = this.dict.get(k);
            boolean isValid = true;
            for (int pos = 0; pos < 5 && pos < this.greenPositions.length; ++pos) {
                if (this.greenPositions[pos] == null)
                    continue;
                char required = this.greenPositions[pos].charValue();
                String dictWordLower = dictWord.toLowerCase();
                if (dictWordLower.length() >= 5 && dictWordLower.charAt(pos) == required)
                    continue;
                isValid = false;
            }
            if (!isValid)
                continue;
            for (int i = 0; i < this.invalidLetters.length(); ++i) {
                if (!dictWord.toLowerCase().contains(this.invalidLetters.substring(i, i + 1)))
                    continue;
                isValid = false;
            }
            if (!isValid)
                continue;
            String dictWordLower = dictWord.toLowerCase();
            for (Map.Entry<Character, List<Integer>> entry : this.yellowLetters.entrySet()) {
                char letter = entry.getKey().charValue();
                List<Integer> wrongPositions = entry.getValue();
                if (!dictWordLower.contains(String.valueOf(letter))) {
                    isValid = false;
                    break;
                }
                for (int pos : wrongPositions) {
                    if (pos >= dictWordLower.length() || dictWordLower.charAt(pos) != letter)
                        continue;
                    isValid = false;
                    break;
                }
                if (isValid)
                    continue;
                break;
            }
            if (!isValid || validWords.contains(dictWord) || !dictWord.matches("(?i)[a-z]{5}"))
                continue;
            validWords.add(dictWord);
        }
        return validWords;
    }

    public String findWordWithMostScrambles() {
        List<String> validCandidates = this.findValidCandidates();
        System.out.println(this.yellow + "\n====== VALID CANDIDATES ======" + this.reset);
        System.out.println(this.yellow + "Total: " + validCandidates.size() + " possible words" + this.reset);
        if (validCandidates.isEmpty()) {
            return this.emergencyword;
        }
        if (validCandidates.size() == 1) {
            String onlyWord = validCandidates.get(0);
            this.lastScrambleCount = 1;
            System.out.println(this.green + "Only one candidate: " + onlyWord + this.reset);
            return onlyWord;
        }
        String bestWord = validCandidates.get(0);
        int maxScrambles = -1;
        for (String candidateWord : validCandidates) {
            HashMap<Character, Integer> candidateCounts = this.getCharCountMap(candidateWord);
            int scrambleCount = 0;
            for (String testWord : validCandidates) {
                if (!this.canForm(testWord, candidateCounts) || !validCandidates.contains(testWord))
                    continue;
                // System.out.println(testWord + " Is a valid scramble");
                ++scrambleCount;
            }
            if (scrambleCount > maxScrambles) {
                maxScrambles = scrambleCount;
                bestWord = candidateWord;
                continue;
            }
            if (scrambleCount != maxScrambles || candidateWord.compareTo(bestWord) >= 0)
                continue;
            bestWord = candidateWord;
        }
        boolean isValid = this.verifyWordConstraints(bestWord);
        this.lastScrambleCount = maxScrambles;
        return bestWord;
    }

    private boolean verifyWordConstraints(String word) {
        String wordLower = word.toLowerCase();
        for (int pos = 0; pos < 5 && pos < this.greenPositions.length; ++pos) {
            if (this.greenPositions[pos] == null || wordLower.charAt(pos) == this.greenPositions[pos].charValue())
                continue;
            return false;
        }
        for (Map.Entry<Character, List<Integer>> entry : this.yellowLetters.entrySet()) {
            char letter = entry.getKey().charValue();
            List<Integer> wrongPositions = entry.getValue();
            if (!wordLower.contains(String.valueOf(letter))) {
                return false;
            }
            for (int pos : wrongPositions) {
                if (pos >= wordLower.length() || wordLower.charAt(pos) != letter)
                    continue;
                return false;
            }
        }
        for (int i = 0; i < this.invalidLetters.length(); ++i) {
            if (!wordLower.contains(this.invalidLetters.substring(i, i + 1)))
                continue;
            return false;
        }
        return true;
    }

    private boolean canForm(String word, Map<Character, Integer> availableCounts) {
        HashMap<Character, Integer> wordCounts = this.getCharCountMap(word);
        int requiredLetterCount = 0;
        for (Character c : this.greenPositions) {
            if (c == null)
                continue;
            ++requiredLetterCount;
        }
        int minNonRequiredLetters = 5 - (requiredLetterCount += this.yellowLetters.size()) - 1;
        int matchedNonRequiredLetters = 0;
        for (Map.Entry<Character, Integer> entry : wordCounts.entrySet()) {
            int available;
            char c = entry.getKey().charValue();
            int needed = entry.getValue();
            if (needed > (available = availableCounts.getOrDefault(Character.valueOf(c), 0).intValue())) {
                return false;
            }
            boolean isRequired = false;
            for (Character green : this.greenPositions) {
                if (green == null || green.charValue() != c)
                    continue;
                isRequired = true;
                break;
            }
            if (isRequired || this.yellowLetters.containsKey(Character.valueOf(c)))
                continue;
            matchedNonRequiredLetters += Math.min(needed, available);
        }
        return matchedNonRequiredLetters >= minNonRequiredLetters;
    }

    private HashMap<Character, Integer> getCharCountMap(String s) {
        HashMap<Character, Integer> counts = new HashMap<Character, Integer>();
        for (char c : s.toLowerCase().toCharArray()) {
            counts.put(Character.valueOf(c), counts.getOrDefault(Character.valueOf(c), 0) + 1);
        }
        return counts;
    }

    private void displayWordLadderHint(String word) {
        System.out.println("\n" + this.yellow + "====== WORD LADDER ======" + this.reset);
        System.out.println(this.yellow + "New word has a total of " + this.lastScrambleCount
                + " possible permutations of other words" + this.reset);
        System.out.println(this.yellow + "========================" + this.reset + "\n");
    }

    public static void main(String[] args) throws IOException {
        DemonWordle demonword = new DemonWordle();
    }
}
