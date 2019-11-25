// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOProxy
//
//  $Id: FIDOProxy.java,v 1.10 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido2.task.*;

/**
 *  This class provides FIDO services to a client.
 */
public class FIDOProxy
{
  /** Environment variable which will contain the server port. */
  public static final String ENV_FIDO_SERVER_PORT = "FIDO_PORT";
  /** Environment variable which will contain the server host. */
  public static final String ENV_FIDO_SERVER_HOST = "FIDO_SERVER_HOST";
  /** Environemtn variable which will contain a flag to turn on FIDO requests through port 80 */
  public static final String ENV_FIDO_SOCKET_FLAG = "FIDO_SOCKET_FLAG";
  /** The default server host. */
  public static final String DEFAULT_HOST = "localhost";
  /** The default server port. */
  public static final int DEFAULT_PORT = 4556;

  /** The singleton instance. */
  private static FIDOProxy instance;
  /** The task processor, which pulls tasks off the queue and processes them. */
  private TaskProcessor processor;
  /** The task receiver, which handles the completed tasks one at a time. */
  private TaskReceiver receiver;

  /** Create a new FIDOProxy instance. */
  private FIDOProxy()
  {
    //  Create the processor with a socket sender, which connects to a FIDO
    //  server using a socket.
    processor = new TaskProcessor( new SocketOrServletTaskSender() );
    processor.startProcessor();
    //  Create and start the receiver.
    receiver = new TaskReceiver();
    receiver.startTaskReceiver();
  }

  /** Get the singelton instance. */
  public static FIDOProxy getInstance()
  {
    if( instance == null )
    {
      synchronized( FIDOProxy.class )
      {
        if( instance == null )
        {
          instance = new FIDOProxy();
        }
      }
    }
    return instance;
  }

  /**
   * Send a FIDO request to the server.
   *
   * @param request The server request.
   * @return The response from the server.
   */
  public FIDOResponse sendRequest( FIDORequest request )
  {
    request.finalizeMsg();
    return new FIDOResponse( sendMsg( request.getMsg() ) );
  }

  /**
   *  Send an asynchronous message to the server.
   *
   * @param request The request message.
   * @param fidoHandler The message handler which will handle the asynchronous reply.
   */
  public void sendMsg( Msg request, edu.ucar.rap.fido.client.IFIDOMsgHandler fidoHandler )
  {
    Task task = new Task( request );
    task.logDebug( "FIDOProxy", "Created new task." );

    FIDOCompletionHandler handler = new FIDOCompletionHandler( fidoHandler );
    task.setCompletionHandler( handler );
    OutgoingQueue.getQueue().enqueue( task );
  }

  /**
   *  Send a synchronous message to the server.
   *
   * @param request The request message.
   * @return The response message.
   */
  public Msg sendMsg( Msg request )
  {
    Msg response = null;

    Task task = new Task( request );
    task.logDebug( "FIDOProxy", "Created new task." );

    TaskCompletionHandler handler = new NotifyCompletionHandler();
    task.setCompletionHandler( handler );

    synchronized( task )
    {
      try
      {
        OutgoingQueue.getQueue().enqueue( task );
        task.wait();
        response = (Msg)task.getOutput();
      }
      catch( InterruptedException ie )
      {
      }
    }
    return response;
  }
}


