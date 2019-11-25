// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.Vector;
import java.util.StringTokenizer;
import edu.ucar.rap.util.log.*;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: SgiMemoryMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */

public class SgiMemoryMonitor extends MemoryMonitor
{
  /**
   * Memory monitor has no target, this constructor only exists to be consistent
   */
  public SgiMemoryMonitor()
  {
  }


  /**
   * Check the amount of memory used
   *
   * @return The percentage of memory used
   */
  public Float checkMemory()
  {
    Vector  memoryInfo = executeCommand("pmem");
    boolean infoParsed = false;
    double  configured = 0;
    double  used       = 0;
    double  free       = 0;

    try
    {
      for(int i=0; i < memoryInfo.size(); i++)
      {
        String nextLine = (String) memoryInfo.elementAt(i);

        if(nextLine.startsWith("Host:"))
        {
          StringTokenizer tokens = new StringTokenizer(nextLine);

          tokens.nextToken();                                           // Host:
          tokens.nextToken();                                           // <host name>
          tokens.nextToken();                                           // Configured:
          configured = Double.parseDouble(tokens.nextToken()) * 1024;   // total memory in bytes
          tokens.nextToken();                                           // Free:
          free       = Double.parseDouble(tokens.nextToken()) * 1024;   // free memory in bytes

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
      double available = (free / configured) * (double)100;
      return new Float( (float) available );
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
      System.out.println("   java edu.ucar.rap.zudnik.SgiMemoryMonitor [firewall] [gateway] [host]");
      System.exit(0);
    }

    Monitor m = new SgiMemoryMonitor();

    m.setFirewall(args[0]);
    m.setGateway(args[1]);
    m.setHost(args[2]);
    m.sendOut();

    System.out.println("Observation time : " + m.getTimestamp().getTime());
    System.out.println("Host             : " + m.getHost());
    System.out.println("Monitor target   : " + m.getTarget());
    System.out.println("Message          : " + m.valueToString());
  }
}


