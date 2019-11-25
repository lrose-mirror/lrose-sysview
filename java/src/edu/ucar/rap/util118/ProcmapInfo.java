// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;

import java.io.InputStream;
import java.io.IOException;

/********************************************************************
 * Class representing the process information for a single process.
 * This is used to register a process with the process mapper.  When
 * requesting information about processes from the process mapper,
 * this class is generally used indirectly as an element in a
 * ProcmapInfoList object.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ProcmapInfoList
 */

public class ProcmapInfo extends Procmap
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
   * Value filled in by the process mapper.  I'm not sure how this
   * differs from _heartbeatTime.
   */

  private UnixDate _lastRegisteredTime;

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
    this(0, 0, 0, 0, 0, 0, 0,
         "", "", "", "", "");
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
   * @param last_registered   time (in UNIX format) the process last
   *                            registered with the process mapper.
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
                     int last_registered, int n_reg,
                     String name, String instance,
                     String host, String user, String status_str)
  {
    _pid = pid;
    _heartbeatTime = new UnixDate(heartbeat_time);
    _startTime = new UnixDate(start_time);
    _maxRegInterval = max_reg_interval;
    _status = status;
    _lastRegisteredTime = new UnixDate(last_registered);
    _nReg = n_reg;

    _name = name;
    _instance = instance;
    _host = host;
    _user = user;
    _statusStr = status_str;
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
    _heartbeatTime = new UnixDate(stream.readInt());
    _startTime = new UnixDate(stream.readInt());
    _maxRegInterval = stream.readInt();
    _status = stream.readInt();
    _lastRegisteredTime = new UnixDate(stream.readInt());
    _nReg = stream.readInt();

    int spare = stream.readInt();

    _name = stream.readString(NAME_MAX);
    _instance = stream.readString(INSTANCE_MAX);
    _host = stream.readString(HOST_MAX);
    _user = stream.readString(USER_MAX);
    _statusStr = stream.readString(STATUS_MAX);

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
   * Returns the last registered time
   *
   * @return      the latest registered time.
   *
   */

  public UnixDate getLastRegTime()
  {
    return(_lastRegisteredTime);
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
    System.out.println("heartbeatTime : " + DateFormater.format(_heartbeatTime));
    System.out.println("startTime : " + DateFormater.format(_startTime));
    System.out.println("maxRegInterval : " + _maxRegInterval);
    System.out.println("status : " + _status);
    System.out.println("lastRegisteredTime : " + DateFormater.format(_lastRegisteredTime));
    System.out.println("nReg : " + _nReg);
  }

}  // end of class ProcmapInfo
