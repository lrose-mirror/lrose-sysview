// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.zudnik.Director;
import edu.ucar.rap.zudnik.output.*;
import edu.ucar.rap.zudnik.monitor.*;
import org.apache.xerces.parsers.*;
import edu.ucar.rap.util.log.*;
import org.jdom2.input.*;
import org.xml.sax.*;
import org.jdom2.*;
import java.util.*;

/**
 * Each application that needs monitoring will extend this class
 * and override the createMonitors method
 *
 *
 * @author David Hahn
 * @date Thu May 24 13:47:03 MDT 2001
 * @version $Id: MonitorFactory.java,v 1.20 2019/08/29 20:20:37 dumont Exp $
 */
public abstract class MonitorFactory extends Thread
{
  /**
   * XML Element Constants
   */
  public static final String XML_ELEMENT_ = "";
  public static final String XML_ELEMENT_APP_ERROR                   = "app_error";
  public static final String XML_ELEMENT_AVN                         = "avn";
  public static final String XML_ELEMENT_CRITICAL_TIME               = "critical_time";
  public static final String XML_ELEMENT_DISK                        = "disk";
  public static final String XML_ELEMENT_ETA                         = "eta";
  public static final String XML_ELEMENT_FACTORY                     = "factory";
  public static final String XML_ELEMENT_GEMPAK                      = "gempak";
  public static final String XML_ELEMENT_HEARTBEAT                   = "heartbeat";
  public static final String XML_ELEMENT_IMAGES                      = "images";
  public static final String XML_ELEMENT_LDM                         = "ldm";
  public static final String XML_ELEMENT_LIGHTNING                   = "lightning";
  public static final String XML_ELEMENT_MEDOC                       = "medoc";
  public static final String XML_ELEMENT_MESOWEST                    = "mesowest";
  public static final String XML_ELEMENT_MM5                         = "mm5";
  public static final String XML_ELEMENT_MONITOR                     = "monitor";
  public static final String XML_ELEMENT_PROCESS                     = "process";
  public static final String XML_ELEMENT_PROFILER                    = "profiler";
  public static final String XML_ELEMENT_RAWS                        = "raws";
  public static final String XML_ELEMENT_ROW_COUNT                   = "row_count";
  public static final String XML_ELEMENT_RTMS                        = "rtms";
  public static final String XML_ELEMENT_SAMS                        = "sams";
  public static final String XML_ELEMENT_SATELLITE                   = "satellite";
  public static final String XML_ELEMENT_TABLE_DATE                  = "table_date";
  public static final String XML_ELEMENT_TABLE_DATE_SITE_DATATYPE_ID = "table_date_site_datatype_id";
  public static final String XML_ELEMENT_WMO                         = "wmo";


  /**
   * XML Attribute Constants
   */
  public static final String XML_ATTRIBUTE_APPLICATION        = "application";
  public static final String XML_ATTRIBUTE_BASE_DIRECTORY     = "base_directory";
  public static final String XML_ATTRIBUTE_BEAT_PERIOD        = "beat_period";
  public static final String XML_ATTRIBUTE_CYCLE              = "cycle";
  public static final String XML_ATTRIBUTE_DIRECTORY          = "directory";
  public static final String XML_ATTRIBUTE_DIRECTORY_COUNT    = "directory_count";
  public static final String XML_ATTRIBUTE_DOMAIN             = "domain";
  public static final String XML_ATTRIBUTE_DOMAIN_PREFIX      = "domain_prefix";
  public static final String XML_ATTRIBUTE_EXPECTED_SIZE      = "expected_size";
  public static final String XML_ATTRIBUTE_EXPECTED_VALUE     = "expected_value";
  public static final String XML_ATTRIBUTE_FILE               = "file";
  public static final String XML_ATTRIBUTE_FILE_COUNT         = "file_count";
  public static final String XML_ATTRIBUTE_FILENAME           = "filename";
  public static final String XML_ATTRIBUTE_FIREWALL           = "firewall";
  public static final String XML_ATTRIBUTE_FORECAST_CYCLE     = "forecast_cycle";
  public static final String XML_ATTRIBUTE_GATEWAY            = "gateway";
  public static final String XML_ATTRIBUTE_GMT_HOUR_AVAILABLE = "gmt_hour_available";
  public static final String XML_ATTRIBUTE_HOST               = "host";
  public static final String XML_ATTRIBUTE_INCREMENT_SIZE     = "increment_size";
  public static final String XML_ATTRIBUTE_MAX_HOUR           = "max_hour";
  public static final String XML_ATTRIBUTE_MAX_TIME           = "max_time";
  public static final String XML_ATTRIBUTE_MINIMUM_COUNT      = "minimum_count";
  public static final String XML_ATTRIBUTE_MONITOR_TYPE       = "monitor_type";
  public static final String XML_ATTRIBUTE_NAME               = "name";
  public static final String XML_ATTRIBUTE_OFFSET             = "offset";
  public static final String XML_ATTRIBUTE_PARTITION          = "partition";
  public static final String XML_ATTRIBUTE_REALTIME_OFFSET    = "realtime_offset";
  public static final String XML_ATTRIBUTE_SIZE               = "size";
  public static final String XML_ATTRIBUTE_TABLE              = "table";
  public static final String XML_ATTRIBUTE_TARGET             = "target";
  public static final String XML_ATTRIBUTE_TOPIC              = "topic";
  public static final String XML_ATTRIBUTE_UPDATE_FREQ        = "update_freq";
  public static final String XML_ATTRIBUTE_WATCH_FILE         = "watch_file";


  /**
   * The RMI time out setting
   */
  protected int rmiTimeOut = Director.DEFAULT_RMI_TIME_OUT;


  /**
   * The XML document
   */
  protected Document xmlDocument;


  /**
   * The list of monitors
   */
  protected Vector monitors;


  /**
   * The output handler for monitors created in this factory
   */
  protected Output output;


  /**
   * The application name
   */
  protected String application;


  /**
   * The domain name
   */
  protected String domain;


  /**
   * Default constructor
   */
  public MonitorFactory( )
  { }


  /**
   * Constructor reads an XML config file
   */
  public MonitorFactory( String xmlFile )
  {
    setXMLFile( xmlFile );
  }


  /**
   * Initialize this factory with an XML Element
   *
   * @param The element from the XML file
   */
  public void init( Element e )
  {
    try
    {
      String  outputClassName        = e.getAttribute("outputClassName").getValue();
      String  xmlFile                = e.getAttribute("configFile").getValue();
      String  domain                 = e.getAttribute("domain").getValue();
      String  application            = e.getAttribute("application").getValue();
      List    outputMethods          = e.getChildren( "outputMethod" );

      rmiTimeOut = ( e.getAttribute("timeOut") == null ) ?
                      ( Director.DEFAULT_RMI_TIME_OUT ) :                                 // Use default if there is not one specified
                      ( Integer.parseInt( e.getAttribute("timeOut").getValue() ) );       // Use the time out from the XML file
      output = (Output) Class.forName( outputClassName ).newInstance();
      this.domain = domain;
      this.application = application;
      this.setXMLFile( xmlFile );

      /* add the optional method calls for the output class */
      for( int i = 0; i < outputMethods.size(); i++ )
      {
        String methodName = ((Element) outputMethods.get(i)).getAttribute("methodName").getValue();
        output.addMethodCall( methodName );
      }
    }
    catch( Throwable t )
    {
      Log.warning( "Could not initialize MonitorFactory.  Check the XML file.", t );
    }
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A Vector of Monitor objects to monitor an application
   */
  public abstract Vector createMonitors();


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createGenericMonitors()
  {
    try
    {
      Vector elements = getElements( XML_ELEMENT_MONITOR );
      Vector monitors = new Vector();

      for(int i=0; i < elements.size(); i++)
      {
        Element e = (Element) elements.elementAt(i);

        try
        {
          String      monitorType   = e.getAttribute( XML_ATTRIBUTE_MONITOR_TYPE ).getValue();
          String      firewall      = e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue();
          String      gateway       = e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue();
          String      host          = e.getAttribute( XML_ATTRIBUTE_HOST ).getValue();
          String      target        = e.getAttribute( XML_ATTRIBUTE_TARGET ).getValue();
          String      domain        = (e.getAttribute( XML_ATTRIBUTE_DOMAIN) == null) ? getDomain() : e.getAttribute( XML_ATTRIBUTE_DOMAIN ).getValue();
          String      application   = (e.getAttribute( XML_ATTRIBUTE_APPLICATION ) == null) ? getApplication() : e.getAttribute( XML_ATTRIBUTE_APPLICATION ).getValue();
          String      topic         = e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue();
          Monitor     m             = (Monitor) Class.forName(monitorType).newInstance();
          String      expectedValue = e.getAttribute( XML_ATTRIBUTE_EXPECTED_VALUE ).getValue();

          m.setFirewall( firewall );
          m.setGateway( gateway );
          m.setHost( host );
          m.setTarget( target );
          m.setDomain( domain );
          m.setApplication( application);
          m.setTopic( topic );
          m.setExpectedValueString( expectedValue );

          monitors.addElement( m );
        }
        catch( Throwable t )
        {
          Log.error("GenericMonitorFactory.createMonitors: Possible error in XML file", t);
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create GENERIC monitors", t );
      return new Vector();
    }
  }


  /**
   * Set the XML configuration file for this factory
   *
   * @param file The XML configuration file
   */
  public final void setXMLFile( String file )
  {
    try
    {
      DOMParser parser = new DOMParser();
      parser.parse( file );
      DOMBuilder builder = new DOMBuilder();
      xmlDocument = builder.build( parser.getDocument() );
    }
    catch( Throwable t )
    {
      Log.error( "readConfig()", t );
    }
  }


  /**
   * Get all the elements with the specified name
   *
   * @param name Get all the elements with this name
   * @return All a Vector of Element objects which match the specified name
   */
  public Vector getElements( String name )
  {
    Vector allElements      = getAllElements(new Vector(), xmlDocument.getRootElement());
    Vector specificElements = new Vector();

    for( int i = 0; i < allElements.size(); i++ )
    {
      Element e = (Element) allElements.elementAt(i);

      if( name.equals(e.getName()) )
        specificElements.addElement(e);
    }

    return specificElements;
  }


  /**
   * Get all the elements in the XML configuration file
   *
   * @param elementList This is passed in as an empty Vector, but this method is called recursively and fills up the Vector
   * @param rootElement This is the root element to start with
   * @return A list of all of the descendant elements of the root element
   */
  protected Vector getAllElements( Vector elementList, Element rootElement )
  {
    List l = rootElement.getChildren();

    for( int i = 0; i < l.size(); i++ )
    {
      Element child = (Element) l.get(i);

      elementList = getAllElements(elementList, child);

      elementList.addElement(child);
    }

    return elementList;
  }

  /**
   * Get the current time of day (GMT)
   *
   * @return The current GMT time
   */
  public static Calendar getCurrentTime()
  {
    return Calendar.getInstance(TimeZone.getTimeZone("GMT"), Locale.US);
  }


  /**
   * Get the 4-digit formatted year
   *
   * @return The 4-digit formatted year
   */
  public static String getYYYY( )
  {
    Calendar datetime = getCurrentTime();
    String   yyyy     = datetime.get( Calendar.YEAR ) + "";

    return yyyy;
  }


  /**
   * Get the 2-digit formatted month
   *
   * @return The 2-digit formatted month
   */
  public static String getMM( )
  {
    Calendar datetime = getCurrentTime();
    String   mm       = ( datetime.get( Calendar.MONTH ) + 1 < 10 ? "0" : "" ) + ( datetime.get( Calendar.MONTH ) + 1 );

    return mm;
  }


  /**
   * Get the 2-digit formatted day
   *
   * @return The 2-digit formatted day
   */
  public static String getDD( )
  {
    Calendar datetime = getCurrentTime();
    String   dd       = ( datetime.get( Calendar.DATE ) < 10 ? "0" : "" ) + datetime.get( Calendar.DATE );

    return dd;
  }


  /**
   * Get the 4-digit formatted year of yesterday's date
   *
   * @param The 4-digit formatted year
   */
  public static String getYesterdayYYYY( )
  {
    Calendar datetime = getCurrentTime();
    datetime.add( Calendar.HOUR_OF_DAY, -24 );
    String   yyyy     = datetime.get( Calendar.YEAR ) + "";

    return yyyy;
  }


  /**
   * Get the 2-digit formatted month of yesterday's date
   *
   * @return The 2-digit formatted month
   */
  public static String getYesterdayMM( )
  {
    Calendar datetime = getCurrentTime();
    datetime.add( Calendar.HOUR_OF_DAY, -24 );
    String   mm       = ( datetime.get( Calendar.MONTH ) + 1 < 10 ? "0" : "" ) + ( datetime.get( Calendar.MONTH ) + 1 );

    return mm;
  }


  /**
   * Get the 2-digit formatted day of yesterday's date
   *
   * @return The 2-digit formatted day
   */
  public static String getYesterdayDD( )
  {
    Calendar datetime = getCurrentTime();
    datetime.add( Calendar.HOUR_OF_DAY, -24 );
    String   dd       = ( datetime.get( Calendar.DATE ) < 10 ? "0" : "" ) + datetime.get( Calendar.DATE );

    return dd;
  }

  /**
   * Get the domain for this factory
   *
   * @return the domain value for this factory
   */
  public String getDomain()
  {
    return domain;
  }


  /**
   * Get the application for this factory
   *
   * @return The application value for this factory
   */
  public String getApplication()
  {
    return application;
  }


  /**
   * Get the RMI time out value
   *
   * @return The RMI time out period
   */
  public int getRMITimeOut( )
  {
    return rmiTimeOut;
  }


  /**
   * Get the list of monitors
   *
   * @return The list of monitors
   */
  public Vector getMonitors( )
  {
    if( monitors == null )
    {
      monitors = createMonitors();
    }

    return monitors;
  }


  /**
   * Get the output object for monitors created by this factory
   *
   * @return
   */
  public Output getOutput( )
  {
    return output;
  }


  /**
   * Create the monitors, check the monitors, and run the output on the monitors
   */
  public void run( )
  {
    try
    {
      Log.debug( getDomain() + " - " + getApplication() + " - creating monitors." );
      Vector monitors = createMonitors();
      Monitor m = null;

      Log.debug( getDomain() + " - " + getApplication() + " - checking monitors." );
      for( int i = 0; i < monitors.size(); i++ )
      {
        try
        {
          m = (Monitor) monitors.elementAt(i);
          m.sendOut();
        }
        catch( Throwable t )
        {
          Log.warning( "MonitorFactory.run(): Could not check monitor: " + m.getDomain() + "  " + m.getApplication() + "  " + m.getTopic(), t );
        }
      }

      Log.verbose( getDomain() + " - " + getApplication() + " - running output." );
      output.createOutput( monitors );
    }
    catch( Throwable t )
    {
      Log.error( "Could not run this MonitorFactory", t );
    }
  }
}


