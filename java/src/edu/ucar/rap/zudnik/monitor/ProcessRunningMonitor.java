// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:44 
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
 * @version $Id: ProcessRunningMonitor.java,v 1.9 2012/09/25 16:51:57 gaydos Exp $
 */

public abstract class ProcessRunningMonitor extends Monitor
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Boolean";


  /**
   * Default constructor
   */
  public ProcessRunningMonitor()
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
      boolean processRunning = checkProcessRunning();
      setValue( new Boolean( processRunning ) );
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
    else if( ((Boolean) getValue()).booleanValue() )
    {
      return GREEN;
    }
    else if( ! ((Boolean) getValue()).booleanValue() )
    {
      return RED;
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
    if( getValue() == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else if( ((Boolean) getValue()).booleanValue() )
    {
      return "Process is running";
    }
    else if( ! ((Boolean) getValue()).booleanValue() )
    {
      return "Process is NOT running";
    }
    else
    {
      return STATE_TEXT[NO_REPORT];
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
    else if( ((Boolean) getExpectedValue()).booleanValue() )
    {
      return "Process is running";
    }
    else if( ! ((Boolean) getExpectedValue()).booleanValue() )
    {
      return "Process is NOT running";
    }
    else
    {
      return STATE_TEXT[NO_REPORT];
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
      return "The process, " + getTarget() + ", is not running on " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      Log.warning( "ProcessRunningMonitor.getMessage( UserConfig ): Process running is yellow state.  What does that mean???", null );
      return "The process, " + getTarget() + ", is sort of running on " + getHost() + ".";
    }
    else if( state == GREEN )
    {
      return "The process, " + getTarget() + ", is running on " + getHost() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check for the process, " + getTarget() + ", on " + getHost() + ".";
    }
    else
    {
      Log.warning( "ProcessRunningMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check for the process, " + getTarget() + ", on " + getHost() + ".";
    }
  }

  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means the process is not running.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    return "This will never report a yellow value.";
  }


  /**
   * Query the process table to see if the target process is running
   *
   * @return True if the process name is running, otherwise false
   */
  protected abstract boolean checkProcessRunning();
}


