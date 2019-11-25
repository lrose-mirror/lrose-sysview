// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:35:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import java.util.Vector;
import org.apache.xerces.parsers.*;
import org.jdom2.input.*;
import org.jdom2.*;
import org.xml.sax.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.zudnik.monitor.*;


/**
 * Create monitors for application errors
 *
 *
 * @author David Hahn (hahnd@ucar.edu)
 * @version $Id: ApplicationErrorFactory.java,v 1.9 2019/08/29 20:20:37 dumont Exp $
 */

public class ApplicationErrorFactory extends MonitorFactory
{
  /**
   * Default constructor
   */
  public ApplicationErrorFactory()
  {
  }


  /**
   * Create all the application error monitor from the XML file
   */
  public Vector createMonitors()
  {
    try
    {
      Vector monitors = createGenericMonitors();
      Vector elements = getElements( XML_ELEMENT_APP_ERROR );

      for( int i=0; i < elements.size(); i++ )
      {
        Element e = (Element) elements.elementAt(i);

        try
        {
          String application = e.getAttribute("application").getValue();

          Monitor m = new ApplicationErrorMonitor();
          m.setDomain( getDomain() );
          m.setApplication( getApplication() );
          m.setTopic( application );   /* the APPLICATION in the xml file IS THE TOPIC of the monitor */

          monitors.addElement(m);
        }
        catch(Throwable t)
        {
          Log.error( "ApplicationErrorFactory.createMonitors: Possible error in XML file", t );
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
   *
   */
  public static void main( String[] args )
  {
    MonitorFactory factory  = new ApplicationErrorFactory();
    Vector         monitors = factory.createMonitors();

    for( int i = 0; i < monitors.size(); i++ )
    {
      Monitor m = (Monitor) monitors.elementAt(i);

      System.out.println( m.getHost() + " : " + m.getTarget() + " : " + m.expectedValueToString() );
      System.out.println( "- - - - - - - - - - - - - - - - - - - - - - - - - - - -\n" );
    }
  }
}


