// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import java.util.*;

import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.jdom2.*;

/**
 * Make all the monitors for the DTRA RT-FDDA system
 *
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: DtraFddaMonitorFactory.java,v 1.9 2019/08/29 20:20:37 dumont Exp $
 */
public class DtraFddaMonitorFactory extends FDDAMonitorFactory
{
  /**
   * Default constructor
   */
  public DtraFddaMonitorFactory()
  {
  }


  /**
   * Get the image data monitors
   *
   * @return A Vector of Monitor objects
   */
  public Vector getImageDataMonitors( )
  {
    try
    {
      Vector   monitors       = new Vector();
      Calendar currentTime    = getCurrentTime();
      Calendar lastCycleTime  = getLastCyclePlus(0);
      int      elapsedTime    = (int) (currentTime.getTime().getTime() - lastCycleTime.getTime().getTime()) / 1000;
      Vector   images         = getElements( XML_ELEMENT_IMAGES );

      /* create the image file size monitors */
      for( int i = 0; i < images.size(); i++ )
      {
        Element  e            = (Element) images.elementAt(i);
        int      offset       = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_REALTIME_OFFSET ).getValue());
        int      update       = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_UPDATE_FREQ ).getValue());
        int      maxFileCount = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_DIRECTORY_COUNT ).getValue());
        int      fileCount    = Math.max(0, Math.min((elapsedTime - offset) / update + 1, maxFileCount));
        String   firewall     = e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue();
        String   gateway      = e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue();
        String   host         = e.getAttribute( XML_ATTRIBUTE_HOST ).getValue();
        String   topic        = e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue();
        String   directory    = e.getAttribute( XML_ATTRIBUTE_DIRECTORY ).getValue();
        String   watchFile    = e.getAttribute( XML_ATTRIBUTE_WATCH_FILE ).getValue();
        String   cycleType    = e.getAttribute( XML_ATTRIBUTE_CYCLE ).getValue();
        String   expected     = e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue();

        lastCycleTime = getLastCyclePlus(0);
        if( cycleType.equals("final") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, -3);
        if( cycleType.equals("prelim") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 0);
        if( cycleType.equals("pfcst") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 3);

        /* create a monitor for each file that should be there */
        for( int j = 0; j < fileCount; j++ )
        {
          String   yyyy = "" + lastCycleTime.get(Calendar.YEAR);
          String   mm   = (lastCycleTime.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (lastCycleTime.get(Calendar.MONTH) + 1);
          String   dd   = (lastCycleTime.get(Calendar.DAY_OF_MONTH) < 10 ? "0" : "") + lastCycleTime.get(Calendar.DAY_OF_MONTH);
          String   hh   = (lastCycleTime.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + lastCycleTime.get(Calendar.HOUR_OF_DAY);
          String   file = directory + "/" + yyyy + mm + dd + hh + "00/" + watchFile;
          Monitor  m    = new FileSizeMonitor();

          /* add an hour to the time */
          lastCycleTime.add(Calendar.HOUR_OF_DAY, 1);

          /* set the attributes in the monitor */
          m.setFirewall(firewall);
          m.setGateway(gateway);
          m.setHost(host);
          m.setDomain(getDomain());
          m.setApplication(getApplication());
          m.setTopic(topic);
          m.setTarget(file);
          m.setExpectedValueString(expected);

          monitors.addElement(m);
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create UGUI Image monitors", t );
      return new Vector();
    }
  }


  /**
   * Test the functionallity of this class
   *
   * @param args Have to effect
   */
  public static void main( String[] args )
  {
    MonitorFactory dtraFactory = new DtraFddaMonitorFactory();
    Vector         v           = null;

    dtraFactory.setXMLFile( "/opt/4dwx/xml/zudnik/DtraFddaMonitorFactory.xml" );
    v = dtraFactory.createMonitors();

    for( int i = 0; i < v.size(); i++ )
    {
      Monitor m = (Monitor) v.elementAt(i);

      System.out.println( "ssh fddasys@" + m.getHost() + " ls -l " + m.getTarget() );
      System.out.println( "Expected value: " + m.getExpectedValue() );
      System.out.println( "- - - - - - - - - - - - - - - - - - - - - - - - - -\n" );
    }
  }
}


