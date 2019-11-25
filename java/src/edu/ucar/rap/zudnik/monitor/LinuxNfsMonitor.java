// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import java.util.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 5 16:12:12 MST 2001
 * @version $Id: LinuxNfsMonitor.java,v 1.4 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxNfsMonitor extends edu.ucar.rap.zudnik.monitor.NfsMonitor implements java.io.Serializable
{
    /**
     * Default constructor
     */
    public LinuxNfsMonitor()
    {
    }


    /**
     * Check nfs mount
     *
     * @return True if the disk is mounted, otherwise false
     */
    protected boolean checkNfsMount()
    {
        StringTokenizer        tokens   = new StringTokenizer(getTarget());
        String                 location = tokens.nextToken();
        String                 mountPnt = tokens.nextToken();
        Vector                 output   = null;

        /* Most (all?) of these are auto mounted, if they are not used then df does not report them */
        /* This execute command will cause the NFS mount to be used so df will report it */
        executeCommand("ls " + mountPnt);

        /* execute the command to report filesystem disk space usage */
        output = executeCommand("df");

        /* check the output of 'df' for the NFS mount */
        for(int i=0; i < output.size(); i++)
        {
          String nextLine = (String) output.elementAt(i);

          if(nextLine.startsWith(location))
          {
            return true;
          }
        }

        return false;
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
      System.out.println("Usage:");
      System.out.println("   java edu.ucar.rap.zudnik.LinuxNfsMonitor [firewall] [gateway] [hostname] [target]");
      System.exit(0);
    }

    Monitor m = new LinuxNfsMonitor();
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


