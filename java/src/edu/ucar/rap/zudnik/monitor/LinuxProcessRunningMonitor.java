// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.Vector;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: LinuxProcessRunningMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxProcessRunningMonitor extends ProcessRunningMonitor
{
  /**
   * Default constructor
   */
  public LinuxProcessRunningMonitor()
  {
  }


  /**
   * Query the process table to see if the target process is running
   *
   * @return True if the process name is running, otherwise false
   */
  protected boolean checkProcessRunning()
  {
    Vector processTable = executeCommand("ps auxwww");

    for(int i=0; i < processTable.size(); i++)
    {
      String nextLine = (String) processTable.elementAt(i);

      if(nextLine.indexOf(getTarget()) >= 0)
      {
        return true;
      }
    }

    return false;
  }


  /**
   * Test the process running class
   */
  public static void main(String[] args)
  {
    if(args.length != 4)
    {
      System.out.println("Usage:");
      System.out.println("  java edu.ucar.rap.zudnik.LinuxProcessRunningMonitor [firewall] [gateway] [host] [process_name]");
      System.exit(0);
    }

    Monitor m = new LinuxProcessRunningMonitor();

    m.setFirewall(args[0]);
    m.setGateway(args[1]);
    m.setHost(args[2]);
    m.setTarget(args[3]);
    m.sendOut();

    System.out.println("Observation time : " + m.getTimestamp().getTime());
    System.out.println("Host             : " + m.getHost());
    System.out.println("Monitor target   : " + m.getTarget());
    System.out.println("Message          : " + m.valueToString());
  }
}


