// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ViewerToolBar
//
//  $Id: ViewerToolBar.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import javax.swing.*;

/**
 *
 */
public class ViewerToolBar extends JToolBar
{

  /**
   *
   */
  public ViewerToolBar()
  {
  }

  /**
   *
   */
  public JButton addButton( String command )
  {
    Action action = ViewerAction.getAction( command, ViewerAction.TOOLBAR );
    JButton button = new JButton( action );
    button.setText( "" );
    add( button );
    return button;
  }

  /**
   *
   */
  public JComboBox addComboBox( String command )
  {
    Action action = ViewerAction.getAction( command, ViewerAction.TOOLBAR );
    JComboBox cbox = new JComboBox( new String [] { "" } );
    cbox.setAction( action );
    add( cbox );
    return cbox;
  }
}


