// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

import java.awt.*;
import java.awt.event.*;

public class AnimationPanel extends Panel implements Runnable {

    MediaTracker tracker;
    Image anim[];
    int index;
    Thread animator;

    private int delay = 100;

    public AnimationPanel( Image[] images ) {
        anim = images;
        init();
        //start();
    }

    // Add images to the MediaTracker
    public void init() {
        tracker = new MediaTracker(this);
        for (int i = 0; i < anim.length; i++) {
            tracker.addImage(anim[i], 0);
        }
    }

    // Start the animation thread.
    public void start() {
        animator = new Thread(this);
        animator.start();
    }

    // Stop the animation thread.
    public void stop() {
        animator = null;
    }

    // Run the animation thread.
    // First wait for all of the animation
    // frames to finish loading. Finally, loop and
    // increment the animation frame index.
    public void run() {
        try {
            tracker.waitForID(0);
        } catch (InterruptedException e) {
            return;
        }
        Thread me = Thread.currentThread();
        while (animator == me) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                break;
            }
            synchronized (this) {
                index++;
                if (index >= anim.length) {
                    index = 0;
                }
            }
            repaint();
        }
    }

    public void update(Graphics g) {
        paint(g);
    }

    // Paint a large red rectangle if there are any errors
    // loading the images.   Finally, only paint the current animation
    // frame if all of the frames (id == 0) are done loading,
    // so that we don't get partial animations.
    public void paint(Graphics g) {
        if ((tracker.statusAll(false) & MediaTracker.ERRORED) != 0) {
            g.setColor(Color.red);
            g.fillRect(0, 0, size().width, size().height);
            return;
        }
        if (tracker.statusID(0, false) == MediaTracker.COMPLETE) {
            g.drawImage(anim[index], 0, 0, this);
        }
    }

    public void setDelay( int delay ) {
        synchronized (this) {
            this.delay = delay;
        }
    }

    public static void main( String[] args ) {
        Image[] images = new Image[9];
        Frame frame = new Frame();
        for (int i = 1; i < 10; i++) {
            String name = "/home/lind/java/images/demo-0"+i+".gif";
            images[i-1] = frame.getToolkit().getImage(name);
        }
        final AnimationPanel ap = new AnimationPanel(images);
        ap.setDelay( 500 );
        //ap.start();

        Button start_button = new Button( "Start" );
        start_button.addActionListener( new ActionListener () {
            public void actionPerformed( ActionEvent event ) {
                ap.start();
            }
        });
        Button stop_button = new Button( "Stop" );
        stop_button.addActionListener( new ActionListener () {
            public void actionPerformed( ActionEvent event ) {
                ap.stop();
            }
        });

        final TextField text = new TextField( ""+ap.delay );
        text.addActionListener( new ActionListener () {
            public void actionPerformed( ActionEvent event ) {
                String s = text.getText();
                int d = Integer.parseInt( s );
                ap.setDelay( d );
            }
        });

        Panel bp = new Panel( new FlowLayout() );
        bp.add( start_button );
        bp.add( stop_button );
        bp.add( text );

        Panel p = new Panel( new BorderLayout() );
        p.add( bp, BorderLayout.SOUTH );
        p.add( ap, BorderLayout.CENTER );

        frame.add( p );
        frame.pack();
        frame.setSize(600,600);
        frame.show();

        //ap.init();
        //ap.start();
    }


}


