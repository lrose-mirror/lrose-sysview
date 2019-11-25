// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:31:48 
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
 * @version $Id: LinuxMemoryMonitor.java,v 1.3 2012/09/25 16:51:57 gaydos Exp $
 */

public class LinuxMemoryMonitor extends MemoryMonitor
{
  /**
   * Default constructor
   */
  public LinuxMemoryMonitor()
  {
  }


  /**
   * Check the amount of memory used
   *
   * @return The percentage of memory used
   */
  public Float checkMemory()
  {
    Vector  memoryInfo = executeCommand("cat /proc/meminfo");
    boolean infoParsed = false;
    double  total      = 0;
    double  used       = 0;
    double  free       = 0;

    try
    {
      for(int i=0; i < memoryInfo.size(); i++)
      {
        String nextLine = (String) memoryInfo.elementAt(i);

        if(nextLine.startsWith("Mem:"))
        {
          StringTokenizer tokens = new StringTokenizer(nextLine);

          tokens.nextToken();                           // Mem:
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
  }
}


