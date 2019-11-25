// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 5 15:13:15 MST 2001
 * @version $Id: NfsMonitor.java,v 1.9 2012/09/25 16:51:57 gaydos Exp $
 */
public abstract class NfsMonitor extends edu.ucar.rap.zudnik.monitor.Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Boolean";


  /**
   * Default constructor
   */
  public NfsMonitor()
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
   * Check the nfs mount
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* check that the nfs mount is up */
      boolean nfsMount = checkNfsMount();

      /* set the value of the boolean variable */
      setValue( new Boolean(nfsMount) );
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

    boolean value = ( (Boolean) getValue() ).booleanValue();

    if( value == true )
    {
      return GREEN;
    }
    else if( value == false )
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
      return "Disk is mounted";
    }
    else if( ! ((Boolean) getValue()).booleanValue() )
    {
      return "Disk is NOT mounted";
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
      return "Disk is mounted";
    }
    else if( ! ((Boolean) getExpectedValue()).booleanValue() )
    {
      return "Disk is NOT mounted";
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
      return "Disk is not mounted " + getTarget() + ".";
    }
    else if( state == YELLOW )
    {
      Log.warning( "NfsMonitor.getMessage( UserConfig ): NFS has a yellow state.  What does that mean???", null );
      return "Disk is sort of mounted " + getTarget() + ".";
    }
    else if( state == GREEN )
    {
      return "Disk is mounted " + getTarget() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check NFS mount: " + getTarget() + ".";
    }
    else
    {
      Log.warning( "NgsMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check NFS mount: " + getTarget() + ".";
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means the disk is not cross mounted.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    return "This will not report a yellow value.";
  }


  /**
   * Check disk mounts
   *
   * @return The fullness (%) of the partition
   */
  protected abstract boolean checkNfsMount();
}


