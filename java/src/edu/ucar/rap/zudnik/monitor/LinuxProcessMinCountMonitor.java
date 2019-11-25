// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.Vector;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: LinuxProcessMinCountMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxProcessMinCountMonitor extends ProcessMinCountMonitor
{
  /**
   * Default constructor
   */
  public LinuxProcessMinCountMonitor()
  {
  }


  /**
   * Query the process table to see if the target process is count
   *
   * @return True if the process name is count, otherwise false
   */
  protected Integer checkProcessCount()
  {
    Vector processTable = executeCommand("ps auxwww");
    int    processCount = 0;

    for(int i=0; i < processTable.size(); i++)
    {
      String nextLine = (String) processTable.elementAt(i);

      if(nextLine.indexOf(getTarget()) >= 0)
      {
        processCount++;
      }
    }

    return new Integer( processCount );
  }


  /**
   * Test the process count class
   */
  public static void main(String[] args)
  {
    if(args.length != 5)
    {
      System.out.println("Usage:");
      System.out.println("  java edu.ucar.rap.zudnik.LinuxProcessMinCountMonitor [firewall] [gateway] [host] [process_name] [expected_count]");
      System.exit(0);
    }

    edu.ucar.rap.zudnik.db.UserConfig uc = new edu.ucar.rap.zudnik.db.UserConfig();
    uc.setDomain( "test_domain" );
    uc.setApplication( "test_application" );
    uc.setTopic( "test_topic" );
    uc.setThresholdRed( 110 );
    uc.setThresholdYellow( 150 );

    Monitor m = new LinuxProcessMinCountMonitor( );
    m.setDomain( "test_domain" );
    m.setApplication( "test_application" );
    m.setTopic( "test_topic" );
    m.setFirewall(args[0]);
    m.setGateway(args[1]);
    m.setHost(args[2]);
    m.setTarget(args[3]);
    m.setExpectedValueString( args[4] );
    m.sendOut();

    System.out.println( "Observation time : " + m.getTimestamp( ).getTime( ) );
    System.out.println( "Host             : " + m.getHost( ) );
    System.out.println( "Monitor target   : " + m.getTarget( ) );
    System.out.println( "Message          : " + m.getMessage( uc ) );
    System.out.println( "State            : " + Monitor.STATE_TEXT[ m.getState( uc ) ] );
    System.out.println( "Value            : " + m.valueToString( ) );
    System.out.println( "Red reason       : " + m.getRedStateReason( uc ) );
    System.out.println( "Yellow reason    : " + m.getYellowStateReason( uc ) );
  }
}


