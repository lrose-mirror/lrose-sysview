// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:49:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgHandlerProxy
//
//  $Id: MsgHandlerProxy.java,v 1.15 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.rmi.*;

import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.msg.*;

/**
 *  This class is a proxy for a real message handler.  The
 *  real message handler may either be a local message
 *  handler or a remote message handler.
 */
public class MsgHandlerProxy implements IMsgHandler
{
  /**
   *  The real message handler
   */
  protected Object mh;

  /**
   *  True if messages handled remotely.
   */
  protected boolean remote = false;

  protected boolean rmiConnectFailed = false;
  protected Throwable rmiConnectException;

  /**
   *  The local host name.
   */
  protected static String localHost = null;

  static
  {
    try
    {
      localHost = java.net.InetAddress.getLocalHost().getHostName();
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_MSG_HANDLER, "Could not get local host.", t );
    }
  }

  /**
   *  Create a new MsgHandlerProxy instance.
   */
  public MsgHandlerProxy( Msg m )
  {
    this( m, null );
  }

  /**
   *  Create a new MsgHandlerProxy instance.  This constructor creates a RMI handler
   *  for the given host.
   */
  public MsgHandlerProxy( String host )
  {
    //  This message is to be handled remotely, so get the RMI message handler.
    try
    {
      mh = (IMsgHandlerRMI)Naming.lookup( "//" + host + "/" + IMsgHandlerRMI.SERVICE_NAME );
      ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Created RMI handler (host: " + host + ")" );

      remote = true;
    }
    catch( Throwable t )
    {
      ServerLog.warning( ServerLog.MODULE_MSG_HANDLER, "Couldn't get remote RMI handler (host: " + host + ")", t );
      rmiConnectFailed = true;
      rmiConnectException = t;
    }
  }

  /**
   *  Create a new MsgHandlerProxy instance.
   */
  public MsgHandlerProxy( Msg m, IMsgSender sender )
  {
    String host = getRemoteHost( m );
    if( host != null && ! host.equals( localHost ) )
    {
      //  This message is to be handled remotely, so get the RMI message handler.
      try
      {
        remote = true;
        mh = (IMsgHandlerRMI)Naming.lookup( "//" + host + "/" + IMsgHandlerRMI.SERVICE_NAME );
        ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Created RMI handler (remote host '" + host + "') for message: " + m );
      }
      catch( Throwable t )
      {
        ServerLog.warning( ServerLog.MODULE_MSG_HANDLER, "Couldn't get remote handler for message: " + m, t );
        rmiConnectFailed = true;
        rmiConnectException = t;
      }
    }
    else
    {
      //  This message will be handled locally.
      mh = new MsgHandlerLocal( sender );
      ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Created local handler for message: " + m );
      remote = false;
    }
  }

  /**
   *  Handle a message.
   *
   *  @param m The message.
   */
  public Msg handleMsg( Msg m )
  {
    Msg response = null;
    if( remote )
    {
      if( rmiConnectFailed )
      {
        response = m.createResponse();
        response.error( "Couldn't get remote handler for message.",  rmiConnectException );
      }
      else
      {
        try
        {
          response = ((IMsgHandlerRMI)mh).handleMsg( m );
        }
        catch( RemoteException re )
        {
          response = m.createResponse();
          response.error( "Could not handle message remotely.", re );
          ServerLog.warning( ServerLog.MODULE_MSG_HANDLER, "Could not handle message remotely.", re );
        }
      }
    }
    else
    {
      response = ((IMsgHandler)mh).handleMsg( m );
    }
    return response;
  }

  /**
   *  Get the name of the remote host that should
   *  handle this message.
   *
   *  @param m The message.
   *  @return Returns a hostname if the message should be handled remotely.  Returns
   *          null if the message should be handled locally.
   */
  protected String getRemoteHost( Msg m )
  {
    String host = null;
    String command = (String)m.get( FIDOMsgConst.KEY_COMMAND );
    String dataType = (String)m.get( FIDOMsgConst.KEY_DATA_TYPE );
    if( command != null && dataType != null )
    {
      host = HostMap.getHost( command, dataType );
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Remote host for command (" + command + ", " + dataType + ") is " + host );
    }
    else
    {
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "No remote host for command (" + command + ", " + dataType + ")" );
    }
    return host;
  }

  /**
   *  Determine if this command requires a response.
   */
  public boolean isResponseCommand()
  {
    boolean responseCommand = false;
    if( remote )
    {
      responseCommand = true;
    }
    else
    {
      responseCommand = ((IMsgHandler)mh).isResponseCommand();
    }
    return responseCommand;
  }

}


