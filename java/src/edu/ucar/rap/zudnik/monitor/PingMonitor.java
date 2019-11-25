// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.io.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.zudnik.db.*;


/**
 *
 * @author David Hahn
 * @date Wed Mar 28 15:49:21 MST 2001
 * @version $Id: PingMonitor.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public class PingMonitor extends Monitor implements java.io.Serializable
{
  /**
   * The class name of the value stored in this class
   */
  protected static final String VALUE_CLASS_NAME = "java.lang.Boolean";


  /**
   * Boolean variable showing if the host can be pang
   */
  private boolean pingable = false;


  /**
   * Default constructor
   */
  public PingMonitor()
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
   * Try to ping this target
   */
  public void check( )
  {
    try
    {
      Runtime        runtime = Runtime.getRuntime();
      Process        process = runtime.exec("ping -c 1 -i 1 " + getTarget());
      BufferedReader in      = new BufferedReader( new InputStreamReader( process.getInputStream() ) );
      String         buffer  = null;

      /* set the time this is being checked */
      setTimeNow();

      /* check the lines of output looking for the packet loss */
      while( (buffer = in.readLine()) != null )
      {
        if( buffer.indexOf(", 0% ") >= 0 ) pingable = true;
        else if( buffer.indexOf(", 100% ") >= 0 ) pingable = false;
      }

      /* wait for the process to die */
      process.waitFor();

      /* set the value */
      if( pingable )
      {
        setValue( new Boolean( true ) );
      }
      else
      {
        setValue( new Boolean( false ) );
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not perform check", t );
    }
  }


  /**
   * Get the message based on the user configuration
   *
   * @param userConfig The user configuration for this monitor
   */
  public String getMessage( UserConfig userConfig )
  {
    int state = getState( userConfig );

    if( state == RED )
    {
      return "The host, " + getTarget() + ", is not pingable.";
    }
    else if( state == YELLOW )
    {
      Log.warning( "PingMonitor.getState( UserConfig ) returned a YELLOW state.  What does that mean???", null );
      return "The host, " + getTarget() + ", is sort of pingable?";
    }
    else if( state == GREEN )
    {
      return "The host, " + getTarget() + ", is pingable.";
    }
    else if( state == NO_REPORT )
    {
      return "Unable to get to " + getHost() + " to ping the host " + getTarget();
    }
    else
    {
      return "No information is available.";
    }
  }


  /**
   * Get the state of this monitor based on user configurable information
   *
   * @param userConfig User configurable information
   */
  public int getState( UserConfig userConfig )
  {
    Boolean value = (Boolean) getValue();

    if( value == null )
    {
      return NO_REPORT;
    }
    else if( value.booleanValue() )
    {
      return GREEN;
    }
    else if( ! value.booleanValue() )
    {
      return RED;
    }
    else
    {
      Log.warning( "PingMonitor.getState(): Could not find state for PingMonitor", null );
      return NO_REPORT;
    }
  }


  /**
   * Get a human readable value string
   *
   * @return A human readable value string
   */
  public String valueToString( )
  {
    Boolean value = (Boolean) getValue();

    if( value == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else if( value.booleanValue() )
    {
      return "Host is pingable";
    }
    else if( ! value.booleanValue() )
    {
      return "Host is NOT pingable";
    }
    else
    {
      return STATE_TEXT[NO_REPORT];
    }
  }


  /**
   * Get a human readable value string
   *
   * @return A human readable value string
   */
  public String expectedValueToString( )
  {
    Boolean value = (Boolean) getExpectedValue();

    if( value == null )
    {
      return STATE_TEXT[NO_REPORT];
    }
    else if( value.booleanValue() )
    {
      return "Host is pingable";
    }
    else if( ! value.booleanValue() )
    {
      return "Host is NOT pingable";
    }
    else
    {
      return STATE_TEXT[NO_REPORT];
    }
  }


  /**
   * Get the reasoning why this monitor would be red
   *
   * @return The reason why this monitor would be red
   */
  public String getRedStateReason( UserConfig uc )
  {
    return "Red means the host is not pingable.";
  }


  /**
   * Get the reasoning why this monitor would be yellow
   *
   * @return The reason why this monitor would be yellow
   */
  public String getYellowStateReason( UserConfig uc )
  {
    return "This will not report a yellow state.";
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
      System.out.println( "Usage: java edu.ucar.rap.zudnik.monitor.Monitor [firewall] [gateway] [host] [target]" );
      System.exit(0);
    }

    Monitor m = new PingMonitor();

    m.setFirewall( args[0] );
    m.setGateway( args[1] );
    m.setHost( args[2] );
    m.setTarget( args[3] );
    m.sendOut();

    System.out.println( "Value: " + m.valueToString() );
    System.exit(0);
  }
}


