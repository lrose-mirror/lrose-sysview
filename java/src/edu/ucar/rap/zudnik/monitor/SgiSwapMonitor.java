// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:32:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.*;
import edu.ucar.rap.util.log.*;

/**
 * Title:
 * Description:
 * Company:
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: SgiSwapMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */
public class SgiSwapMonitor extends SwapMonitor
{
  /**
   * Get the percentage of free swap space
   *
   * @return The percentage of free swap space
   */
  public Long checkSwap()
  {
    Vector  swapInfo   = executeCommand("swap -l");
    boolean infoParsed = false;
    double  blocks     = 0;
    double  free       = 0;

    try
    {
      for(int i=0; i < swapInfo.size(); i++)
      {
        String nextLine = (String) swapInfo.elementAt(i);

        if(nextLine.startsWith("lswap"))
        {
          continue;
        }

        try
        {
          StringTokenizer tokens = new StringTokenizer(nextLine);

          tokens.nextToken();                               // dev
          tokens.nextToken();                               // pri
          tokens.nextToken();                               // swaplo
          blocks = Double.parseDouble(tokens.nextToken());  // total blocks configured
          free   = Double.parseDouble(tokens.nextToken());  // free blocks

          infoParsed = true;
        }
        catch( Throwable t )
        {
          Log.warning( "SgiSwapMonitor", t );
          continue;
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
      double available = (free / blocks) * (double)100;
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
      System.out.println("   java edu.ucar.rap.zudnik.SgiSwapMonitor [firewall] [gateway] [host]");
      System.exit(0);
    }

    Monitor m = new SgiSwapMonitor();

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


