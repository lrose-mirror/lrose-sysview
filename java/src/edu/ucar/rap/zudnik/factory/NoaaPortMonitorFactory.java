// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import org.jdom2.*;

/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: NoaaPortMonitorFactory.java,v 1.10 2019/08/29 20:20:37 dumont Exp $
 *
 * This factory was created for WSMR and will hopefully work for the
 * other ranges.  Following is a list of monitors that will be created.
 *
 * ProcessRunning "/opt/pdi/pdinrs/bin/pdinrs"
 * ProcessRunning "/rpc.ldmd -q"
 * ProcessRunning "/home/mcidas/pdinrs/vis_pdinrsd 3501" 4dwx-server
 * ProcessRunning "/home/mcidas/pdinrs/ir_pdinrsd 3502" 4dwx-server
 * ProcessRunning "/home/mcidas/pdinrs/wv_pdinrsd 3505" 4dwx-server
 * ProcessRunning "/home/mcidas/pdinrs/ltg_pdinrsd 3506" 4dwx-server
 * FileDate "/sat/bigvis"  2700 seconds (45 minutes) 4dwx-server
 * FileDate "/sat/goesir"  2700 seconds 4dwx-server
 * FileDate "/sat/goesvis" 2700 seconds 4dwx-server
 * FileDate "/sat/goeswv"  2700 seconds 4dwx-server
 * FileDate "/eta/avn"     43200 seconds (12 hours) 4dwx-server
 * FileDate "/eta/npeta"   43200 seconds 4dwx-server
 * FileDate "/ext_obs/ldm/YYYYMMDD" 3600 (1 hour)
 */
public class NoaaPortMonitorFactory extends MonitorFactory
{
  /**
   * Default constructor
   */
  public NoaaPortMonitorFactory()
  {
  }


  /**
   * Create a list of items to check
   *
   * ProcessRunning "/opt/pdi/pdinrs/bin/pdinrs"
   * ProcessRunning "/rpc.ldmd -q"
   * ProcessRunning "/home/mcidas/pdinrs/vis_pdinrsd 3501" 4dwx-server
   * ProcessRunning "/home/mcidas/pdinrs/ir_pdinrsd 3502" 4dwx-server
   * ProcessRunning "/home/mcidas/pdinrs/wv_pdinrsd 3505" 4dwx-server
   * ProcessRunning "/home/mcidas/pdinrs/ltg_pdinrsd 3506" 4dwx-server
   * FileDate "/sat/bigvis" 2700 seconds (45 minutes) 4dwx-server
   * FileDate "/sat/goesir" 2700 seconds 4dwx-server
   * FileDate "/sat/goesvis" 2700 seconds 4dwx-server
   * FileDate "/sat/goeswv" 2700 seconds 4dwx-server
   * FileDate "/eta/avn" 43200 seconds (12 hours) 4dwx-server
   * FileDate "/eta/npeta" 43200 seconds 4dwx-server
   * FileDate "/ext_obs/ldm/YYYYMMDD" 3600 (1 hour)
   */
  public Vector createMonitors()
  {
    Vector monitors = createGenericMonitors();
    Vector elements = null;

    /* get process watches */
    {
      elements = getElements("linux_process_running");

      for(int i=0; i < elements.size(); i++)
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new LinuxProcessRunningMonitor();
        m.setTarget(e.getAttribute("process_name").getValue());
        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic(e.getAttribute("topic").getValue());
        m.setExpectedValueString("true");
        if(e.getAttribute("domain") != null)
          m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    /* get file/directory date watches */
    {
      elements = getElements("linux_file_date");

      for(int i=0; i < elements.size(); i++)
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new FileDateMonitor();
        m.setTarget(e.getAttribute("file").getValue());
        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic(e.getAttribute("topic").getValue());
        m.setExpectedValueString(e.getAttribute("expected_value").getValue());
        if(e.getAttribute("domain") != null)
          m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    /* get the ldm directory */
    {
      Calendar now  = Calendar.getInstance();
      String   yyyy = now.get(Calendar.YEAR) + "";
      String   mm   = (now.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (now.get(Calendar.MONTH) + 1);
      String   dd   = (now.get(Calendar.DATE) < 10 ? "0" : "") + now.get(Calendar.DATE);

      elements = getElements("ldm");

      for(int i=0; i < elements.size(); i++)
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new FileDateMonitor();
        m.setTarget(e.getAttribute("directory").getValue() + "/" + yyyy + mm + dd);
        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic(e.getAttribute("topic").getValue());
        m.setExpectedValueString(e.getAttribute("expected_value").getValue());
        if(e.getAttribute("domain") != null)
          m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    return monitors;
  }


  /**
   *
   */
  public static void main(String[] args)
  {
    try
    {
      if(args.length != 1)
      {
        System.out.println("Usage:\n    java edu.ucar.rap.zudnik.factory.NoaaPortMonitorFactory [xml_file]");
        System.exit(0);
      }

      NoaaPortMonitorFactory factory = new NoaaPortMonitorFactory();
      Vector                 v       = null;

      factory.setXMLFile(args[0]);
      v = factory.createMonitors();

      for(int i=0; i < v.size(); i++)
      {
        Monitor m = (Monitor) v.elementAt(i);

        System.out.println("ssh 4dwx@" + m.getHost() + " ls -ld " + m.getTarget());
        System.out.println("expected: " + m.getExpectedValue());
      }
    }
    catch(Throwable t)
    {
      Log.error("NoaaPortMonitorFactory.main()", t);
    }
  }
}


