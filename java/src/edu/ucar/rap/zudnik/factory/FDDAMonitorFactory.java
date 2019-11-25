// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.zudnik.monitor.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import java.util.*;
import java.rmi.*;

import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.jdom2.*;

import edu.ucar.rap.zudnik.command.ZudnikMsgConst;


/**
 * Make all the monitors for the RT-FDDA system
 *
 *
 * @author David Hahn
 * @date Mon Jun 2 12:04:52 MDT 2001
 * @version $Id: FDDAMonitorFactory.java,v 1.38 2019/08/29 20:20:37 dumont Exp $
 */
public class FDDAMonitorFactory extends MonitorFactory
{
  /**
   * Constant value for the cluster not responding to critical int request
   */
  protected static final int CLUSTER_NOT_RESPONDING_TO_CRITICAL_INT_REQUEST = -4;


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    try
    {
      Vector   generic = createGenericMonitors();
      Vector   host    = getHostMonitors();
      Vector   input   = getInputDataMonitors();
      Vector   output  = getOutputDataMonitors();
      Vector   medoc   = getMedocDataMonitors();
      Vector   images  = getImageDataMonitors();
      Vector   eta     = getEtaDataMonitors();

      /* add the generic monitors */
      for( int i = 0; i < generic.size(); i++ )
      {
        output.addElement( generic.elementAt(i) );
      }

      /* add the host monitors */
      for( int i = 0; i < host.size(); i++ )
      {
        output.addElement( host.elementAt(i) );
      }

      /* add the input data monitors */
      for( int i = 0; i < input.size(); i++ )
      {
        output.addElement( input.elementAt(i) );
      }

      /* add the medoc data monitors */
      for( int i = 0 ; i < medoc.size(); i++ )
      {
        output.addElement( medoc.elementAt(i) );
      }

      /* add the image data monitors */
      for( int i = 0; i < images.size(); i++ )
      {
        output.addElement( images.elementAt(i) );
      }

      /* add the eta data monitors */
      for( int i = 0; i < eta.size(); i++ )
      {
        output.addElement( eta.elementAt(i) );
      }

      return output;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create RT-FDDA monitors", t );
      return new Vector();
    }
  }


  /**
   * Get the monitors defined in the host section (process elements named load, disk, and process)
   *
   * @return The monitor created from the XML configuration
   */
  public Vector getHostMonitors( )
  {
    try
    {
      Vector diskElements    = getElements( XML_ELEMENT_DISK );
      Vector processElements = getElements( XML_ELEMENT_PROCESS );
      Vector monitors        = new Vector();

      /* get the disk monitors */
      for( int i = 0; i < diskElements.size(); i++ )
      {
        Element e = (Element) diskElements.elementAt(i);
        Monitor m = new LinuxDiskMonitor( );

        m.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
        m.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
        m.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
        m.setApplication(getApplication());
        m.setDomain(getDomain());
        m.setTopic(e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue());
        m.setTarget(e.getAttribute( XML_ATTRIBUTE_PARTITION ).getValue());
        m.setExpectedValueString( "90" );

        monitors.addElement(m);
      }

      /* get the process monitors */
      for( int i = 0; i < processElements.size(); i++ )
      {
        Element e = (Element) processElements.elementAt(i);
        Monitor m = new LinuxMaxTimeProcessMonitor();

        m.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
        m.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
        m.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
        m.setDomain(getDomain());
        m.setApplication(getApplication());
        m.setTopic(e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue());
        m.setTarget(e.getAttribute( XML_ATTRIBUTE_NAME ).getValue());
        m.setExpectedValueString(e.getAttribute( XML_ATTRIBUTE_MAX_TIME ).getValue());

        monitors.addElement(m);
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create HOST monitors", t );
      return new Vector();
    }
  }


  /**
   * Create a size monitor with the XML element (element must have realtime_offset, update_freq, and increment_size)
   *
   * @param xmlElement The element from the XML config file
   * @param topic The topic String for the monitor
   * @param file The name of the file (or in Monitor terms, the target)
   * @param fileTimeExistence Number of seconds since the file was created
   *
   * @return A file size monitor
   */
  protected Monitor createSizeMonitor( Element xmlElement, String file, long fileTimeExistence )
  {
    Monitor size            = new FileSizeMonitor();
    Element e               = xmlElement;
    String  topic           = e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue();
    long    realtimeOffset  = new Integer(e.getAttribute( XML_ATTRIBUTE_REALTIME_OFFSET ).getValue()).intValue();
    long    updateFrequency = new Integer(e.getAttribute( XML_ATTRIBUTE_UPDATE_FREQ ).getValue()).intValue();
    long    incrementSize   = new Integer(e.getAttribute( XML_ATTRIBUTE_INCREMENT_SIZE ).getValue()).intValue();

    /* calculate the expected size */
    long expectedSize = ((fileTimeExistence / updateFrequency) + 1) * incrementSize;

    /* set the monitor parameters */
    size.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
    size.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
    size.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
    size.setDomain(getDomain());
    size.setApplication(getApplication());
    size.setTopic(topic);
    size.setTarget( file );
    size.setExpectedValueString(expectedSize+"");

    return size;
  }


  /**
   * Create a date monitor with the XML element (element must have realtime_offset and update_freq)
   *
   * @param xmlElement The element from the XML config file
   * @param topic The topic String for the monitor
   * @param file The name of the file (or in Monitor terms, the target)
   * @param fileCreationTime Number of seconds since 1970-Jan-01 00:00:00 GMT until the file was created
   *
   * @return A file date monitor
   */
  protected Monitor createDateMonitor( Element xmlElement, String file, long fileCreationTime, long fileTimeExistence )
  {
    Monitor time            = new FileDateMonitor();
    Element e               = xmlElement;
    String  topic           = e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue();
    long    realtimeOffset  = new Integer(e.getAttribute( XML_ATTRIBUTE_REALTIME_OFFSET ).getValue()).intValue();
    long    updateFrequency = new Integer(e.getAttribute( XML_ATTRIBUTE_UPDATE_FREQ ).getValue()).intValue();

    /* calculate the expected date and time */
    long expectedDate = fileCreationTime + ((fileTimeExistence / updateFrequency) * updateFrequency);

    /* set the monitor parameters */
    time.setFirewall(e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue());
    time.setGateway(e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue());
    time.setHost(e.getAttribute( XML_ATTRIBUTE_HOST ).getValue());
    time.setDomain(getDomain());
    time.setApplication(getApplication());
    time.setTopic(topic);
    time.setTarget( file );
    time.setExpectedValueString( (new Date().getTime() - (expectedDate * 1000)) + "");

    return time;
  }


  /**
   * Get the input data monitors
   *
   * @return A Vector of Monitor objects which describe the input data set
   */
  public Vector getInputDataMonitors( )
  {
    try
    {
      Vector   monitors  = new Vector();
      Vector   sams      = getElements( XML_ELEMENT_SAMS );
      Vector   rtms      = getElements( XML_ELEMENT_RTMS );
      Vector   raws      = getElements( XML_ELEMENT_RAWS );
      Vector   wmo       = getElements( XML_ELEMENT_WMO );
      Vector   profiler  = getElements( XML_ELEMENT_PROFILER );
      Vector   satellite = getElements( XML_ELEMENT_SATELLITE );

      /* sams */
      for( int i = 0; i < sams.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) sams.elementAt(i);
        long     realtimeOffset = new Long(e.getAttribute("realtime_offset").getValue()).longValue();

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add(Calendar.SECOND, (int) (0 - realtimeOffset));

        /* create the file name */
        String yy    = (date.get(Calendar.YEAR) % 100 < 10 ? "0" : "") + (date.get(Calendar.YEAR) % 100);
        String mm    = (date.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (date.get(Calendar.MONTH) + 1);
        String dd    = (date.get(Calendar.DATE) < 10 ? "0" : "") + date.get(Calendar.DATE);
        String file  = e.getAttribute("directory").getValue() + "/sams." + yy + mm + dd + ".000000.cdf";

        /* calculate the number of seconds that the file has been around (sams is a daily file) */
        long fileTimeExistence = (date.get(Calendar.HOUR_OF_DAY) * 3600) + (date.get(Calendar.MINUTE) * 60) + date.get(Calendar.SECOND);
        long fileCreationTime  = (date.getTime().getTime() / 1000) - fileTimeExistence;

        /* add the monitors to the list */
        monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
        monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
      }

      /* rtms */
      for( int i = 0; i < rtms.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) rtms.elementAt(i);
        long     realtimeOffset = new Long(e.getAttribute("realtime_offset").getValue()).longValue();

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add(Calendar.SECOND, (int) (0 - realtimeOffset));

        /* create the file name */
        String yy    = (date.get(Calendar.YEAR) % 100 < 10 ? "0" : "") + (date.get(Calendar.YEAR) % 100);
        String mm    = (date.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (date.get(Calendar.MONTH) + 1);
        String dd    = (date.get(Calendar.DATE) < 10 ? "0" : "") + date.get(Calendar.DATE);
        String file  = e.getAttribute("directory").getValue() + "/rtms." + yy + mm + dd + ".000000.cdf";

        /* calculate the number of seconds that the file has been around (rtms is a daily file) */
        long fileTimeExistence = (date.get(Calendar.HOUR_OF_DAY) * 3600) + (date.get(Calendar.MINUTE) * 60) + date.get(Calendar.SECOND);
        long fileCreationTime  = (date.getTime().getTime() / 1000) - fileTimeExistence;

        /* add the monitors to the list */
        monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
        monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
      }

      /* raws */
      for( int i = 0; i < raws.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) raws.elementAt(i);
        long     realtimeOffset = new Long(e.getAttribute("realtime_offset").getValue()).longValue();

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add(Calendar.SECOND, (int) (0 - realtimeOffset));

        /* create the file name */
        String yy    = (date.get(Calendar.YEAR) % 100 < 10 ? "0" : "") + (date.get(Calendar.YEAR) % 100);
        String mm    = (date.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (date.get(Calendar.MONTH) + 1);
        String dd    = (date.get(Calendar.DATE) < 10 ? "0" : "") + date.get(Calendar.DATE);
        String hh    = (date.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + date.get(Calendar.HOUR_OF_DAY);
        String file  = e.getAttribute("directory").getValue() + "/" + yy + mm + dd + hh + "_sflist_all.utah";

        /* calculate the number of seconds that the file has been around (raws is an hourly file) */
        long fileTimeExistence = (date.get(Calendar.MINUTE) * 60) + date.get(Calendar.SECOND);
        long fileCreationTime  = (date.getTime().getTime() / 1000) - fileTimeExistence;

        /* add the monitors to the list */
        monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
        monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
      }

      /* wmo */
      for( int i = 0; i < wmo.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) wmo.elementAt(i);
        long     realtimeOffset = new Long(e.getAttribute("realtime_offset").getValue()).longValue();

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add(Calendar.SECOND, (int) (0 - realtimeOffset));

        /* create the file name */
        String yyyy  = (date.get(Calendar.YEAR) < 10 ? "0" : "") + date.get(Calendar.YEAR);
        String mm    = (date.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (date.get(Calendar.MONTH) + 1);
        String dd    = (date.get(Calendar.DATE) < 10 ? "0" : "") + date.get(Calendar.DATE);
        String hh    = (date.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + date.get(Calendar.HOUR_OF_DAY);
        String file  = e.getAttribute("directory").getValue() + "/" + yyyy + mm + dd + hh + "_sao.wmo";

        /* calculate the number of seconds that the file has been around (wmo is an hourly file) */
        long fileTimeExistence = (date.get(Calendar.MINUTE) * 60) + date.get(Calendar.SECOND);
        long fileCreationTime  = (date.getTime().getTime() / 1000) - fileTimeExistence;

        /* add the monitors to the list */
        monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
        monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
      }

      /* profiler */
      for( int i = 0; i < profiler.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) profiler.elementAt(i);
        long     realtimeOffset = new Long(e.getAttribute("realtime_offset").getValue()).longValue();
        String   profilerType   = (e.getAttribute("profiler_type") == null) ? "W" : e.getAttribute("profiler_type").getValue();

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add(Calendar.SECOND, (int) (0 - realtimeOffset));

        /* create the file name */
        String yy     = (date.get(Calendar.YEAR) % 100 < 10 ? "0" : "") + (date.get(Calendar.YEAR) % 100);
        String julian = (date.get(Calendar.DAY_OF_YEAR) < 10 ? "00" : (date.get(Calendar.DAY_OF_YEAR) < 100 ? "0" : "")) + date.get(Calendar.DAY_OF_YEAR);
        String file   = e.getAttribute("directory").getValue() + "/" + profilerType + yy + julian + ".CNS";

        /* calculate the number of seconds that the file has been around (profiler is a daily file) */
        long fileTimeExistence = (date.get(Calendar.HOUR_OF_DAY) * 3600) + (date.get(Calendar.MINUTE) * 60) + date.get(Calendar.SECOND);
        long fileCreationTime  = (date.getTime().getTime() / 1000) - fileTimeExistence;

        /* add the monitors to the list */
        monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
        monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
      }


      /* satellite winds */
      CompositeMonitor satelliteSizeCompositeMonitor = new CompositeFileSizeMonitor();
      for( int i = 0; i < satellite.size(); i++ )
      {
        Calendar date           = getCurrentTime();
        Element  e              = (Element) satellite.elementAt( i );
        long     realtimeOffset = new Long( e.getAttribute( "realtime_offset" ).getValue( ) ).longValue( );

        /* adjust the current time, with the dataset delay (realtime_offset) */
        date.add( Calendar.SECOND, (int) ( 0 - realtimeOffset ) );

        /* create the file name */
        int    hour = ( date.get( Calendar.HOUR_OF_DAY ) / 3 ) * 3 + 1;
        String yy   = ( date.get( Calendar.YEAR ) % 100 < 10 ? "0" : "" ) + ( date.get( Calendar.YEAR ) % 100 );
        String mm   = ( date.get( Calendar.MONTH ) + 1 < 10 ? "0" : "" ) + ( date.get( Calendar.MONTH ) + 1 );
        String dd   = ( date.get( Calendar.DATE ) < 10 ? "0" : "" ) + date.get( Calendar.DATE );
        String hh   = ( hour < 10 ? "0" : "") + hour;
        String file = e.getAttribute( "directory" ).getValue( ) + "/" + "W" + yy + mm + dd + hh + "30.wv";

        /* calculate the number of seconds that the file has been around (satellite is every three hours) */
        long fileTimeExistence = ( ( date.get( Calendar.HOUR_OF_DAY ) - hour ) * 3600 ) + ( date.get( Calendar.MINUTE ) * 60 ) + date.get( Calendar.SECOND );
        long fileCreationTime  = ( date.getTime().getTime() / 1000 ) - fileTimeExistence;

        /* add the monitors to the composite monitor */
        satelliteSizeCompositeMonitor.addMonitor( createSizeMonitor( e, file, fileTimeExistence ) );
        satelliteSizeCompositeMonitor.setDomain( getDomain() );
        satelliteSizeCompositeMonitor.setApplication( getApplication() );
        satelliteSizeCompositeMonitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
        satelliteSizeCompositeMonitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
        satelliteSizeCompositeMonitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
        satelliteSizeCompositeMonitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
        //monitors.addElement( createSizeMonitor( e, file, fileTimeExistence ) );
        //monitors.addElement( createDateMonitor( e, file, fileCreationTime, fileTimeExistence ) );
      }
      monitors.addElement( satelliteSizeCompositeMonitor );

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create RT-FDDA INPUT data monitors", t );
      return new Vector();
    }
  }


  /**
   * Get the ETA data monitors
   */
  public Vector getEtaDataMonitors( )
  {
    try
    {
      Vector   monitors    = new Vector();
      Vector   eta         = getElements( XML_ELEMENT_ETA );
      Calendar currentTime = getCurrentTime();
      Calendar yesterday   = getCurrentTime();  yesterday.add( Calendar.DATE, -1 );
      String   todayYY     = ((currentTime.get(Calendar.YEAR) % 100) < 10 ? "0" : "") + (currentTime.get(Calendar.YEAR) % 100);
      String   todayMM     = ((currentTime.get(Calendar.MONTH) + 1) < 10 ? "0" : "") + (currentTime.get(Calendar.MONTH) + 1);
      String   todayDD     = ((currentTime.get(Calendar.DATE) < 10) ? "0" : "") + (currentTime.get(Calendar.DATE));
      String   yesterdayYY = ((yesterday.get(Calendar.YEAR) % 100) < 10 ? "0" : "") + (yesterday.get(Calendar.YEAR) % 100);
      String   yesterdayMM = ((yesterday.get(Calendar.MONTH) + 1) < 10 ? "0" : "") + (yesterday.get(Calendar.MONTH) + 1);
      String   yesterdayDD = ((yesterday.get(Calendar.DATE) < 10) ? "0" : "") + (yesterday.get(Calendar.DATE));

      for( int i = 0; i < eta.size(); i++ )
      {
        Element  e         = (Element) eta.elementAt(i);
        boolean  eta00Z    = currentTime.get( Calendar.HOUR_OF_DAY ) >= Integer.parseInt( e.getAttribute("arrival_hour_00z").getValue() );
        boolean  eta12Z    = currentTime.get( Calendar.HOUR_OF_DAY ) >= Integer.parseInt( e.getAttribute("arrival_hour_12z").getValue() );
        String   directory = e.getAttribute("directory").getValue();

        if( eta00Z ) /* if today's 0Z ETA has arrived */
        {
          String HH = "00";
          for( int j = 0; j <= 48; j+=3 )
          {
            String  hh      = (j < 10 ? "0" : "") + j;
            Monitor monitor = new FileSizeMonitor();

            monitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
            monitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
            monitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
            monitor.setTarget( directory + "/eta.T" + HH + "Z.AWIP3D" + hh + ".tm00." + todayYY + todayMM + todayDD + HH );
            monitor.setDomain( getDomain() );
            monitor.setApplication( getApplication() );
            monitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
            monitor.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue() );

            monitors.addElement( monitor );
          }
        }
        else /* Look at yesterday's 0Z ETA */
        {
          String HH = "00";
          for( int j = 0; j <= 48; j+=3 )
          {
            String  hh      = (j < 10 ? "0" : "") + j;
            Monitor monitor = new FileSizeMonitor();

            monitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
            monitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
            monitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
            monitor.setTarget( directory + "/eta.T" + HH + "Z.AWIP3D" + hh + ".tm00." + yesterdayYY + yesterdayMM + yesterdayDD + HH );
            monitor.setDomain( getDomain() );
            monitor.setApplication( getApplication() );
            monitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
            monitor.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue() );

            monitors.addElement( monitor );
          }
        }

        if( eta12Z ) /* if today's 12Z ETA has arrived */
        {
          String HH = "12";
          for( int j = 0; j <= 48; j+=3 )
          {
            String  hh      = (j < 10 ? "0" : "") + j;
            Monitor monitor = new FileSizeMonitor();

            monitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
            monitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
            monitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
            monitor.setTarget( directory + "/eta.T" + HH + "Z.AWIP3D" + hh + ".tm00." + todayYY + todayMM + todayDD + HH );
            monitor.setDomain( getDomain() );
            monitor.setApplication( getApplication() );
            monitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
            monitor.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue() );

            monitors.addElement( monitor );
          }
        }
        else /* Look at yesterday's 12Z ETA */
        {
          String HH = "12";
          for( int j = 0; j <= 48; j+=3 )
          {
            String  hh      = (j < 10 ? "0" : "") + j;
            Monitor monitor = new FileSizeMonitor();

            monitor.setFirewall( e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue() );
            monitor.setGateway( e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue() );
            monitor.setHost( e.getAttribute( XML_ATTRIBUTE_HOST ).getValue() );
            monitor.setTarget( directory + "/eta.T" + HH + "Z.AWIP3D" + hh + ".tm00." + yesterdayYY + yesterdayMM + yesterdayDD + HH );
            monitor.setDomain( getDomain() );
            monitor.setApplication( getApplication() );
            monitor.setTopic( e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue() );
            monitor.setExpectedValueString( e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue() );

            monitors.addElement( monitor );
          }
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
   * Get the MM5 output data monitors
   *
   * @return Output data monitors
   */
  public Vector getOutputDataMonitors( )
  {
    try
    {
      Vector   monitors        = new Vector();
      Vector   mm5             = getElements( XML_ELEMENT_MM5 );
      Vector   critical        = getElements( XML_ELEMENT_CRITICAL_TIME );
      Element  criticalElement = (Element) critical.elementAt(0);
      String   criticalFile    = criticalElement.getAttribute( XML_ATTRIBUTE_FILENAME ).getValue();
      String   criticalHost    = criticalElement.getAttribute( XML_ATTRIBUTE_HOST ).getValue();
      String   cycle           = getLastCycle(getCurrentTime());
      int      criticalOffset  = Integer.parseInt(((Element)critical.elementAt(0)).getAttribute( XML_ATTRIBUTE_OFFSET ).getValue());
      int      criticalInt     = getCriticalTime(criticalHost, criticalFile);
      String   criticalTime1   = null;
      String   criticalTime2   = null;

      /* if the cluster is not responding, do not try to check anything */
      if( criticalInt == CLUSTER_NOT_RESPONDING_TO_CRITICAL_INT_REQUEST )
      {
        Log.error( "Cluster is not responding to critical time request: " + criticalHost, null );
        return new Vector();
      }

      /* adjust the critical time */
      if( getCurrentTime().getTime().getTime() > getLastCyclePlus(criticalOffset).getTime().getTime() )
        criticalInt--;

      /* create the critical time strings */
      if( criticalInt != 0 )
      {
        criticalTime1 = "_" + (criticalInt < 10 ? "00" : (criticalInt < 100 ? "0" : "")) + criticalInt;
        criticalTime2 = "_" + ((criticalInt+1) < 10 ? "00" : ((criticalInt+1) < 100 ? "0" : "")) + (criticalInt+1);
      }
      else
      {
        criticalTime1 = "";
        criticalTime2 = "_001";
      }

      /* mm5 */
      for( int i = 0; i < mm5.size(); i++ )
      {
        Element e              = (Element) mm5.elementAt(i);
        int     realtimeOffset = Integer.parseInt(e.getAttribute("realtime_offset").getValue());

        /* RT-FDDA final analysis output */
        if( (getCurrentTime().getTime().getTime() > getLastCyclePlus(realtimeOffset).getTime().getTime()) &&  // current time is later than the time the file should appear
            (getCurrentTime().getTime().getTime() < getLastCyclePlus(realtimeOffset + 1200).getTime().getTime()) && // current time is earlier than the time when the temp file will disappear
            (e.getAttribute("cycle").getValue().equals("FINAL")))  // this is the final analysis cycle
        {
          /* create the file name for the final analysis */
          String directory = e.getAttribute("directory").getValue();
          String domain    = e.getAttribute("domain").getValue();
          String file      = directory + "/" + cycle + "/MM5_F/" + "MMOUT_DOMAIN" + domain + criticalTime1;

          /* calculate the time that the files have existed */
          long fileTimeExistence = ((getCurrentTime().getTime().getTime() - getLastCyclePlus(0).getTime().getTime()) / 1000) - realtimeOffset;
          long fileCreationTime  = (getCurrentTime().getTime().getTime() / 1000) - fileTimeExistence;

          /* limit the predicted size when the file stops updating */
          if( fileTimeExistence > Integer.parseInt(e.getAttribute("update_freq").getValue()) * 3 )
              fileTimeExistence = Integer.parseInt(e.getAttribute("update_freq").getValue()) * 3;

          /* add the monitors to the list */
          monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
          monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
        }

        /* RT-FDDA preliminary and forecast output */
        if( (getCurrentTime().getTime().getTime() > getLastCyclePlus(realtimeOffset).getTime().getTime()) &&  // current time is later than the time the file should appear
            (getCurrentTime().getTime().getTime() < getLastCyclePlus(realtimeOffset + 1200).getTime().getTime()) && // current time is earlier than the time the temp file will disappear
            (e.getAttribute("cycle").getValue().equals("PRELIM")))  // this is the preliminary/forecast cycle
        {
          /* create the file name for the final analysis */
          String directory = e.getAttribute("directory").getValue();
          String domain    = e.getAttribute("domain").getValue();
          String file      = directory + "/" + cycle + "/MM5_P/" + "MMOUT_DOMAIN" + domain + criticalTime2;

          /* calculate the time that the files have existed */
          long fileTimeExistence = ((getCurrentTime().getTime().getTime() - getLastCyclePlus(0).getTime().getTime()) / 1000) - realtimeOffset;
          long fileCreationTime  = (getCurrentTime().getTime().getTime() / 1000) - fileTimeExistence;

          /* limit the predicted size when the file stops updating */
          if( fileTimeExistence > Integer.parseInt(e.getAttribute("update_freq").getValue()) * 12 )
              fileTimeExistence = Integer.parseInt(e.getAttribute("update_freq").getValue()) * 12;

          /* add the monitors to the list */
          monitors.addElement(createSizeMonitor(e, file, fileTimeExistence));
          monitors.addElement(createDateMonitor(e, file, fileCreationTime, fileTimeExistence));
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create RT-FDDA OUTPUT data monitors", t );
      return new Vector();
    }
  }


  /**
   * Get the medoc data monitors
   *
   * @return A vector of monitors for the medoc files on *-server
   */
  public Vector getMedocDataMonitors( )
  {
    try
    {
      Vector   monitors       = new Vector();
      Calendar currentTime    = getCurrentTime();
      Calendar lastCycleTime  = getLastCyclePlus(0);
      int      elapsedTime    = (int) (currentTime.getTime().getTime() - lastCycleTime.getTime().getTime()) / 1000;
      Vector   medoc          = getElements( XML_ELEMENT_MEDOC );

      /* create the medoc file size monitors */
      for( int i = 0; i < medoc.size(); i++ )
      {
        Element  e            = (Element) medoc.elementAt(i);
        int      offset       = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_REALTIME_OFFSET ).getValue());
        int      update       = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_UPDATE_FREQ ).getValue());
        int      maxFileCount = Integer.parseInt(e.getAttribute( XML_ATTRIBUTE_FILE_COUNT ).getValue());
        int      fileCount    = Math.max(0, Math.min((elapsedTime - offset) / update + 1, maxFileCount));
        String   firewall     = e.getAttribute( XML_ATTRIBUTE_FIREWALL ).getValue();
        String   gateway      = e.getAttribute( XML_ATTRIBUTE_GATEWAY ).getValue();
        String   host         = e.getAttribute( XML_ATTRIBUTE_HOST ).getValue();
        String   topic        = e.getAttribute( XML_ATTRIBUTE_TOPIC ).getValue();
        String   directory    = e.getAttribute( XML_ATTRIBUTE_DIRECTORY ).getValue();
        String   cycleType    = e.getAttribute( XML_ATTRIBUTE_CYCLE ).getValue();
        String   expected     = e.getAttribute( XML_ATTRIBUTE_SIZE ).getValue();
        String   domainPrefix = e.getAttribute( XML_ATTRIBUTE_DOMAIN_PREFIX ).getValue();

        lastCycleTime = getLastCyclePlus(0);
        if( cycleType.equals("final") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, -3);
        if( cycleType.equals("prelim") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 0);
        if( cycleType.equals("fcst") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 3);

        /* create a monitor for each file that should be there */
        for( int j = 0; j < fileCount; j++ )
        {
          String   yyyy = "" + lastCycleTime.get(Calendar.YEAR);
          String   mm   = (lastCycleTime.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (lastCycleTime.get(Calendar.MONTH) + 1);
          String   dd   = (lastCycleTime.get(Calendar.DAY_OF_MONTH) < 10 ? "0" : "") + lastCycleTime.get(Calendar.DAY_OF_MONTH);
          String   hh   = (lastCycleTime.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + lastCycleTime.get(Calendar.HOUR_OF_DAY);
          String   file = directory + "/" + domainPrefix + yyyy + mm + dd + hh + "00." + cycleType + ".fmt.gz";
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
          m.setTarget( file );
          m.setExpectedValueString(expected);

          /* add the monitor to the list */
          monitors.addElement(m);
        }
      }

      return monitors;
    }
    catch( Throwable t )
    {
      Log.error( "Could not create MEDOC data monitors", t );
      return new Vector();
    }
  }


  /**
   * Get the image data monitors
   *
   * @return A vector of image data monitors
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
          m.setTarget( file );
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



//
//   This is the old way of storing the UGUI images.  This way is possibly still used
//   for the RT-FDDA system running on c2.  Do NOT erase this unless you are sure this
//   way is no longer used anywhere!!!!
//
//  /**
//   * Get the image data monitors
//   *
//   * @return A vector of image data monitors
//   */
//  public Vector getImageDataMonitors( )
//  {
//    Vector   monitors       = new Vector();
//    Calendar currentTime    = getCurrentTime();
//    Calendar lastCycleTime  = getLastCyclePlus(0);
//    int      elapsedTime    = (int) (currentTime.getTime().getTime() - lastCycleTime.getTime().getTime()) / 1000;
//    Vector   images         = getElements( XML_ELEMENT_IMAGES );
//
//    /* create the image file size monitors */
//    for( int i = 0; i < images.size(); i++ )
//    {
//      Element  e            = (Element) images.elementAt(i);
//      int      offset       = Integer.parseInt(e.getAttribute("realtime_offset").getValue());
//      int      update       = Integer.parseInt(e.getAttribute("update_freq").getValue());
//      int      maxFileCount = Integer.parseInt(e.getAttribute("file_count").getValue());
//      int      fileCount    = Math.max(0, Math.min((elapsedTime - offset) / update + 1, maxFileCount));
//      String   firewall     = e.getAttribute("firewall").getValue();
//      String   gateway      = e.getAttribute("gateway").getValue();
//      String   host         = e.getAttribute("host").getValue();
//      String   topic        = e.getAttribute("topic").getValue();
//      String   directory    = e.getAttribute("directory").getValue();
//      String   cycleType    = e.getAttribute("cycle").getValue();
//      String   expected     = e.getAttribute("size").getValue();
//
//      lastCycleTime = getLastCyclePlus(0);
//      if( cycleType.equals("final") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, -3);
//      if( cycleType.equals("prelim") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 0);
//      if( cycleType.equals("pfcst") ) lastCycleTime.add(Calendar.HOUR_OF_DAY, 3);
//
//      /* create a monitor for each file that should be there */
//      for( int j = 0; j < fileCount; j++ )
//      {
//        String   yyyy = "" + lastCycleTime.get(Calendar.YEAR);
//        String   mm   = (lastCycleTime.get(Calendar.MONTH) + 1 < 10 ? "0" : "") + (lastCycleTime.get(Calendar.MONTH) + 1);
//        String   dd   = (lastCycleTime.get(Calendar.DAY_OF_MONTH) < 10 ? "0" : "") + lastCycleTime.get(Calendar.DAY_OF_MONTH);
//        String   hh   = (lastCycleTime.get(Calendar.HOUR_OF_DAY) < 10 ? "0" : "") + lastCycleTime.get(Calendar.HOUR_OF_DAY);
//        String   file = directory + "/" + yyyy + mm + dd + hh + "00_" + cycleType + (cycleType.equals("pfcst")?"_"+(j+1<10?"0":"")+(j+1)+"hr":"");
//        Monitor  m    = new FileSizeMonitor();
//
//        /* add an hour to the time */
//        lastCycleTime.add(Calendar.HOUR_OF_DAY, 1);
//
//        /* set the attributes in the monitor */
//        m.setFirewall(firewall);
//        m.setGateway(gateway);
//        m.setHost(host);
//        m.setDomain(getDomain());
//        m.setApplication(getApplication());
//        m.setTopic(topic);
//        m.setTarget( file );
//        m.setExpectedValueString(expected);
//
//        monitors.addElement(m);
//      }
//    }
//
//    return monitors;
//  }


  /**
   * Get the last cycle time of the model plus an offset in minutes
   *
   * @param seconds Number of seconds to offset the last cycle time by
   */
  protected static Calendar getLastCyclePlus( int seconds )
  {
    Calendar c = getCurrentTime();

    c.set(Calendar.MINUTE, 0);
    c.set(Calendar.SECOND, 0);

    while( (c.get(Calendar.HOUR_OF_DAY) == 0) || (c.get(Calendar.HOUR_OF_DAY) + 1) % 3 != 0 )
    {
      c.add(Calendar.HOUR_OF_DAY, -1);
    }

    Date d = c.getTime();
    d.setTime(d.getTime() + (1000 * seconds));
    c.setTime(d);

    return c;
  }


  /**
   * Get the critical time of the run, used as a suffix for the cycle files
   *
   * @return The critical time of the run, used as a suffix for the cycle files
   */
  private static int getCriticalTime(String host, String filename)
  {
    try
    {
      IMsgHandlerRMI mhi = (IMsgHandlerRMI) Naming.lookup("rmi://" + host + "/" + MsgHandlerRMI.SERVICE_NAME);
      Msg            req = new Msg(ZudnikMsgConst.getUniqueID(), ZudnikMsgConst.COMMAND_GET_CRITICAL_TIME);
      Msg            res = null; //mhi.handleMsg(req);
      int            ct  = 0; //((Integer)(res.get(ZudnikMsgConst.KEY_CRITICAL_TIME))).intValue();

      if(filename != null)
      {
        req.put(ZudnikMsgConst.KEY_CRITICAL_FILE_NAME, filename);
      }

      /* send the request message */
      res = mhi.handleMsg(req);

      /* make sure that the response has a critical time key/value pair */
      if( res.get(ZudnikMsgConst.KEY_CRITICAL_TIME) == null )
      {
        return CLUSTER_NOT_RESPONDING_TO_CRITICAL_INT_REQUEST;
      }

      /* get the critical time value from the response message */
      ct  = ((Integer)(res.get(ZudnikMsgConst.KEY_CRITICAL_TIME))).intValue();

      return ct;
    }
    catch( Throwable t )
    {
      Log.error( "Could not connect to remote host to find critical time value", t );

      return -1;
    }
  }


  /**
   * Get the last cycle time of the model
   *
   * @param datetime Get the last cycle using this time
   * @return The last cycle time of the model (YYYYMMDDHH)
   */
  protected static String getLastCycle( Calendar datetime )
  {
    Calendar c = getCurrentTime();

    while((c.get(Calendar.HOUR_OF_DAY) + 1) % 3 != 0)
    {
      Date d = c.getTime();

      d.setTime(d.getTime() - 3600000);
      c.setTime(d);
    }

    String year  = "" + c.get(Calendar.YEAR);
    String month = (c.get(Calendar.MONTH) + 1 >= 10) ? "" + (c.get(Calendar.MONTH) + 1) : "0" + (c.get(Calendar.MONTH) + 1);
    String day   = (c.get(Calendar.DAY_OF_MONTH) >= 10) ? "" + c.get(Calendar.DAY_OF_MONTH) : "0" + c.get(Calendar.DAY_OF_MONTH);
    String hour  = (c.get(Calendar.HOUR_OF_DAY) >= 10) ? "" + c.get(Calendar.HOUR_OF_DAY) : "0" + c.get(Calendar.HOUR_OF_DAY);

    return year + month + day + hour;
  }
}


