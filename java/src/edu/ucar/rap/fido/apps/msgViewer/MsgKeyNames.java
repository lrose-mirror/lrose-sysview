// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgKeyNames
//
//  $Id: MsgKeyNames.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.msg.*;
import java.lang.reflect.*;
import java.util.*;

/**
 *  This class gets the message keys from the FIDOMsgConst class.
 */
public class MsgKeyNames
{
  /**  The default msg key for new rows. */
  public final static MsgKey DEFAULT_MSG_KEY = MsgKey.DATA_TYPE;
  /** The message keys and values map. */
  private static HashMap msgKeyMap = new HashMap();
  /** The list of message keys. */
  private static String [] msgKeys;

  //
  //  Initialize the msgKeys and msgKeyMap with the keys defined in FIDOMsgConst.
  //
  static
  {
    try
    {
      Class keyClass = MsgKey.class;
      Field [] keyFields = keyClass.getFields();
      int numFields = keyFields.length;
      for( int i = 0; i < numFields; i++ )
      {
        Field field = keyFields[ i ];
        Object fieldValue = field.get( keyClass );
        if( fieldValue instanceof MsgKey )
        {
          String fieldName = field.getName();
          msgKeyMap.put( fieldName, fieldValue );
        }
      }
      msgKeys = new String[ msgKeyMap.size() ];
      Set keys = msgKeyMap.keySet();
      Iterator iter = keys.iterator();
      int i = 0;
      while( iter.hasNext() )
      {
        msgKeys[ i++ ] = (String)iter.next();
      }
    }
    catch( Exception e )
    {
      System.err.println( "ERROR: " + e );
      e.printStackTrace();
    }
  }

  /**
   *  This constructor is private because the MsgKeyNames class
   *  should not be instantiated.
   */
  private MsgKeyNames()
  {
  }

  /**
   *  Get a list of all of the MsgKey field names.
   */
  public static String [] getMsgKeyNames()
  {
    return msgKeys;
  }

  /**
   *  Get a MsgKey field name from a MsgKey instance.
   */
  public static String getNameFromKey( MsgKey value )
  {
    String retString = null;
    if( value != null )
    {
      Set keys = msgKeyMap.keySet();
      Iterator iter = keys.iterator();
      while( iter.hasNext() )
      {
        String keyName = (String)iter.next();
        MsgKey val = (MsgKey)msgKeyMap.get( keyName );
        if( val.equals( value ) )
        {
          retString = keyName;
          break;
        }
      }
    }
    return retString;
  }

  /**
   *  Get a MsgKey from the field name.
   */
  public static MsgKey getKeyFromName( String name )
  {
    return (MsgKey)msgKeyMap.get( name );
  }
}


