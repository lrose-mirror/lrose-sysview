// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:14 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgSender
//
//  $Id: MsgSender.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

import java.io.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.util.log.*;

import edu.ucar.rap.fido.msg.*;

/**
 *  This class tries to send an asynchronous message on a
 *  socket.
 */
public class MsgSender implements Runnable
{
  private Msg msgToSend = null;
  private FIDOClient client;
  private boolean stop = false;

  /**
   *  Create a new MsgSender instance.
   *
   * @param m The message to send.
   * @param client The client has the socket.
   */
  protected MsgSender( Msg m, FIDOClient client )
  {
    msgToSend = m;
    this.client = client;
  }

  /**
   *  Attempt to send the message.
   */
  public void run()
  {
    FIDOProxy fp = FIDOProxy.getFIDO();
    int timeoutSeconds = fp.getMessageTimeout();
    int maxRetries = fp.getNumRetries();
    int timeBetweenRetries = fp.getTimeBetweenRetries();
    boolean msgSent = false;

    try
    {
      int numTries = 0;
      synchronized( client )
      {
        while(( ! client.isConnectionOK() && ( numTries <= maxRetries ) ) && ! stop )
        {
          try
          {
            Thread.sleep( timeBetweenRetries * 1000 ); // possibly wait for run() to initialize the socket
            numTries++;
//            if( numTries % 600 == 0 ) // every minute
//            {
//              Log.log( "Can't send message after " + numTries/600 + " minute(s)...", Severity.INFO, null );
//            }
          }
          catch ( Throwable t )
          {
          }
        }

//        if( numTries > 0 )
//        {
//          Log.log( "MsgSender: FIDO Connection now OK.", Severity.INFO, null );
//        }

        if( client.isConnectionOK() )
        {
          ObjectOutputStream out = new ObjectOutputStream( client.getSocket().getOutputStream() );

          Log.verbose( "MsgSender: Sending message: " + msgToSend );

          out.writeObject( msgToSend );
          out.flush();
          msgSent = true;
        }
      }
    }
    catch ( Throwable t )
    {
      Log.error( "MsgSender: Couldn't send message.", t );
    }
    finally
    {
      try
      {
        //client.removeMsgThread( this );

        if( ! msgSent )
        {
          Log.log( "Can't send message." + msgToSend, Severity.WARNING, null );
          Msg response = msgToSend.createResponse();
          response.error( "Can't send message.", null );
          response.put( FIDOMsgConst.KEY_FIDO_ERROR, FIDOMsgConst.VALUE_FIDO_ERROR_MESSAGE_NOT_SENT );
          fp.handleMsg( response );
        }
        else
        {
          client.removeMsgThread( this );
        }
      }
      catch (Throwable t)
      {
        Log.error( "MsgSender: Unexpected error.", t );
      }
    }
    //client.sender = null;
  }

  public void stop()
  {
    stop = true;
  }
}


