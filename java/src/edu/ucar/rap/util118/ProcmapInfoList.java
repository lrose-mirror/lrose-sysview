// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.IOException;

import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

import java.util.Enumeration;
import java.util.Vector;


/**************************************************************
 * Class representing a list of ProcmapInfo objects.  This is generally
 * used when requesting process status from the process mapper.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ProcmapInfo
 */

public class ProcmapInfoList
{
  /**
   * List of ProcmapInfo objects.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */

  private Vector _list;


  /********************************
   * "Null" constructor.  This creates an empty list of ProcmapInfo
   * objects.
   */

  public ProcmapInfoList()
  {
    _list = new Vector();
  }


  /********************************
   * Loads the information for all processes registered with the
   * process mapper located on each host in Vector hosts
   *
   */

  public void load(Vector hosts) throws UnknownHostException, IOException
  {
    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements()) {
      Object obj = host_enum.nextElement();
      if (obj instanceof String) {
        load((String)obj);
      }
    }
  }
     
  /********************************
   * Loads the information for all processes registered with the process mapper
   * located on each host in Vector hosts, catching any exceptions and 
   * continuing with the rest of the hosts.
   *
   * @param  hosts  a Vector of hosts to load process info from 
   */
  public void loadSafely(Vector hosts) {
    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements()) {
      Object obj = host_enum.nextElement();
      if (obj instanceof String) {
        try {
          load((String)obj);
        } catch (UnknownHostException e) {
          // e.printStackTrace();
        } catch (IOException e) {
          // e.printStackTrace();
        }
      }
    }
  }

  /********************************
   * Loads the information for all processes registered with the
   * default process mapper.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load() throws UnknownHostException, IOException
  {
    String host = System.getProperty("rap.util118.procmap_host", "localhost").trim();
    int port = Integer.getInteger("rap.util118.procmap_port",
                                  5433).intValue();

    load(host, port);
  }


  /********************************
   * Loads the information for all processes registered with the
   * process mapper on the specified host.
   *
   * @param host   process mapper host name.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load(String host) throws UnknownHostException, IOException
  {
    int port = Integer.getInteger("rap.util118.procmap_port",
                                      5433).intValue();

    load(host, port);
  }


  /********************************
   * Loads the information for all processes registered with the process 
   * mapper on the specified host and port. The host may  a colon separated
   * list of relay hosts used to access the host.
   *
   * @param host   process mapper host name or a colon separated list of hosts
   *               through which to relay.
   * @param port   process mapper port number.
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
    Socket procmap_socket = null;
    String relayHosts = null;

    // Check if we are relaying the request through other hosts
    int i;
    if ((i = host.indexOf(":")) != -1) {
      relayHosts = host.substring(i+1);
      host = host.substring(0,i);
    }

    try
    {
      // Try to connect to the process mapper
      procmap_socket = new Socket(host, port);

      // Send the request to the process mapper
      ProcmapRequest request = new ProcmapRequest();
      if (relayHosts != null) {
        request.setRelayHosts(relayHosts);
      }

      CSerializableOutputStream output_stream =
	new CSerializableOutputStream(procmap_socket.getOutputStream());
      
      request.send(output_stream);

      // Process the response from the process mapper.

      CSerializableInputStream input_stream =
	new CSerializableInputStream(procmap_socket.getInputStream());
      
      load(input_stream);

    }
    finally
    {
      // Close the socket

      if (procmap_socket != null)
        procmap_socket.close();
    }
  }


  /********************************
   * Loads the information for all processes as received on the given
   * input stream.  The input stream is generally a socket connection
   * with a process mapper.
   *
   * @param stream    the InputStream object with the process information.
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

    ProcmapReply reply = new ProcmapReply(stream);

    ProcmapInfo info;

    for (int i = 0; i < reply.getNProcesses(); i++)
    {
      info = new ProcmapInfo(stream);
      _list.addElement(info);
    }
  }  // end of load()


  /************************
   * Remove all elements from the ProcmapInfo list.
   */

  public void removeAllElements()
  {
    _list.removeAllElements();
  }  // end of removeAllElements()


  /**************************
   * Find the first occurrence of the indicated process in the list.
   *
   * @param name        process name.
   * @param instance    process instance.
   * @param host        process host name.
   *
   * @return            the desired ProcmapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */
  public ProcmapInfo findProcess(String name, String instance, String hostIp)
  {
    ProcmapInfo info;
    Enumeration list_enum = _list.elements();

    while (list_enum.hasMoreElements())
    {
      info = (ProcmapInfo)list_enum.nextElement();
       
      String infoHostIp = new String("");

      try {
        infoHostIp = InetAddress.getByName(info.getHost()).getHostAddress();
      }
      catch (UnknownHostException e) {
        System.err.println("Skipping hostIp verification, because " + info.getHost() + " (this is the host in the procmap entry) is not a recognized host.");
        System.err.println("ProcmapInfo : " + info);
        // System.err.println(e);
      }
      finally {
        if ( (infoHostIp.length() == 0 || infoHostIp.equals(hostIp)) &&
            info.getName().equals(name) &&
            info.getInstance().equals(instance)) {
          return(info);
        }
      }
    }  // endwhile

    return(null);

  }  // end of findProcess()

  /**
   * Find the first occurrence of the indicated process in the list.
   *
   * @param name        a String containing the process name
   * @param instance    a String containing the process instance
   *
   * @return            the desired ProcmapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */
  public ProcmapInfo findProcess(String name, String instance) {

    ProcmapInfo info;
    Enumeration list_enum = _list.elements();

    while (list_enum.hasMoreElements()) {
      info = (ProcmapInfo)list_enum.nextElement();       
      if (info.getName().equals(name) && info.getInstance().equals(instance)) {
        return(info);
      }
    }

    return(null);
  }

  /****************************
   * Print each of the ProcmapInfo in my list
   *
   */

  public void print()
  {
    ProcmapInfo info;
    Enumeration list_enum = _list.elements();

    System.out.println();
    System.out.println("ProcmapInfoList -");
    System.out.println(getNProcesses() + " processes :");

    while (list_enum.hasMoreElements()) 
    {
       info = (ProcmapInfo)list_enum.nextElement();

       info.print();
    }
  }

  /*****************************
   * Returns the number of processes in the list
   *
   * @return     the number of processes in the list.
   */

  public int getNProcesses()
  {
    return(_list.size());
  }

}  // end of class ProcmapInfoList
