// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.sql.*;
import edu.ucar.rap.zudnik.db.*;

import java.util.*;

import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 * Check the latest date in a table
 *
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: WxdbTableDateMonitor.java,v 1.13 2012/09/25 16:51:57 gaydos Exp $
 */
public class WxdbTableDateMonitor extends DatabaseTableDateMonitor
{
  public WxdbTableDateMonitor()
  {
  }

  /**
   * Query the database for the last time an observations was inserted, and store the results using the setValue() method
   */
  public void check( )
  {
    SQLConnection     connection     = null;
    PreparedStatement statement      = null;
    ResultSet         results        = null;
    try
    {
      CalendarWrapper   maxdt          = null;
      CalendarWrapper   now            = new CalendarWrapper();
      StringTokenizer   targetTokens   = new StringTokenizer( getTarget() );
      String            tableName      = targetTokens.nextToken();
      String            siteDatatypeId = targetTokens.nextToken();

      /* set the time this is being checked */
      setTimeNow();

      /* make a connection to the database */
      connection = new SQLConnection("jdbc:mysql://" + getHost() + "/", EnvironmentVariables.get("WXDB_DB_USER"), EnvironmentVariables.get("WXDB_DB_PASSWORD") );

      /* connect to the server */
      connection.connect();

      /* check to see if we were able to connect */
      if( connection.getNoConnect() )
      {
        Log.warning( "Error connecting to MySQL server on " + getHost() + ":3306", null );
        return;
      }

      /* query the database table (target) for the most recent timestamp */
      statement = connection.getPreparedStatement("SELECT max(dt) FROM " + tableName + " WHERE site_datatype_id=?" );
      statement.setInt( 1, Integer.parseInt( siteDatatypeId ) );
      results   = statement.executeQuery();

      /* get the results from the query */
      if( results.next() )
      {
        String dtString = results.getString( 1 );

        if( dtString != null )
        {
          maxdt = CalendarWrapper.valueOf( dtString );
        }
      }

      /* set the value describing the last time the database was updated */
      if( maxdt != null )
      {
        setValue( new Long( now.getTime() - maxdt.getTime() ) );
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
   * Test the monitor
   */
  public static void main( String[] args )
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.monitor.WxdbTableDateMonitor [firewall] [gateway] [host] [table_name site_datatype_id]" );
      System.exit(0);
    }

    Monitor m = new WxdbTableDateMonitor();
    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );

    //m.sendOut();
    m.check();

    System.out.println( "Monitor message: " + m.getMessage( null ) );
    System.out.println( "Monitor value  : " + m.valueToString() );
  }
}


