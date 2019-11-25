// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:13:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcmapInfo
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.extensions;

import java.io.IOException;
import java.util.TreeMap;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.DateFormater;
import edu.ucar.rap.util118.Procmap;
import edu.ucar.rap.util118.UnixDate;

/********************************************************************
 * Class representing the process information for a single process.
 * This is used to register a process with the process mapper.  When
 * requesting information about processes from the process mapper,
 * this class is generally used indirectly as an element in a
 * ProcmapInfoList object.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ProcmapInfoList
 *
 * Change from util118:  ProcmapInfo is now a TreeMap
 */

public class ProcmapInfo extends TreeMap implements IMapInfoConst
{
  /**
   * PID of the process.
   */

  private int _pid;

  /**
   * Last time the process registered a heartbeat.
   */

  private UnixDate _heartbeatTime;

  /**
   * Process start time.
   */

  private UnixDate _startTime;

  /**
   * The time given in the filename if this info came from a file.
   */

  private UnixDate _fileTime;

  /**
   * The expected maximum number of seconds between registrations for
   * this process.
   */

  private int _maxRegInterval;

  /**
   * The process' current status.  Currently, this will always be set
   * to STATUS_OK and the process status must be inferred from the last
   * heartbeat time.
   *
   * @see edu.ucar.rap.util118.Procmap#STATUS_OK
   */

  private int _status;

  /**
   * Number of registrations for the process.  This value is filled
   * in by the process mapper.
   */

  private int _nReg;

  /**
   * Process name.
   */

  private String _name;

  /**
   * Process instance.
   */

  private String _instance;

  /**
   * Name of host where the process is running.
   */

  private String _host;

  /**
   * User name of process owner.
   */

  private String _user;

  /**
   * Process status string.
   */

  private String _statusStr;


  /***********************************
   * "Null" constructor.  This creates a ProcmapInfo object with all
   * fields set to null values.
   */

  public ProcmapInfo()
  {
    this(0, 0, 0, 0, 0, 0,
         "", "", "", "", "",null);
  }


  /************************************
   * Constructs a ProcmapInfo object with the given field values.
   *
   * @param pid               process PID.
   * @param heartbeat_time    last time (in UNIX format) the process
   *                            registered a heartbeat.
   * @param start_time        time (in UNIX format) the process started.
   * @param max_reg_interval  expected maximum number of seconds
   *                            between process registrations.
   * @param status            current status of the process (currently
   *                            always STATUS_OK).
   * @param n_reg             number of times the process has registered
   *                            with the process mapper.
   * @param name              process name string.
   * @param instance          process instance string.
   * @param host              process host name.
   * @param user              user name under which the process was started.
   * @param status_str        process status string.
   * @param fileTime          the time associated with the XML file that held that status info (or NULL)
   */

  public ProcmapInfo(int pid, int heartbeat_time, int start_time,
                     int max_reg_interval, int status,
                     int n_reg,
                     String name, String instance,
                     String host, String user, String status_str,
                     UnixDate fileTime)
  {
    _pid = pid;
      put( KEY_PID, new Integer( _pid ));
    _heartbeatTime = new UnixDate(heartbeat_time);
      put( KEY_HB_TIME, _heartbeatTime );
    _startTime = new UnixDate(start_time);
      put( KEY_START_TIME, _startTime );
    _maxRegInterval = max_reg_interval;
      put( KEY_MAX_REG_INTERVAL, new Integer( _maxRegInterval * 1000 ));
    _status = status;
      put( KEY_STATUS, new Integer( _status ));
    _nReg = n_reg;
      put( KEY_NUM_REG, new Integer( _nReg ));

    _name = name;
      put( KEY_NAME, _name );
    _instance = instance;
      put( KEY_INSTANCE, _instance );
    _host = host;
      put( KEY_HOST, _host );
    _user = user;
      put( KEY_USER, _user );
    _statusStr = status_str;
      put( KEY_STATUS_STR, _statusStr );

    _fileTime = fileTime;
      put( KEY_FILE_TIME, _fileTime);

  }
  /************************************
   * Constructs a ProcmapInfo object with the given field values.
   *
   * @param pid               process PID.
   * @param heartbeat_time    last time (in UNIX format) the process
   *                            registered a heartbeat.
   * @param start_time        time (in UNIX format) the process started.
   * @param max_reg_interval  expected maximum number of seconds
   *                            between process registrations.
   * @param status            current status of the process (currently
   *                            always STATUS_OK).
   * @param n_reg             number of times the process has registered
   *                            with the process mapper.
   * @param name              process name string.
   * @param instance          process instance string.
   * @param host              process host name.
   * @param user              user name under which the process was started.
   * @param status_str        process status string.
   */

  public ProcmapInfo(int pid, int heartbeat_time, int start_time,
                     int max_reg_interval, int status,
                     int n_reg,
                     String name, String instance,
                     String host, String user, String status_str)
  {
   this(pid,heartbeat_time,start_time,max_reg_interval,status,n_reg,name,instance,host,user,status_str,null);
  }

  /************************************
   * Constructs a ProcmapInfo object by reading the field values
   * from the given InputStream.
   *
   * @param stream    InputStream object to read the fields from.
   */

  public ProcmapInfo(CSerializableInputStream stream) throws IOException
  {
    _pid = stream.readInt();
      put( KEY_PID, new Integer( _pid ));
    _heartbeatTime = new UnixDate(stream.readInt());
      put( KEY_HB_TIME, _heartbeatTime );
    _startTime = new UnixDate(stream.readInt());
      put( KEY_START_TIME, _startTime );
    _maxRegInterval = stream.readInt();
      put( KEY_MAX_REG_INTERVAL, new Integer( _maxRegInterval * 1000));
    _status = stream.readInt();
      put( KEY_STATUS, new Integer( _status ));
     UnixDate _lastRegisteredTime = new UnixDate(stream.readInt());
      //throw _lastRegisteredTime out, because we are now using hearbeatTime exclusively

    _nReg = stream.readInt();
      put( KEY_NUM_REG, new Integer( _nReg ));

    int spare = stream.readInt();

    _name = stream.readString(Procmap.NAME_MAX);
      put( KEY_NAME, _name );
    _instance = stream.readString(Procmap.INSTANCE_MAX);
      put( KEY_INSTANCE, _instance );
    _host = stream.readString(Procmap.HOST_MAX);
      put( KEY_HOST, _host );
    _user = stream.readString(Procmap.USER_MAX);
      put( KEY_USER, _user );
    _statusStr = stream.readString(Procmap.STATUS_MAX);
      put( KEY_STATUS_STR, _statusStr );

//    System.out.println(this);
  }


  /***********************************
   * Returns the string equivalent of the object.
   *
   * @return        the string equivalent of the object.
   */

  public String toString()
  {
    return(_name + " " + _instance + " " + _host + " " + _user + " " +
           _pid + " " + _maxRegInterval + " " + _startTime + " " +
           _nReg + " " + _status + " " + _statusStr);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /*****************************
   * Returns the process name string.
   *
   * @return     the process name.
   */

  public String getName()
  {
    return(_name);
  }


  /*****************************
   * Returns the process instance string.
   *
   * @return     the process instance.
   */

  public String getInstance()
  {
    return(_instance);
  }


  /*****************************
   * Returns the process host name.
   *
   * @return      the process host name.
   */

  public String getHost()
  {
    return(_host);
  }

  /**
   * Sets the host on this ProcmapInfo object. Used by the ProcmapInfoList to override the remote
   * Procmap server's notion of what its host name is, forcing the host name to be whatever host
   * name the querying entity used to contact the Procmap server.
   *
   * @param host  the String host name to assume for this ProcmapInfo object
   */
  void setHost( String host ) {
    _host = host;
    put( KEY_HOST, _host );
  }
  
  /*****************************
   * Returns the process user name.
   *
   * @return      the process user name.
   */

  public String getUser()
  {
    return(_user);
  }


  /*****************************
   * Returns the process ID.
   *
   * @return      the process ID.
   */

  public int getPID()
  {
    return(_pid);
  }


  /*****************************
   * Returns the process status value.  Currently, this value will
   * always be STATUS_OK.
   *
   * @return    the current process status.
   *
   * @see edu.ucar.rap.util118.Procmap#STATUS_OK
   */

  public int getStatus()
  {
    return(_status);
  }


  /*****************************
   * Returns the process status string.
   *
   * @return    the current process status string.
   */

  public String getStatusString()
  {
    return(_statusStr);
  }

  /*****************************
   * Returns the heartbeat time
   *
   * @return      the latest heartbeat time.
   *
   */

  public UnixDate getHeartbeatTime()
  {
    return(_heartbeatTime);
  }

  /*****************************
   * Returns the file time
   *
   * @return      the file time
   *
   */

  public UnixDate getFileTime()
  {
    return(_fileTime);
  }

   /*****************************
   * Returns the start time
   *
   * @return      the start time.
   *
   */

  public UnixDate getStartTime()
  {
    return(_startTime);
  }


  /*****************************
   * Returns the number of registrations.
   *
   * @return     the number of registrations.
   */

  public int getNumRegistrations()
  {
    return(_nReg);
  }

  /*****************************
   * Returns the process registration interval in msec.
   *
   * @return     the process registration interval in msec.
   */

  public long getRegisterInterval()
  {
    return((long)_maxRegInterval * 1000);
  }

  /****************************
   * Pretty Print
   *
   */

  public void print()
  {

    System.out.println("---------------------------------------------");
    System.out.println("Procmap Info :");
    System.out.println("name : " + _name);
    System.out.println("pid : " + _pid);
    System.out.println("instance : " + _instance);
    System.out.println("host : " + _host);
    System.out.println("user : " + _user);
    System.out.println("heartbeatTime : " + DateFormater.format(_heartbeatTime,"yyyy/MM/dd hh:mm:ss"));
    System.out.println("startTime : " + DateFormater.format(_startTime,"yyyy/MM/dd hh:mm:ss"));
    System.out.println("maxRegInterval : " + _maxRegInterval);
    System.out.println("status : " + _status);
    System.out.println("nReg : " + _nReg);
  }

}  // end of class ProcmapInfo


