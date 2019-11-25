// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:4:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import java.rmi.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.CalendarWrapper;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: MonitorableRMIService.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
 */
public class MonitorableRMIService extends java.rmi.server.UnicastRemoteObject implements IMonitorableRMIService
{
  private CalendarWrapper serviceInitDate;


  /**
   * Default constructor
   */
  public MonitorableRMIService() throws java.rmi.RemoteException
  {
    serviceInitDate = CalendarWrapper.now();
  }


  /**
   * Get the date/time when this RMI service was initialized
   *
   * @return The date/time when this RMI service was initialized
   */
  public CalendarWrapper getServiceInitDate( ) throws java.rmi.RemoteException
  {
    return serviceInitDate;
  }


  /**
   * Check a Monitorable RMI Service
   *
   * @param args See usage statement
   */
  public static void main( String[] args )
  {
    if( args.length != 2 )
    {
      System.out.println( "Usage:\n  java edu.ucar.rap.util.MonitorableRMIService [host] [serviceName]" );
      System.exit(0);
    }

    String host             = args[0];
    String serviceName      = args[1];
    String rmiConnectString = "rmi://" + host + "/" + serviceName;

    try
    {
      IMonitorableRMIService service = (IMonitorableRMIService) Naming.lookup( rmiConnectString );

      System.out.println( rmiConnectString + " was initalized at " + service.getServiceInitDate() );
    }
    catch( Throwable t )
    {
      Log.error( "Could not connect to RMI Service: " + serviceName + " on " + host, t );
    }
  }
}


