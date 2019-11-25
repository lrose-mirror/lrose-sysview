// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: PassMsgToRMICommand.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
 */

public class PassMsgToRMICommand implements ICommand
{
  public final static String COMMAND_PASS_TO_RMI  = "edu.ucar.rap.msg.command.PassMsgToRMICommand";
  public final static String KEY_MESSAGE_REQUEST  = "Key Message Request";
  public final static String KEY_MESSAGE_RESPONSE = "Key Message Response";
  public final static String KEY_RMI_HOST         = "Key RMI Host";

  public PassMsgToRMICommand()
  {
  }

  public boolean handleCommand( Msg request, Msg response )
  {
    Msg    msgReq  = null;
    Msg    msgRes  = null;
    String rmiHost = null;

    try
    {
      msgReq  = (Msg) request.get( KEY_MESSAGE_REQUEST );
      rmiHost = (String) request.get( KEY_RMI_HOST );

      /* send the message to the next msg handler service */
      RMIProxy.setEnableMessageForwarding( false );
      msgRes = RMIProxy.sendMsg( msgReq, rmiHost );

      /* put that response in this response */
      response.put( KEY_MESSAGE_RESPONSE, msgRes );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not pass message to RMI message handler on host " + rmiHost, t );
      return false;
    }
  }

  public static void main( String[] args )
  {
    edu.ucar.rap.xml.EnvironmentVariables.init();
    RMIProxy.setEnableMessageForwarding( true );
    Msg request = new Msg( IdGenerator.getId(), IMsgConst.COMMAND_GET_TIME );
    Msg respons = RMIProxy.sendMsg( request, "rmi://caffeine/MsgHandlerRMI" );

    Object o = respons.get( edu.ucar.rap.msg.command.GetTimeCommand.KEY_TIMESTAMP );
    System.out.println( o );
  }
}


