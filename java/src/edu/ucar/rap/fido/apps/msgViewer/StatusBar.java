// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  StatusBar
//
//  $Id: StatusBar.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 *
 */
public class StatusBar extends JPanel
{
  JLabel statusLabel;
  JProgressBar statusProgress;

  /**
   *  Create a new status bar.
   */
  public StatusBar( int minProgress, int maxProgress )
  {
    setLayout( new GridBagLayout() );
    setBorder( new BevelBorder( BevelBorder.LOWERED ) );
    GridBagConstraints c = new GridBagConstraints( );
    statusLabel = new JLabel( "", Label.LEFT );
    statusProgress = new JProgressBar( minProgress, maxProgress );
    statusProgress.setForeground( Color.green );
    c.anchor = GridBagConstraints.WEST;
    c.weightx = 1.0;
    c.weighty = 0.0;
    c.insets = new Insets( 2, 2, 2, 2 );
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridx = 0; c.gridy = 0;
    c.gridwidth = 3; c.gridheight = 1;
    add( statusLabel, c );
    c.gridx = 3;
    c.gridwidth = 1;
    c.anchor = GridBagConstraints.EAST;
    c.fill = GridBagConstraints.NONE;
    add( statusProgress, c );
  }

  /**
   *  Set the status label.
   */
  public void setStatusLabel( String msg )
  {
    statusLabel.setText( msg );
  }

  /**
   *  Set the status progress bar.
   */
  public void setStatusProgress( int val )
  {
    statusProgress.setValue( val );
  }

}


