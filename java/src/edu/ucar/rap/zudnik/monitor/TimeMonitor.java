// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.zudnik.db.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.log.*;

/**
 * This monitor will compare the difference between the clock on a remote
 * host and the client host.  The larger absolute time difference will be
 * considered abnormal.
 *
 * Company: NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: TimeMonitor.java,v 1.7 2012/09/25 16:51:57 gaydos Exp $
 */
public class TimeMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Integer";


  /**
   * The current time on the local host
  */
  protected CalendarWrapper currentTimeOnLocalHost;


  /**
   * Default constructor
   */
  public TimeMonitor()
  {
    currentTimeOnLocalHost = CalendarWrapper.now();
  }


  /**
   * Return the class name of the value stored in this type of monitor
   *
   * @return The class name of the value stored in this type of monitor
   */
  public String getValueType()
  {
    return VALUE_CLASS_NAME;
  }


  /**
   * Get the state of this monitor depending on the UserConfig
   *
   * @param The user configuration information
   * @return The state of this monitor/userConfig pair
   */
  public int getState( UserConfig userConfig )
  {
    if( getValue() == null )
    {
      return NO_REPORT;
    }

    long timeDifference  = ( (Integer) getValue() ).longValue();
    long redThreshold    = (long) userConfig.getThresholdRed();
    long yellowThreshold = (long) userConfig.getThresholdYellow();

    if( Math.abs( timeDifference ) >= redThreshold )
    {
      return RED;
    }
    else if( Math.abs( timeDifference ) >= yellowThreshold )
    {
      return YELLOW;
    }
    else
    {
      return GREEN;
    }
  }


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String valueToString()
  {
    return ( (Integer) value ).toString();
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig userConfig )
  {
    return "Yellow means the time difference is more than " + ( (int) userConfig.getThresholdYellow() ) + " seconds.";
  }


  /**
   * Get the expected value of this monitor in a human readable format
   *
   * @return A human readable expected value string
   */
  public String expectedValueToString()
  {
    return ( (Integer) expectedValue ).toString();
  }


  /**
   * Get the message of this monitor (message describes the state)
   *
   * @return The message of this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    return "The time difference is " + ( (Integer) value ).intValue() + " seconds.";
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig userConfig )
  {
    return "Red means the time difference is greater than " + ( (int) userConfig.getThresholdRed() ) + " seconds.";
  }


  /**
   * Check the time on a remote host
   */
  public void check()
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* find difference in time on server and client */
      CalendarWrapper currentTimeOnRemoteHost = CalendarWrapper.now();
      Integer timeDifferenceInSeconds = new Integer( (int) ( currentTimeOnRemoteHost.getTime() - currentTimeOnLocalHost.getTime() ) );
      setValue( timeDifferenceInSeconds );
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
    }
  }


  /**
   * Test this class
   *
   * @param args See usage statement
   */
  public static void main( String[] args )
  {
    if( args.length != 3 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.monitor.TimeMonitor [firewall] [gateway] [host]" );
      System.exit( 0 );
    }

    String firewall = args[0];
    String gateway  = args[1];
    String host     = args[2];

    TimeMonitor m = new TimeMonitor();
    m.setFirewall( firewall );
    m.setGateway( gateway );
    m.setHost( host );
    m.sendOut();

    System.out.println( "The time difference between the localhost and " + host + " is " + m.valueToString() + " seconds." );
  }
}


