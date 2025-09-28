/*
 * The MIT License
 *
 * Copyright 2018 graeme.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */
package hangman;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Santiago Piovesanel Lain
 * Grade 9, ISY
 * Jan. 24, 2020
 * 
 */
public class Hangman {

    private static long begin;    
    private static String word;
    private static StringBuilder hiddenLetters;
    private static StringBuilder usedLetters;
    private static final String VALID_LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static int lives; // number of lives lost
    private static enum letterState{UNKNOWN, ALREADYSELECTED, FOUND, MISSED};
    private static enum gameState{PLAYING, LOST, WON};
    private static ArrayList<String> wordList;
    private static Random randomNum = new Random();

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        readWordList();
        Boolean keepPlaying = Boolean.TRUE;
        while (keepPlaying){
            initialiseVariables();
            playGame();
            keepPlaying = askNewGame();
        }
    }
    
    private static void  initialiseVariables(){
        begin = System.currentTimeMillis();
        word = getWordFromFile();
        hiddenLetters = new StringBuilder ();
        for (int i=0; i<word.length();i++){
            hiddenLetters.append("_");
        }
        usedLetters = new StringBuilder ();
        lives = 0;
    }
    
    private static void readWordList(){
        wordList = new ArrayList<String>();
        File data = new File("data/nounlist.txt");
        Scanner scanner;
        try {
            scanner = new Scanner(data);
        } catch (FileNotFoundException ex) {
            String workingDir = "Current working directory: " + System.getProperty("user.dir");
            Logger.getLogger("JavaApp04Hangman").log(Level.SEVERE, workingDir, ex);
            return;
        }
        while (scanner.hasNext()){
            wordList.add(scanner.next());
        }
    }
    
    private static String getWordFromFile(){
        int rnum = randomNum.nextInt(wordList.size());
        word = wordList.get(rnum);
        return word.toUpperCase();
    }
    
    private static void playGame(){
        gameState gState = gameState.PLAYING;
        while (gState == gameState.PLAYING){
            displayScreen();
            char letter = getLetterFromPlayer ();
            letterState state = checkLetter(letter);
            respondToLetter(letter, state);
            gState = checkGameState ();
        }
        displayScreen();
        displayGameResult(gState);
    }
    
    private static void displayScreen(){
        displayCartoon();
        displayUsedCharacters();
    }
    
    private static void displayCartoon (){
        String[][] cartoon = new String[12][8];
        cartoon[0]  = new String[]{"           ","           ","           ","           ","           ", "           ","           ","           "};
        cartoon[1]  = new String[]{"           ","           ","           ","           ","           ", "           ","           ","___________"};
        cartoon[2]  = new String[]{"    |      ","    |      ","    |      ","    |      ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[3]  = new String[]{"    |----  ","    |      ","    |      ","    |      ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[4]  = new String[]{"    |----  ","    | /    ","    |/     ","    |      ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[5]  = new String[]{"    |----  ","    | / |  ","    |/     ","    |      ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[6]  = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |      ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[7]  = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |   |  ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[8]  = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |   |- ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[9]  = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |  -|- ","    |      ", "    |      ","    |      ","____|______"};
        cartoon[10] = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |  -|- ","    |    \\ ","    |      ","    |      ","____|______"};
        cartoon[11] = new String[]{"    |----  ","    | / |  ","    |/  O  ","    |  -|- ","    |  / \\ ","    |      ","    |      ","____|______"};
        
        for (int line = 0; line< 8; line++){
            if (line ==3){
                System.out.print(cartoon [lives][line]);
                displayHiddenWord();
            }else{
                System.out.println(cartoon[lives][line]);
            }
        }         
    }
    
    private static void displayHiddenWord (){
        for (int i =0; i<hiddenLetters.length();i++){ 
            System.out.print(hiddenLetters.charAt(i)+" ");
        }
        System.out.println();
    }
    
    private static void displayUsedCharacters (){
        for(int i=0; i<usedLetters.length(); i++){
            System.out.print(usedLetters.charAt(i)+" ");
        }
        System.out.println();
        
    }
    
    //(try of making a highscore board but unsuccessful)
    
    //private static void highScore(gameState gState){
        //if(gState == gameState.WON){
            //long end = System.currentTimeMillis();
            //int time = (int) ((end - begin) / 1000);
            //int [] points = new int [10000];
            //for (int i = 0; i < 10001; i++){
                //points[i] = (lives / time) * 100;
            //}
            //Collections.sort(points);
            //try{
                //FileWriter fstream = new FileWriter(System.currentTimeMillis() + "out.txt");
                //BufferedWriter out = new BufferedWriter(fstream);
                //out.write("Hello Java");
                //out.close();
            //}catch (Exception e){
                //System.err.println("Error: " + e.getMessage());
            //}
        //}else{
            //askNewGame();
        //}
    //}
    
    
    private static void displayGameResult(gameState gState){
        if(gState == gameState.LOST){
            System.out.println("HAAAAA! U loooooooost!");
            System.out.print("The correct answer was " + word + ".");
        }else if ( gState == gameState.WON){
            System.out.println("YAY! You won... Or did you?");
            long end = System.currentTimeMillis();
            int time = (int) ((end - begin) / 1000);
            System.out.println("Time taken: " + time + "seconds.");
        }
    }
   
    
    private static void helpMePlease(){
        if (lives == 6){
            System.out.println("If you need help say yes, it's your only chance!");
            Scanner input = new Scanner(System.in);
            String please = input.nextLine();
            please = please.toUpperCase();
            if("YES".equals(please)){
                int pnum = randomNum.nextInt(word.length());
                hiddenLetters.replace(pnum, pnum + 1, "" + word.charAt(pnum));
                System.out.println("The letter given is " + word.charAt(pnum) + ".");
            }
        }
    }
    
    
    private static char getLetterFromPlayer (){
        System.out.println("Hey you! Give me a letter!");
        Scanner input = new Scanner(System.in);
        String player = input.nextLine();
        player = player.toUpperCase();
        char PlayeInput = player.charAt(0);
        return PlayeInput;
    }
    
    private static letterState checkLetter (char letter){
        letterState state = letterState.UNKNOWN;
        if(hiddenLetters.indexOf("" + letter)!= -1){
            state = letterState.ALREADYSELECTED;
        }else if(usedLetters.indexOf("" + letter)!= -1){
            state = letterState.ALREADYSELECTED;
        }else if (word.indexOf("" + letter)!= -1){
            state = letterState.FOUND;
        }else if (word.indexOf("" + letter)== -1){
            state = letterState.MISSED;
        }
        return state;
    }
    
    private static void respondToLetter(char letter, letterState state){
        if (state == letterState.MISSED){
            lives++;
            usedLetters.append(letter);
            helpMePlease();
        }
        if (state == letterState.FOUND){
            for (int i = 0; word.length() > i; i++){
                if (word.charAt(i)== letter){
                    hiddenLetters.replace(i, i + 1, "" + letter);
                }
                   
            }
        }          
    }
    
    private static gameState checkGameState (){
        gameState gState = gameState.PLAYING;
        if (lives >= 11){
            gState = gameState.LOST;
        } 
        int underscore=0;
        for (int i =0; i<hiddenLetters.length(); i++){
            if (hiddenLetters.charAt(i) == '_'){
                underscore++;
            }
        }
        if (underscore == 0){
            gState = gameState.WON;
        }
        return gState;
    }
    
    private static Boolean askNewGame(){
        System.out.println("Bro do you want to replay?");
        Scanner input = new Scanner(System.in);
        String newletter = input.nextLine();
        newletter = newletter.toUpperCase();
        char newPlayerInput = newletter.charAt(0);
        if (newPlayerInput == 'Y'){
            return true;
        }else{
            //System.out.println("If you want to see the high scores, type points.");
            //Scanner again = new Scanner(System.in);
            //String request = again.nextLine();
            //request = request.toUpperCase();
            //if("POINTS".equals(request)){
                //System.out.println();
            return false;
        }
    }
}
