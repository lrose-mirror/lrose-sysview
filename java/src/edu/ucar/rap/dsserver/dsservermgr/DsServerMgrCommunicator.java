// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:23 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver.dsservermgr;

import java.io.IOException;
import java.util.Enumeration;

import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.didss.DsUrlInvalidException;
import edu.ucar.rap.dsserver.Communicator;
import edu.ucar.rap.dsserver.DsLocator;
import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.dsserver.UrlPart;

/**
 * DsSvrMgrSocket.cc
 *
 * Paddy McCarthy, RAP, NCAR, POBox 3000, Boulder, CO, 80307-3000
 *
 * Jan 1999
 *
 * PORTED to Java: Aaron Braeckel 1/19/06
 *
 */

/**
 * This version of findPortForURL() opens the connection, makes
 * the enquiry and closes the connection
 */
public class DsServerMgrCommunicator extends Communicator
{
  public static final String EXEC_NAME = "DsServerMgr";

  /**
   * Makes a request to the DsServerMgr to ask for the URL/port of the given URL.  Contacts
   * the DsServerMgr on the same host at the default port for DsServerMgr.
   * @param url the URL of the server to look up (such as an MDV or SPDB URL)
   * @param timeoutMs the timeout when connecting and reading data
   * @return a "resolved" URL that points to where the DsServerMgr indicated
   * @throws IOException
   */
  public DsUrl findActualUrl( DsUrl url, int timeoutMs )
      throws IOException
  {
    DsServerMgrMsg msg = new DsServerMgrMsg();
    msg.setCategory( DsServerMsg.GENERIC_CATEGORY );
    UrlPart urlPart = new UrlPart( url.toString() );
    msg.addPart( urlPart );
    DsUrl mgrUrl;
    try
    {
      //build the URL we will use to contact the DsServerMgr
      //put in a dummy protocol here to make sure the DsUrl does not fail.  It should get
      //ignored by everything else
      mgrUrl = new DsUrl( "mgrp:://"+url.getHost()+":"+ DsLocator.getDefaultPort( EXEC_NAME )+":" );

      //if the url to the service we are looking up has a tunnel, use a tunnel
      //when contacting the DsServerMgr.  Otherwise if the server is behind a
      //you can get "Connection refused" error messages all over the place
      if( url.getTunnelUrl() != null ){
        mgrUrl.setTunnelUrl( url.getTunnelUrl() );
      }
    }
    catch( DsUrlInvalidException e )
    {
      e.printStackTrace();
      throw new IOException( e.getMessage() );
    }

    //we don't want to contact the DsServerMgr trying to find the well-known address of
    //the DsServerMgr, so set allowMgrContact to false.  :)
    DsServerMsg replyMessage = sendMessage( msg, mgrUrl, timeoutMs, false );

    Enumeration parts = replyMessage.getPartsByType( DsServerMsg.URL_PART );
    if( !parts.hasMoreElements() )
    {
      throw new IOException( "Reply from server did not contain a URL." );
    }
    DsMsgPart part = (DsMsgPart) parts.nextElement();
    UrlPart serverUrlPart = new UrlPart( part );
    String returnedUrl = serverUrlPart.getUrlString();
    try
    {
      return new DsUrl( returnedUrl );
    }
    catch( DsUrlInvalidException e )
    {
      e.printStackTrace();
      throw new IOException( "Invalid URL format returned from server, cause: "+ e.getMessage() );
    }
  }
}


