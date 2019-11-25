// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import org.apache.xerces.parsers.*;
import edu.ucar.rap.util.log.*;
import org.jdom2.input.*;
import org.xml.sax.*;
import org.jdom2.*;
import java.util.*;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.zudnik.db.*;
import java.lang.reflect.*;

/**
 * The generic factory will read XML file which contains ALL information
 * necessary to build a monitor.  The necessary information is monitor type,
 * firewall, gateway, host, target, domain, application, topic, and expected
 * value.
 *
 * @date Tue Aug 28 10:39:24 MDT 2001
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: GenericMonitorFactory.java,v 1.13 2019/08/29 20:20:37 dumont Exp $
 */
public class GenericMonitorFactory extends MonitorFactory
{
  /**
   * Default constructor
   */
  public GenericMonitorFactory()
  {
  }


  /**
   * Constructor with XML file
   *
   * @param xmlFile The XML file to use to create the monitor list
   */
  public GenericMonitorFactory(String xmlFile)
  {
    setXMLFile(xmlFile);
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    return createGenericMonitors();
  }


  /**
   *
   */
  public static void main(String[] args)
  {
    MonitorFactory genericMonitorFactory = null;
    Vector         monitors              = null;

    if(args.length == 0)
    {
      genericMonitorFactory = new GenericMonitorFactory();
    }
    else
    {
      genericMonitorFactory = new GenericMonitorFactory(args[0]);
    }

    monitors = genericMonitorFactory.createMonitors();

    for(int i=0; i < monitors.size(); i++)
    {
      Monitor m = (Monitor) monitors.elementAt(i);

      m.sendOut();
      System.out.println(m + " value: " + m.valueToString());
    }
  }
}


