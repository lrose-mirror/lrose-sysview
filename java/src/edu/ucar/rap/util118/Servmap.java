// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;


/******************************************************************
 * Abstract class containing constants used by the other server
 * mapper classes.
 *
 * @author Nancy Rehak
 */

public abstract class Servmap
{
  ////////////////////
  // String lengths //
  ////////////////////

  /**
   * Number of characters in the server type and server subtype fields.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int NAME_MAX = 32;

  /**
   * Number of characters in the host name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int HOST_MAX = 64;

  /**
   * Number of characters in the user name field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int USER_MAX = 32;

  /**
   * Number of characters in the server instance field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int INSTANCE_MAX = 64;

  /**
   * Number of characters in the user information field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int USER_INFO_MAX = 64;

  /**
   * Number of characters in the directory field.
   * This is the number of characters that must be used when
   * communicating with a C program.
   */

  public static final int DIR_MAX = 128;

  ///////////////////
  // Array lengths //
  ///////////////////

  /**
   * Number of integers in the user information array.  This
   * is user specific information that is not used by the server
   * mapper.
   */

  public static final int USER_DATA_MAX = 8;

  /**
   * Number of bytes to swap in the ServmapInfo object when sent or
   * received over a stream.
   *
   * @see edu.ucar.rap.util118.ServmapInfo
   */

  public static final int INFO_NBYTES_SWAP = 72;


  ///////////////////
  // Message types //
  ///////////////////

  /**
   * Beginning of message type interval.  All message types should
   * be between this value and the value of REQUEST_LAST.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int REQUEST_FIRST = 300;

  /**
   * Message type indicating a register message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int REGISTER_SERVER = 300;

  /**
   * Message type indicating a request for server information message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int GET_SERVER_INFO = 301;

  /**
   * Message type indicating a reply message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int REPLY = 302;

  /**
   * Message type indicating an unregister message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int UNREGISTER_SERVER = 303;

  /**
   * Message type indicating a server last data message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int LAST_DATA = 304;

  /**
   * Message type indicating a server data times message.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   * @see edu.ucar.rap.util118.Servmap#REQUEST_LAST
   */

  public static final int DATA_TIMES = 305;

  /**
   * End of message type interval.  All message types should
   * be between this value and the value of REQUEST_FIRST.
   *
   * @see edu.ucar.rap.util118.Servmap#REQUEST_FIRST
   */

  public static final int REQUEST_LAST = 305;

  //////////////////////////
  // Server status values //
  //////////////////////////

  /**
   * Server status value indicating that the server has not set
   * its status value.
   */

  public static final int STATUS_NONE = 0;

  /**
   * Server status value indicating that the server is okay.
   */

  public static final int STATUS_OK = 1;

  /**
   * Server status value indicating that the server has no data.
   */

  public static final int STATUS_NO_DATA = 2;

  /**
   * Server status value indicating that the server is in an error state.
   */

  public static final int STATUS_ERR = 3;

}
