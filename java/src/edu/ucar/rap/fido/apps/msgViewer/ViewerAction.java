// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ViewerAction
//
//  $Id: ViewerAction.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import java.awt.*;
import java.awt.event.*;
import java.lang.reflect.*;
import java.util.*;
import javax.swing.*;

/**
 *  This class contains the information used to handle actions.
 *  This information is stored in the command map for each command.
 */
class MethodReceiver
{
  Object receiver;
  Method method;
}

/**
 *  This class implements Action for handling MsgViewer commands.
 */
public class ViewerAction extends AbstractAction
{
  /**  Action type for menu actions. */
  public static final int MENU = 1;
  /**  Action type for toolbar actions. */
  public static final int TOOLBAR = 2;
  /**  Key for command value in Action. The value is used to look up the receiver method in the command map. */
  public static final String COMMAND = "COMMAND";
  /**  Maps commands to receiver methods. */
  private static HashMap commandMap = new HashMap();
  /**  List of actions. */
  private static ArrayList actions = new ArrayList();
  /** Type of action. */
  private int actionType;

  /**
   *  Create a new ViewerAction instance.
   */
  public ViewerAction( String name, String shortDescription, String iconPath,
                       String mnemonic, String accelerator, boolean enabled, String command, int actionType )
  {
    super( name );
    if( shortDescription != null )
    {
      putValue( SHORT_DESCRIPTION, shortDescription );
    }
    if( iconPath != null )
    {
      ImageIcon icon = new ImageIcon( iconPath );
      putValue( SMALL_ICON, icon );
    }
    if( mnemonic != null )
    {
      char key = mnemonic.charAt( 0 );
      putValue( MNEMONIC_KEY, new Integer( key ) );
    }
    if( accelerator != null )
    {
      char key = accelerator.charAt( 0 );
      putValue( ACCELERATOR_KEY, KeyStroke.getKeyStroke( key , Event.CTRL_MASK, false ) );
    }
    if( command != null )
    {
      putValue( COMMAND, command );
    }
    setEnabled( enabled );
    this.actionType = actionType;
  }

  /**
   *  Creates a new ViewerAction and adds it to the action list.
   */
  public static void makeAction( String name, String shortDescription, String iconPath,
                                 String mnemonic, String accelerator, boolean enabled, String command, int actionType )
  {
    ViewerAction action = new ViewerAction( name, shortDescription, iconPath, mnemonic, accelerator, enabled, command, actionType );
    actions.add( action );
  }

  /**
   *  Handle an action.
   */
  public void actionPerformed( ActionEvent event )
  {
    String command = (String)getValue( COMMAND );
    if( command == null )
    {
      System.err.println( "ERROR - No command for this action: " + this );
    }
    else
    {
      MethodReceiver mr = (MethodReceiver)commandMap.get( command );
      if( mr == null )
      {
        System.err.println( "ERROR - No method in command map for " + command );
      }
      else
      {
        try
        {
          mr.method.invoke( mr.receiver, new Object [] { event } );
        }
        catch( IllegalAccessException iae )
        {
          System.err.println( "ERROR - Couldn't invoke action method " + mr.method + ": " + iae );
          iae.printStackTrace();
        }
        catch( IllegalArgumentException iae2 )
        {
          System.err.println( "ERROR - Couldn't invoke action method " + mr.method + ": " + iae2 );
          iae2.printStackTrace();
        }
        catch( InvocationTargetException ite )
        {
          System.err.println( "ERROR - Couldn't invoke action method " + mr.method + ": " + ite );
          ite.printStackTrace();
        }
        catch( Exception e )
        {
          System.err.println( "ERROR - Error in action method " + mr.method + ": " + e );
          e.printStackTrace();
        }
      }
    }
  }

  /**
   *  Remove a command from the command map.
   */
  public static void removeCommandMapEntry( String command )
  {
    commandMap.remove( command );
  }

  /**
   *  Add a command and receiver method to the command map.
   */
  public static void addCommandMapEntry( Object receiver, String command, String methodName )
  {
    Class c = receiver.getClass();
    try
    {
      Method m = c.getMethod( methodName, new Class [] { ActionEvent.class } );
      MethodReceiver mr = new MethodReceiver();
      mr.receiver = receiver;
      mr.method = m;
      commandMap.put( command, mr );
    }
    catch( NoSuchMethodException nsme )
    {
      System.err.println( "ERROR - Couldn't get method: " + methodName );
      nsme.printStackTrace();
    }
  }

  /**
   *  Get the action associated with the given command and action type.
   */
  public static Action getAction( String command, int actionType )
  {
    Iterator iter = actions.iterator();
    Action retAction = null;
    while( iter.hasNext() )
    {
      ViewerAction a = (ViewerAction)iter.next();
      String c = (String)a.getValue( COMMAND );
      if( c.equals( command ) && actionType == a.actionType )
      {
        retAction = a;
        break;
      }
    }
    return retAction;
  }

  /**
   *  Enable an action.
   */
  public static void setActionEnabled( String command, boolean enabled )
  {
    Action action = getAction( command, MENU );
    if( action != null )
    {
      //System.out.println( "" + ( enabled  ? "Enabling" : "Disabling" ) + " menu command: " + command );
      action.setEnabled( enabled );
    }
    action = getAction( command, TOOLBAR );
    if( action != null )
    {
      action.setEnabled( enabled );
    }
  }
}


