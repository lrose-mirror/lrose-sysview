// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:21 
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
 * @version $Id: MemoryMonitor.java,v 1.8 2012/09/25 16:51:57 gaydos Exp $
 */

public abstract class MemoryMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Float";


  /**
   * Default constructor
   */
  public MemoryMonitor( )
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
   *
   */
  public void check()
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* set the memory usage */
      setValue( checkMemory() );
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
      float expectedValue = ((Float) getExpectedValue()).floatValue();
      float yellow        = ((userConfig.getThresholdYellow() / 100F) * (float) expectedValue);
      float red           = ((userConfig.getThresholdRed() / 100F) * (float) expectedValue);
      float value         = ((Float) getValue()).floatValue();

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
      return ((Float) getValue()) + " %";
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
      return ((Float) getExpectedValue()) + " %";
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
      return "Memory is very low on " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      return "Memory is running low on " + getHost() + ".";
    }
    else if( state == GREEN )
    {
      return "Memory is plentiful on " + getHost() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check memory on " + getHost() + ".";
    }
    else
    {
      Log.warning( "MemoryMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check memory on " + getHost() + ".";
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

    return "Red is less than " + redValue + "% free memory.";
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

    return "Yellow is less than " + yellowValue + "% free memory.";
  }


  /**
   * Check the amount of memory used
   *
   * @return The percentage of memory used
   */
  public abstract Float checkMemory();
}


