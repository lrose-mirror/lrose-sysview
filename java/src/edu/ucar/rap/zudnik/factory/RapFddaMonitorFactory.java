// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:34:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.factory;

import edu.ucar.rap.zudnik.monitor.*;

import java.util.*;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version $Id: RapFddaMonitorFactory.java,v 1.10 2012/09/25 16:51:57 gaydos Exp $
 */
public class RapFddaMonitorFactory extends FDDAMonitorFactory
{
  /**
   * Default constructor
   */
  public RapFddaMonitorFactory()
  {
  }


  /**
   * Test the functionallity of this class
   *
   * @param args Have to effect
   */
  public static void main( String[] args )
  {
    MonitorFactory rapFactory = new RapFddaMonitorFactory();
    Vector         v          = null;

    rapFactory.setXMLFile( "/opt/4dwx/xml/zudnik/RapFddaMonitorFactory.xml" );
    v = rapFactory.createMonitors();

    for( int i = 0; i < v.size(); i++ )
    {
      Monitor m = (Monitor) v.elementAt(i);

      System.out.println( m.getHost() + " ls -l " + m.getTarget() );
      System.out.println( "Expected value: " + m.getExpectedValue() );
      System.out.println( "- - - - - - - - - - - - - - - - - - - - - - - - - -\n" );
    }
  }
}


