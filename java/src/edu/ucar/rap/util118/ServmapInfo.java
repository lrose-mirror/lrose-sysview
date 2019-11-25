// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;

import java.io.InputStream;
import java.io.IOException;

import java.util.Date;

import edu.ucar.rap.util118.UnixDate;


/********************************************************************
 * Class representing the server information for a single server.
 * This is used to register a server with the server mapper.  When
 * requesting information about servers from the server mapper,
 * this class is generally used indirectly as an element in a
 * ServmapInfoList object.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ServmapInfoList
 */

public class ServmapInfo extends Servmap
{
  /**
   * Number of spare integers in the message.  These integers must
   * be read off of the input stream when receiving information from
   * the server mapper and must be written to the stream when sending
   * information to the server mapper.
   */

  private static final int NUM_SPARES = 6;

  /**
   * Number of extra characters in the message.  These characters must
   * be read off of the input stream when receiving information from
   * the server mapper and must be written to the stream when sending
   * information to the server mapper.
   */

  private static final int NUM_EXTRAS = 128;

  /**
   * The port number being used by the server to service clients.
   */

  private int _port;

  /**
   * Flag indicating if realtime data is available from the server.
   * 0 means false and non-zero means true.
   */

  private int _realtimeAvail;

  /**
   * Start time of data if historical data is available, 0 otherwise.
   */

  private UnixDate _startTime;

  /**
   * End time of data if historical data is available.
   */

  private UnixDate _endTime;

  /**
   * Last time data was received by the server.
   */

  private UnixDate _lastDataTime;

  /**
   * Last time data was requested from the server by a client.
   */

  private UnixDate _lastRequestTime;

  /**
   * The server's current status.  Currently, this will always be set
   * to STATUS_NONE and the server status must be inferred from the 
   * other information.
   *
   * @see edu.ucar.rap.util118.Servmap#STATUS_NONE
   * @see edu.ucar.rap.util118.Servmap#STATUS_OK
   * @see edu.ucar.rap.util118.Servmap#STATUS_NO_DATA
   * @see edu.ucar.rap.util118.Servmap#STATUS_ERR
   */

  private int _status;

  /**
   * Server start time.
   */

  private UnixDate _serverStartTime;

  /**
   * Last time the server registered with the server mapper.  This value
   * is filled in by the server mapper.
   */

  private UnixDate _lastRegisteredTime;

  /**
   * Number of queries received by the server mapper about this server.
   * This value is filled in by the server mapper.
   */

  private int _nServmapQueries;

  /**
   * User data array.  This data is not used by the server mapper.
   */

  private int[] _userData = new int[USER_DATA_MAX];

  /**
   * Number of requests for data received by the server.
   */

  private int _nDataRequests;
 
  /**
   * Number of registrations.  I'm not sure what this value means.
   * This value is filled in by the server mapper.
   */

  private int _nReg;

  /**
   * Server type.
   */

  private String _serverType;

  /**
   * Server subtype.
   */

  private String _serverSubtype;

  /**
   * Server instance.
   */

  private String _instance;

  /**
   * Server data directory.
   */

  private String _dir;

  /**
   * User name under which the server was started.
   */

  private String _user;

  /**
   * Server host.
   */

  private String _host;

  /**
   * Server host IP address.
   */

  private String _ipaddr;

  /**
   * User information.  This information is not used by the server
   * mapper.
   */

  private String _userInfo;


  /***********************************
   * "Null" constructor.  This creates a ServmapInfo object with all
   * fields set to null values.
   */

  public ServmapInfo()
  {
    this(0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
         new int[USER_DATA_MAX], 0, 0,
         "", "", "", "", "", "", "", "");
  }

  /************************************
   * Constructs a ServmapInfo object with the given field values.
   *
   * @param port                 the server's port number.
   * @param realtime_avail       flag indicating if the server has realtime
   *                               data available (0 = false, true otherwise).
   * @param start_time           data start time (in UNIX format) if historical
   *                               data is available from the server, 0
   *                               otherwise.
   * @param end_time             data end time (in UNIX format) if historical
   *                               data is available from the server, 0
   *                               otherwise.
   * @param last_data            last time (in UNIX format) data was received
   *                               by the server.
   * @param last_request         last time (in UNIX format) data was requested
   *                               from the server.
   * @param status               server status (STATUS_NONE, STATUS_OK,
   *                               STATUS_NO_DATA, or STATUS_ERR).
   * @param server_start_time    time (in UNIX format) the server process
   *                               was started.
   * @param last_registered      time (in UNIX format) the server last
   *                               registered with the server mapper.
   * @param n_servmap_queries    number of queries received by the server
   *                               mapper about this server.
   * @param user_data            array of USER_DATA_MAX integers containing
   *                               user-defined data.
   * @param n_data_requests      number of requests for data received by this
   *                               server.
   * @param n_reg                number of times this server has registered
   *                               with the server mapper.
   * @param type                 server type string.
   * @param subtype              server subtype string.
   * @param instance             server instance string.
   * @param dir                  server data directory.
   * @param user                 user name under which the server was started.
   * @param host                 server host name.
   * @param ipaddr               server host IP address.
   * @param user_info            user-defined information.
   */

  public ServmapInfo(int port, int realtime_avail,
                     int start_time, int end_time,
                     int last_data, int last_request,
                     int status, int server_start_time,
                     int last_registered, int n_servmap_queries,
                     int[] user_data,
                     int n_data_requests, int n_reg,
                     String type, String subtype, String instance,
		     String dir,
                     String user, String host, String ipaddr,
                     String user_info)
  {
    _port = port;
    _realtimeAvail = realtime_avail;
    _startTime = new UnixDate(start_time);
    _endTime = new UnixDate(end_time);
    _lastDataTime = new UnixDate(last_data);
    _lastRequestTime = new UnixDate(last_request);
    _status = status;
    _serverStartTime = new UnixDate(server_start_time);
    _lastRegisteredTime = new UnixDate(last_registered);
    _nServmapQueries = n_servmap_queries;

    _userData = user_data;

    _nDataRequests = n_data_requests;
    _nReg = n_reg;

    _serverType = type;
    _serverSubtype = subtype;
    _instance = instance;
    _dir = dir;
    _user = user;
    _host = host;
    _ipaddr = ipaddr;
    _userInfo = user_info;
  }


  /************************************
   * Constructs a ServmapInfo object by reading the field values
   * from the given InputStream.
   *
   * @param stream    InputStream object to read the fields from.
   */

  public ServmapInfo(CSerializableInputStream stream) throws IOException
  {
    _port = stream.readInt();
    _realtimeAvail = stream.readInt();
    _startTime = new UnixDate(stream.readInt());
    _endTime = new UnixDate(stream.readInt());
    _lastDataTime = new UnixDate(stream.readInt());
    _lastRequestTime = new UnixDate(stream.readInt());
    _status = stream.readInt();
    _serverStartTime = new UnixDate(stream.readInt());
    _lastRegisteredTime = new UnixDate(stream.readInt());
    _nServmapQueries = stream.readInt();

    for (int i = 0; i < USER_DATA_MAX; i++)
      _userData[i] = stream.readInt();

    _nDataRequests = stream.readInt();
    _nReg = stream.readInt();

    int spare;
    for (int i = 0; i < NUM_SPARES; i++)
      spare = stream.readInt();

    _serverType = stream.readString(NAME_MAX);
    _serverSubtype = stream.readString(NAME_MAX);
    _instance = stream.readString(INSTANCE_MAX);
    _dir = stream.readString(DIR_MAX);
    _user = stream.readString(USER_MAX);
    _host = stream.readString(HOST_MAX);
    _ipaddr = stream.readString(HOST_MAX);
    _userInfo = stream.readString(USER_INFO_MAX);

    byte extra;
    for (int i = 0; i < NUM_EXTRAS; i++)
      extra = stream.readByte();
  }


  /***********************************
   * Returns the string equivalent of the object.
   *
   * @return        the string equivalent of the object.
   */

  public String toString()
  {
    return(_serverType + " " + _serverSubtype + " " + _instance + " " +
	   _dir + " " +
           _host + " " + _port + " " + _ipaddr + " " + _user + " " +
           _status + " " + _nDataRequests + " " + _nServmapQueries + " " +
           _nReg + " " + _startTime + " " + _endTime + " " + _lastDataTime + " " +
           _lastRegisteredTime + " " + _lastRequestTime + " " + _serverStartTime);
  }


  /*************************************
   * Display's the server information in the given Panel.
   *
   * @param panel     panel to use for display.
   */

  public void showInfo(Panel panel)
  {
    GridBagLayout gb_layout = new GridBagLayout();
    panel.setLayout(gb_layout);

    GridBagConstraints gb_constraints = new GridBagConstraints();

    gb_constraints.anchor = GridBagConstraints.WEST;
    gb_constraints.insets = new Insets(0, 0, 0, 0);

    int row = 0;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Type: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_serverType), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Subtype: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_serverSubtype), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Instance: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_instance), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Data directory: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_dir), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("User: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_user), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Host: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_host), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Port: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(Integer.toString(_port)), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("IP address: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_ipaddr), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Status: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(getStatusString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Server start time: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_serverStartTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Last time registered: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_lastRegisteredTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Number of registrations: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(Integer.toString(_nReg)), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Realtime available?: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(Integer.toString(_realtimeAvail)), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Archive data start time: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_startTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Archive data end time: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_endTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Last data time: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_lastDataTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Last request time: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(_lastRequestTime.toString()), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Num data requests: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(Integer.toString(_nDataRequests)), gb_constraints);

    row++;
    
    gb_constraints.gridx = 0;
    gb_constraints.gridy = row;
    panel.add(new Label("Num servmap queries: "), gb_constraints);

    gb_constraints.gridx = 1;
    gb_constraints.gridy = row;
    panel.add(new Label(Integer.toString(_nServmapQueries)), gb_constraints);

    gb_layout.columnWeights = new double [] { 0.0, 1.0 };
    gb_layout.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0,
                                          0.0, 0.0, 0.0, 0.0, 0.0,
                                          0.0, 0.0, 0.0, 0.0, 0.0,
                                          0.0, 0.0, 0.0, 0.0, 0.0 };
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************
   * Returns the server type string.
   *
   * @return        the server type.
   */

  public String getType()
  {
    return(_serverType);
  }


  /**********************
   * Returns the server subtype string.
   *
   * @return      the server subtype.
   */

  public String getSubtype()
  {
    return(_serverSubtype);
  }


  /***********************
   * Returns the server instance string.
   *
   * @return     the server instance.
   */

  public String getInstance()
  {
    return(_instance);
  }


  /***********************
   * Returns the server data directory.
   *
   * @return     the server data directory.
   */

  public String getDataDirectory()
  {
    return(_dir);
  }


  /***********************
   * Returns the server status.  Currently, this value will always be
   * STATUS_NONE.
   *
   * @return       the current server status.
   *
   * @see edu.ucar.rap.util118.Servmap#STATUS_NONE
   * @see edu.ucar.rap.util118.Servmap#STATUS_OK
   * @see edu.ucar.rap.util118.Servmap#STATUS_NO_DATA
   * @see edu.ucar.rap.util118.Servmap#STATUS_ERR
   */

  public int getStatus()
  {
    return(_status);
  }


  /***********************
   * Returns the server status as a String.
   *
   * @return       the current server status string.
   *
   * @see edu.ucar.rap.util118.Servmap#STATUS_NONE
   * @see edu.ucar.rap.util118.Servmap#STATUS_OK
   * @see edu.ucar.rap.util118.Servmap#STATUS_NO_DATA
   * @see edu.ucar.rap.util118.Servmap#STATUS_ERR
   */

  public String getStatusString()
  {
    String status_string;

    switch(_status)
    {
      case STATUS_NONE :
        status_string = new String("STATUS_NONE");
        break;

      case STATUS_OK :
        status_string = new String("STATUS_OK");
        break;

      case STATUS_NO_DATA :
        status_string = new String("STATUS_NO_DATA");
        break;

      case STATUS_ERR :
        status_string = new String("STATUS_ERR");
        break;

      default :
        status_string = new String("*** invalid status value ***");
        break;
    }

    return(status_string);
  }


  /***********************
   * Returns the last time data was received by the server in the Java
   * Date format.
   *
   * @return         the server's last data time.
   *
   * @see java.util.Date
   */

  public Date getLastDataTime()
  {
    return(_lastDataTime);
  }


  /*************************
   * Returns true if the server has realtime data available, false
   * otherwise.
   *
   * @return            the realtime data available flag.
   */

  public boolean isRealtime()
  {
    return(_realtimeAvail != 0);
  }

}
