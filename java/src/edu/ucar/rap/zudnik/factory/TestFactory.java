// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:54 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.Vector;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.xml.sax.*;
import org.jdom2.*;

/**
 * Test the factories
 *
 * @author David Hahn
 * @date Wed May 30 15:59:12 MDT 2001
 * @version $Id: TestFactory.java,v 1.13 2019/08/29 20:20:37 dumont Exp $
 */
public class TestFactory extends MonitorFactory
{
  /**
   * Default constructor
   */
  public TestFactory( )
  {
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    Vector elements = getElements( XML_ELEMENT_MONITOR );
    Vector monitors = new Vector();

    Monitor one = new FileSizeMonitor( );
    one.setDomain( getDomain() );
    one.setApplication( getApplication() );
    one.setTopic( "test_topic" );
    one.setFirewall( "" );
    one.setGateway( "" );
    one.setHost( "4dwx-ingest-wsmr.rap.ucar.edu" );
    one.setTarget( "/tmp/one" );
    one.setExpectedValue(new Long (20));

    Monitor two = new FileSizeMonitor( );
    two.setDomain( getDomain() );
    two.setApplication( getApplication() );
    two.setTopic( "test_topic" );
    two.setFirewall( "" );
    two.setGateway( "" );
    two.setHost( "4dwx-ingest-wsmr.rap.ucar.edu" );
    two.setTarget( "/tmp/two" );
    two.setExpectedValue(new Long (25));

    Monitor three = new FileSizeMonitor( );
    three.setDomain( getDomain() );
    three.setApplication( getApplication() );
    three.setTopic( "test_topic" );
    three.setFirewall( "" );
    three.setGateway( "" );
    three.setHost( "4dwx-ingest-wsmr.rap.ucar.edu" );
    three.setTarget( "/tmp/three" );
    three.setExpectedValue(new Long (30));

    Monitor four = new FileSizeMonitor( );
    four.setDomain( getDomain() );
    four.setApplication( getApplication() );
    four.setTopic( "test_topic" );
    four.setFirewall( "" );
    four.setGateway( "" );
    four.setHost( "4dwx-ingest-wsmr.rap.ucar.edu" );
    four.setTarget( "/tmp/four" );
    four.setExpectedValue(new Long (35));

    CompositeMonitor cfsMonitor = new CompositeFileSizeMonitor( );
    cfsMonitor.setDomain( getDomain() );
    cfsMonitor.setApplication( getApplication() );
    cfsMonitor.setTopic( "test_topic" );
    cfsMonitor.setFirewall( "" );
    cfsMonitor.setGateway( "" );
    cfsMonitor.setHost( "4dwx-ingest-wsmr.rap.ucar.edu" );
    cfsMonitor.setTarget( "Composite" );
    cfsMonitor.addMonitor( one );
    cfsMonitor.addMonitor( two );
    cfsMonitor.addMonitor( three );
    cfsMonitor.addMonitor( four );
    monitors.addElement( cfsMonitor );

    Monitor m = new DatabaseTableCountMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "wxdb_global.surface_data" );
    m.setExpectedValueString( "50" );
    monitors.addElement( m );

    m = new DatabaseTableDateMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "wxdb_global.surface_data" );
    m.setExpectedValueString( "3600" );
    monitors.addElement( m );

    m = new LinuxDiskMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "/home" );
    m.setExpectedValueString( "50" );
    monitors.addElement( m );

    m = new FileDateMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "/tmp/one" );
    m.setExpectedValueString( "300" );
    monitors.addElement( m );

    m = new FTPMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "caffeine.rap.ucar.edu" );
    m.setExpectedValueString( "true" );
    monitors.addElement( m );

    m = new LinuxMaxTimeProcessMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "httpd" );
    m.setExpectedValueString( "7200" );
    monitors.addElement( m );

    m = new LinuxMemoryMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "" );
    m.setExpectedValueString( "10" );
    monitors.addElement( m );

    m = new LinuxNfsMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "4dwx-fido-wsmr /raid" );
    m.setExpectedValueString( "true" );
    monitors.addElement( m );

    m = new LinuxProcessMaxCountMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "mysqld" );
    m.setExpectedValueString( "5" );
    monitors.addElement( m );

    m = new LinuxProcessRunningMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "crond" );
    m.setExpectedValueString( "true" );
    monitors.addElement( m );

    m = new LinuxSwapMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "" );
    m.setExpectedValueString( "10" );
    monitors.addElement( m );

    m = new LinuxSystemLoadMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "" );
    m.setExpectedValueString( "7" );
    monitors.addElement( m );

    m = new PingMonitor();
    m.setDomain( getDomain() );
    m.setApplication( getApplication() );
    m.setTopic( "test_topic" );
    m.setFirewall( "" );
    m.setGateway( "" );
    m.setHost("4dwx-ingest-wsmr.rap.ucar.edu");
    m.setTarget( "atec-server.rap.ucar.edu" );
    m.setExpectedValueString( "true" );
    monitors.addElement( m );

    return monitors;
  }


  /**
   *
   */
  public static void main(String[] args)
  {
    MonitorFactory testMonitorFactory = new TestFactory();
    Vector         monitors           = null;

    monitors = testMonitorFactory.createMonitors();

    for(int i=0; i < monitors.size(); i++)
    {
      Monitor m = (Monitor) monitors.elementAt(i);

      m.sendOut();
      System.out.println(m + " value: " + m.valueToString());
    }
  }
}


