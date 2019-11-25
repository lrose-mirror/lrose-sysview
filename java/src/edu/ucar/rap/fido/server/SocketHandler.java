// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SocketHandler
//
//  $Id: SocketHandler.java,v 1.18 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.io.*;
import java.net.*;
import edu.ucar.rap.msg.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.fido.msg.*;
import java.util.*;

/**
 *   SocketHandler handles input and output on a Socket.  It forwards incoming
 *   messages to a MsgHandler, and sends outgoing messages through the
 *   IMsgSender interface.
 */
public class SocketHandler implements IMsgSender
{
  /** Prefix for message threads. */
  private static final String MSG_THREAD_PREFIX = "FIDOMsg";

  /** The socket. */
  private Socket socket;

  /** Flag indicating socket handling should stop. */
  private boolean stop = false;

  /** The client name. */
  private String clientName;

  /** Allow all messages. */
  private boolean allowAll = false;

  /** This class handles the message for the socket handler. */
  protected class MessageTask implements Runnable
  {
    protected Msg msg;
    protected ServerMsgHandler handler;
    protected String clientName;

    /** Create a new MessageTask instance. */
    public MessageTask( Msg msg, ServerMsgHandler handler )
    {
      this.msg = msg;
      this.handler = handler;
    }

    /** Create a new MessageTask instance. */
    public MessageTask( Msg msg, ServerMsgHandler handler, String clientName )
    {
      this.msg = msg;
      this.handler = handler;
      this.clientName = clientName;
    }

    /** Get the client name for this message thread. */
    public String getClientName()
    {
      return clientName;
    }

    /** Handle the message. */
    public void run()
    {
      try
      {
        ServerLog.verbose( ServerLog.MODULE_SOCKET_HANDLER, "Running task for client: " + clientName );
        if( clientName != null )
        {
          ClientNameMap.getInstance().addClientName( clientName );
          ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Handling message: " + msg );
          handler.handleMsg( msg );
          ClientNameMap.getInstance().removeClientName( );
        }
        else
        {
          ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Handling message: " + msg );
          handler.handleMsg( msg );
        }
      }
      catch( Throwable t )
      {
        ServerLog.warning( ServerLog.MODULE_SOCKET_HANDLER, "Couldn't handle message: " + msg, t);
      }
    }

  }

  /**
   *  Create a new SocketHandler instance.
   *
   * @param sock The socket.
   */
  public SocketHandler( Socket sock )
  {
    this.socket = sock;
  }

  /**
   *  Handle socket connection.
   */
  public void handleSocket()
  {
    String remoteHost = null;
    String remoteIP = null;

    try
    {
      remoteHost = socket.getInetAddress().getHostName();
      remoteIP = socket.getInetAddress().getHostAddress();
      ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Connection from " + remoteHost + " ( " + remoteIP + " )" );

      // Handle connection
      Msg m;
      ServerMsgHandler mh = new ServerMsgHandler( this );
      stop = false;
      while( ! stop )
      {
        try
        {
          ObjectInputStream in = new ObjectInputStream( socket.getInputStream() );
          ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Waiting for next message" );
          m = (Msg) in.readObject();
          ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Message received: " + m );
          //  LOGIN special case
          if( m.isa( FIDOMsgConst.COMMAND_LOGIN ) )
          {
            clientName = (String)m.get( FIDOMsgConst.KEY_CLIENT_NAME );
          }
          //  QUIT special case
          if( m.isa( FIDOMsgConst.COMMAND_QUIT ) )
          {
            stop = true;
          }

          //  Only run message if allowed.
          if( msgAllowed( m ) )
          {
            MessageTask mt = null;
            if( clientName != null )
            {
              mt = new MessageTask( m, mh, clientName );
            }
            else
            {
              mt = new MessageTask( m, mh );
            }
            MsgThreadPool.queue( mt );
          }
        }
        catch( final SocketException se )
        {
          stop = true;
          ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Socket to " + remoteHost + " (" + remoteIP + ") closed remotely." );
        }
        catch( final InterruptedIOException iioe )
        {
          stop = true;
          ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Socket to " + remoteHost + " (" + remoteIP + ") timeout." );
        }
        catch( EOFException eofe )
        {
          stop = true;
          ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Socket to " + remoteHost + " (" + remoteIP + ") closed remotely." );
        }
        catch( StreamCorruptedException sce)
        {
          stop = true;
          ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Socket to " + remoteHost + " (" + remoteIP + ") close remotely." );
        }
      }
      //  Socket handling loop ended.
      ServerLog.info( ServerLog.MODULE_SOCKET_HANDLER, "Connection closed from " + remoteHost + " ( " + remoteIP + " )" );
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_SOCKET_HANDLER, "Exception handling socket to " + remoteHost + " (" + remoteIP + ")", t );
    }
    finally
    {
      stop = true;
      try
      {
        // Toast any DBPollMeister THreads that might still be running for this client.
        NotificationMgr nm = NotificationMgr.getInstance();
        nm.quit( this );

        socket.close();
      }
      catch( final IOException ioe )
      {
        ServerLog.error( ServerLog.MODULE_SOCKET_HANDLER, "Exception closing socket to " + remoteHost +" (" + remoteIP + ")", ioe );
      }
    }

  }


  /**
   *   Send an asynchronous message.
   */
  public synchronized boolean sendMsg( Msg response )
  {
    boolean msgSent = false;
    if( ! stop )
    {
      try
      {
        //if ( response.hasa ( Msg.KEY_ERROR_DESCRIPTION ) )
        if ( response.hasa ( Msg.KEY_ERROR ) )
        {
          ArrayList errors = (ArrayList) response.get( Msg.KEY_ERROR );
          Iterator it = errors.iterator();
          while( it.hasNext() )
          {
            ErrorContainer ec = (ErrorContainer) it.next();
            Throwable t = ec.getThrowable();
            Log.log( "SocketHandler error in response msg " + ec, Severity.WARNING, t );
          }

//          Integer severity = (Integer)response.get( Msg.KEY_ERROR_SEVERITY );
//          String errorString = (String)response.get( Msg.KEY_ERROR_DESCRIPTION );
         // Log.log( errorString, severity.intValue(), null );
        }
        ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "SocketHandler.sendMsg() - Sending message: " + response );
        ObjectOutputStream out = new ObjectOutputStream( socket.getOutputStream() );
        out.writeObject( response );
        out.flush();
        msgSent = true;
      }
      catch (Throwable t)
      {
        // Must be a socket error or the client went bye-bye
        ServerLog.warning( ServerLog.MODULE_SOCKET_HANDLER, "Can't send message." + response, t );
      }
    }
    return msgSent;
  }

  /**
   *  Determined if a message is allowed.
   */
  public boolean msgAllowed( Msg m )
  {
    boolean allowed = false;
    if( allowAll )
    {
      allowed = true;
    }
    else
    {
      String command = (String)m.get( Msg.KEY_COMMAND );
      ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Looking up command access (" + clientName + ", " + command + ")" );
      allowed = AccessControl.getInstance().isAllowed( clientName, command );
      ServerLog.debug( ServerLog.MODULE_SOCKET_HANDLER, "Command access for (" + clientName + ", " + command + ") " +
                       ( allowed ? "is" : "is not" ) + " allowed" );
    }
    return allowed;
  }
}


