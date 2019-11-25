// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.*;
import edu.ucar.rap.zudnik.monitor.*;

/**
 *
 * @author David Hahn
 * @date Wed Jul 11 11:36:14 MDT 2001
 * @version $Id: Mdv2KavourasMonitorFactory.java,v 1.8 2012/09/25 16:51:57 gaydos Exp $
 */
public class Mdv2KavourasMonitorFactory extends edu.ucar.rap.zudnik.factory.MonitorFactory
{
  /**
   * Default constructor
   */
  public Mdv2KavourasMonitorFactory( )
  {
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    Vector   monitors = createGenericMonitors();
    Calendar current  = Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US); current.add(Calendar.MINUTE, -10);
    String   yyyy     = current.get(Calendar.YEAR) + "";
    String   mm       = (current.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (current.get(Calendar.MONTH) + 1);
    String   dd       = (current.get(Calendar.DATE) < 10 ? "0" : "") + current.get(Calendar.DATE);
    String   hh       = (current.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + current.get(Calendar.HOUR_OF_DAY);
    String   mi       = (current.get(Calendar.MINUTE) / 10) + "0";
    String   ss       = "00";

    /* check to see if nubes is up */
    {
      PingMonitor m = new PingMonitor( );
      m.setHost("atec-server.rap.ucar.edu");
      m.setApplication(getApplication());
      m.setDomain(getDomain());
      m.setTopic("network");
      m.setTarget("nubes.dnsalias.net");
      monitors.addElement(m);
    }

    /* check to see if the new file is here */
    {
      FileSizeMonitor m = new FileSizeMonitor( );
      m.setHost("atec-server.rap.ucar.edu");
      m.setExpectedValueString("15000");
      m.setApplication(getApplication());
      m.setDomain(getDomain());
      m.setTopic("kavouras_file");
      m.setTarget("/YPG/hahnd/UAE_RADAR_DATA/" + yyyy + mm + dd + "/UDRA" + hh + mi + ".MNG");
      monitors.addElement(m);
    }

    return monitors;
  }


  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    Vector monitors = new Mdv2KavourasMonitorFactory().createMonitors();

    for( int i = 0; i < monitors.size(); i++ )
    {
      System.out.println( (Monitor) monitors.elementAt(i) );
    }
  }
}


