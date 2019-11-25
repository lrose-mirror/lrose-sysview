// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Tue Mar 13 11:50:28 MST 2001
 * @version $Id: MaxTimeProcessMonitor.java,v 1.11 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class MaxTimeProcessMonitor extends edu.ucar.rap.zudnik.monitor.Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * The number of seconds that the process has been running
   */
  protected Long time;


  /**
   * Default constructor
   */
  public MaxTimeProcessMonitor()
  { }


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
   * Set the process time
   *
   * @param time The process running time
   */
  protected void setTime( Long time )
  {
    this.time = time;
  }


  /**
   * Check the process and set the message describing its state
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* set the time */
      setValue( checkProcess( getTarget() ) );
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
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
    if( getValue() == null )
    {
      return NO_REPORT;
    }
    else
    {
      long expectedValue = ((Long) getExpectedValue()).longValue();
      long yellow        = (long) ((userConfig.getThresholdYellow() / 100F) * (float) expectedValue);
      long red           = (long) ((userConfig.getThresholdRed() / 100F) * (float) expectedValue);
      long value         = ((Long) getValue()).longValue();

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

    int elapsedSeconds = ((Long) getValue()).intValue();
    int minutes        = elapsedSeconds / 60;
    int seconds        = elapsedSeconds % 60;

    return minutes + " minutes and " + seconds + " seconds";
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

    int elapsedSeconds = ((Long) getExpectedValue()).intValue();
    int minutes        = elapsedSeconds / 60;
    int seconds        = elapsedSeconds % 60;

    return minutes + " minutes and " + seconds + " seconds";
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
      return getTarget() + " has been running much too long on " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      return getTarget() + " is running over its time limit on " + getHost() + ".";
    }
    else if( state == GREEN )
    {
      return getTarget() + " is OK on " + getHost();
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the status of the " + getTarget() + " process on " + getHost() + ".";
    }
    else
    {
      Log.warning( "MaxTimeProcessMonitor.getMessage(): Could not match state: " + state, null );
      return "Unable to check the status of the " + getTarget() + " process on " + getHost() + ".";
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

    return "Red means the process has been running more than " + redValue + " seconds.";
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

    return "Yellow means the process has been running more than " + yellowValue + " seconds.";
  }


  /**
   * Check the process
   *
   * @param process The name of the process to check
   * @return The number of seconds the process has been running
   */
  protected abstract Long checkProcess( String process );
}


