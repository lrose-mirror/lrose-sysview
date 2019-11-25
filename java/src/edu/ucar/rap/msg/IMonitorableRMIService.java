// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg;

import edu.ucar.rap.util.time.CalendarWrapper;
/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: IMonitorableRMIService.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
 */
public interface IMonitorableRMIService extends java.rmi.Remote
{
  /**
   * Get the date/time when this RMI service was initialized
   *
   * @return The date/time when this RMI service was initialized
   */
  public CalendarWrapper getServiceInitDate( ) throws java.rmi.RemoteException;
}


