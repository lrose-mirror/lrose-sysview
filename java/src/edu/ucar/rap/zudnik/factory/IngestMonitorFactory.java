// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import org.jdom2.*;

/**
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: IngestMonitorFactory.java,v 1.10 2019/08/29 20:20:37 dumont Exp $
 *
 * This factory was created for WSMR and will hopefully work for the
 * other ranges.  Following is a list of monitors that will be created.
 *
 * ProcessRunning "/home/4dwx/bin/rtsams_qc -r wsmr -n"
 * FileDate "/ext_obs/noaaport/lightning/ingested" 300 seconds
 * FileDate "/range_obs/soundings" 86400 seconds
 * FileDate "/images/zebra/soundings" 86400 seconds
 * FileDate "/zebra/wsmr-raw/sams/yyyymmddhhmm.sams" 900 seconds
 * FileDate "/zebra/wsmr-raw/soundings/yyyymmdd*.pos" 604800 seconds (7 days)
 */
public class IngestMonitorFactory extends MonitorFactory
{
  /**
   * Default constructor
   */
  public IngestMonitorFactory()
  {
  }


  /**
   * Create a list of items to check
   *
   * ProcessRunning "/home/4dwx/bin/rtsams_qc -r wsmr -n"
   * FileDate "/ext_obs/noaaport/lightning/ingested" 300 seconds
   * FileDate "/range_obs/soundings" 86400 seconds
   * FileDate "/images/zebra/soundings" 86400 seconds
   * FileDate "/zebra/wsmr-raw/sams/yyyymmddhhmm.sams" 900 seconds
   * FileDate "/zebra/wsmr-raw/soundings/yyyymmdd*.pos" 604800 seconds (7 days)
   */
  public Vector createMonitors()
  {
    Vector monitors = createGenericMonitors();
    Vector elements = null;

    /* watch the rtsams_qc -r wsmr -n process */
    {
      elements = getElements("sams_process");

      if(elements.size() == 1)
      {
        Element e = (Element) elements.elementAt(0);
        Monitor m = new LinuxProcessRunningMonitor( );

        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic("SAMS Ingest Process");
        m.setTarget( e.getAttribute("process_name").getValue() );
        m.setExpectedValueString("true");
        if(e.getAttribute("domain") != null) m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    /* watch the directory dates */
    {
      elements = getElements("ingest_directory");

      for(int i=0; i < elements.size(); i++)
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new FileDateMonitor( );

        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic(e.getAttribute("topic").getValue());
        m.setTarget( e.getAttribute("directory_name").getValue() );
        m.setExpectedValueString(e.getAttribute("expected_value").getValue());
        if(e.getAttribute("domain") != null) m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    /* watch the incoming sams files */
    {
      elements = getElements("sams_files");

      if(elements.size() == 1)
      {
        Element  e        = (Element) elements.elementAt(0);
        Monitor  m        = new WildCardFileDateMonitor();
        String   d        = e.getAttribute("directory_name").getValue();
        Calendar c        = getCurrentTime();
        String   yyyy     = c.get(Calendar.YEAR) + "";
        String   mm       = (c.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (c.get(Calendar.MONTH) + 1);
        String   dd       = (c.get(Calendar.DATE) < 10 ? "0" : "") + c.get(Calendar.DATE);
        String   hh       = (c.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + c.get(Calendar.HOUR_OF_DAY);
        String   fileName = "sams";
        String   directory = e.getAttribute("directory_name").getValue();

        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic("Raw SAMS Data");
        m.setExpectedValueString(e.getAttribute("expected_value").getValue());
        m.setTarget(directory + " " + fileName);
        if(e.getAttribute("domain") != null) m.setDomain(e.getAttribute("domain").getValue());

        monitors.addElement(m);
      }
    }

    {
      elements = getElements("sounding_files");

      if(elements.size() == 1)
      {
        Element e = (Element) elements.elementAt(0);
        Monitor m = new WildCardFileDateMonitor();
        String   d        = e.getAttribute("directory_name").getValue();
        Calendar c        = getCurrentTime();
        String   yyyy     = c.get(Calendar.YEAR) + "";
        String   mm       = (c.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (c.get(Calendar.MONTH) + 1);
        String   fileName = "pos";
        String   directory = e.getAttribute("directory_name").getValue();

        m.setFirewall(e.getAttribute("firewall").getValue());
        m.setGateway(e.getAttribute("gateway").getValue());
        m.setHost(e.getAttribute("host").getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic("Raw Sounding Data");
        m.setExpectedValueString(e.getAttribute("expected_value").getValue());
        m.setTarget(directory + " " + fileName);
        if(e.getAttribute("domain") != null) m.setDomain(e.getAttribute("domain").getValue());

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
        System.out.println("Usage:\n    java edu.ucar.rap.zudnik.factory.IngestFactory [xml_file]");
        System.exit(0);
      }

      IngestMonitorFactory factory = new IngestMonitorFactory();
      Vector               v       = null;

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
      Log.error("IngestMonitorFactory.main()", t);
    }
  }
}


