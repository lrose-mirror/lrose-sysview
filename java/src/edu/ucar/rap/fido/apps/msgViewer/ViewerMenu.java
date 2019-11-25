// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ViewerMenu
//
//  $Id: ViewerMenu.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import java.util.*;
import javax.swing.*;

/**
 *
 */
public class ViewerMenu extends JMenuBar
{
  private HashMap menus = new HashMap();

  /**
   *
   */
  public ViewerMenu()
  {
  }

  public void addMenuItem( String menuName, String command )
  {
    Action action = ViewerAction.getAction( command, ViewerAction.MENU );
    if( action == null )
    {
      System.err.println( "ERROR - No action for command: " +command );
    }
    addMenuItem( menuName, action );
  }

  public void addMenuItem( String menuName, Action action )
  {
    JMenu menu = getMenu( menuName );
    JMenuItem item = new JMenuItem( action );
    menu.add( item );

    KeyStroke keyStroke = (KeyStroke)action.getValue( Action.ACCELERATOR_KEY );
    if( keyStroke != null )
    {
      item.setAccelerator( keyStroke );
    }
  }

  public void addCheckBoxMenuItem( String menuName, String command, boolean initial )
  {
    Action action = ViewerAction.getAction( command, ViewerAction.MENU );
    addCheckBoxMenuItem( menuName, action, initial );
  }

  public void addCheckBoxMenuItem( String menuName, Action action, boolean initial )
  {
    JMenu menu = getMenu( menuName );
    JCheckBoxMenuItem item = new JCheckBoxMenuItem( action );
    item.setState( initial );
    menu.add( item );

    KeyStroke keyStroke = (KeyStroke)action.getValue( Action.ACCELERATOR_KEY );
    if( keyStroke != null )
    {
      item.setAccelerator( keyStroke );
    }
  }

  public void addSeparator( String menuName )
  {
    JMenu menu = getMenu( menuName );
    menu.addSeparator();
  }

  private JMenu getMenu( String menuName )
  {
    JMenu menu = (JMenu)menus.get( menuName );
    if( menu == null )
    {
      menu = new JMenu( menuName );
      menus.put( menuName, menu );
      char m = menuName.charAt( 0 );
      menu.setMnemonic( m );
      add( menu );
    }
    return menu;
  }
}


