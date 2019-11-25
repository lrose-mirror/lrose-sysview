// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.*;
import edu.ucar.rap.zudnik.db.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.*;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: ApplicationErrorMonitor.java,v 1.9 2012/09/25 16:51:57 gaydos Exp $
 */

public class ApplicationErrorMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.String";


  /**
   * The severity of the application log messages
   */
  private int severity;


  /**
   * This is the list of all log errors since the last time it was checked
   */
  private static Vector appErrorList;


  /**
   *
   */
  public ApplicationErrorMonitor()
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
   * Find all the application errors that have occured since the last time they where checked
   */
  public void check()
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      setValue( "100" );

      /* if the appErrorList is null, we still need to query the database */
      if( appErrorList == null )
      {
        MonitorDatabase monitordb = MonitorDatabase.makeMonitorDatabase();

        appErrorList = monitordb.getAppErrors();
      }

      /* search for errors that belong to this application */
      for( int i = 0; i < appErrorList.size(); i++ )
      {
        AppError ae = (AppError) appErrorList.elementAt(i);

        /* set the timestamp */
        setTimestamp( new java.sql.Timestamp( new java.util.Date().getTime() ) );

        /* The AppError's application property is the Monitor's topic property */
        if( ! ae.getApplication().equals( getTopic() ) )
        {
          continue;
        }

        /* store the worst severity of any application log message */
        severity = (ae.getSeverity() < severity) ? ae.getSeverity() : severity;

        /* pull the information out of the AppError */
        String          application   = ae.getApplication();
        CalendarWrapper datetime      = ae.getDatetime();
        String          hostname      = ae.getHostname();
        String          primaryInfo   = ae.getPrimaryInfo();
        String          clientInfo    = ae.getClientInfo();
        String          exceptionInfo = ae.getExceptionInfo();

        /* make sure value is not null */
        if( value == null ) value = new String();

        /* append information to the value */
        String v = (String) value;
        v +=
            "Application   : " + application + "\n" +
            "Date/time     : " + datetime.toString() + "\n" +
            "Hostname      : " + hostname + "\n" +
            "Severity      : " + severity + "\n" +
            "Primary Info  : " + primaryInfo + "\n" +
            "Client Info   : " + clientInfo + "\n" +
            "Exception Info: " + exceptionInfo + "\n- - - - - - - - - - - - - - - - - - - - - - - - - - - \n\n";
        value = v;
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
    }
  }


  /**
   * Get the message based on the user configuration
   *
   * @param userConfig The user configuration for this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    /* build a message depending on state */
    if( getState( userConfig ) == RED )
    {
      return "Please check the application errors\n" + valueToString();
    }
    else if( getState( userConfig ) == YELLOW )
    {
      return "Please check the application warnings\n" + valueToString();
    }
    else if( getState( userConfig ) == GREEN )
    {
      return "The application is running normally\n" + valueToString();
    }
    else if( getState( userConfig ) == NO_REPORT )
    {
      return "Unable to retrieve information about this application";
    }
    else
    {
      Log.warning( "getState( UserConfig ) did not return a valid state: " + getState( userConfig ), null );
      return "Unable to retrieve information about this application";
    }
  }


  /**
   * Print out a human readable string for the value of this monitor
   *
   * @return A human readable string for the value of this monitor
   */
  public String valueToString( )
  {
    /* For this class, value is already a string */
    return (String) value;
  }


  /**
   * Print out a human readable string for the value of this monitor
   *
   * @return A human readable string for the value of this monitor
   */
  public String expectedValueToString( )
  {
    /* For this class, value is already a string */
    return (String) expectedValue;
  }


  /**
   * Get the state of this monitor based on the user configuration information
   */
  public int getState( UserConfig userConfig )
  {
    float yellowThreshold = userConfig.getThresholdYellow();
    float redThreshold    = userConfig.getThresholdRed();

    if( getValue() == null )
    {
      return NO_REPORT;
    }
    else if( ((String) getValue()).equals( STATE_TEXT[NO_REPORT] ) )
    {
      return NO_REPORT;
    }
    else if( severity <= redThreshold )
    {
      return RED;
    }
    else if( severity <= yellowThreshold )
    {
      return YELLOW;
    }
    else if( severity > yellowThreshold )
    {
      return GREEN;
    }
    else
    {
      Log.warning( "Could not find suitable state in ApplicationErrorMonitor.getState( UserConfig )", null );
      return NO_REPORT;
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float redThresh = uc.getThresholdRed();

    return "Red means the severity is less than " + redThresh + ".";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float yellowThresh = uc.getThresholdYellow();

    return "Yellow means the severity is less than " + yellowThresh + ".";
  }


  /**
   * Send out a monitor of this type
   */
  public static void main( String[] args )
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [target]" );
      System.exit(0);
    }

    Monitor m = new ApplicationErrorMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();

    System.out.println( "Value: " + m.valueToString() );
    System.exit(0);
  }
}


