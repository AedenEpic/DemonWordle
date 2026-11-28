
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import objectdraw.*;

public class DemonWordleGUI extends WindowController {
    private Dictionary dict = new Dictionary();
    private String solveword;
    private String[] currentGuess = new String[5];
    private String[] result = new String[5];
    private int guessCount = 0;
    private boolean wordfound = false;
    private String emergencyword;
    private Character[] greenPositions = new Character[5];
    private HashMap<Character, List<Integer>> yellowLetters = new HashMap();
    private String invalidLetters = new String();
    private HashMap<Character, String> letterStates = new HashMap();
    private List<String> guessHistory = new ArrayList<String>();
    private List<String[]> guessLetterStates = new ArrayList<String[]>();
    private String green = "\u001b[32m";
    private String yellow = "\u001b[33m";
    private String black = "\u001b[30m";
    private String reset = "\u001b[0m";
    private Text[] guessText = new Text[5];
    private Text invalidText;
    private Text guessCountText;
    private Text feedbackText;
    private Text keyboardText;
    private Text targetWordText;
    private List<Text> previousGuessTexts = new ArrayList<Text>();
    private Button[] keyButtons = new Button[26];
    private static final String[] LETTER_LABELS = new String[] { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K",
            "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z" };
    private Button newGameButton;
    private Button submitButton;
    private Button deleteButton;

    public void begin() {
        this.dict.loadDictionary();
        this.startNewGame();
        this.drawUI();
    }

    private void startNewGame() {
        int i;
        int wordgen = (int) (Math.random() * 4002.0);
        this.emergencyword = this.solveword = this.dict.get(wordgen).toLowerCase();
        for (i = 0; i < this.result.length; ++i) {
            this.currentGuess[i] = "";
        }
        for (i = 0; i < this.result.length; ++i) {
            this.result[i] = "";
        }
        this.guessCount = 0;
        this.wordfound = false;
        this.greenPositions = new Character[5];
        this.yellowLetters = new HashMap();
        this.letterStates.clear();
        this.guessHistory.clear();
        this.guessLetterStates.clear();
        this.previousGuessTexts.clear();
    }

    private void drawUI() {
        this.clear();
        double width = this.canvas.getWidth();
        double height = this.canvas.getHeight();
        Text title = new Text((Object) "DEMON WORDLE", 450.0, 20.0, this.canvas);
        title.setFontSize(65);
        this.guessCountText = new Text((Object) ("Guesses: " + this.guessCount), 20.0, 70.0, this.canvas);
        this.guessCountText.setFontSize(45);
        Text guessLabel = new Text((Object) "Your Guess:", 20.0, 140.0, this.canvas);
        guessLabel.setFontSize(25);
        for (int i = 0; i < this.guessText.length; ++i) {
            double guessX = 20 + i * 70;
            this.guessText[i] = new Text((Object) this.currentGuess[i].toUpperCase(), guessX, 160.0, this.canvas);
            this.guessText[i].setFontSize(35);
        }
        double guessY = 210.0;
        this.previousGuessTexts.clear();
        for (int guessIdx = 0; guessIdx < this.guessHistory.size(); ++guessIdx) {
            String guess = this.guessHistory.get(guessIdx);
            String[] states = this.guessLetterStates.get(guessIdx);
            double guessX = 20.0;
            for (int j = 0; j < guess.length(); ++j) {
                Text letterText = new Text((Object) guess.substring(j, j + 1).toUpperCase(), guessX, guessY,
                        this.canvas);
                letterText.setFontSize(45);
                if ("green".equals(states[j])) {
                    letterText.setColor(Color.GREEN);
                } else if ("yellow".equals(states[j])) {
                    letterText.setColor(Color.YELLOW);
                } else {
                    letterText.setColor(Color.GRAY);
                }
                this.previousGuessTexts.add(letterText);
                guessX += 45.0;
            }
            guessY += 45.0;
        }
        this.invalidText = new Text((Object) this.invalidLetters.toString().toUpperCase(), 20.0, 300.0, this.canvas);
        this.invalidText.setFontSize(0);
        this.feedbackText = new Text((Object) "", 600.0, 340.0, this.canvas);
        this.feedbackText.setFontSize(30);
        double buttonX = 50.0;
        double buttonY = 800.0;
        double buttonWidth = 80.0;
        double buttonHeight = 80.0;
        double spacing = 15.0;
        for (int i = 0; i < 26; ++i) {
            if (i == 13) {
                buttonX = 20.0;
                buttonY += buttonHeight + spacing;
            }
            FilledRect buttonBg = new FilledRect(buttonX, buttonY, buttonWidth, buttonHeight, this.canvas);
            char letterChar = Character.toLowerCase(LETTER_LABELS[i].charAt(0));
            Color buttonColor = Color.GRAY;
            if (this.letterStates.containsKey(Character.valueOf(letterChar))) {
                String state = this.letterStates.get(Character.valueOf(letterChar));
                if ("green".equals(state)) {
                    buttonColor = Color.GREEN;
                } else if ("yellow".equals(state)) {
                    buttonColor = Color.YELLOW;
                } else if ("grey".equals(state)) {
                    buttonColor = new Color(100, 100, 100);
                }
            }
            buttonBg.setColor(buttonColor);
            Text buttonLabel = new Text((Object) LETTER_LABELS[i], buttonX + 8.0, buttonY + 8.0, this.canvas);
            buttonLabel.setFontSize(25);
            if (buttonColor == Color.GREEN || buttonColor == Color.YELLOW) {
                buttonLabel.setColor(Color.BLACK);
            }
            this.keyButtons[i] = new Button(buttonLabel, (DrawableInterface) buttonBg);
            buttonX += buttonWidth + spacing;
        }
        FilledRect clearButtonBg = new FilledRect(20.0, height - 80.0, 100.0, 30.0, this.canvas);
        clearButtonBg.setColor(Color.ORANGE);
        Text clearLabel = new Text((Object) "Clear", 25.0, height - 75.0, this.canvas);
        clearLabel.setFontSize(20);
        Button clearButton = new Button(clearLabel, (DrawableInterface) clearButtonBg);
        FilledRect deleteButtonBg = new FilledRect(140.0, height - 80.0, 100.0, 30.0, this.canvas);
        deleteButtonBg.setColor(Color.RED);
        Text deleteLabel = new Text((Object) "Delete", 145.0, height - 75.0, this.canvas);
        deleteLabel.setColor(new Color(255, 255, 255));
        deleteLabel.setFontSize(20);
        this.deleteButton = new Button(deleteLabel, (DrawableInterface) deleteButtonBg);
        Text submitTextButton = new Text((Object) "Submit", width / 2.0 - 35.0, height - 75.0, this.canvas);
        this.submitButton = new Button(submitTextButton,
                (DrawableInterface) new FilledRect(width / 2.0 - 50.0, height - 80.0, 100.0, 30.0, this.canvas));
        ((FilledRect) this.submitButton.getShape()).setColor(Color.GREEN);
        submitTextButton = new Text((Object) "Submit", width / 2.0 - 35.0, height - 75.0, this.canvas);
        submitTextButton.setColor(new Color(0, 0, 0));
        submitTextButton.setFontSize(20);
        Text textGamebutton = new Text((Object) "New Game", width - 145.0, height - 75.0, this.canvas);
        this.newGameButton = new Button(textGamebutton,
                (DrawableInterface) new FilledRect(width - 150.0, height - 80.0, 100.0, 30.0, this.canvas));
        ((FilledRect) this.newGameButton.getShape()).setColor(Color.BLUE);
        textGamebutton = new Text((Object) "New Game", width - 145.0, height - 75.0, this.canvas);
        textGamebutton.setColor(new Color(0, 0, 0));
        textGamebutton.setFontSize(18);
    }

    private void clear() {
        this.canvas.clear();
    }

    public void onMouseClick(Location point) {
        ArrayList<String> LetterArray = new ArrayList<String>(Arrays.asList(LETTER_LABELS));
        for (int i = 0; i < 26; ++i) {
            if (this.keyButtons[i] == null || !this.keyButtons[i].contains(point))
                continue;
            this.addLetterToGuess(LetterArray.get(i));
            return;
        }
        if (this.submitButton != null && this.submitButton.contains(point)) {
            this.processGuess();
            return;
        }
        if (this.deleteButton != null && this.deleteButton.contains(point)) {
            this.deleteLastLetter();
            return;
        }
        if (this.newGameButton != null && this.newGameButton.contains(point)) {
            this.startNewGame();
            this.drawUI();
            return;
        }
    }

    private void addLetterToGuess(String letter) {
        for (int i = 0; i < this.currentGuess.length; ++i) {
            if (!this.currentGuess[i].isEmpty())
                continue;
            this.currentGuess[i] = letter;
            this.displayColoredGuess();
            return;
        }
    }

    private void deleteLastLetter() {
        for (int i = this.currentGuess.length - 1; i >= 0; --i) {
            if (this.currentGuess[i].isEmpty())
                continue;
            this.currentGuess[i] = "";
            this.displayColoredGuess();
            return;
        }
    }

    private void displayColoredGuess() {
        int i;
        String[] coloredGuess = new String[5];
        for (i = 0; i < this.currentGuess.length; ++i) {
            String c = this.currentGuess[i];
            coloredGuess[i] = this.greenPositions[i] != null ? c.toUpperCase()
                    : (i < this.solveword.length() && this.solveword.substring(i, i + 1).equals(c) ? c.toUpperCase()
                            : (this.solveword.contains(String.valueOf(c)) ? c.toUpperCase() : c.toUpperCase()));
        }
        for (i = 0; i < this.guessText.length; ++i) {
            this.guessText[i].setText(coloredGuess[i]);
        }
    }

    private void processGuess() {
        int i;
        int i2;
        if (this.currentGuess.length != 5) {
            this.feedbackText.setText("Word must be 5 letters!");
            return;
        }
        Object validGuessWord = "";
        for (int i3 = 0; i3 < this.currentGuess.length; ++i3) {
            validGuessWord = (String) validGuessWord + this.currentGuess[i3];
        }
        if (!this.dict.contains(((String) validGuessWord).toLowerCase())) {
            this.feedbackText.setText("Word not in dictionary!");
            return;
        }
        Object guess = "";
        for (i2 = 0; i2 < this.currentGuess.length; ++i2) {
            guess = (String) guess + this.currentGuess[i2];
        }
        for (i2 = 0; i2 < 5; ++i2) {
            if (this.greenPositions[i2] == null || ((String) guess).charAt(i2) == this.greenPositions[i2].charValue())
                continue;
            this.feedbackText.setText("Position " + (i2 + 1) + " must be '"
                    + Character.toUpperCase(this.greenPositions[i2].charValue()) + "'");
            return;
        }
        if (((String) guess).equals(this.solveword)) {
            this.feedbackText.setText("YOU WIN! :D");
            this.wordfound = true;
            for (i2 = 0; i2 < 5; ++i2) {
                this.greenPositions[i2] = Character.valueOf(this.solveword.charAt(i2));
                this.result[i2] = ((String) guess).substring(i2, i2 + 1).toUpperCase() + " ";
            }
        }
        for (i2 = 0; i2 < ((String) guess).length(); ++i2) {
            String currentLetter = ((String) guess).substring(i2, i2 + 1);
            if (this.solveword.substring(i2, i2 + 1).equals(currentLetter)) {
                this.greenPositions[i2] = Character.valueOf(currentLetter.charAt(0));
                this.result[i2] = "[" + currentLetter.toUpperCase() + "] ";
                continue;
            }
            if (this.solveword.contains(currentLetter)) {
                char letter = currentLetter.charAt(0);
                int countInTarget = 0;
                for (char c : this.solveword.toCharArray()) {
                    if (c != letter)
                        continue;
                    ++countInTarget;
                }
                int countInGuessUpToI = 0;
                for (int j = 0; j <= i2; ++j) {
                    if (((String) guess).charAt(j) != letter)
                        continue;
                    ++countInGuessUpToI;
                }
                if (countInTarget == 1 && countInGuessUpToI == 1) {
                    if (!this.yellowLetters.containsKey(Character.valueOf(letter))) {
                        this.yellowLetters.put(Character.valueOf(letter), new ArrayList());
                    }
                    this.yellowLetters.get(Character.valueOf(letter)).add(i2);
                    this.result[i2] = this.green + currentLetter.toUpperCase() + this.reset;
                    continue;
                }
                if (countInTarget > 1 || countInGuessUpToI > 1) {
                    if (!this.yellowLetters.containsKey(Character.valueOf(letter))) {
                        this.yellowLetters.put(Character.valueOf(letter), new ArrayList());
                        this.yellowLetters.get(Character.valueOf(letter)).add(i2);
                        this.result[i2] = this.yellow + currentLetter.toUpperCase() + this.reset;
                        continue;
                    }
                    this.result[i2] = this.black + currentLetter.toUpperCase() + this.reset;
                    continue;
                }
                this.result[i2] = currentLetter.toUpperCase() + " ";
                continue;
            }
            if (this.invalidLetters.indexOf(currentLetter) == -1) {
                this.invalidLetters = this.invalidLetters + currentLetter;
            }
            this.result[i2] = currentLetter.toUpperCase() + " ";
        }
        ++this.guessCount;
        StringBuilder guessWord = new StringBuilder();
        String[] letterStatesArray = new String[5];
        for (i = 0; i < this.currentGuess.length; ++i) {
            guessWord.append(this.currentGuess[i]);
            String currentLetter = this.currentGuess[i].toLowerCase();
            char letter = currentLetter.charAt(0);
            if (this.solveword.substring(i, i + 1).equals(currentLetter)) {
                letterStatesArray[i] = "green";
                this.letterStates.put(Character.valueOf(letter), "green");
                continue;
            }
            if (this.solveword.contains(currentLetter)) {
                letterStatesArray[i] = "yellow";
                if (this.letterStates.containsKey(Character.valueOf(letter))
                        && "green".equals(this.letterStates.get(Character.valueOf(letter))))
                    continue;
                this.letterStates.put(Character.valueOf(letter), "yellow");
                continue;
            }
            letterStatesArray[i] = "grey";
            if (this.letterStates.containsKey(Character.valueOf(letter)))
                continue;
            this.letterStates.put(Character.valueOf(letter), "grey");
        }
        this.guessHistory.add(guessWord.toString());
        this.guessLetterStates.add(letterStatesArray);
        for (i = 0; i < this.currentGuess.length; ++i) {
            this.currentGuess[i] = "";
        }
        this.invalidText.setText(this.invalidLetters.toString());
        this.guessCountText.setText("Guesses: " + this.guessCount);
        for (i = 0; i < this.guessText.length; ++i) {
            this.guessText[i].setText("");
        }
        this.feedbackText.setText("");
        this.drawUI();
    }

    private void clearCurrentGuess() {
        if (this.currentGuess.length > 0) {
            for (int i = 0; i < this.currentGuess.length; ++i) {
                this.currentGuess[i] = this.currentGuess[i].substring(0, i - 1);
                this.displayColoredGuess();
            }
        }
    }

    public static void main(String[] args) {
        DemonWordleGUI demon = new DemonWordleGUI();
        demon.startController(1500, 1200);
        demon.start();
        demon.drawUI();
    }
}
