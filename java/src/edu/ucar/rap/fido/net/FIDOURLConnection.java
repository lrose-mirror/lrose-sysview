// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  FIDOURLConnection
//
//  $Id: FIDOURLConnection.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.net;

import java.net.*;
import java.io.OutputStream;
import java.io.InputStream;

/**
 *  This class implements URLConnection for the fido protocol.
 */
public class FIDOURLConnection extends URLConnection
{
  /**  The default FIDO port. */
  private static final int DEFAULT_PORT = 4556;

  /**  The socket connection. */
  Socket socket;

  /**
   *  Create a new FIDOURLConnection instance.
   */
  public FIDOURLConnection( URL u )
  {
    super( u );

    // By default, FIDO connections are used for both input and output.
    setDoInput( true );
    setDoOutput( true );
  }

  /**
   *  Connect to the FIDO server described in the URL.
   */
  public void connect() throws java.io.IOException
  {
    URL u = getURL();

    //  Return if already connected.
    if( connected )
    {
      return;
    }

    //  Get the internet address of the host
    InetAddress dst = InetAddress.getByName( u.getHost() );

    //  Get the host port if contained in the URL, or the default.
    int port = ( u.getPort() != -1 ) ? u.getPort() : DEFAULT_PORT;

    //  Open a socket to the connection
    socket = new Socket( dst, port );
  }

  /**
   *  Returns an output stream that writes to this connection.
   */
  public OutputStream getOutputStream() throws java.io.IOException
  {
    OutputStream os = null;
    if( socket != null )
    {
      os = socket.getOutputStream();
    }
    return os;
  }

  /**
   *  Returns an input stream that reads from this open connection.
   */
  public InputStream getInputStream() throws java.io.IOException
  {
    InputStream is = null;
    if( socket != null )
    {
      is = socket.getInputStream();
    }
    return is;
  }

}


