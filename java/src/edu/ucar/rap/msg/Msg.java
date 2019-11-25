// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import java.util.*;
import java.lang.reflect.Array;
import java.io.Serializable;
import edu.ucar.rap.util.log.*;

import java.io.*;

/**
 *
 *
 */
public class Msg extends Hashtable implements IMsgConst, Serializable
{

  /**
   * Create a new Msg instance.
   *
   * @param id The unique id for the message.
   * @param command The command for the message.
   *
   */
  public Msg( String id, String command )
  {
    put( KEY_ID, id );
    put( KEY_COMMAND, command );
  }

  public static Msg makeMsg( Msg clone )
  {
     // For making a new response for a given request
     // should not have any problems with deep vs. shallow clones
     // but keep an eye out for such issues downstream...
//     Enumeration e = clone.keys();
//     while( e.hasMoreElements() )
//     {
//       Object key = e.nextElement();
//       Object value = clone.get( key );
//       put( key, value );
//     }
    try
    {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream( baos );
        oos.writeObject( clone );
        oos.flush();
        byte[] cloneBytes = baos.toByteArray();
        oos.close();
        oos = null;
        baos = null;
        ByteArrayInputStream bais = new ByteArrayInputStream( cloneBytes );
        ObjectInputStream ois = new ObjectInputStream( bais );
        Object o = ois.readObject();
        ois.close();
        return (Msg) o;
    }
    catch( Throwable t )
    {
      Log.error( "Cannot clone Msg", t );
    }
    return null;
  }

  /**
   *  Returns true if this message contains the given command.
   */
  public boolean isa( String command )
  {
    return get( KEY_COMMAND ).equals( command );
  }

  /**
   *  Returns true if this message contains a key.
   *
   */
  public boolean hasa( String key )
  {
    return ( get( key ) != null);
  }

  /**
   *  Get a string representation of this message.
   */
  public String toString()
  {
    String s = new String( "Message:" );

    Enumeration e = keys();
    while (e.hasMoreElements())
    {
      String key = (String) e.nextElement();
      Object value = get( key );
      if (value instanceof String)
      {
        s += " | " + key + "=" + value;
      }
      else if (value instanceof Boolean )
      {
        s += " | " + key + "=" + value;
      }
      else if (value instanceof Integer )
      {
        s += " | " + key + "=" + value;
      }
      else if (value instanceof Double )
      {
        s += " | " + key + "=" + value;
      }
      else
      {
        Class c = value.getClass();
        //String type = c.getName();
        if ( c.isArray() )
        {
          s += " | " + key + "=<" + c + "  length:" + Array.getLength(value) + ">";
        }
        else
        {
          s += " | " + key + "=<" + c + ">";
        }
      }
    }
    return s;
  }

  /**
   *  Copy from another message.
   */
  public void copyFrom( Msg m )
  {
    clear();
    Enumeration enumeration = m.keys();
    while( enumeration.hasMoreElements() )
    {
      Object key = enumeration.nextElement();
      Object val = m.get( key );
      put( key, val );
    }
  }

  /**
   *  Create a response message.
   */
  public Msg createResponse() // return clone!!! Maybe change this???
  {
//    Msg response = new Msg( (String)get( KEY_ID ), (String)get( KEY_COMMAND ) );
    Msg response = Msg.makeMsg( this );
    return response;
  }

  /**
   *  Put error information into the message.
   *
   * @param t A throwable of the error.  This parameter may be null.
   * @param englishString A description of the error, may be null.
   *
   */
  public void error( String englishString, Throwable t )
  {
    ErrorContainer ec = new ErrorContainer( Severity.ERROR, t, englishString );
    ArrayList errors = null;
    if( hasa( Msg.KEY_ERROR ) )
    {
      errors = (ArrayList) get( Msg.KEY_ERROR );
    }
    else
    {
      errors = new ArrayList();
      put( Msg.KEY_ERROR, errors );
    }
    errors.add( ec );
  }

  public void warning( String englishString, Throwable t )
  {
    ErrorContainer ec = new ErrorContainer( Severity.WARNING, t, englishString );
    ArrayList errors = null;
    if( hasa( Msg.KEY_ERROR ) )
    {
      errors = (ArrayList) get( Msg.KEY_ERROR );
    }
    else
    {
      errors = new ArrayList();
      put( Msg.KEY_ERROR, errors );
    }
    errors.add( ec );
  }

  public String getErrorsAsString() {
    StringBuffer buf = new StringBuffer();
    if( get( Msg.KEY_ERROR ) instanceof ArrayList ) {
      List errors = (ArrayList)get( Msg.KEY_ERROR );
      if( errors != null ) {
        Iterator iter = errors.iterator();
        while( iter.hasNext() ) {
          ErrorContainer ec = (ErrorContainer)iter.next();
          String englishString = ec.getEnglishString();
          String severityString = Severity.asText( ec.getSeverity() );
          String throwableString = ec.getThrowableString();
          buf.append( severityString + " : " + englishString + " : " + throwableString + "\n" );
        }
      }
    }
    return buf.toString();
  }
}


