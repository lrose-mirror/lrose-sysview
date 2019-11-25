// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 12 17:11:23 MST 2001
 * @version $Id: SystemLoadMonitor.java,v 1.9 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class SystemLoadMonitor extends edu.ucar.rap.zudnik.monitor.Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Float";


  /**
   * Constructor takes no args
   */
  public SystemLoadMonitor( )
  {
    setTarget("");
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
   * Check the system loads
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* check the system load */
      checkLoad();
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
      float yellow        = (userConfig.getThresholdYellow() / 100F) * (float) expectedValue;
      float red           = (userConfig.getThresholdRed() / 100F) * (float) expectedValue;
      float value         = ((Float) getValue()).floatValue();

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
    else
    {
      Float load5 = (Float) getValue();

      return load5.toString();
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
      Float load5 = (Float) getExpectedValue();

      return load5.toString();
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
      return "The system load is very high on " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      return "The system load is higher than normal on " + getHost() + ".";
    }
    else if( state == GREEN )
    {
      return "The system load is normal on " + getHost() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the system load on " + getHost() + ".";
    }
    else
    {
      Log.warning( "SystemLoadMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check the system load on " + getHost() + ".";
    }
  }


  /**
   * Find the largest value in the array
   *
   * @return The largest element in the array
   */
  private float findMax( float[] a )
  {
    float max = 0;

    for( int i = 0; i < a.length; i++ )
    {
      if( a[i] > max )
      {
        max = a[i];
      }
    }

    return max;
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    float expected  = ( (Float) getExpectedValue() ).floatValue();
    float redThresh = uc.getThresholdRed();
    float redValue  = expected * ( redThresh / 100F );

    return "Red is a system load higher than " + redValue + ".";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    float expected = ( (Float) getExpectedValue() ).floatValue();
    float yellowThresh = uc.getThresholdYellow();
    float yellowValue  = expected * ( yellowThresh / 100F );

    return "Yellow is a system load higher than " + yellowValue + ".";
  }


  /**
   * Check the system load and set it using setLoad method
   */
  public abstract void checkLoad( );
}


