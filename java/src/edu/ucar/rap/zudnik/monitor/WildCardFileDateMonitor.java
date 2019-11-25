// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:33 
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
 * @version $Id: WildCardFileDateMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public class WildCardFileDateMonitor extends edu.ucar.rap.zudnik.monitor.Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Long";


  /**
   * Default constructor
   */
  public WildCardFileDateMonitor()
  {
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
   * Return the class name of the value stored in this type of monitor
   *
   * @return The class name of the value stored in this type of monitor
   */
  public String getValueType( )
  {
    return VALUE_CLASS_NAME;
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

    long value   = ((Long) getValue()).longValue();
    int  minutes = (int) (value / 60);
    int  seconds = (int) (value % 60);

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
      return "No expected value";
    }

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
   * Get the date of the target file
   *
   * @param file The target file
   * @return The date of the target file
   */
  public Long checkFile( String file )
  {
    StringTokenizer tokens      = new StringTokenizer(file);
    String          directory   = tokens.nextToken();
    String          filePattern = tokens.nextToken();
    File            fileDir     = new File( directory );
    String[]        files       = fileDir.list();
    long            recent      = 0;

    for(int i=0; i < files.length; i++)
    {
      if( files[i].indexOf(filePattern) >= 0 )
      {
        File f = new File(directory + "/" + files[i]);

        if( i == 0 ) recent = f.lastModified();
        else if(recent < f.lastModified()) recent = f.lastModified();
      }
    }

    return new Long( ( new Date().getTime() - recent ) / 1000 );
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
   * Test the functionality of this class.
   *
   * @param args Has no effect
   */
  public static void main( String[] args ) throws Exception
  {
    if(args.length != 4)
    {
      System.out.println("Usage:\n    java edu.ucar.rap.zudnik.WildCardFileDateMonitor [firewall] [gateway] [host] [target]");
      System.exit(0);
    }

    Monitor m = new WildCardFileDateMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();

    System.out.println("Most recently modified: " + m.valueToString());
  }
}


