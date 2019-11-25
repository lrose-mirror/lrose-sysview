// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:26 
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
 * @version $Id: DiskMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public class DiskMonitor extends Monitor implements Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Integer";


  /**
   * Default constructor
   */
  public DiskMonitor()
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
   * Check the disk
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* set the disk usage */
      setValue( checkDisk( getTarget() ) );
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
      int expectedValue = ( (Integer) getExpectedValue() ).intValue();
      int yellow        = (int) ( (userConfig.getThresholdYellow() / 100F) * (float) expectedValue );
      int red           = (int) ( (userConfig.getThresholdRed() / 100F) * (float) expectedValue );
      int value         = ( (Integer) getValue() ).intValue();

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
      return getValue() + " %";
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
      return getExpectedValue() + " %";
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
      return "The disk partition, " + getTarget() + ", is very full.";
    }
    else if( state == YELLOW )
    {
      return "The disk partition, " + getTarget() + ", is getting full.";
    }
    else if( state == GREEN )
    {
      return "The disk partition, " + getTarget() + ", is not very full.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the disk partition, " + getTarget() + ".";
    }
    else
    {
      Log.warning( "DiskMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check the disk partition, " + getTarget() + ".";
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

    return "Red is more than " + redValue + "% of the disk used.";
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

    return "Yellow is more than " + yellowValue + "% of the disk used.";
  }


  /**
   * Check disk mounts
   *
   * @return The fullness (%) of the partition
   */
  protected Integer checkDisk( String partition )
  {
    File f = new File( partition );

    double total  = f.getTotalSpace();
    double usable = f.getUsableSpace();
    int    usage  = (int) ( ( 100.0 * ( total - usable ) ) / total );

    return new Integer( usage );
  }


  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args ) throws Exception
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.DiskMonitor [firewall] [gateway] [hostname] [partition]" );
      System.exit(0);
    }

    DiskMonitor dm = new DiskMonitor();

    /* set routing information */
    dm.setFirewall( args[0] );
    dm.setGateway( args[1] );
    dm.setHost( args[2] );
    dm.setTarget( args[3] );

    /* check the monitor */
    dm.sendOut();

    /* check the monitor results */
    System.out.println( "Target: " + dm.getTarget() );
    System.out.println( "Value : " + dm.getValue() );
  }
}


