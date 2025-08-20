package flappy.bird;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Random;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int boardwidth = 360;
    int boardheight = 650;

    // Images
    Image background;
    Image flappybird;
    Image toppipe;
    Image bottompipe;

    // Bird

    int birdX = boardheight/8;
    int birdY = boardheight/2;

    int birdwidth = 34;
    int birdheight = 24;

    class  Bird{
       int X = birdX;
       int Y = birdY;

       int width = birdwidth;
       int height = birdheight;

        Image img;

        Bird(Image img){
            this.img = img;
        }
    }

    // Pipes
    int pipeX = boardwidth;
    int pipeY = 0;

    int pipewidth = 64;
    int pipeheight = 450;

    class Pipes{
        int X = pipeX;
        int Y = pipeY;
        int width = pipewidth;
        int height = pipeheight;
        Image img ;
        boolean Passed = false;

        Pipes(Image img){
            this.img = img;
        }
    }


    // game logic;
    Bird bird;
    Timer gameloop;
    Timer pipesmove;

    ArrayList<Pipes> allpipe;
    Random random = new Random();

    int velocityY = 0;
    int velocityX = -5;
    int gravity = 1;

    boolean gameover = false;
    double score = 0;

    FlappyBird(){
        setPreferredSize(new Dimension(boardwidth,boardheight));

        // Images fill
        background = new ImageIcon(getClass().getClassLoader().getResource("./Icon/flappybirdbg.png")).getImage();
        flappybird = new ImageIcon(getClass().getClassLoader().getResource("./Icon/flappybird.png")).getImage();
        toppipe = new ImageIcon(getClass().getClassLoader().getResource("./Icon/toppipe.png")).getImage();
        bottompipe = new ImageIcon(getClass().getClassLoader().getResource("./Icon/bottompipe.png")).getImage();

        // Bird
         bird = new Bird(flappybird);
         setFocusable(true);
         addKeyListener(this);

         // Pipes
        allpipe = new ArrayList<Pipes>();


         // Gameloop
           gameloop = new Timer(1000/40,this);
           gameloop.start();
        pipesmove = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placepipes();
            }
        });
        pipesmove.start();
    }

    public void placepipes(){

             int randompipeY = (int) (pipeY - pipeheight/4 - Math.random() * pipeheight/2);
             int openingspace = boardheight/4;


             Pipes toppipes = new Pipes(toppipe);
             toppipes.Y = randompipeY;
             allpipe.add(toppipes);

             Pipes bottompipes = new Pipes(bottompipe);
             bottompipes.Y = toppipes.Y + openingspace + pipeheight;
             allpipe.add(bottompipes);
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){
        g.drawImage(background,0,0,boardwidth,boardheight,null);
        g.drawImage(flappybird, bird.X, bird.Y,bird.width,bird.height, null);

        for(int i=0; i<allpipe.size();i++){
                 Pipes pipes =  allpipe.get(i);
                  g.drawImage(pipes.img,pipes.X,pipes.Y,pipes.width,pipes.height,null);
        }

        g.setFont(new Font("Raleway",Font.BOLD,30));
        g.setColor(Color.WHITE);
        if(gameover){
            g.drawString("Game Over: " + String.valueOf((int) score), 10,35);
            g.drawString("Press Enter to restart The game",10,300);
        }else{
            g.drawString(String.valueOf((int) score),10,35);
        }

    }

    public void  move(){
        velocityY += gravity;
        bird.Y += velocityY;
        bird.Y = Math.max(bird.Y,0);

        for(int i=0;i<allpipe.size();i++){
            Pipes pipes = allpipe.get(i);
            pipes.X += velocityX;

            if(!pipes.Passed && bird.X + bird.width < pipes.X + pipes.width ){
                score += 0.5;
                pipes.Passed = true;
            }
            if(collision(bird,pipes)){
                gameover = true;
            }
        }
        if(bird.Y > boardheight){
            gameover = true;
        }

    }

    public void restartgame(){
        bird.X = birdX;
        bird.Y = birdY;

        score = 0;
        allpipe.clear();
        gameover = false;
        velocityY = 0;

        gameloop.start();
        pipesmove.start();
    }


    public boolean collision(Bird a, Pipes b){
        return a.X < b.X + b.width &&
                a.X + a.width  > b.X &&
                a.Y < b.Y + b.height &&
                a.Y + a.height > b.Y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
           move();
           repaint();
           if(gameover){
               gameloop.stop();
               pipesmove.stop();
           }
    }


    @Override
    public void keyPressed(KeyEvent e) {
          if(e.getKeyCode() == KeyEvent.VK_SPACE && !gameover){
              velocityY = -12;
          }
          if(e.getKeyCode() == KeyEvent.VK_ENTER && gameover){
              restartgame();
          }

    }
    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

    }
    public static void main(String[] args) {

        
    }
}
