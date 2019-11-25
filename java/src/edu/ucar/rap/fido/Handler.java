// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Handler
//
//  $Id: Handler.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido;

import java.net.*;

/**
 *  This class implements a URLStreamHandler for the fido protocol.
 *
 *  To tell the URL class to find this handler, set the java.protocol.handler.pkgs
 *  property to edu.ucar.rap.
 */
public class Handler extends URLStreamHandler
{
  /**  Default FIDO port. */
  private static final int DEFAULT_PORT = 4556;

  /**
   *  Create a new Handler instance.
   */
  public Handler()
  {
  }

  /**
   *  Opens a connection to the object referenced by the URL argument.
   */
  protected URLConnection openConnection( URL u ) throws java.io.IOException
  {
    URLConnection conn = new edu.ucar.rap.fido.net.FIDOURLConnection( u );

    return conn;
  }

  /**
   *  Get the default port.
   */
  protected int getDefaultPort()
  {
    return DEFAULT_PORT;
  }
}


