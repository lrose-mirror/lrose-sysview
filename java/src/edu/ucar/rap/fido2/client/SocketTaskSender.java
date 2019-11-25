// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SocketTaskSender
//
//  $Id: SocketTaskSender.java,v 1.9 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.msg.Msg;

import java.io.*;
import java.net.*;

/**
 *  This task sender sends a task to a FIDO SocketServer.
 */
public class SocketTaskSender implements ITaskSender
{
  /** The server host. */
  private String host;
  /** The server port. */
  private int port;

  /** Create a new SocketTaskSender instance. */
  public SocketTaskSender()
  {
    host = EnvironmentVariables.get( FIDOProxy.ENV_FIDO_SERVER_HOST, FIDOProxy.DEFAULT_HOST );
    String strPort = EnvironmentVariables.get( FIDOProxy.ENV_FIDO_SERVER_PORT );
    port = FIDOProxy.DEFAULT_PORT;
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
   *  Send a task to the server.  The task is sent via socket, and the
   *  method blocks until the task returns on the same socket.
   *
   * @param task The task to send.
   */
  public void sendTask( Task task )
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
      }
      catch( OutOfMemoryError oome )
      {
        //task.logError( "SocketTaskSender", "Could not read output from socket (Out of memory)." );
        Log.error( "Could not read output from socket (Out of memory).", oome );
      }
      task.setOutput( output );

    }
    catch( ClassNotFoundException cnfe )
    {
      Log.error( "Could not read output from socket (Class not found).", cnfe );
      Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
      replyERROR.warning( "Unable to send Msg " + task.getInput(), cnfe );
      task.setOutput(replyERROR);
    }
    catch( IOException ioe )
    {
      Log.error( "Socket error.", ioe );
      Msg replyERROR = new Msg( "-1", "Failure" ); // return failure msg
      replyERROR.warning( "Unable to send Msg " + task.getInput(), ioe );
      task.setOutput(replyERROR);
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
      // finally enqueue the task even it failed    
      IncomingQueue.getQueue().enqueue( task );
    }
  }
}


