// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.InputStream;
import java.io.IOException;

import java.net.Socket;
import java.net.UnknownHostException;

import java.util.Enumeration;
import java.util.Vector;


/**************************************************************
 * Class representing a list of ServmapInfo objects.  This is generally
 * used when requesting server status from the server mapper.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ServmapInfo
 */

public class ServmapInfoList
{
  /**
   * List of ServmapInfo objects.
   *
   * @see edu.ucar.rap.util118.ServmapInfo
   */

  private Vector _list;


  /********************************
   * "Null" constructor.  This creates an empty list of ServmapInfo
   * objects.
   */

  public ServmapInfoList()
  {
    _list = new Vector();
  }


  /********************************
   * Loads the information for all servers registered with the
   * default server mapper.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load() throws UnknownHostException, IOException
  {
    String host = System.getProperty("rap.util118.servmap_host", "localhost").trim();
    int port = Integer.getInteger("rap.util118.servmap_port",
                                      5432).intValue();

    load(host, port);
  }


  /********************************
   * Loads the information for all servers registered with the
   * server mapper on the specified host.
   *
   * @param host   server mapper host name.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load(String host) throws UnknownHostException, IOException
  {
    int port = Integer.getInteger("rap.util118.servmap_port",
                                      5432).intValue();

    load(host, port);
  }


  /********************************
   * Loads the information for all servers registered with the
   * server mapper on the specified host and port.
   *
   * @param host   server mapper host name.
   * @param port   server mapper port number.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load(String host, int port)
    throws UnknownHostException, IOException
  {
    Socket servmap_socket = null;

    try
    {
      // Try to connect to the process mapper

      servmap_socket = new Socket(host, port);

      // Send the request to the process mapper

      ServmapRequest request = new ServmapRequest();
      CSerializableOutputStream output_stream =
	new CSerializableOutputStream(servmap_socket.getOutputStream());
      
      request.send(output_stream);

      // Process the response from the process mapper

      CSerializableInputStream input_stream =
	new CSerializableInputStream(servmap_socket.getInputStream());
      
      load(input_stream);

    }
    finally
    {
      // Close the socket

      if (servmap_socket != null)
        servmap_socket.close();
    }
  }


  /********************************
   * Loads the information for all servers as received on the given
   * input stream.  The input stream is generally a socket connection
   * with a server mapper.
   *
   * @param stream    the InputStream object with the server information.
   *
   * @exception UnknownHostException
   *                  if the host name is not known by the system.
   * @exception IOException
   *                  if there is any error reading the information
   *                  from the socket.
   */

  public void load(CSerializableInputStream stream) throws IOException
  {
    // Pull all of the information off of the stream

    SkuHeader header = new SkuHeader(stream);

    ServmapReply reply = new ServmapReply(stream);

    ServmapInfo info;

    for (int i = 0; i < reply.getNServers(); i++)
    {
      info = new ServmapInfo(stream);
      _list.addElement(info);
    }
  }  // end of load()


  /*****************************
   * Remove all elements from the ServmapInfo list.
   */

  public void removeAllElements()
  {
    _list.removeAllElements();
  }  // end of removeAllElements()


  /******************************
   * Find the first occurrence of the indicated server in the list.
   *
   * @param type        server type.
   * @param subtype     server subtype.
   * @param instance    server instance.
   *
   * @return            the desired ServmapInfo object, or null if the
   *                      server isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ServmapInfo
   */

  public ServmapInfo findServer(String type, String subtype, String instance)
  {
    ServmapInfo info;
    Enumeration list_enum = _list.elements();

    while (list_enum.hasMoreElements())
    {
      info = (ServmapInfo)list_enum.nextElement();

      if (info.getType().equals(type) &&
          info.getSubtype().equals(subtype) &&
          info.getInstance().equals(instance))
        return(info);

//      System.out.println("Info " + info.getType() + " " +
//                         info.getSubtype() + " " +
//                         info.getInstance() + " doesn't equal server " +
//                         type + " " + subtype + " " + instance);
    } // endwhile

    return(null);

  }  // end of findServer()


  /*****************************
   * Returns the number of servers in the list
   *
   * @return     the number of servers in the list.
   */

  public int getNServers()
  {
    return(_list.size());
  }

}  // end of class ServmapInfoList
