// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;
import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 12 16:33:05 MST 2001
 * @version $Id: FileDateMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public class FileDateMonitor extends edu.ucar.rap.zudnik.monitor.Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * Default constructor
   */
  public FileDateMonitor()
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
   * Check the status of the target file
   */
  public void check( )
  {
    try
    {
      /* set the time this is being checked */
      setTimeNow();

      /* determine the date of the target file */
      setValue( checkFile(target) );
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
    else if( ( (Long) getValue() ).longValue() < 0 )
    {
      return RED;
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
      return "The file does not exist.";
    }

    long value   = ((Long) getValue()).longValue();
    int  minutes = (int) (value / 60);
    int  seconds = (int) (value % 60);

    if( value == Long.MAX_VALUE )
    {
      return "The file does not exist.";
    }
    else if( value >= 0 )
    {
      return minutes + " minutes and " + seconds + " seconds";
    }
    else
    {
      return "The file does not exist.";
    }
  }


  /**
   * Get the value of this monitor in a human readable format
   *
   * @return A human readable value string
   */
  public String expectedValueToString( )
  {
    long value   = ((Long) getExpectedValue()).longValue();
    int  minutes = (int) (value / 60);
    int  seconds = (int) (value % 60);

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
      return "The file, " + getTarget() + ", is late to update.";
    }
    else if( state == YELLOW )
    {
      return "The file, " + getTarget() + ", has not updated as recently as expected.";
    }
    else if( state == GREEN )
    {
      return "The file, " + getTarget() + ", has updated recently.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the file, " + getTarget() + ".";
    }
    else
    {
      Log.warning( "FileDateMonitor.getMessage( UserConfig ): Returned invalid state: " + state, null );
      return "Unable to check the file, " + getTarget() + ".";
    }
  }


  /**
   * Check the elapsed time since the file was last modified
   *
   * @param file The target file
   * @return The size of the file in bytes
   */
  public Long checkFile( String file )
  {
    File f = new File(file);

    if( ! f.exists() )
    {
      return new Long( Long.MAX_VALUE );
    }

    return new Long( (new Date().getTime() - f.lastModified()) / 1000 );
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

    return "Red is more than " + redValue + " seconds ago.";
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

    return "Yellow is more than " + yellowValue + " seconds ago.";
  }


  /**
   *
   */
  public static void main( String[] args )
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [target]" );
      System.exit(0);
    }

    Monitor m = new FileDateMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();

    System.out.println( "Value: " + m.valueToString() );
    System.exit(0);
  }
}


