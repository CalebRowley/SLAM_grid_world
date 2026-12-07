
import javax.swing.*;
import java.awt.event.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.lang.*;
import javax.swing.JComponent;
import javax.swing.JFrame;
import java.io.*;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;
import java.net.*;


// This class draws the probability map and value iteration map that you create to the window
// You need only call updateProbs() and updateValues() from your theRobot class to update these maps
class mySmartMap extends JComponent implements KeyListener {
    public static final int NORTH = 0;
    public static final int SOUTH = 1;
    public static final int EAST = 2;
    public static final int WEST = 3;
    public static final int STAY = 4;

    int currentKey;

    int winWidth, winHeight;
    double sqrWdth, sqrHght;
    Color gris = new Color(170,170,170);
    Color myWhite = new Color(220, 220, 220);
    World mundo;
    
    int gameStatus;

    double[][] probs;
    double[][] vals;
    
    public mySmartMap(int w, int h, World wld) {
        mundo = wld;
        probs = new double[mundo.width][mundo.height];
        vals = new double[mundo.width][mundo.height];
        winWidth = w;
        winHeight = h;
        
        sqrWdth = (double)w / mundo.width;
        sqrHght = (double)h / mundo.height;
        currentKey = -1;
        
        addKeyListener(this);
        
        gameStatus = 0;
    }
    
    public void addNotify() {
        super.addNotify();
        requestFocus();
    }
    
    public void setWin() {
        gameStatus = 1;
        repaint();
    }
    
    public void setLoss() {
        gameStatus = 2;
        repaint();
    }
    
    public void updateProbs(double[][] _probs) {
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                probs[x][y] = _probs[x][y];
            }
        }
        
        repaint();
    }
    
    public void updateValues(double[][] _vals) {
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                vals[x][y] = _vals[x][y];
            }
        }
        
        repaint();
    }

    public void paint(Graphics g) {
        paintProbs(g);
        //paintValues(g);
    }

    public void paintProbs(Graphics g) {
        double maxProbs = 0.0;
        int mx = 0, my = 0;
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                if (probs[x][y] > maxProbs) {
                    maxProbs = probs[x][y];
                    mx = x;
                    my = y;
                }
                if (mundo.grid[x][y] == 1) {
                    g.setColor(Color.black);
                    g.fillRect((int)(x * sqrWdth), (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 0) {
                    //g.setColor(myWhite);
                    
                    int col = (int)(255 * Math.sqrt(probs[x][y]));
                    if (col > 255)
                        col = 255;
                    g.setColor(new Color(255-col, 255-col, 255));
                    g.fillRect((int)(x * sqrWdth), (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 2) {
                    g.setColor(Color.red);
                    g.fillRect((int)(x * sqrWdth), (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 3) {
                    g.setColor(Color.green);
                    g.fillRect((int)(x * sqrWdth), (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
            
            }
            if (y != 0) {
                g.setColor(gris);
                g.drawLine(0, (int)(y * sqrHght), (int)winWidth, (int)(y * sqrHght));
            }
        }
        for (int x = 0; x < mundo.width; x++) {
                g.setColor(gris);
                g.drawLine((int)(x * sqrWdth), 0, (int)(x * sqrWdth), (int)winHeight);
        }
        
        //System.out.println("repaint maxProb: " + maxProbs + "; " + mx + ", " + my);
        
        g.setColor(Color.green);
        g.drawOval((int)(mx * sqrWdth)+1, (int)(my * sqrHght)+1, (int)(sqrWdth-1.4), (int)(sqrHght-1.4));
        
        if (gameStatus == 1) {
            g.setColor(Color.green);
            g.drawString("You Won!", 8, 25);
        }
        else if (gameStatus == 2) {
            g.setColor(Color.red);
            g.drawString("You're a Loser!", 8, 25);
        }
    }
    
    public void paintValues(Graphics g) {
        double maxVal = -99999, minVal = 99999;
        int mx = 0, my = 0;
        
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                if (mundo.grid[x][y] != 0)
                    continue;
                
                if (vals[x][y] > maxVal)
                    maxVal = vals[x][y];
                if (vals[x][y] < minVal)
                    minVal = vals[x][y];
            }
        }
        if (minVal == maxVal) {
            maxVal = minVal+1;
        }

        int offset = winWidth+20;
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                if (mundo.grid[x][y] == 1) {
                    g.setColor(Color.black);
                    g.fillRect((int)(x * sqrWdth)+offset, (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 0) {
                    //g.setColor(myWhite);
                    
                    //int col = (int)(255 * Math.sqrt((vals[x][y]-minVal)/(maxVal-minVal)));
                    int col = (int)(255 * (vals[x][y]-minVal)/(maxVal-minVal));
                    if (col > 255)
                        col = 255;
                    g.setColor(new Color(255-col, 255-col, 255));
                    g.fillRect((int)(x * sqrWdth)+offset, (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 2) {
                    g.setColor(Color.red);
                    g.fillRect((int)(x * sqrWdth)+offset, (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
                else if (mundo.grid[x][y] == 3) {
                    g.setColor(Color.green);
                    g.fillRect((int)(x * sqrWdth)+offset, (int)(y * sqrHght), (int)sqrWdth, (int)sqrHght);
                }
            
            }
            if (y != 0) {
                g.setColor(gris);
                g.drawLine(offset, (int)(y * sqrHght), (int)winWidth+offset, (int)(y * sqrHght));
            }
        }
        for (int x = 0; x < mundo.width; x++) {
                g.setColor(gris);
                g.drawLine((int)(x * sqrWdth)+offset, 0, (int)(x * sqrWdth)+offset, (int)winHeight);
        }
    }

    
    public void keyPressed(KeyEvent e) {
        //System.out.println("keyPressed");
    }
    public void keyReleased(KeyEvent e) {
        //System.out.println("keyReleased");
    }
    public void keyTyped(KeyEvent e) {
        char key = e.getKeyChar();
        //System.out.println(key);
        
        switch (key) {
            case 'i':
                currentKey = NORTH;
                break;
            case ',':
                currentKey = SOUTH;
                break;
            case 'j':
                currentKey = WEST;
                break;
            case 'l':
                currentKey = EAST;
                break;
            case 'k':
                currentKey = STAY;
                break;
        }
    }
}


// This is the main class that you will add to in order to complete the lab
public class theRobot extends JFrame {
    // Mapping of actions to integers
    public static final int NORTH = 0;
    public static final int SOUTH = 1;
    public static final int EAST = 2;
    public static final int WEST = 3;
    public static final int STAY = 4;

    Color bkgroundColor = new Color(230,230,230);
    
    static mySmartMap myMaps; // instance of the class that draw everything to the GUI
    String mundoName;
    
    World mundo; // mundo contains all the information about the world.  See World.java
    double moveProb, sensorAccuracy;  // stores probabilies that the robot moves in the intended direction
                                      // and the probability that a sonar reading is correct, respectively
    
    // variables to communicate with the Server via sockets
    public Socket s;
	public BufferedReader sin;
	public PrintWriter sout;
    
    // variables to store information entered through the command-line about the current scenario
    boolean isManual = false; // determines whether you (manual) or the AI (automatic) controls the robots movements
    boolean knownPosition = false;
    int startX = -1, startY = -1;
    int decisionDelay = 250;
    
    // store your probability map (for position of the robot in this array
    double[][] probs;
    
    // store your computed value of being in each state (x, y)
    double[][] Vs;
    double[][] R;
    boolean changeMoreThanEps = false;
    double GAMMA = 0.99;
    double EPSILON = 0.1;
    double[] prev_moves = new double[5];
    
    public theRobot(String _manual, int _decisionDelay) {
        // initialize variables as specified from the command-line
        if (_manual.equals("automatic"))
            isManual = false;
        else
            isManual = true;
        decisionDelay = _decisionDelay;
        
        // get a connection to the server and get initial information about the world
        initClient();
    
        // Read in the world
        mundo = new World(mundoName);
        
        // set up the GUI that displays the information you compute
        int width = 500;
        int height = 500;
        int bar = 20;
        setSize(width,height+bar);
        getContentPane().setBackground(bkgroundColor);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(0, 0, width, height+bar);
        myMaps = new mySmartMap(width, height, mundo);
        getContentPane().add(myMaps);
        
        setVisible(true);
        setTitle("Probability and Value Maps");
        
        doStuff(); // Function to have the robot move about its world until it gets to its goal or falls in a stairwell
    }
    
    // this function establishes a connection with the server and learns
    //   1 -- which world it is in
    //   2 -- it's transition model (specified by moveProb)
    //   3 -- it's sensor model (specified by sensorAccuracy)
    //   4 -- whether it's initial position is known.  if known, its position is stored in (startX, startY)
    public void initClient() {
        int portNumber = 3333;
        String host = "localhost";
        
        try {
			s = new Socket(host, portNumber);
            sout = new PrintWriter(s.getOutputStream(), true);
			sin = new BufferedReader(new InputStreamReader(s.getInputStream()));
            
            mundoName = sin.readLine();
            moveProb = Double.parseDouble(sin.readLine());
            sensorAccuracy = Double.parseDouble(sin.readLine());
            System.out.println("Need to open the mundo: " + mundoName);
            System.out.println("moveProb: " + moveProb);
            System.out.println("sensorAccuracy: " + sensorAccuracy);
            
            // find out of the robots position is know
            String _known = sin.readLine();
            if (_known.equals("known")) {
                knownPosition = true;
                startX = Integer.parseInt(sin.readLine());
                startY = Integer.parseInt(sin.readLine());
                System.out.println("Robot's initial position is known: " + startX + ", " + startY);
            }
            else {
                System.out.println("Robot's initial position is unknown");
            }
        } catch (IOException e) {
            System.err.println("Caught IOException: " + e.getMessage());
        }
    }

    // function that gets human-specified actions
    // 'i' specifies the movement up
    // ',' specifies the movement down
    // 'l' specifies the movement right
    // 'j' specifies the movement left
    // 'k' specifies the movement stay
    int getHumanAction() {
        System.out.println("Reading the action selected by the user");
        while (myMaps.currentKey < 0) {
            try {
                Thread.sleep(50);
            }
            catch(InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        int a = myMaps.currentKey;
        myMaps.currentKey = -1;
        
        System.out.println("Action: " + a);
        
        return a;
    }
    
    // initializes the probabilities of where the AI is
    void initializeProbabilities() {
        probs = new double[mundo.width][mundo.height];
        // if the robot's initial position is known, reflect that in the probability map
        if (knownPosition) {
            for (int y = 0; y < mundo.height; y++) {
                for (int x = 0; x < mundo.width; x++) {
                    if ((x == startX) && (y == startY))
                        probs[x][y] = 1.0;
                    else
                        probs[x][y] = 0.0;
                }
            }
        }
        else {  // otherwise, set up a uniform prior over all the positions in the world that are open spaces
            int count = 0;
            
            for (int y = 0; y < mundo.height; y++) {
                for (int x = 0; x < mundo.width; x++) {
                    if (mundo.grid[x][y] == 0)
                        count++;
                }
            }
            
            for (int y = 0; y < mundo.height; y++) {
                for (int x = 0; x < mundo.width; x++) {
                    if (mundo.grid[x][y] == 0)
                        probs[x][y] = 1.0 / count;
                    else
                        probs[x][y] = 0;
                }
            }
        }
        System.out.println("INITIAL PROBS ARRAY");
        for (int y = 0; y < probs.length; y++) {
            System.out.println(Arrays.toString(probs[y]));
        }
        myMaps.updateProbs(probs);
    }
    
    // TODO (FILTERING ASSIGNMENT): update the probabilities of where the AI thinks it is based on the action selected and the new sonar readings
    //       To do this, you should update the 2D-array "probs"
    // Note: sonars is a bit string with four characters, specifying the sonar reading in the direction of North, South, East, and West
    //       For example, the sonar string 1001, specifies that the sonars found a wall in the North and West directions, but not in the South and East directions
    void updateProbabilities(int action, String sonars) {
        double [][] prev_probs = getPrevProbs();
        transitionModel(prev_probs, action, moveProb);

        double [][] prev_probs_post_transition = getPrevProbs();
        sensorModel(prev_probs_post_transition, sensorAccuracy, sonars);

        normalizeProbs();
        
        System.out.println(probs[0][0]);
        myMaps.updateProbs(probs); // make sure to call this function after updating your probabilities so that the new probabilities will show up in the probability map on the GUI
    }

    double [][] getPrevProbs() {
        double [][] prev_probs = new double[probs.length][probs[0].length];

        for (int x = 0; x < probs.length; x++) {
            for (int y = 0; y < probs[x].length; y++) {
                prev_probs[x][y] = probs[x][y];
            }
        }
        return prev_probs;
    }

    void sensorModel(double [][] prevPositionProbs, double sensorProbability, String sonars) {
        // P(S=t|X)
        for (int x = 1; x < (probs.length - 1); x++) {
            for (int y = 1; y < (probs[x].length - 1); y++) {
                if (probs[x][y] != 0) {
                    probs[x][y] = calculateSensorProb(prevPositionProbs, y, x, sensorProbability, sonars);
                }
            }
        }
    }

    double calculateSensorProb(double [][] prevPositionProbs, int y, int x, double sensorProbability, String sonars) {
        double probability = prevPositionProbs[x][y];

        int val1 = sonars.charAt(0) - '0';
        int val2 = sonars.charAt(1) - '0';
        int val3 = sonars.charAt(2) - '0';
        int val4 = sonars.charAt(3) - '0';

        if ((val1 == 1 && mundo.grid[x][y-1] == 1) || (val1 == 0 && mundo.grid[x][y-1] != 1)) {
            probability *= sensorProbability;
        }         
        else {
            probability *= (1-sensorProbability);
        }  
        if ((val2 == 1 && mundo.grid[x][y+1] == 1) || (val2 == 0 && mundo.grid[x][y+1] != 1)) {
            probability *= sensorProbability;
        }         
        else {
            probability *= (1-sensorProbability);
        } 
        if ((val3 == 1 && mundo.grid[x+1][y] == 1) || (val3 == 0 && mundo.grid[x+1][y] != 1)) {
            probability *= sensorProbability;
        }         
        else {
            probability *= (1-sensorProbability);
        } 
        if ((val4 == 1 && mundo.grid[x-1][y] == 1) || (val4 == 0 && mundo.grid[x-1][y] != 1)) {
            probability *= sensorProbability;
        }         
        else {
            probability *= (1-sensorProbability);
        } 
        
        return probability;

    }

    void transitionModel(double [][] prevPositionProbs, int action, double moveProbability) {
        for (int x = 1; x < (probs.length - 1); x++) {
            for (int y = 1; y < (probs[x].length - 1); y++) {
                if (mundo.grid[x][y] == 0) {
                    double sum = 0;
                    double randomLuckyMove = (1-moveProbability)/4;

                    double upper = prevPositionProbs[x][y-1];
                    double lower = prevPositionProbs[x][y+1];
                    double right = prevPositionProbs[x+1][y];
                    double left = prevPositionProbs[x-1][y];
                    double current = prevPositionProbs[x][y];
                    

                    double fromUpper = (action == SOUTH) ? moveProbability : randomLuckyMove;
                    double fromLower = (action == NORTH) ? moveProbability : randomLuckyMove;
                    double fromLeft = (action == EAST) ? moveProbability : randomLuckyMove;
                    double fromRight = (action == WEST) ? moveProbability : randomLuckyMove;
                    double fromCurrent = (action == STAY) ? moveProbability : randomLuckyMove;

                    sum += upper * fromUpper;
                    sum += lower * fromLower;
                    sum += left * fromLeft;
                    sum += right * fromRight;
                    sum += current * fromCurrent;

                    boolean upperWall = mundo.grid[x][y-1] == 1;
                    boolean lowerWall = mundo.grid[x][y+1] == 1;
                    boolean rightWall = mundo.grid[x+1][y] == 1;
                    boolean leftWall = mundo.grid[x-1][y] == 1;

                    if (upperWall && action == NORTH)
                        sum += current * moveProbability;
                    if (lowerWall && action == SOUTH)
                        sum += current * moveProbability;
                    if (rightWall && action == EAST)
                        sum += current * moveProbability;
                    if (leftWall && action == WEST)
                        sum += current * moveProbability;

                    if (upperWall && action != NORTH)
                        sum += current * randomLuckyMove;
                    if (lowerWall && action != SOUTH)
                        sum += current * randomLuckyMove;
                    if (rightWall && action != EAST)
                        sum += current * randomLuckyMove;
                    if (leftWall && action != WEST)
                        sum += current * randomLuckyMove;

                    probs[x][y] = sum;
                }
            }
        }
    }

    void normalizeProbs() {
        double sum = 0;
        for (int x = 0; x < probs.length; x++) {
            for (int y = 0; y < probs[x].length; y++) {
                sum += probs[x][y];
            }
        }
        System.out.println("Sum = " + sum);
        for (int x = 0; x < probs.length; x++) {
            for (int y = 0; y < probs[x].length; y++) {
                probs[x][y] /= sum;
            }
        }

    }
    
    // This is the function to implement to make the robot move using your AI;
    // (FILTERING ASSIGNMENT): You do NOT need to write this function yet; it can remain as is
    int automaticAction() {
        double[] scores = new double[5];
        for (int x = 0; x < probs.length; x++) {
            for (int y = 0; y < probs[x].length; y++) {
                if (probs[x][y] != 0) {
                    double[] expectedValues = getExpectedValues(x, y);
                    scores[0] += probs[x][y] * expectedValues[0];
                    scores[1] += probs[x][y] * expectedValues[1];
                    scores[3] += probs[x][y] * expectedValues[2];
                    scores[2] += probs[x][y] * expectedValues[3];
                    scores[4] += probs[x][y] * expectedValues[4];
                }
            }
        }

        int max_action = 0;
        double max_score = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] > max_score) {
                max_action = i;
                max_score = scores[i];
            }
        }
        boolean shouldChooseRandom = true;
        for (int i = 0; i < prev_moves.length; i++) {
            if (Math.abs(max_score - prev_moves[i]) > 5)
                shouldChooseRandom = false;
        }
        for (int i = 0; i < prev_moves.length - 1; i++) {
            prev_moves[i] = prev_moves[i+1];
        }
        prev_moves[4] = max_score;

        if (shouldChooseRandom) {
            Random r = new Random();
            max_action = r.nextInt(4);
        }
        
            
        return max_action;
    }

    double[] getExpectedValues(int x, int y) {
        double[] expectedValues = new double[5];

        double stayVal = Vs[x][y];
        int[] availableMoves = getAvailableActions(y, x);
        if (availableMoves[0] == 1)
            expectedValues[0] = Vs[x][y-1];
        else 
            expectedValues[0] = stayVal;
        
        if (availableMoves[1] == 1)
            expectedValues[1] = Vs[x][y+1];
        else
            expectedValues[1] = stayVal;

        if (availableMoves[2] == 1)
            expectedValues[2] = Vs[x-1][y];
        else 
            expectedValues[2] = stayVal;

        if (availableMoves[3] == 1)
            expectedValues[3] = Vs[x+1][y];
        else 
            expectedValues[3] = stayVal;
        
        expectedValues[4] = stayVal;
        return expectedValues;
    }

    void valueIteration() {
        R = createInitialReward();
        Vs = createInitialReward();
        int goalX = 0;
        int goalY = 0;
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                if (mundo.grid[x][y] == 0) {
                    goalX = x;
                    goalY = y;
                    break;
                }
            }
        }
        changeMoreThanEps = true;
        while (changeMoreThanEps) {
            changeMoreThanEps = false;
            int[][] visited = new int[mundo.width][mundo.height];
            iterateOnVals(goalY, goalX, GAMMA, EPSILON, visited);
        }
    }

    double iterateOnVals(int y, int x, double gamma, double eps, int[][] visited) {
        if (visited[x][y]==1) {
            return Vs[x][y];
        }
        if (mundo.grid[x][y] != 0) {
            return Vs[x][y];
        }
        visited[x][y] = 1;
        int[] availableActions = getAvailableActions(y, x);
        double max_val = Double.NEGATIVE_INFINITY;
        double stayExpectedVal = getExpectedValue(x, y, STAY, gamma, eps, visited);
        if (availableActions[0] == 1) {
            double upExpectedVal = getExpectedValue(x, y, NORTH, gamma, eps, visited);
            if (upExpectedVal > max_val) {
                max_val = upExpectedVal;
            }
        }
        else {
            if (max_val < stayExpectedVal)
                max_val = stayExpectedVal;
        }
        if (availableActions[1] == 1) {
            double downExpectedVal = getExpectedValue(x, y, SOUTH, gamma, eps, visited);
            if (downExpectedVal > max_val) {
                max_val = downExpectedVal;
            }
        }
        else {
            if (max_val < stayExpectedVal)
                max_val = stayExpectedVal;
        }
        if (availableActions[2] == 1) {
            double leftExpectedVal = getExpectedValue(x, y, WEST, gamma, eps, visited);
            if (leftExpectedVal > max_val) {
                max_val = leftExpectedVal;
            }
        }
        else {
            if (max_val < stayExpectedVal)
                max_val = stayExpectedVal;
        }
        if (availableActions[3] == 1) {
            double rightExpectedVal = getExpectedValue(x, y, EAST, gamma, eps, visited);
            if (rightExpectedVal > max_val) {
                max_val = rightExpectedVal;
            }
        }
        else {
            if (max_val < stayExpectedVal)
                max_val = stayExpectedVal;
        }

        
        double resulting_reward = R[x][y] + (gamma * max_val);

        // Convergence Check
        if (Math.abs(Vs[x][y] - resulting_reward) > eps) {
            changeMoreThanEps = true;
        }

        Vs[x][y] = resulting_reward;
        return resulting_reward;
    }

    double getExpectedValue(int x, int y, int chosen_direction, double gamma, double eps, int[][] visited) {
        double expectedValue = 0.0;
        double upProb = (1-moveProb)/4;
        double downProb = (1-moveProb)/4;
        double leftProb = (1-moveProb)/4;
        double rightProb = (1-moveProb)/4;
        double stayProb = (1-moveProb)/4;

        if (chosen_direction == NORTH)
            upProb = moveProb;
        if (chosen_direction == SOUTH)
            downProb = moveProb;
        if (chosen_direction == WEST)
            leftProb = moveProb;
        if (chosen_direction == EAST)
            rightProb = moveProb;
        if (chosen_direction == STAY)
            stayProb = moveProb;

        double stayVal = iterateOnVals(y, x, gamma, eps, visited);
        int[] availableMoves = getAvailableActions(y, x);
        if (availableMoves[0] == 1)
            expectedValue += upProb * iterateOnVals(y-1, x, gamma, eps, visited);
        else 
            expectedValue += upProb * stayVal;
        if (availableMoves[1] == 1)
            expectedValue += downProb * iterateOnVals(y+1, x, gamma, eps, visited);
        else
            expectedValue += downProb * stayVal;

        if (availableMoves[2] == 1)
            expectedValue += leftProb * iterateOnVals(y, x-1, gamma, eps, visited);
        else 
             expectedValue += leftProb * stayVal;
        if (availableMoves[3] == 1)
            expectedValue += rightProb * iterateOnVals(y, x+1, gamma, eps, visited);
        else 
             expectedValue += rightProb * stayVal;
        
        expectedValue += stayProb * stayVal;
        return expectedValue;
    }

    int[] getAvailableActions(int y, int x) {
        int[] availableActions = new int[4];
        if (mundo.grid[x][y-1] != 1) {
            availableActions[0] = 1;
        }
        if (mundo.grid[x][y+1] != 1) {
            availableActions[1] = 1;
        }
        if (mundo.grid[x-1][y] != 1) {
            availableActions[2] = 1;
        }
        if (mundo.grid[x+1][y] != 1) {
            availableActions[3] = 1;
        }
        return availableActions;
    }

    double[][] createInitialReward() {
        double[][] initialReward = new double[mundo.width][mundo.height];
        for (int y = 0; y < mundo.height; y++) {
            for (int x = 0; x < mundo.width; x++) {
                if (mundo.grid[x][y] == 0) {
                    initialReward[x][y] = -1;
                }
                else if (mundo.grid[x][y] == 2) {
                    initialReward[x][y] = -67;
                }
                else if (mundo.grid[x][y] == 3) {
                    initialReward[x][y] = 1000;
                }
            }
        }
        return initialReward;
    }

    
    void doStuff() {
        int action;
        
        valueIteration();
        initializeProbabilities();  // Initializes the location (probability) map
        
        while (true) {
            try {
                if (isManual)
                    action = getHumanAction();  // get the action selected by the user (from the keyboard)
                else
                    action = automaticAction(); // TODO (MDP ASSIGNMENT): get the action selected by your AI;
                
                sout.println(action); // send the action to the Server
                
                // get sonar readings after the robot moves
                String sonars = sin.readLine();
                //System.out.println("Sonars: " + sonars); // Uncomment if you want to see what the sonar readings are at each time step
                updateProbabilities(action, sonars); // TODO (FILTERING ASSIGNMENT): this function should update the probabilities of where the AI thinks it is
                
                if (sonars.length() > 4) {  // check to see if the robot has reached its goal or fallen down stairs
                    if (sonars.charAt(4) == 'w') {
                        System.out.println("I won!");
                        myMaps.setWin();
                        break;
                    }
                    else if (sonars.charAt(4) == 'l') {
                        System.out.println("I lost!");
                        myMaps.setLoss();
                        break;
                    }
                }
                else {
                    // here, you'll want to update the position probabilities
                    // since you know that the result of the move as that the robot
                    // was not at the goal or in a stairwell
                }
                Thread.sleep(decisionDelay);  // delay that is useful to see what is happening when the AI selects actions
                                              // decisionDelay is specified by the send command-line argument, which is given in milliseconds
            }
            catch (IOException e) {
                System.out.println(e);
            }
            catch(InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // java theRobot [manual/automatic] [delay]
    public static void main(String[] args) {
        theRobot robot = new theRobot(args[0], Integer.parseInt(args[1]));  // starts up the robot
    }
}