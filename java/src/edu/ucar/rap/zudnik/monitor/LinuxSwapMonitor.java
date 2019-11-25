// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.*;
import edu.ucar.rap.util.log.*;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: LinuxSwapMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxSwapMonitor extends SwapMonitor
{
  /**
   *
   */
  public LinuxSwapMonitor()
  {
  }


  /**
   * Get the percentage of free swap space
   *
   * @return The percentage of free swap space
   */
  public Long checkSwap()
  {
    Vector  swapInfo   = executeCommand("cat /proc/meminfo");
    boolean infoParsed = false;
    double  total      = 0;
    double  used       = 0;
    double  free       = 0;

    try
    {
      for(int i=0; i < swapInfo.size(); i++)
      {
        String nextLine = (String) swapInfo.elementAt(i);

        if(nextLine.startsWith("Swap:"))
        {
          StringTokenizer tokens = new StringTokenizer(nextLine);

          tokens.nextToken();                               // Swap:
          total = Double.parseDouble(tokens.nextToken());   // total memory in bytes
          used  = Double.parseDouble(tokens.nextToken());   // used memory in bytes
          free  = Double.parseDouble(tokens.nextToken());   // free memory in bytes

          infoParsed = true;
        }
      }
    }
    catch(Throwable t)
    {
      Log.warning("Could not parse memory information", t);
      return null;
    }

    if(infoParsed)
    {
      double available = (free / total) * (double)100;
      return new Long( (long) available );
    }
    else
    {
      return null;
    }
  }

  /**
   * Test this class
   */
  public static void main(String[] args)
  {
    if(args.length != 3)
    {
      System.out.println("Usage:");
      System.out.println("   java edu.ucar.rap.zudnik.LinuxSwapMonitor [firewall] [gateway] [host]");
      System.exit(0);
    }

    Monitor m = new LinuxSwapMonitor();

    m.setFirewall(args[0]);
    m.setGateway(args[1]);
    m.setHost(args[2]);
    m.sendOut();

    System.out.println("Observation time : " + m.getTimestamp().getTime());
    System.out.println("Host             : " + m.getHost());
    System.out.println("Monitor target   : " + m.getTarget());
    System.out.println("Value            : " + m.valueToString());
  }
}


