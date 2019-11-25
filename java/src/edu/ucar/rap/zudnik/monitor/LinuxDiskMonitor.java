// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.monitor;

import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.*;

/**
 *
 * @author David Hahn
 * @date Mon Feb 5 16:12:12 MST 2001
 * @version $Id: LinuxDiskMonitor.java,v 1.7 2012/09/25 16:51:57 gaydos Exp $
 */
public class LinuxDiskMonitor extends DiskMonitor implements Serializable
{
  /**
   * Default constructor
   */
  public LinuxDiskMonitor()
  {
  }


  /**
   * Check disk mounts
   *
   * @return The fullness (%) of the partition
   */
  protected Integer checkDisk( String partition )
  {
    Integer         fullness = new Integer(0);
    StringTokenizer tokens   = null;
    Vector          output   = null;

    try
    {
      /* execute the command to report filesystem disk space usage */
      output = executeCommand("df " + partition);

      /* parse the string */
      tokens = new StringTokenizer((String) output.elementAt(1));

      /* skip tokens up until the use% field */
      for( int i = 0; i < 4; i++ )
      {
        tokens.nextToken();
      }

      /* get the use% of this partition */
      String f = tokens.nextToken();
      fullness = new Integer(f.substring(0, f.length() - 1));
    }
    catch( ArrayIndexOutOfBoundsException AIOOBx )
    {
      Log.warning( "No such partition or disk not mounted", AIOOBx );
    }
    catch( NoSuchElementException NSEx )
    {
      Log.warning( "Could not parse output", NSEx );
    }
    catch( Throwable t )
    {
      Log.warning( "Could not check disk partition: " + partition, t );
    }

    return fullness;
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
      System.out.println( "Usage:\n  java edu.ucar.rap.zudnik.LinuxDiskMonitor [firewall] [gateway] [hostname] [partition]" );
      System.exit(0);
    }

    LinuxDiskMonitor ldm = new LinuxDiskMonitor();

    /* set routing information */
    ldm.setFirewall( args[0] );
    ldm.setGateway( args[1] );
    ldm.setHost( args[2] );
    ldm.setTarget( args[3] );

    /* check the monitor */
    ldm.sendOut();

    /* check the monitor results */
    System.out.println( "Target: " + ldm.getTarget() );
    System.out.println( "Value : " + ldm.getValue() );
  }
}


