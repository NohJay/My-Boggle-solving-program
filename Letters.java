import java.util.*;
import java.io.*;
public class Letters {
    private static Letters[][] list = new Letters[4][4]; //the letter grid
    private static Trie wordlist; //dictionary named "wordlist.txt"
    //wordlist is initialized in main to allow for different dictionaries
    private static ArrayList<String> answers = new ArrayList<String>();
    private String name;
    private int row;
    private int col;
    private Letters[] neighbors; //initialized in main
    
    public Letters(String n, int row, int col) {
        name = n;
        this.row = row;
        this.col = col;
    }
    
    public String getName() {
        return name;
    }
    
    public int getRow() {
        return row;
    }
    
    public int getCol() {
        return col;
    }
    
    public Letters[] getNeighbors() {
        return neighbors;
    }
    
    //This was originally part of the constructor, but the entire
    //grid needs to be filled before neighbors can be calculated
    public void setNeighbors() {
        ArrayList<Letters> temp = new ArrayList<Letters>();
        int[] rowOffsets = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] colOffsets = {-1, 0, 1, -1, 1, -1, 0, 1};
        for(int i = 0; i < 8; i++) {
            int newRow = row + rowOffsets[i];
            int newCol = col + colOffsets[i];
            if (newRow >= 0 && newRow < 4 && newCol >= 0 && newCol < 4) {
                temp.add(list[newRow][newCol]);
            }
        }
        neighbors = temp.toArray(new Letters[0]);
    }
    
    //sort of a "launcher" for the DFS algorithm; initializes everything
    //for recursePrint
    public static void findAllWords(int startingRow, int startingCol, int wordLength) {
        Letters[] currentWord = new Letters[wordLength];
        currentWord[0] = list[startingRow][startingCol];
        recursePrint(currentWord, currentWord[0], 0);
        removeDupes(answers);
    }
    
    //recursive DFS -- should optimize with prefix trees
    public static void recursePrint(Letters[] currentWord, Letters current, int depth) {
        if (depth < currentWord.length - 1) {
            Letters[] currentNeighbors = current.getNeighbors();
            for(int i = 0; i < currentNeighbors.length; i++) {
                if (!isInWord(currentWord, currentNeighbors[i])) {
                    if (wordlist.prefixExists(stringSum(currentWord))) {
                        currentWord[depth + 1] = currentNeighbors[i];
                        recursePrint(currentWord, currentWord[depth + 1], depth + 1);
                        currentWord[depth + 1] = null;
                    }
                }
            }
        } else {
            String answer = "";
            for(int i = 0; i < currentWord.length; i++) {
                answer += currentWord[i].getName();
            }
                if (wordlist.search(answer))
                    answers.add(answer);
        }
    }
    
    //checks if target has already been used in the current word
    //ideal case is false
    public static boolean isInWord(Letters[] l, Letters target) {
        for(int i = 0; i < l.length; i++) {
                if (l[i] == target) {
                    return true;
                }
        }
        return false;
    }
    
    public static String stringSum(Letters[] word) {
        String result = "";
        for(int i = 0; i < word.length; i++) {
            if (word[i] != null) {
                result += word[i].getName();
            }
        }
        return result;
    }
    
    //trims duplicate branches, but only after the fact 
    //NEED to update with prefix trees
    public static void removeDupes(ArrayList<String> modder) {
        for(int i = 0; i < modder.size(); i++) {
            for(int j = i + 1; j < modder.size(); j++) {
                if (modder.get(i).equals(modder.get(j))) {
                    modder.remove(i);
                    j--;
                }
            }
        }
    }
    
    public String toString() {
        return name + " (" + row + ", " + col + ")";
    }
    
    //could have used Collections.binarySearch() but wanted
    //to make my own binary search for educational purposes
    public static int binarySearch(String[] array, String target) {
        int left = 0;
        int right = array.length - 1;
        int middle = -1;
        while (right >= left) {
            middle = left + (right - left) / 2;
            if (target.compareTo(array[middle]) > 0) {
                left = middle + 1;
            } else if (target.compareTo(array[middle]) < 0) {
                right = middle - 1;
            } else {
                break;
            }
        }
        if (!(array[middle].equals(target)))
            middle = -1;
        return middle;
    }
    
    //Could move initialization and setNeighbors() to a separate
    //method to avoid potential errors
    public static void main(String[] args) throws IOException {
        long startTime = System.nanoTime();
        File file = new File("wordlist.txt");
        Scanner reader = new Scanner(file);
        wordlist = new Trie();
        while (reader.hasNext()) {
            wordlist.insert(reader.nextLine());
        }
        reader.close();
        long endTime = System.nanoTime();
        double dubDuration = (endTime - startTime) / 1000000.0;
        System.out.println("Trie created in " + ((int) dubDuration) / 1000.0 + " s");
        Scanner input = new Scanner(System.in);
        input.useDelimiter("");
        System.out.println("Welcome to the boggle solver. Please input the letters in your grid, all at once, all lowercase, from top left to bottom right.");
        for(int i = 0; i < 4; i++) {
            for(int j = 0; j < 4; j++) {
                list[i][j] = new Letters(input.next(), i, j);
            }
        }
        input.nextLine();
        //precondition: the grid is already filled
        for(int i = 0; i < 4; i++) {
            for(int j = 0; j < 4; j++) {
                list[i][j].setNeighbors();
            }
        }
        input.close();
        //start a timer to track execution time
        startTime = System.nanoTime();
        System.out.println("Thanks. Finding words...");
        //loop order: 
        //all rows -> all columns -> all word lengths -> all branches
        for(int r = 0; r < 4; r++) {
            for(int c = 0; c < 4; c++) {
                for(int i = 4; i < 8; i++) {
                    findAllWords(r, c, i);
                }
            }
        }
        Collections.sort(answers);
        //precondition: findAllWords() executed correct amount of times
        for(int i = 0; i < answers.size(); i++) {
            System.out.println(answers.get(i));
        }
        endTime = System.nanoTime();
        dubDuration = (endTime - startTime) / 1000000.0;
        System.out.println("Executed in " + ((int) dubDuration) / 1000.0 + " s");
    }
}

class Trie {
    private TrieNode root;
    
    public Trie() {
        root = new TrieNode();
    }
    
    public void insert(String word) {
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (current.children[ch - 'a'] == null) {
                current.children[ch - 'a'] = new TrieNode();
            }
            current = current.children[ch - 'a'];
        }
        current.isEndOfWord = true;
    }
    
    public boolean search(String word) {
        TrieNode current = root;
      
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
          
            if (current.children[ch - 'a'] == null) {
                return false; 
            }
          
            current = current.children[ch - 'a'];
        }
        return current != null && current.isEndOfWord;
    }
    
    public boolean prefixExists(String prefix) {
        TrieNode current = root;
        for (int i = 0; i < prefix.length(); i++) {
            char ch = prefix.charAt(i);
          
            if (current.children[ch - 'a'] == null) {
                  // Prefix not found
                return false; 
            }
          
            current = current.children[ch - 'a'];
        }
        return true;
    }
}

class TrieNode {
    TrieNode[] children;
    boolean isEndOfWord;
    
    public TrieNode() {
        children = new TrieNode[26];
        isEndOfWord = false;
    }
}