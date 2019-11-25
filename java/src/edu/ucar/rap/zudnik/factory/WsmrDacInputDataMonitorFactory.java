// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.Vector;
import edu.ucar.rap.zudnik.monitor.Monitor;

/**
 * Title:        Zudnik Monitor
 * Description:
 * Company:      NCAR/RAP
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: WsmrDacInputDataMonitorFactory.java,v 1.4 2012/09/25 16:51:57 gaydos Exp $
 */

public class WsmrDacInputDataMonitorFactory extends DacInputDataMonitorFactory
{
  public WsmrDacInputDataMonitorFactory()
  {
  }

  public static void main( String[] args )
  {
    MonitorFactory factory = new WsmrDacInputDataMonitorFactory();

    if( args.length != 1 )
    {
      System.out.println( "Usage: \n  java edu.ucar.rap.zudnik.factory.WsmrDacInputDataMonitorFactory [xml_file]" );
      System.exit(0);
    }

    factory.setXMLFile( args[0] );
    Vector monitors = factory.createMonitors();
    for( int i = 0; i < monitors.size(); i++ )
    {
      Monitor m = (Monitor) monitors.elementAt(i);

      m.sendOut();

      System.out.println( "host: " + m.getHost() + "  target: " + m.getTarget() + "  value: " + m.valueToString() );
    }
  }
}


