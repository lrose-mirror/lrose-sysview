// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SocketOrServletTaskSender
//
//  $Id: SocketOrServletTaskSender.java,v 1.19 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido2.task.Task;
import edu.ucar.rap.msg.IMsgConst;
import edu.ucar.rap.msg.IdGenerator;
import edu.ucar.rap.msg.Msg;
import edu.ucar.rap.msg.ServletProxy;
import edu.ucar.rap.util.log.Log;
import edu.ucar.rap.xml.EnvironmentVariables;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 *  This task sender sends a task to a FIDO SocketServer.
 */
public class SocketOrServletTaskSender implements ITaskSender
{
  /** The server host. */
  private String host;
  /** The server port. */
  private int port;
  /** The send method. */
  private boolean sendViaSocket = true;

  /** Create a new SocketTaskSender instance. */
  public SocketOrServletTaskSender()
  {
    host = EnvironmentVariables.get( FIDOProxy.ENV_FIDO_SERVER_HOST, FIDOProxy.DEFAULT_HOST );
    String strPort = EnvironmentVariables.get( FIDOProxy.ENV_FIDO_SERVER_PORT );
    port = FIDOProxy.DEFAULT_PORT;
//1.5 version:    sendViaSocket = Boolean.parseBoolean( EnvironmentVariables.get(FIDOProxy.ENV_FIDO_SOCKET_FLAG,"true" ) );
    sendViaSocket = Boolean.valueOf(EnvironmentVariables.get(FIDOProxy.ENV_FIDO_SOCKET_FLAG,"true" )).booleanValue();

    if( strPort != null )
    {
      try
      {
        port = Integer.valueOf( strPort ).intValue();
      }
      catch( NumberFormatException ex )
      {
        Log.warning( "The FIDO port must be an integer. Using default value.", null );
      }
    }
  }

  /**
   *  Send a task to the server.
   *
   * @param task The task to send.
   */
  public void sendTask( Task task )
  {
    /* try to send via socket the first time or until fail */
    if( sendViaSocket )
    {
      sendViaSocket = sendTaskSocket( task );
    }

    /* try to send via servlet if socket ever fails */
    if( ! sendViaSocket )
    {
      task.logInfo( "SocketOrServletTaskSender", "Could not send message via socket.  Trying to send via servlet." );

      sendViaSocket = ! sendTaskServlet( task );
    }

    // enqueue for completion always. If not enqueued the thread will hang for ever waiting for task completion.
    IncomingQueue.getQueue().enqueue( task );
  }

  /**
   *  Send a task to the server via the socket method.
   *
   * @param task The task to send.
   * @return True if the task was sent, otherwise false
   */
  private boolean sendTaskSocket( Task task )
  {
    Socket socket = null;
    try
    {
      //  Create a socket to the server, then serialize the
      //  task's input over the socket, then wait for the reply.
      //  The reply goes in the tasks output and then the task
      //  is queued for completion.
      socket = new Socket( host, port );
      ObjectOutputStream ostream = new ObjectOutputStream( socket.getOutputStream() );
      Object input = task.getInput();
      ostream.writeObject( input );
      ObjectInputStream istream = new ObjectInputStream( socket.getInputStream() );
      Object output = null;
      try
      {
        output = istream.readObject();
        task.setOutput( output );
      }
      catch( OutOfMemoryError oome )
      {
        //task.logError( "SocketOrServletTaskSender", "Could not read output from socket (Out of memory)." );
        Log.error( "Could not read output from socket (Out of memory).", oome );
        Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
        replyERROR.error( "Could not read output from socket (Out of memory) for task : " + task.getInput(), oome );
        task.setOutput(replyERROR);
        return false;
      }

      return true;
    }
    catch( ClassNotFoundException cnfe )
    {
      Log.error( "Could not read output from socket (Class not found).", cnfe );
      Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
      replyERROR.error(
          "Could not read output from socket (Class not found) for task : " + task.getInput(), cnfe );
      task.setOutput( replyERROR );
      return false;
    }
    catch( IOException ioe )
    {
      Log.error( "Socket error.", ioe );
      Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
      replyERROR.error(
          "Socket error.", ioe );
      task.setOutput( replyERROR );
      return false;
    }
    finally
    {
      try
      {
        if( socket != null )
        {
          socket.close();
        }
      }
      catch( IOException ioe )
      {
        Log.error( "Couldn't close socket.", ioe );
      }
    }
  }

  /**
   * Send a task to the server via the servlet method.
   *
   * @param task The task to send.
   * @return True if the task was sent, otherwise false
   */
  private boolean sendTaskServlet( Task task )
  {
    try
    {
      Msg request  = new Msg( IdGenerator.getId(), IMsgConst.COMMAND_MSG_FORWARD );
      Msg response = null;

      request.put( IMsgConst.KEY_FORWARDED_MESSAGE, task.getInput() );
      request.put( IMsgConst.KEY_FORWARDED_MESSAGE_HOST, host );
      request.put( IMsgConst.KEY_FORWARDED_MESSAGE_PORT, new Integer( port ) );

      response = ServletProxy.sendMsg( request, EnvironmentVariables.get( "FIREWALL_SERVLET_URL" ) );

      if( response.hasa( response.KEY_ERROR ) )
      {
        // set the error in the task.
        task.setOutput( response );
        return false;
      }

      Msg output = (Msg) response.get( IMsgConst.KEY_FORWARDED_MESSAGE );
      task.setOutput( output );

      return true;
    }
    catch( Throwable t )
    {
      Log.error( "Couldn't send task via servlet", t );
      Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
      replyERROR.error( "Unable to send Msg via servlet" + task.getInput(), t );
      task.setOutput(replyERROR);
      return false;
    }
  }
}


