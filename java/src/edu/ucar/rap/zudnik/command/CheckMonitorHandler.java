// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.zudnik.monitor.Monitor;

/**
 * This command will call the check method in the Monitor object and send
 * it back.
 *
 *
 * @author David Hahn
 * @date Tue May 29 18:01:13 MDT 2001
 * @version $Id: CheckMonitorHandler.java,v 1.12 2012/09/25 16:51:57 gaydos Exp $
 */
public class CheckMonitorHandler implements edu.ucar.rap.msg.command.ICommand
{
  /**
   * Call the monitor's check method and return the monitor
   *
   * @param request The command message
   * @param response The result message
   * @return The success of the command
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    Monitor monitor = null;

    try
    {
      /* get the monitor from the request */
      monitor = (Monitor) request.get(ZudnikMsgConst.KEY_MONITOR);

      /* check the monitor */
      monitor.setTimeNow();
      monitor.check();

      /* put the checked monitor in the response */
      response.put(ZudnikMsgConst.KEY_MONITOR, monitor);
    }
    catch( Throwable t )
    {
      Log.error("Error in CheckMonitorHandler", t);

      if( monitor != null )
      {
        monitor.setValue( null );
      }

      response.put(ZudnikMsgConst.KEY_MONITOR, monitor);
      return false;
    }

    return true;
  }
}


