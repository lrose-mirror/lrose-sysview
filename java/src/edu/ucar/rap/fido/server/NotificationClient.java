// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  NotificationClient
//
//  $Id: NotificationClient.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;

/**
 *  This class maintains client information for new data notifications.
 */
public class NotificationClient
{
  /** The message sender. */
  private IMsgSender sender;

  /**  The request message. */
  private Msg notificationRequest;

  /**
   *  Create a new NotificationClient instance.
   */
  public NotificationClient( IMsgSender sender, Msg notificationRequest )
  {
    this.sender = sender;
    this.notificationRequest = notificationRequest;
  }

  /**
   *  Get the request message.
   */
  public Msg getNotificationRequest()
  {
    return notificationRequest;
  }

  /**
   *  Set the request message.
   */
  public void setNotificationRequest( Msg newNotificationRequest )
  {
    notificationRequest = newNotificationRequest;
  }

  /**
   *  Set the sender.
   */
  public void setSender( IMsgSender newSender )
  {
    sender = newSender;
  }

  /**
   *  Get the sender.
   */
  public IMsgSender getSender()
  {
    return sender;
  }

  /**
   *  Get the request message id.
   */
  public String getId()
  {
    return (String)notificationRequest.get( IMsgConst.KEY_ID );
  }

  /**
   *  Get the request message data type.
   */
  public String getDataType()
  {
    return (String)notificationRequest.get( FIDOMsgConst.KEY_DATA_TYPE );
  }

  /**
   *  Send a message.
   */
  public boolean sendMsg( Msg msg )
  {
    return sender.sendMsg( msg );
  }
}


