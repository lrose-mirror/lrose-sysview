// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.sql.*;
import edu.ucar.rap.zudnik.db.*;
import java.io.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Locale;
import edu.ucar.rap.util.time.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Fri Apr 13 15:41:53 MDT 2001
 * @version $Id: DatabaseTableDateMonitor.java,v 1.15 2012/09/25 16:51:57 gaydos Exp $
 */
public class DatabaseTableDateMonitor extends Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * Default constructor
   */
  public DatabaseTableDateMonitor()
  {
  }


  /**
   * Return the class name of the value stored in this type of monitor
   *
   * @return The class name of the value stored in this type of monitor
   */
  public String getValueType( )
  {
    return VALUE_CLASS_NAME;
  }


  /**
   * Query the database for the last time an observations was inserted, and store the results using the setValue() method
   */
  public void check( )
  {
    SQLConnection     connection = null;
    PreparedStatement statement  = null;
    ResultSet         results    = null;

    try
    {
      CalendarWrapper   maxdt = null;
      CalendarWrapper   now   = new CalendarWrapper( );

      /* set the time this is being checked */
      setTimeNow();

      /* make a connection to the database */
      connection = new SQLConnection("jdbc:mysql://" + getHost() + "/", "remote", "remote");

      /* connect to the server */
      connection.connect();

      /* check to see if we were able to connect */
      if( connection.getNoConnect() )
      {
        Log.warning( "Error connecting to MySQL server on " + getHost() + ":3306", null );
        return;
      }

      /* query the database table (target) for the most recent timestamp */
      statement = connection.getPreparedStatement("SELECT max(dt) FROM " + getTarget());
      results   = statement.executeQuery();

      /* get the results from the query */
      if( results.next() )
      {
        String maxdtString = results.getString( 1 );
        if( maxdtString != null )
        {
          maxdt = CalendarWrapper.valueOf( maxdtString );
        }
      }

      /* set the value describing the last time the database was updated */
      if( maxdt != null )
      {
        setValue( new Long((now.getTime() - maxdt.getTime())) );
      }
      else
      {
        setValue( new Long( Long.MAX_VALUE ) );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
      setValue( new Long( Long.MAX_VALUE ) );
    }
    finally
    {
      try
      {
        results.close();
        connection.disconnect();
      }
      catch( Throwable t )
      {
        Log.error( "Could not close connection", t );
      }
    }
  }


  /**
   * Get the state of this monitor depending on the UserConfig
   *
   * @param The user configuration information
   * @return The state of this monitor/userConfig pair
   */
  public int getState( UserConfig userConfig )
  {
    if( userConfig == null )
    {
      return GREEN;
    }

    if( getValue() == null )
    {
      return NO_REPORT;
    }
    else
    {
      long  expectedValue = ((Long) getExpectedValue()).longValue();
      long  yellow        = (long) ((userConfig.getThresholdYellow() / 100F) * (float) expectedValue);
      long  red           = (long) ((userConfig.getThresholdRed() / 100F) * (float) expectedValue);
      long  value         = ((Long) getValue()).longValue();

      if( value >= red )
      {
        return RED;
      }
      else if( value >= yellow )
      {
        return YELLOW;
      }
      else if( value < yellow )
      {
        return GREEN;
      }
      else
      {
        return NO_REPORT;
      }
    }
  }


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String valueToString( )
  {
    if( getValue() == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else if( ( (Long) getValue() ).longValue() == Long.MAX_VALUE )
    {
      return "No information exists in the table";
    }
    else
    {
      Long elapsedSeconds = (Long) getValue();
      long es             = elapsedSeconds.longValue();
      int  minutes        = (int) (es / 60);
      int  seconds        = (int) (es % 60);

      return minutes + " minutes and " + seconds + " seconds.";
    }
  }


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String expectedValueToString( )
  {
    if( getExpectedValue() == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else
    {
      Long elapsedSeconds = (Long) getExpectedValue();
      long es             = elapsedSeconds.longValue();
      int  minutes        = (int) (es / 60);
      int  seconds        = (int) (es % 60);

      return minutes + " minutes and " + seconds + " seconds.";
    }
  }


  /**
   * Get the message of this monitor (message describes the state)
   *
   * @return The message of this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "Database table, " + getTarget() + " does not have recent information.";
    }
    else if( state == YELLOW )
    {
      return "Database table, " + getTarget() + " should have updated by now.";
    }
    else if( state == GREEN )
    {
      return "Database table, " + getTarget() + " has recent information.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to get latest date/time from table: " + getTarget();
    }
    else
    {
      Log.warning( "DatabaseTableDateMonitor.getMessage( UserConfig ) Could not match state: " + state, null );
      return "Unable to get latest date/time from table: " + getTarget();
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float expected  = ( (Long) getExpectedValue() ).floatValue();
    float redThresh = uc.getThresholdRed();
    float redValue  = expected * ( redThresh / 100F );

    return "Red is more than " + redValue + " seconds ago.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected = ( (Long) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow is more than " + yellowValue + " seconds ago.";
  }


  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [target]" );
      System.exit(0);
    }

    Monitor m = new DatabaseTableDateMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    //m.sendOut();
    m.check();

    System.out.println( "Value: " + m.valueToString() );
    System.exit(0);
  }
}


