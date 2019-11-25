// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.zudnik.db.*;
import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.*;

/**
 *
 * This monitor will check for the most recent file in a given
 * directory.  The target value should be the directory to search in,
 * and the value will be the date/time on the latest file in that directory.
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: LatestFileMonitor.java,v 1.6 2012/09/25 16:51:57 gaydos Exp $
 */
public class LatestFileMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * The name of the latest file
   */
  protected String latestName;


  /**
   * Default constructor
   */
  public LatestFileMonitor()
  {
  }


  /**
   *
   */
  public String getValueType()
  {
    return VALUE_CLASS_NAME;
  }


  /**
   *
   */
  public void check()
  {
    try
    {
      File     directory  = new File( getTarget() );
      String[] fileNames  = directory.list();
      long     latestTime = 0;

      /* set the time this is being checked */
      setTimeNow();

      for( int i = 0; i < fileNames.length; i++ )
      {
        File file = new File( getTarget() + "/" + fileNames[i] );

        if( file.isDirectory() )
        {
          continue;
        }

        long time = file.lastModified();
        if( time > latestTime )
        {
          latestTime = time;
          latestName = getTarget() + "/" + fileNames[i];
        }
      }

      if( latestTime == 0 )
      {
        setValue( new Long( -1 ) );
      }
      else
      {
        long lastUpdated = ( new Date().getTime() - latestTime ) / 1000;
        setValue( new Long( lastUpdated ) );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
    }
  }


  /**
   *
   */
  public String valueToString()
  {
    Long value   = (Long) getValue();

    if( value == null )
    {
      return "Data unavailable";
    }

    int  minutes = (int) ( value.longValue() / 60 );
    int  seconds = (int) ( value.longValue() % 60 );

    return ( minutes + " minutes and " + seconds + " seconds" );
  }


  /**
   *
   */
  public String expectedValueToString()
  {
    long expected = ( (Long) getExpectedValue() ).longValue();
    int  minutes  = (int) ( expected / 60 );
    int  seconds  = (int) ( expected % 60 );

    return ( minutes + " minutes and " + seconds + " seconds" );
  }


  /**
   * Get the state of the monitor
   *
   * @param userConfig The user configuration
   */
  public int getState( UserConfig userConfig )
  {
    if( userConfig == null )
    {
      return NO_REPORT;
    }

    if( getValue() == null )
    {
      return NO_REPORT;
    }

    if( ( (Long) getValue() ).longValue() == -1 )
    {
      return NO_REPORT;
    }

    long expectedValue = ( (Long) getExpectedValue() ).longValue();
    long yellow        = (long) ( ( userConfig.getThresholdYellow() / 100F) * (float) expectedValue );
    long red           = (long) ( ( userConfig.getThresholdRed() / 100F) * (float) expectedValue );
    long value         = ( (Long) getValue() ).longValue();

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


  /**
   *
   */
  public String getMessage( UserConfig userConfig )
  {
    int  state = getState( userConfig );
    Long value = (Long) getValue();

    switch( state )
    {
      case RED:
        return "The latest file, " + latestName + ", has not updated recently.";

      case YELLOW:
        return "The latest file, " + latestName + ", should have updated by now.";

      case GREEN:
        return "The latest file, " + latestName + ", has updated recently.";

      case NO_REPORT:
        if( value != null && value.longValue() == -1 )
        {
          return "No file were found in " + getTarget() + ".";
        }
        else
        {
          return "Unable to check the latest file in " + getTarget() + ".";
        }

      default:
        Log.warning( "Invalid state returned from LatestFileMonitor.getState(): " + state, null );
        return "Unable to check the latest file in " + getTarget() + ".";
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

    return "Red means all files are older than " + redValue + " seconds ago.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected     = ( (Long) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow means all files are older than " + yellowValue + " seconds ago.";
  }


  /**
   *
   */
  public static void main( String[] args )
  {
    if( args.length != 5 )
    {
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [directory] [expected_value]" );
      System.exit(0);
    }

    UserConfig uc = new UserConfig();
    uc.setThresholdRed( 150 );
    uc.setThresholdYellow( 100 );

    Monitor m = new LatestFileMonitor();
    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.setExpectedValueString( args[4] );
    m.sendOut();

    System.out.println( "Directory    : " + m.getTarget() );
    System.out.println( "State        : " + STATE_TEXT[ m.getState( uc ) ] );
    System.out.println( "Value        : " + m.getValue() );
    System.out.println( "Red reason   : " + m.getRedStateReason( uc ) );
    System.out.println( "Yellow reason: " + m.getYellowStateReason( uc ) );
    System.out.println( "Message      : " + m.getMessage( uc ) );
  }
}


