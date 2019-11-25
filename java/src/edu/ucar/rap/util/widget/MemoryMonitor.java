// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

import java.awt.event.*;
import javax.swing.*;

public class MemoryMonitor extends JLabel implements ActionListener {

    public MemoryMonitor() {
        super();
        Timer timer = new Timer( 1000, this );
        timer.start();
    }

    public void actionPerformed( ActionEvent event ) {
        Runtime rt = Runtime.getRuntime();
        double free = (double) rt.freeMemory();
        double tot  = (double) rt.totalMemory();
        double usage = (tot-free)/tot;
        //System.out.println("free = " + free);
        //System.out.println("total = " + tot);
        //setText( "total: "+tot+" free: "+free+" usage: "+usage );
        setText( "Memory Usage: "+((int) (usage * 100)) +"%" );
    }

    public static void main( String[] args ) {
        MemoryMonitor mm = new MemoryMonitor();

        JFrame frame = new JFrame("Memory Test");
        frame.getContentPane().add( mm );
        frame.pack();
        frame.show();

        java.util.List list = new java.util.ArrayList();
        while ( true ) {
            list.add( new Double( 1.0 ) );
        }
    }

}



