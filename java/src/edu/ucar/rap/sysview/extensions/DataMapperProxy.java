// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:13:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DataMapperProxy
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.extensions;

import edu.ucar.rap.util118.CSerializableOutputStream;
import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.didss.DsMessage;
import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.dsserver.RelayHostsPart;
import edu.ucar.rap.sysview.params.Parameters;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.IOException;

import java.net.Socket;
import java.net.UnknownHostException;

import java.util.Enumeration;
import java.util.Vector;

/************************************************************
 *  	
 * DataMapperProxy
 *
 * Class used as an interface to the Data Mapper process.
 * Usually used by the Procview/ProcviewEdit process to
 * query for data set status.
 *
 * @author John Teague  
 *
 ***********************************************************/

public class DataMapperProxy 
{
  // 
  // Message types (see data_mapper.h)
  //
  public static final int DS_MESSAGE_TYPE_DMAP   = 3818000;
  public static final int DMAP_REQ_ALL_SETS_INFO = 3818203;
  public static final int DMAP_REPLY_WITH_INFO   = 3818205;
  public static final int DMAP_RELAY_HOSTS_PART  = 3818402;
  // 
  // Error flags (data_mapper.h)
  // 
  public static final int DMAP_REPLY_OK		= 3818302; 
  public static final int DMAP_REPLY_ERROR 	= 3818303;

  //
  // Null constructor
  //

  public DataMapperProxy()
  {
  }

  //
  // Data members
  // 

  // DataMapper socket

  Socket _datamap_socket = null;

  // DataMapper output stream

  CSerializableOutputStream _output_stream = null;
   
  // DataMapper input stream

  CSerializableInputStream _input_stream = null;
   
  //
  // Accessors
  //

  public Socket dmSocket()
  {
    return _datamap_socket;
  }

  public CSerializableOutputStream dmStreamOut()
  {
    return _output_stream;
  }

  public CSerializableInputStream dmStreamIn()
  {
    return _input_stream;
  }

  /************************************************
   * connectToDataMapper
   * 
   * Create a socket to the host:port and create an
   * input/output stream pair to the host:port 
   *
   * @param host	Data Mapper host
   * @param port	Data Mapper port
   * @return 		success/failure
   ************************************************/
   
  public boolean connectToDataMapper(String host, int port) 
    throws UnknownHostException, IOException
  {
    boolean status = true;
    try 
    {
       // Try to connect to the Data Mapper

       _datamap_socket = new Socket(host, port);  
       _datamap_socket.setSoTimeout( 3000 );
      
       // Create output stream to Data Mapper
      
       _output_stream = new CSerializableOutputStream(_datamap_socket.getOutputStream());

       // Create input stream to Data Mapper

       _input_stream = new CSerializableInputStream(_datamap_socket.getInputStream());
    }
    catch (UnknownHostException e) 
    {
      System.err.println("DataMapperProxy.connectToDataMapper(...): " + e);
      System.err.println("Host: " + host + " Port: " + port);
     
      closeConnToDataMapper();
      status = false;
    }
    catch (IOException e) 
    {
      System.err.println("DataMapperProxy.connectToDataMapper(...): " + e);
      System.err.println("Host: " + host + " Port: " + port);

      closeConnToDataMapper();
      status = false;
    }

    return status;
  }
  
  /************************************************
   * closeConnToDataMapper
   * 
   ***********************************************/

  public void closeConnToDataMapper()
    throws IOException
  {
    if (_datamap_socket != null) {
      _datamap_socket.close();
    }
  }

  /**
   * 
   * requestUpdateStatus
   *
   * @param DatamapInfoList to be populated with data set status
   * @return success/fail 
   **/

  public boolean requestUpdateStatus(DatamapInfoList dmInfoList)
      throws UnknownHostException, IOException
  {
    Parameters p = Parameters.getInstance();
    String host = p.dataset.datamapHost.getValue();//System.getProperty("rap.util118.datamap_host", "localhost").trim();
    int port = p.dataset.datamapPort.getValue();//Integer.getInteger("rap.util118.datamap_port", 5434).intValue();

    return (requestUpdateStatus(host, port, dmInfoList)); 
  }

  /**
   *
   * requestUpdateStatus
   *
   * @param DatamapInfoList to be populated with data set status
   * @param hosts list of hosts to query
   * @return success/fail
   **/
  public boolean requestUpdateStatus(DatamapInfoList dmInfoList,
                                     Vector hosts)
      throws UnknownHostException, IOException
  {
    boolean status = true;
    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements() && status) {
      Object obj = host_enum.nextElement();

      if (obj instanceof String) {
        status = requestUpdateStatus((String)obj, dmInfoList);
      } 
    }

    return status;
  }
    
  /**
   * Gets the status of a list of hosts, catching any exceptions and 
   * continuing with the other hosts.
   *
   * @param DatamapInfoList to be populated with data set status
   * @param hosts list of hosts to query
   * @return success/fail
   **/
  public boolean requestUpdateStatusSafely(DatamapInfoList dmInfoList,
                                           Vector hosts) {
    boolean status = true;
    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements() && status) {
      Object obj = host_enum.nextElement();

      if (obj instanceof String) {
        try {
          status = requestUpdateStatus((String)obj, dmInfoList);
        } catch (UnknownHostException e) {
          e.printStackTrace();
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }

    return status;
  }

  /**
   * 
   * requestUpdateStatus
   *
   * @param host Data Mapper host
   * @param DatamapInfoList to be populated with data set status
   * @return success/fail 
   *
   **/

  public boolean requestUpdateStatus(String host, DatamapInfoList dmInfoList)
      throws UnknownHostException, IOException
  {
    int port = Parameters.getInstance().dataset.datamapPort.getValue();
        //Integer.getInteger("rap.util118.datamap_port", 5434).intValue();

    return (requestUpdateStatus(host, port, dmInfoList));
  }

  /**
   * 
   * requestUpdateStatus
   *
   * Connect to the Data Mapper, send a DMAP_REQ_ALL_SETS_INFO type
   * DsMessage request, receive the DMAP_REPLY_WITH_INFO message
   * and populate the return Info List with the response.
   *
   * @param host Data Mapper host
   * @param port Data Mapper port
   * @param DatamapInfoList to be populated with data set status
   * @return success/fail 
   * @see edu.ucar.rap.didss.DsMessage
   * @see edu.ucar.rap.util118.DataMapInfoList
   *
   **/

  public boolean requestUpdateStatus(String host, int port, DatamapInfoList dmInfoList)
      throws UnknownHostException, IOException
  {
    if (dmInfoList == null) {
       dmInfoList = new DatamapInfoList();
    }

    // Check if we are relaying the request through other hosts
    String relayHosts = null;
    int i;
    String rawHost = host;
    if ((i = host.indexOf(":")) != -1) {
      relayHosts = host.substring(i+1);
      host = host.substring(0,i);
    }

    // Connect to the data mapper   
    if (connectToDataMapper(host, port) == false) {
      System.err.println("Error connecting to Data Mapper");
      System.err.println("Dmap Host : " + host);
      System.err.println("Dmap Port : " + port);
      return (false);
    }

    // Create request message
    // Type :    DS_MESSAGE_TYPE_DMAP
    // Subtype : DMAP_REQ_ALL_SETS_INFO
    // Category: StartGet 	(see rap.edu.ucar.dsserver.DsServerMsg)
    
    DsMessage reqMsg = new DsMessage(DS_MESSAGE_TYPE_DMAP, 
                                     DMAP_REQ_ALL_SETS_INFO);
    reqMsg.setCategory(DsServerMsg.START_GET_CATEGORY);
    // If this is a relayed message, add the relay part
    if (relayHosts != null) {
      RelayHostsPart relayHostsPart = new RelayHostsPart(relayHosts);
      reqMsg.addPart(relayHostsPart);
    }

    // Send the request to the Data Mapper 
    reqMsg.write(dmStreamOut());

    // Get response containing the info for ALL data sets
    DsMessage rspMsg = new DsMessage(dmStreamIn());

    // Close connection to the Data Mapper
    closeConnToDataMapper();

    // Check return type
    if ((rspMsg.getType() != DS_MESSAGE_TYPE_DMAP) ||
        (rspMsg.getSubType() != DMAP_REPLY_WITH_INFO))  {
       throw new IOException("Unexpected response messgae type : " + rspMsg.getType());
    }
    
    // Check for error flag
    if (rspMsg.getFlags() == DMAP_REPLY_ERROR) {
      throw new IOException("Reply Error flag set");
    }

    // Assign the response message INFO to the DataMapInfoList
    dmInfoList.add(rspMsg, rawHost);

    return (true);

  } // requestUpdateStatus
 
} // End of class DataMapperProxy
  


