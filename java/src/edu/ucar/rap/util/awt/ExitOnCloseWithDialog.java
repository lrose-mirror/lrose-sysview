// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////
// File: awtExamples\ExitOnCloseWithDialog.java

package edu.ucar.rap.util.awt;

import java.awt.event.*;
import java.awt.*;

public class ExitOnCloseWithDialog extends WindowAdapter
{
  private IExit parent;
  public ExitOnCloseWithDialog( IExit parent )
  {
    this.parent = parent;
  }

  public void windowClosing( WindowEvent we )
  {
    ExitDialog modalDialog = new ExitDialog();
    modalDialog.show();
    boolean answer = modalDialog.doExit();
    if( answer == true ) // exit = yes
    {
      System.out.println( "GOODBYE !!! " + we );
      parent.exit();
      we.getWindow().dispose(); // garbage
      System.gc();
      System.exit( 0 );
    }
  }
}


