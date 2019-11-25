// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:30:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.zudnik.command;

import edu.ucar.rap.zudnik.monitor.Monitor;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.util.log.Log;

/**
 * This command will take a monitor and pass it between the client and another
 * MsgService without touching the monitor.  This will allow things to be
 * checked on a private network through a gateway host.
 *
 * @author David Hahn
 * @date Wed May 30 11:53:33 MDT 2001
 * @version $Id: PassThroughHandler.java,v 1.11 2012/09/25 16:51:57 gaydos Exp $
 */
public class PassThroughHandler implements edu.ucar.rap.msg.command.ICommand
{
  /**
   * The pass through command will pass this message to another command handler
   *
   * @param request The parameters to this command
   * @param response The results from this command
   * @return A boolean denoting the success of this command (true = success, false = failure)
   */
  public boolean handleCommand( Msg request, Msg response )
  {
    Monitor m = null;

    try
    {
      /* get the monitor from the request */
      m = (Monitor) request.get(ZudnikMsgConst.KEY_MONITOR);

      /* check if the message had a monitor object */
      if( m == null )
      {
        return false;
      }

      /* preserve the firewall and gateway values */
      String firewall = m.getFirewall();
      String gateway  = m.getGateway();

      /* temporarily chop out this routing point */
      if((firewall != null) && (!firewall.equals("")))
      {
        m.setFirewall("");
      }
      else if((gateway != null) && (!gateway.equals("")))
      {
        m.setGateway("");
      }

      /* send the monitor out from here */
      m.sendOut();

      /* restore the firewall and gateway values */
      m.setFirewall(firewall);
      m.setGateway(gateway);

      response.put(ZudnikMsgConst.KEY_MONITOR, m);
    }
    catch( Throwable t )
    {
      /* log the error */
      Log.error("Exception was thrown while passing job through", t);

      /* set the error message in the monitor */
      m.setValue( null );

      /* return failure */
      return false;
    }

    return true;
  }
}


