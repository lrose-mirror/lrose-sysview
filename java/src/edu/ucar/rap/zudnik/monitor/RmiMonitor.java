// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.msg.IMonitorableRMIService;

import java.rmi.*;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: RmiMonitor.java,v 1.13 2012/09/25 16:51:57 gaydos Exp $
 */
public class RmiMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "edu.ucar.rap.util.time.CalendarWrapper";


  /**
   * Use this value when the service is not running (do not use null, since null is equivalent to NO_REPORT)
   */
  private static final CalendarWrapper SERVICE_NOT_RUNNING_VALUE = new CalendarWrapper( 0 );


  /**
   * Default constructor
   */
  public RmiMonitor()
  {
  }


  /**
   * Get the state of this monitor depending on the UserConfig
   *
   * @param The user configuration information
   * @return The state of this monitor/userConfig pair
   */
  public int getState( UserConfig userConfig )
  {
    CalendarWrapper value = (CalendarWrapper) getValue();

    if( value == null )
    {
      return NO_REPORT;
    }
    else if( value.getTime() == SERVICE_NOT_RUNNING_VALUE.getTime() )
    {
      return RED;
    }
    else if( value.getTime() > 0 )
    {
      return GREEN;
    }
    else
    {
      return NO_REPORT;
    }
  }


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String valueToString( )
  {
    if( value == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else if( ( (CalendarWrapper) getValue() ).getTime() == 0 )
    {
      return "The RMI service is not running";
    }
    else
    {
      return "The RMI service has been running since " + value.toString();
    }
  }


  /**
   * Check the RMI service
   */
  public void check( )
  {
      /* set the time this is being checked */
      setTimeNow();

    /* get the initialization date of the RMI service */
    try
    {
      String rmiConnectString = getTarget( );
      IMonitorableRMIService monitorableService = (IMonitorableRMIService) Naming.lookup( rmiConnectString );
      CalendarWrapper initDate = monitorableService.getServiceInitDate();
      setValue( initDate );
    }
    catch( ConnectException ce )
    {
      setValue( SERVICE_NOT_RUNNING_VALUE );
    }
    catch( NotBoundException nbe )
    {
      setValue( SERVICE_NOT_RUNNING_VALUE );
    }
    catch( Throwable t )
    {
      Log.error( "Could not check Monitorable RMI Service", t );
      setValue( null );
    }
  }


  /**
   * Get the expected value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String expectedValueToString( )
  {
    return expectedValue.toString();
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
   * Get the message of this monitor (message describes the state)
   *
   * @return The message of this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "The RMI message handling service is down on " + getTarget() + ".";
    }
    else if( state == YELLOW )
    {
      return "The RMI message handling service is sort of down on " + getTarget() + ".  What does that mean?!";
    }
    else if( state == GREEN )
    {
      return "The RMI message handling service is running on " + getTarget() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the RMI message handling service on " + getTarget() + ".";
    }
    else
    {
      Log.warning( "RmiMonitor.getMessage(): Invalid state returned from getState(): " + state, null );
      return "Unable to check the RMI message handling service on " + getTarget() + ".";
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means the RMI service is not running.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    return "This will not report a yellow state.";
  }


  /**
   * Test this monitor
   *
   * @param args See usage statement
   */
  public static void main( String[] args )
  {
    Monitor m = new RmiMonitor();

    if( args.length != 4 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.monitor.RmiMonitor [firewall] [gateway] [host] [target]" );
      System.exit( 0 );
    }

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();
    System.out.println( "value: " + m.valueToString() );
  }
}


