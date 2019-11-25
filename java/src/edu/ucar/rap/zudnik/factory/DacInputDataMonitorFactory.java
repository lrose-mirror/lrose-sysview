// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.Vector;
import java.util.Calendar;
import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.util.log.*;
import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.xml.sax.*;
import org.jdom2.*;

/**
 * Make all the monitors for the DAC input data
 *
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: DacInputDataMonitorFactory.java,v 1.10 2019/08/29 20:20:37 dumont Exp $
 */

public class DacInputDataMonitorFactory extends MonitorFactory
{
  /**
   * Create the DAC input data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  public Vector createMonitors()
  {
    try
    {
      Vector monitors       = new Vector();
      Vector monitorVectors = new Vector();
      Vector generics       = createGenericMonitors();
      Vector lightning      = createLightningDataMonitors();
      Vector mesowest       = createMesowestDataMonitors();
      Vector ldm            = createLdmDataMonitors();
      Vector gempak         = createGempakDataMonitors();
      Vector satellite      = createSatelliteDataMonitors();
      Vector eta            = createEtaDataMonitors();
      Vector avn            = createAvnDataMonitors();

      monitorVectors.addElement( generics );
      monitorVectors.addElement( lightning );
      monitorVectors.addElement( mesowest );
      monitorVectors.addElement( ldm );
      monitorVectors.addElement( gempak );
      monitorVectors.addElement( satellite );
      monitorVectors.addElement( eta );
      monitorVectors.addElement( avn );

      for( int i = 0; i < monitorVectors.size(); i++ )
      {
        Vector monitorList = (Vector) monitorVectors.elementAt(i);

        for( int j = 0; j < monitorList.size(); j++ )
        {
          monitors.addElement( monitorList.elementAt(j) );
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the LIGHTNING data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createLightningDataMonitors( )
  {
    try
    {
      Vector monitors = new Vector();
      Vector elements = getElements(  XML_ELEMENT_LIGHTNING );

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new WildCardFileDateMonitor();
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_TARGET ).getValue() );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue() );
        monitors.addElement( m );
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create lightning data monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the MESOWEST data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createMesowestDataMonitors( )
  {
    try
    {
      Vector monitors = new Vector();
      Vector elements = getElements(  XML_ELEMENT_MESOWEST );

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new WildCardFileDateMonitor();
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_TARGET ).getValue() );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue() );
        monitors.addElement( m );
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create mesowest data monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the LDM data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createLdmDataMonitors( )
  {
    try
    {
      Vector   monitors = new Vector();
      Vector   elements = getElements( XML_ELEMENT_LDM );
      String   yyyy     = getYYYY();
      String   mm       = getMM();
      String   dd       = getDD();

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new WildCardFileDateMonitor();
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_BASE_DIRECTORY ).getValue() + "/" + yyyy + mm + dd + "/ " + yyyy + mm + dd );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue() );
        monitors.addElement( m );
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create LDM monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the GemPak data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createGempakDataMonitors( )
  {
    try
    {
      Vector   monitors  = new Vector();
      Vector   elements  = getElements( XML_ELEMENT_GEMPAK );
      String   yyyy      = getYYYY();
      String   mm        = getMM();
      String   dd        = getDD();

      CompositeMonitor composite = new CompositeFileDateMonitor();
      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new WildCardFileDateMonitor();
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_BASE_DIRECTORY ).getValue() + "/ " + yyyy + mm + dd );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue() );
        composite.setDomain( getDomain() );
        composite.setApplication( getApplication() );
        composite.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        composite.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        composite.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        composite.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        composite.addMonitor( m );
      }

      monitors.addElement( composite );

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create GemPak monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the satellite data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createSatelliteDataMonitors( )
  {
    try
    {
      Vector           monitors                  = new Vector();
      Vector           elements                  = getElements( XML_ELEMENT_SATELLITE );
      CompositeMonitor satelliteCompositeMonitor = new CompositeFileDateMonitor();

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        Monitor m = new WildCardFileDateMonitor();
        satelliteCompositeMonitor.setDomain( getDomain() );
        satelliteCompositeMonitor.setApplication( getApplication() );
        satelliteCompositeMonitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        satelliteCompositeMonitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        satelliteCompositeMonitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        satelliteCompositeMonitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setDomain( getDomain() );
        m.setApplication( getApplication() );
        m.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        m.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        m.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        m.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        m.setTarget( e.getAttribute( XML_ATTRIBUTE_TARGET ).getValue() );
        m.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue() );
        satelliteCompositeMonitor.addMonitor( m );
      }

      monitors.addElement( satelliteCompositeMonitor );
      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create satellite data monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the ETA data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createEtaDataMonitors( )
  {
    try
    {
      Vector   monitors         = new Vector();
      Vector   elements         = getElements( XML_ELEMENT_ETA );
      boolean  isAvailableToday = false;
      Calendar now              = getCurrentTime();
      int      currentGMTHour   = now.get( Calendar.HOUR_OF_DAY );
      String   firewall;
      String   gateway;
      String   host;
      String   directory;
      String   topic;
      String   forecastCycle;
      int      expectedSize;
      int      maxHour;

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        /* find out the routing information */
        firewall = e.getAttribute(  XML_ATTRIBUTE_FIREWALL ).getValue();
        gateway  = e.getAttribute(  XML_ATTRIBUTE_GATEWAY ).getValue();
        host     = e.getAttribute(  XML_ATTRIBUTE_HOST ).getValue();

        /* find out which directory to look in */
        directory = e.getAttribute(  XML_ATTRIBUTE_DIRECTORY ).getValue();

        /* find out what the topic is */
        topic = e.getAttribute(  XML_ATTRIBUTE_TOPIC ).getValue();

        /* find out which forecast cycle this is */
        forecastCycle = e.getAttribute(  XML_ATTRIBUTE_FORECAST_CYCLE ).getValue();

        /* find the expected size for each file */
        expectedSize = Integer.parseInt( e.getAttribute(  XML_ATTRIBUTE_EXPECTED_SIZE ).getValue() );

        /* find out the max hour for each forecast cycle */
        maxHour = Integer.parseInt( e.getAttribute(  XML_ATTRIBUTE_MAX_HOUR ).getValue() );

        /* find out which data are available for today */
        if( currentGMTHour >= Integer.parseInt( e.getAttribute( XML_ATTRIBUTE_GMT_HOUR_AVAILABLE ).getValue() ) )
        {
          isAvailableToday = true;
        }
        else
        {
          isAvailableToday = false;
        }

        /* make the file monitors */
        for( int j = 0; j <= maxHour; j+=3 )
        {
          String  yyyy     = ( isAvailableToday ? getYYYY() : getYesterdayYYYY() );
          String  mm       = ( isAvailableToday ? getMM() : getYesterdayMM() );
          String  dd       = ( isAvailableToday ? getDD() : getYesterdayDD() );
          String  hh       = ( j < 10 ? "0" : "" ) + j;
          String  filename = yyyy + mm + dd + "_" + forecastCycle + "00_mesoEta_212_" + hh + ".grib";
          Monitor m        = new FileSizeMonitor();

          m.setDomain( getDomain() );
          m.setApplication( getApplication() );
          m.setTopic( topic );
          m.setFirewall( firewall );
          m.setGateway( gateway );
          m.setHost( host );
          m.setTarget( directory + "/" + filename );
          m.setExpectedValueString( "" + expectedSize );

          monitors.addElement( m );
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create ETA data monitors", t );
      return new Vector();
    }
  }


  /**
   * Create the AVN data monitors from the XML file
   *
   * @return A Vector of Monitor objects
   */
  private Vector createAvnDataMonitors( )
  {
    try
    {
      Vector monitors = new Vector();
      Vector elements = getElements( XML_ELEMENT_AVN );

      for( int i = 0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create AVN data monitors", t );
      return new Vector();
    }
  }


  public static void main( String[] args )
  {
    MonitorFactory factory = new DacInputDataMonitorFactory();

    if( args.length != 1 )
    {
      System.out.println( "Usage: \n  java edu.ucar.rap.zudnik.factory.DacInputDataMonitorFactory [xml_file]" );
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


