// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOMsg
//
//  $Id: FIDOMsg.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.msg;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.decorator.*;

import edu.ucar.rap.msg.*;
import java.io.*;
import java.util.*;
import edu.ucar.rap.util.log.ErrorContainer;

/**
 *  This class is a wrapper for the edu.ucar.rap.msg.Msg class.
 */
public class FIDOMsg
{
  /**  The message. */
  private Msg msg;

  /**
   *  Create a new FIDOMsg instance.
   */
  public FIDOMsg()
  {
  }

  /**
   *  Create a new FIDOMsg instance.
   */
  public FIDOMsg( Msg msg )
  {
    this.msg = msg;
  }

  /**
   *  Set the message.
   */
  public void setMsg( Msg m )
  {
    msg = m;
  }

  /**
   *  Get the message.
   */
  public Msg getMsg()
  {
    return msg;
  }

  public boolean isa( FIDOCommand commandType )
  {
    return msg.isa( commandType.toString() );
  }

  public boolean hasa( String key )
  {
    return msg.hasa( key );
  }

  public boolean hasErrors()
  {
    return ( hasa( IMsgConst.KEY_ERROR ) || hasa( FIDOMsgConst.KEY_FIDO_ERROR ) );
  }

  public void printErrors( Writer writer )
  {
    if( hasa( IMsgConst.KEY_ERROR ) )
    {
      PrintWriter pw = new PrintWriter( writer );
      List list = (List)msg.get( IMsgConst.KEY_ERROR );
      Iterator iter = list.iterator();
      while( iter.hasNext() )
      {
        ErrorContainer ec = (ErrorContainer)iter.next();
        pw.println( "error: " + ec.toString() );
      }
      pw.flush();
    }
  }

  /**
   *  Put a key-value pair into the message.
   */
  public void put( Object key, Object value )
  {
    Object realKey = key;
    Object realValue = value;
    if( key instanceof IMsgStringValue )
    {
      realKey = key.toString();
    }
    if( value instanceof IMsgStringValue )
    {
      realValue = value.toString();
    }
    msg.put( realKey, realValue );
  }

  /**
   *  Get an object from the message.
   */
  public Object get( Object key )
  {
    Object realKey = key;
    if( key instanceof IMsgStringValue )
    {
      realKey = key.toString();
    }
    return msg.get( realKey );
  }

  /**
   *  Remove an object from the message.
   */
  public Object remove( Object key )
  {
    Object realKey = key;
    if( key instanceof IMsgStringValue )
    {
      realKey = key.toString();
    }
    return msg.remove( realKey );
  }

  /**
   *  Get the constraints.
   */
  public Constraints getConstraints()
  {
    Constraints c = (Constraints)get( MsgKey.CONSTRAINTS );
    return c;
  }

  /**
   *  Get the decorators.
   */
  public DataSetDecorators getDecorators()
  {
    DataSetDecorators d = null;
    Object o = get( MsgKey.DECORATORS );
    if( o instanceof DataSetDecorators )
    {
      d = (DataSetDecorators)o;
    }
    return d;
  }

  /**
   *  Get the fields.
   */
  public Fields getFields()
  {
    Fields f = (Fields)msg.get( MsgKey.FIELDS );
    return f;
  }

  /**
   *  Get a string representation of this message.
   */
  public String toString()
  {
    StringBuffer sbuffer = new StringBuffer();
    Msg msg = getMsg();

    Constraints c = (Constraints)get( MsgKey.CONSTRAINTS );
    DataSetDecorators d = (DataSetDecorators)get( MsgKey.DECORATORS );
    Fields f = (Fields)get( MsgKey.FIELDS );
    Object u = get( MsgKey.USER_DATA );
    sbuffer.append( msg + "\n" );
    if( c != null )
    {
      sbuffer.append( "\t" + c + "\n" );
    }
    if( d != null )
    {
      sbuffer.append( "\t" + d + "\n" );
    }
    if( f != null )
    {
      sbuffer.append( "\t" + f + "\n" );
    }
    if( u != null )
    {
      if( u instanceof Object [] )
      {
        Object [] oa = (Object [])u;
        sbuffer.append( "\tUserData: " );
        for( int i = 0; i < oa.length; i++ )
        {
          sbuffer.append( "[" + oa[ i ] + "] " );
        }
        sbuffer.append( "\n" );
      }
      else
      {
        sbuffer.append( "\tUserData: " + u + "\n" );
      }
    }
    return sbuffer.toString();
  }
}


