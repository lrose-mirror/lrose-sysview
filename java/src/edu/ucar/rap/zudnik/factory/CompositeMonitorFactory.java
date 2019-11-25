// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.zudnik.Director;

import java.util.Vector;

import org.jdom2.Element;
import edu.ucar.rap.xml.EnvironmentVariables;

/**
 * Manage all of the factories for a run
 *
 *
 * @author David Hahn
 * @version $Id: CompositeMonitorFactory.java,v 1.24 2019/08/29 20:20:37 dumont Exp $
 */
public class CompositeMonitorFactory extends MonitorFactory
{
  /**
   * The configuration file to build the different types of factories
   */
  private static String COMPOSITE_MONITOR_FACTORY_XML;


  /**
   * A list of all the other factories
   */
  private Vector factories = new Vector();


  /**
   * Constructor with alternate XML config file
   *
   * @param xmlFile Use this file to decide which factories to make
   */
  public CompositeMonitorFactory( String xmlFile )
  {
    try
    {
      /* read this xml file */
      setXMLFile(xmlFile);

      /* get all the factory elements */
      Vector v = getElements( XML_ELEMENT_FACTORY );

      /* create all the new factories */
      for(int i = 0; i < v.size(); i++)
      {
        /* create a new monitor factory and set its xml file */
        Element        element    = (Element) v.elementAt(i);
        String         className  = element.getAttribute("factoryClassName").getValue();
        MonitorFactory newFactory = (MonitorFactory) Class.forName( className ).newInstance();

        /* initialize the new factory */
        newFactory.init( element );

        /* add the factory to the list of factories */
        factories.addElement( newFactory );
      }
    }
    catch( Exception x )
    {
      Log.error("Exception was thrown while creating MonitorFactories", x);
    }
  }


  /**
   * Set the XML config file for this factory
   *
   * @param Set the file which determines which factories to use
   */
  public static void setConfigFile( String configFile )
  {
    COMPOSITE_MONITOR_FACTORY_XML = configFile;
  }


  /**
   * Create the monitor objects for an application
   *
   * @return A list of Monitor objects to monitor an application
   */
  public Vector createMonitors()
  {
    Log.error( "This method should never be called: CompositeMonitorFactory.createMonitors()", new Exception( "Do not call this method" ) );
    return new Vector();
  }


  /**
   * Get a list of all the factories
   *
   * @return A list of all the factories
   */
  public Vector getFactories()
  {
    return factories;
  }


  /**
   * Create the monitors, check the monitors, and run the output on the monitors
   */
  public void run( )
  {
    try
    {
      String  concurrentRunString = EnvironmentVariables.get( "concurrentRun" );
      boolean concurrentRun       = true;

      /* start all the monitor factories */
      for( int i = 0; i < factories.size(); i++ )
      {
        MonitorFactory mf = (MonitorFactory) factories.elementAt(i);
        Director.RMI_TIME_OUT = mf.getRMITimeOut();
        mf.start();

        if( ! concurrentRun )
        {
          try
          {
            mf.join();
          }
          catch( InterruptedException ignore ) { }
        }
      }

      /* wait for all the monitor factories to finish */
      if( concurrentRun )
      {
        for( int i = 0; i < factories.size(); i++ )
        {
          try
          {
            MonitorFactory mf = (MonitorFactory) factories.elementAt(i);
            mf.join();
          }
          catch( Throwable ignore )
          {
          }
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "Could not run composite monitor factory", t );
    }
  }


  /**
   * Test this class
   *
   * @param args See usage statement
   */
  public static void main( String[] args )
  {
    String xmlFile = COMPOSITE_MONITOR_FACTORY_XML;

    if( args.length != 0 )
    {
      xmlFile = args[0];
    }

    CompositeMonitorFactory cmf = new CompositeMonitorFactory( xmlFile );
  }
}


