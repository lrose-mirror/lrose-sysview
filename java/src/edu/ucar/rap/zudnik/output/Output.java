// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.output;

import java.util.Vector;
import java.util.StringTokenizer;
import java.lang.reflect.*;
import edu.ucar.rap.zudnik.db.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Thu May 31 14:19:22 MDT 2001
 * @version $Id: Output.java,v 1.22 2012/09/25 16:51:57 gaydos Exp $
 */
public class Output
{
  protected Vector methodCalls;


  /**
   * Add the name of a method to optionally call
   *
   * @param methodName New method name
   */
  public void addMethodCall( String methodName )
  {
    if( methodCalls == null ) methodCalls = new Vector();

    methodCalls.addElement( methodName );
  }


  /**
   * Create the output for this module
   *
   * @param monitors A list of monitors that have been checked
   */
  public void createOutput( Vector monitors )
  {
    String methodName = null;

    /* call all of the optional methods */
    for( int i = 0; i < methodCalls.size(); i++ )
    {
      try
      {
        methodName = (String) methodCalls.elementAt(i);

        Method method = getClass().getDeclaredMethod( methodName, new Class[] { Vector.class } );
        method.invoke( this, new Object[] { monitors } );
      }
      catch( Throwable t )
      {
        Log.warning( "Could not execute method in edu.ucar.rap.zudnik.output.Output: " + methodName, t );
      }
    }
  }


  /**
   * Save the history in the database
   *
   * @param monitors A list of monitors that have been checked
   */
  protected void writeToDatabase( Vector monitors )
  {
    try
    {
      MonitorDatabase dbc = MonitorDatabase.makeMonitorDatabase();

      for( int i = 0; i < monitors.size(); i++ )
      {
        Monitor m = (Monitor) monitors.elementAt(i);

        /* if this monitor is null, ignore it */
        if( m == null ) continue;

        try
        {
          dbc.saveHistory( m, null );
        }
        catch( Throwable t )
        {
          Log.error( "Exception was thrown while trying to save monitor history in database", t );
        }
      }
    }
    catch(Throwable t)
    {
      Log.error( "Exception was thrown while trying to save monitor history in database", t );
    }
  }


  /**
   * Send any e-mail messages that need to be sent
   *
   * @param monitors A list of monitors that have been checked
   */
  protected void sendMessages( Vector monitors )
  {
    MonitorDatabase dbc    = null;
    Vector          config = null;

    /* try to make a database connection */
    try
    {
      dbc    = MonitorDatabase.makeMonitorDatabase();
      config = dbc.getUserConfig();
    }
    catch( Throwable t )
    {
      Log.error("Exception was thrown while trying to get user configurations; no messages were sent", t);
      return;
    }

    try
    {
      /* find monitors and user configurations that match domain, application, and topic */
      for( int i = 0; i < monitors.size(); i++ )
      {
        Monitor m = (Monitor) monitors.elementAt(i);

        /* if this monitor is null, ignore it */
        if( m == null ) continue;

        /* search through the user configurations for a match */
        for( int j = 0; j < config.size(); j++ )
        {
          UserConfig uc = (UserConfig) config.elementAt(j);

          /* if the domain, application, and topic do not match this monitor skip it */
          if( ! uc.matches( m ) )
            continue;

          /* find the state of this monitor */
          uc.addMonitor( m );
        }
      }

      /* send the messages */
      for( int i = 0; i < config.size( ); i++ )
      {
        UserConfig uc = (UserConfig) config.elementAt( i );

        /* if this monitor is null, ignore it */
        if( uc == null ) continue;

        uc.sendMessage();
        dbc.updateLastState( uc );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not match monitors with users or send e-mail", t );
    }
  }


  /**
   * Used for debugging - print the monitors and their information
   *
   * @param monitors List of checked monitors
   */
  public void printMonitorInfo( Vector monitors )
  {
    for( int i = 0; i < monitors.size(); i++ )
    {
      Monitor m = (Monitor) monitors.elementAt( i );
      Log.verbose( m + " value: " + m.valueToString() );
    }
  }
}


