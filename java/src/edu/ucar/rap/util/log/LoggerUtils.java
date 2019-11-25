// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.log;

import java.util.logging.*;

/**
 *
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author Rob Weingruber,Aaron Braeckel
 * @version 1.0
 */
public class LoggerUtils {

  public static void logStackTrace( Logger log, Throwable t )
  {
    StringBuffer result = getStackTraceText( t );

    while( t.getCause() != null )
    {
      t = t.getCause();
      result.append( "\nCaused by: " );
      result.append( getStackTraceText( t ) );
    }

    //stack traces should be seen by everyone
    log.warning( result.toString() );
  }

  public static StringBuffer getStackTraceText( Throwable t )
  {
    StringBuffer result = new StringBuffer();
    String msg = t.getMessage();

    result.append( t.getClass().getName() );

    if( msg != null )
      result.append( ": " );
      result.append( msg );
      //log.warning( "Message = " + t.getMessage() );

    result.append( "\n" );

    //log.warning( t.getClass().getName() );

    StackTraceElement[] stack = t.getStackTrace();
    for( int i = 0; i < stack.length; i++ )
    {
      StackTraceElement elem = stack[i];
      result.append( "\t" );
      result.append( "at " );
      result.append( elem.toString() );

      //don't put on the newline if this is the last stack trace element.  The
      //log.warning call will put this on for us, so if we leave it on it will
      //be extra
      if( i < ( stack.length - 1 ) )
      {
        result.append( "\n" );
      }
    }
    return result;
  }

  public static void main( String [] args )
  {
    Logger log = Logger.getLogger( LoggerUtils.class.getName() );
    Exception exc = new Exception();
    exc.printStackTrace();
    System.err.println();
    LoggerUtils.logStackTrace( log, exc );

    System.err.println("------------------------------------");

    Exception messageExc = new Exception( "TEST MESSAGE" );
    messageExc.printStackTrace();
    System.err.println();
    LoggerUtils.logStackTrace( log, messageExc );

    System.err.println("------------------------------------");

    Exception nestedExc = new Exception( new Exception( "NESTED EXCEPTION" ) );
    nestedExc.printStackTrace();
    System.err.println();
    LoggerUtils.logStackTrace( log, nestedExc );

    System.err.println("------------------------------------");

    Exception doublyNestedExc = new Exception( "TOP EXCEPTION", new Exception( "NESTED EXCEPTION", new Exception( "DOUBLY NESTED" ) ) );
    doublyNestedExc.printStackTrace();
    System.err.println();
    LoggerUtils.logStackTrace( log, doublyNestedExc );

    System.err.println("------------------------------------");
  }
}


