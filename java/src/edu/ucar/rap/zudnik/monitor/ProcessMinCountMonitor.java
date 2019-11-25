// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:25 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: ProcessMinCountMonitor.java,v 1.6 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class ProcessMinCountMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Integer";


  /**
   * Default constructor
   */
  public ProcessMinCountMonitor()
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
   * Check to see if the <CODE>target</CODE> process is running
   */
  public void check()
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* check if the process is running (true/false) */
      setValue( checkProcessCount() );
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
      int expectedValue = ((Integer) getExpectedValue()).intValue();
      int yellow        = (int) ((userConfig.getThresholdYellow() / 100F) * (float) expectedValue);
      int red           = (int) ((userConfig.getThresholdRed() / 100F) * (float) expectedValue);
      int value         = ((Integer) getValue()).intValue();

      if( value <= red )
      {
        return RED;
      }
      else if( value <= yellow )
      {
        return YELLOW;
      }
      else if( value > yellow )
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
    else
    {
      return ((Integer) getValue()).intValue() + " processes";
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
      return ((Integer) getExpectedValue()).intValue() + " processes";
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
      return "There are not enough " + getTarget() + " processes running.";
    }
    else if( state == YELLOW )
    {
      return "There are not enough " + getTarget() + " processes running.";
    }
    else if( state == GREEN )
    {
      return "There are the right number of " + getTarget() + " processes running.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the number of " + getTarget() + " processes running.";
    }
    else
    {
      Log.warning( "ProcessMinCountMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check the number of " + getTarget() + " processes running.";
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float expected  = ( (Integer) getExpectedValue() ).floatValue();
    float redThresh = uc.getThresholdRed();
    float redValue  = expected * ( redThresh / 100F );

    return "Red is less than " + redValue + " processes running.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected = ( (Integer) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow is less than " + yellowValue + " processes running.";
  }


  /**
   * Query the process table to see if the target process is running
   *
   * @return True if the process name is running, otherwise false
   */
  protected abstract Integer checkProcessCount();
}


