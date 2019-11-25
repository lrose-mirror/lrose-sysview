// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

/******************************************************************
 * Abstract class containing constants used by the other process
 * mapper classes.
 *
 * @author Nancy Rehak
 */

public abstract class Procmap
{
  ////////////////////
  // String lengths //
  ////////////////////

  /**
   * Number of characters in the process name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int NAME_MAX = 64;

  /**
   * Number of characters in the user name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int USER_MAX = 32;

  /**
   * Number of characters in the host name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int HOST_MAX = 64;

  /**
   * Number of characters in the relay hosts name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int RELAY_HOSTS_MAX = 512;

  /**
   * Number of characters in the process instance field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int INSTANCE_MAX = 64;

  /**
   * Number of characters in the status string field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int STATUS_MAX = 256;

  ////////////////////////////////////
  // Time intervals for registering //
  ////////////////////////////////////

  /**
   * Default process registration interval in seconds.
   */

  public static final int REGISTER_INTERVAL = 60;

  /**
   * Default process purge interval in seconds.  If a process has
   * registered in this interval, it is purged from the mapper.
   */

  public static final int PURGE_INTERVAL = 600;

  ///////////////////
  // Message types //
  ///////////////////

  /**
   * Beginning of message type interval.  All message types should
   * be between this value and the value of REQUEST_LAST.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int REQUEST_FIRST = 400;

  /**
   * Message type indicating a register message.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int REGISTER = 400;

  /**
   * Message type indicating a request for process information message.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int GET_INFO = 401;

  /**
   * Message type indicating a reply message.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int REPLY = 402;

  /**
   * Message type indicating an unregister message.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int UNREGISTER = 403;

  /**
   * Message type indicating a relay request message.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Procmap#REQUEST_LAST
   */

  public static final int GET_RELAY_INFO = 404;

  /**
   * End of message type interval.  All message types should
   * be between this value and the value of REQUEST_FIRST.
   *
   * @see edu.ucar.rap.util118.Procmap#REQUEST_FIRST
   */

  public static final int REQUEST_LAST = 404;

  ///////////////////////////
  // Process status values //
  ///////////////////////////

  /**
   * Process status value indicating that the process is okay.
   */

  public static final int STATUS_OK = 0;
}
