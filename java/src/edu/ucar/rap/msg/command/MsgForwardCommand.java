// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/13 16:5:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.msg.command;

import java.io.*;
import java.net.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: NCAR/RAP</p>
 * @author unascribed
 * @version $Id: MsgForwardCommand.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
 */

public class MsgForwardCommand implements ICommand
{
  public MsgForwardCommand()
  {
  }

  /**
   * Forward a message to a different server
   *
   * @param request The message request
   * @param response The message response
   * @return True upon success, otherwise false
   */
  public boolean handleCommand(Msg request, Msg response)
  {
    String  host         = null;
    Integer port         = null;
    Msg     forwardedMsg = null;
    Socket  socket       = null;

    try
    {
      host         = (String) request.get( IMsgConst.KEY_FORWARDED_MESSAGE_HOST );
      port         = (Integer) request.get( IMsgConst.KEY_FORWARDED_MESSAGE_PORT );
      forwardedMsg = (Msg) request.get( IMsgConst.KEY_FORWARDED_MESSAGE );

      //  Create a socket to the server, then serialize the
      //  task's input over the socket, then wait for the reply.
      //  The reply goes in the tasks output and then the task
      //  is queued for completion.
      socket = new Socket( host, port.intValue() );
      ObjectOutputStream ostream = new ObjectOutputStream( socket.getOutputStream() );
      ostream.writeObject( forwardedMsg );
      ObjectInputStream istream = new ObjectInputStream( socket.getInputStream() );
      Object output = istream.readObject();
      response.put( IMsgConst.KEY_FORWARDED_MESSAGE, output );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Could not forward message to " + host + ":" + port, t );
      return false;
    }
    finally
    {
      try
      {
        socket.close();
      }
      catch( IOException ioe )
      {
        Log.error( "Couldn't close socket.", ioe );
      }
    }
  }
}


