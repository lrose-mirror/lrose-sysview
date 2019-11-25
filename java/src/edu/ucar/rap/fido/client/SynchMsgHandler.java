// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SynchMsgHandler
//
//  $Id: SynchMsgHandler.java,v 1.10 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

/**
 *
 */
public class SynchMsgHandler implements IFIDOMsgHandler
{
  /**  Timeout in milliseconds. */
  private long timeout = 600000;

  /** The response message. */
  private Msg response;

  /** The sender thread. */
  //private Thread senderThread;

  private Object lock;

  /**
   *
   */
  public SynchMsgHandler()
  {
    lock = new Object();
  }

  public SynchMsgHandler( Object lock )
  {
    this.lock = lock;
  }

  /**
   *  Set the message timeout in milliseconds.
   */
  public void setTimeout( long newTimeout )
  {
    timeout = newTimeout;
  }

  /**
   *  Get the message timeout in milliseconds.
   */
  public long getTimeout()
  {
    return timeout;
  }

  /**
   *  Send a message to the FIDO server.
   *
   *  @param request The request message.
   *  @return The response message.
   */
  public Msg sendMsg( Msg request )
  {
    synchronized( lock )
    {
      FIDOProxy proxy = FIDOProxy.getFIDO();
      response = null;
      proxy.sendMsg( request, this );

      //  Wait for response.
      try
      {
        lock.wait( timeout );  // Maybe remove this timeout in favor of guarantee of response from FIDO Proxy
      }
      catch( Throwable t )
      {
        Log.warning( "SynchMsgHandler.sendMsg() - Unexpected exception while waiting for response.", t );
      }

      if( response == null )
      {
        Log.warning( "SynchMsgHandler.sendMsg() - No response message (Creating error message).", null );
        response = request.createResponse();
        response.error( "No response from server.", null );
      }
    }
    return response;
  }

  /**
   * Handle a response message from the FIDO server.
   */
  public boolean handleMsg( Msg response )
  {
    synchronized( lock )
    {
      this.response = response;
      lock.notifyAll();
    }
    return true;
  }
}


