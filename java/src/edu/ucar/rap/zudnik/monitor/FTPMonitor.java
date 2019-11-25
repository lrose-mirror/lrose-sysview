// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:33:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.net.*;
import java.io.*;
import java.util.*;
import edu.ucar.rap.zudnik.db.UserConfig;
import edu.ucar.rap.util.log.*;

/**
 *
 * @author David Hahn
 * @date Thu Mar 22 10:41:21 MST 2001
 * @version $Id: FTPMonitor.java,v 1.8 2012/09/25 16:51:57 gaydos Exp $
 */
public class FTPMonitor extends Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Boolean";


  /**
   * The port the FTP service should be listening on
   */
  public static final int FTP_PORT = 21;


  /**
   * A flag telling if the ftp service is up or not
   */
  protected boolean serverUp = false;


  /**
   * Default constructor
   */
  public FTPMonitor()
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
   * Try to connect to the FTP server, and set the results in the serverUp variable
   */
  public void check( )
  {
    try
    {
      CheckFTPThread cthread = new CheckFTPThread(target);

      /* set the time this is being checked */
      setTimeNow();

      /* start the checking thread */
      cthread.start();
      try
      {
        cthread.join(5000);
      }
      catch( Throwable t )
      {
        Log.error( "Error while sleeping.", t );
      }

      serverUp = !cthread.isAlive();
      setValue( new Boolean( serverUp ) );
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
      boolean value = ( (Boolean) getValue() ).booleanValue();

      if( value == true )
      {
        return "FTP server is up";
      }
      else if( value == false )
      {
        return "FTP server is down";
      }
      else
      {
        return STATE_TEXT[NO_REPORT];
      }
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
      boolean value = ( (Boolean) getValue() ).booleanValue();

      if( value == true )
      {
        return "FTP server is up";
      }
      else if( value == false )
      {
        return "FTP server is down";
      }
      else
      {
        return STATE_TEXT[NO_REPORT];
      }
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
      return "The FTP server is down on " + getHost() + ".";
    }
    else if( state == YELLOW )
    {
      Log.warning( "FTPMonitor.getMessage( UserConfig ): Set yellow state for FTPMonitor.  What does that mean???", null );
      return "The FTP server is sort of down on " + getHost() + ".";
    }
    else if( state == GREEN )
    {
      return "The FTP server is running on " + getHost() + ".";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to check the FTP server on " + getHost() + ".";
    }
    else
    {
      Log.warning( "FTPMonitor.getMessage( UserConfig ): Returned invalid state: " + state + ".", null );
      return "Unable to check the FTP server on " + getHost() + ".";
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means the FTP server is not responding.";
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
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args ) throws Throwable
  {
    if( args.length != 4 )
    {
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [target]" );
      System.exit(0);
    }

    Monitor m = new FTPMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();

    System.out.println( "Value: " + m.valueToString() );
    System.exit(0);
  }
}


class CheckFTPThread extends java.lang.Thread
{
  protected String host = null;


  /**
   * The constructor
   *
   * @param host The host to check the ftp server on
   */
  public CheckFTPThread( String host )
  {
    this.host = host;
  }


  /**
   * Connect to a ftp server and exit
   */
  public void run()
  {
    try
    {
      Socket socket = new Socket( host, FTPMonitor.FTP_PORT );
    }
    catch( Throwable t )
    {
      Log.error( "Could not check FTP server", t );

//      try
//      {
//        Thread.sleep(100000);
//      }
//      catch( Throwable t )
//      {
//        Log.error( "Error while sleeping.", t );     // Why does this sleep?
//      }
    }
  }
}


