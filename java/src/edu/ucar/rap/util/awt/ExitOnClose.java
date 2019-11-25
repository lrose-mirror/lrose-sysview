// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////
// File: awtExamples\ExitOnClose.java

package edu.ucar.rap.util.awt;

import java.awt.event.*;
import java.awt.*;

public class ExitOnClose extends WindowAdapter
{
  public void windowClosing( WindowEvent we )
  {
    System.out.println( "GOODBYE !!! " + we );
    we.getWindow().dispose(); // garbage
    System.gc();
    System.exit( 0 );
  }
}


