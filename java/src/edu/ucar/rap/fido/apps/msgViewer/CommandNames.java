// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  CommandNames
//
//  $Id: CommandNames.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.lang.reflect.*;
import java.util.*;

/**
 *   This class gets the static FIDO commands defined in the FIDOCommand class.
 */
public class CommandNames
{
  /**  Map of command names to FIDOCommand instance. */
  private static HashMap commandMap = new HashMap();
  /**  List of command names. */
  private static String [] msgCommands;

  //
  //  Get all of the FIDO commands and store them in the commandMap and
  //  msgCommands fields.
  //
  static
  {
    try
    {
      Class commandClass = FIDOCommand.class;
      Field [] commandFields = commandClass.getFields();
      int numFields = commandFields.length;
      for( int i = 0; i < numFields; i++ )
      {
        String fieldName = commandFields[ i ].getName();
        Object field = commandFields[ i ].get( commandClass );
        if( field instanceof FIDOCommand )
        {
          commandMap.put( fieldName, field );
        }
      }
      msgCommands = new String[ commandMap.size() ];
      Set keys = commandMap.keySet();
      Iterator iter = keys.iterator();
      int i = 0;
      while( iter.hasNext() )
      {
        msgCommands[ i++ ] = (String)iter.next();
      }
    }
    catch( Exception e )
    {
      System.err.println( "ERROR: " + e );
      e.printStackTrace();
    }
  }

  /**
   *  This constructor is private because the CommandNames class shouldn't be instantiated.
   */
  private CommandNames()
  {
  }

  /**
   *  Get a list of all of the Command names.
   */
  public static String [] getCommandNames()
  {
    return msgCommands;
  }

  /**
   *  Get a command name from a FIDOCommand instance.
   */
  public static String getNameFromCommand( FIDOCommand value )
  {
    String retString = null;
    if( value != null )
    {
      Set keys = commandMap.keySet();
      Iterator iter = keys.iterator();
      while( iter.hasNext() )
      {
        String commandName = (String)iter.next();
        FIDOCommand val = (FIDOCommand)commandMap.get( commandName );
        if( val.equals( value ) )
        {
          retString = commandName;
          break;
        }
      }
    }
    return retString;
  }

  /**
   *  Get a FIDOCommand from the name.
   */
  public static FIDOCommand getCommandFromName( String name )
  {
    return (FIDOCommand)commandMap.get( name );
  }
}


