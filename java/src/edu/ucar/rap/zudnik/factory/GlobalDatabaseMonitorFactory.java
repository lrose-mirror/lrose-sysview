// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import java.util.*;
import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.xml.sax.*;
import org.jdom2.*;

/**
 * Make all the monitors for the global database
 *
 *
 * @author David Hahn
 * @date Mon Jul 2 12:04:52 MDT 2001
 * @version $Id: GlobalDatabaseMonitorFactory.java,v 1.14 2019/08/29 20:20:37 dumont Exp $
 */
public class GlobalDatabaseMonitorFactory extends MonitorFactory
{
  /**
   *
   */
  public GlobalDatabaseMonitorFactory( )
  {
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    try
    {
      Vector monitors       = createGenericMonitors();
      Vector heartbeatFiles = createHeartbeatFileMonitors();
      Vector rowCount       = createRowCountMonitors();
      Vector tableDate      = createDatabaseDateMonitors();
      Vector sdtidDate      = createDatabaseDateSiteDatatypeIdMonitors();

      /* add the heartbeat file monitors to the monitor list */
      for( int i = 0; i < heartbeatFiles.size(); i++ )
      {
        monitors.addElement( heartbeatFiles.elementAt(i) );
      }

      /* add the row count monitors to the monitor list */
      for( int i = 0; i < rowCount.size(); i++ )
      {
        monitors.addElement( rowCount.elementAt(i) );
      }

      /* add the table date monitors to the list */
      for( int i = 0; i < tableDate.size(); i++ )
      {
        monitors.addElement( tableDate.elementAt(i) );
      }

      /* add the table data monitors with site_datatype_ids to the list */
      for( int i = 0; i < sdtidDate.size(); i++ )
      {
        monitors.addElement( sdtidDate.elementAt(i) );
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create GLOBAL DATABASE monitors", t );
      return new Vector();
    }
  }


  /**
   *
   */
  private Vector createHeartbeatFileMonitors( )
  {
    try
    {
      Vector   monitors = new Vector();
      Vector   elements = getElements( XML_ELEMENT_HEARTBEAT );
      Calendar now      = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
      long     seconds  = now.getTime().getTime();

      for( int i = 0; i < elements.size(); i++ )
      {
        Element         e      = (Element) elements.elementAt(i);
        FileDateMonitor m      = new FileDateMonitor( );
        String          domain = getDomain();

        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setDomain( domain );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_FILE ).getValue() );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_BEAT_PERIOD ).getValue() );

        monitors.addElement( m );
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create HEARTBEAT FILE monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the monitors for the database table row count
   *
   * @return A vector of DatabaseTableCountMonitor objects to check all the tables used by the global database
   */
  private Vector createRowCountMonitors( )
  {
    try
    {
      Vector   monitors = new Vector();
      Vector   elements = getElements( XML_ELEMENT_ROW_COUNT );
      Calendar now      = Calendar.getInstance();
      long     seconds  = (now.get(Calendar.HOUR_OF_DAY) * 3600) + (now.get(Calendar.MINUTE) * 60) + now.get(Calendar.SECOND);

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e         = (Element) elements.elementAt(i);
        String  tableName = (String) e.getAttribute( XML_ATTRIBUTE_TABLE ).getValue();
        int     increment = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_INCREMENT_SIZE ).getValue());
        int     frequency = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_UPDATE_FREQ ).getValue());
        int     minimum   = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_MINIMUM_COUNT ).getValue());
        String  expected  = "" + (((seconds / frequency) * increment) + minimum);
        String  domain    = ( e.getAttribute( XML_ATTRIBUTE_DOMAIN ) == null ? getDomain() : e.getAttribute( XML_ATTRIBUTE_DOMAIN ).getValue() );
        Monitor m         = new DatabaseTableCountMonitor( );

        m.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
        m.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
        m.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
        m.setDomain( domain );
        m.setApplication( getApplication() );
        m.setTopic(e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue());
        m.setTarget( tableName );
        m.setExpectedValueString(expected);

        monitors.addElement(m);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create ROW COUNT monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the monitors for the database table row count
   *
   * @return A vector of DatabaseTableCountMonitor objects to check all the tables used by the global database
   */
  private Vector createDatabaseDateMonitors( )
  {
    try
    {
      Vector   monitors = new Vector();
      Vector   elements = getElements( XML_ELEMENT_TABLE_DATE );

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e         = (Element) elements.elementAt(i);
        String  tableName = e.getAttribute( XML_ATTRIBUTE_TABLE ).getValue();
        String  expected  = e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue();
        String  domain    = getDomain();
        Monitor m         = new DatabaseTableDateMonitor();

        m.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
        m.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
        m.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
        m.setDomain( domain );
        m.setApplication( getApplication() );
        m.setTopic(e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue());
        m.setTarget( tableName );
        m.setExpectedValueString(expected);

        monitors.addElement(m);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create LATEST DATE monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the monitors for the database table row count
   *
   * @return A vector of DatabaseTableCountMonitor objects to check all the tables used by the global database
   */
  private Vector createDatabaseDateSiteDatatypeIdMonitors( )
  {
    try
    {
      Vector   monitors = new Vector();
      Vector   elements = getElements( XML_ELEMENT_TABLE_DATE_SITE_DATATYPE_ID );

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e         = (Element) elements.elementAt(i);
        String  target    = e.getAttribute( XML_ATTRIBUTE_TARGET ).getValue();
        String  expected  = e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue();
        String  domain    = getDomain();
        Monitor m         = new WxdbTableDateMonitor();

        m.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
        m.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
        m.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
        m.setDomain( domain );
        m.setApplication( getApplication() );
        m.setTopic(e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue());
        m.setTarget( target );
        m.setExpectedValueString(expected);

        monitors.addElement(m);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create SITE DATATYPE ID monitors", t );
      return new Vector();
    }
  }


  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    if(args.length != 1)
    {
      System.out.println("Usage:\n  java edu.ucar.rap.zudnik.factory.GlobalDatabaseMonitorFactory [xmlFile]");
      System.exit(0);
    }

    MonitorFactory factory = new GlobalDatabaseMonitorFactory();
    Vector monitors = null;

    factory.setXMLFile(args[0]);
    monitors = factory.createMonitors();

    for( int i = 0; i < monitors.size(); i++ )
    {
      Monitor m = (Monitor) monitors.elementAt(i);
      System.out.println( m.getTarget() + "\t" + m.getExpectedValue() );
    }
  }
}


