// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver;

import java.io.IOException;
import java.io.Serializable;

import java.util.Enumeration;
import java.util.Vector;

import edu.ucar.rap.didss.DsMessage;
import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;


/********************************************************************
 * Class representing a DS Server message.
 *
 * @author Nancy Rehak
 */

public class DsServerMsg extends DsMessage implements Serializable
{
  /////////////////////////
  // Constant part types //
  /////////////////////////

  /**
   * A message part containing a RAP URL string.
   */

  public static final int URL_PART = 1;

  /**
   * A message part containing a protocol version number.
   */

  public static final int VERSION_PART = 2;

  /**
   * A message part containing a message serial number.
   */

  public static final int SERIAL_PART = 4;

  /**
   * A message part containing an error string.
   */

  public static final int ERR_STRING_PART = 8;

  /**
   * A message part containing a string.
   */

  public static final int STRING_PART = 16;

  /**
   * A message part containing an integer.
   */

  public static final int INT_PART = 32;

  /**
   * The username under which the client application is running
   */
  public static final int CLIENT_USER_PART = 64;

  /**
   * The host on which the client application is running
   */
  public static final int CLIENT_HOST_PART = 128;

  /**
   * The IP address of the host on which the client application is running
   */
  public static final int CLIENT_IPADDR_PART = 256;

  /**
   * A message part containing relay hosts
   */

  public static final int RELAY_HOSTS_PART = 3818402;

  /////////////////////////////////
  // Constant message categories //
  /////////////////////////////////

  /**
   * A generic message.
   */

  public static final int GENERIC_CATEGORY = 8389420;

  /**
   * A message requesting server status.
   */

  public static final int SERVER_STATUS_CATEGORY = 8389421;

  /**
   * The start of a series of messages for a put.
   */

  public static final int START_PUT_CATEGORY = 8389422;

  /**
   * The start of a series of messages for a get.
   */

  public static final int START_GET_CATEGORY = 8389423;

  /**
   * The end of a series of messages.
   */

  public static final int END_SERIES_CATEGORY = 8389424;


  ////////////////////////////////////////////////////////////////////
  // Constant reserved error codes.  These codes are maskable.  Use //
  // the top order bits only to avoid conflicts.  Only DsServer and //
  // DsServerMgr errors are reserved.  Other errors should be       //
  // defined in client/server protocols.                            //
  // Integers smaler than 16^4 (65,536) are not reserved.           //
  ////////////////////////////////////////////////////////////////////

  /////////////////////////////////
  // DsServer and all subclasses //
  /////////////////////////////////

  /**
   * Bad message error.
   */

  public static final int BAD_MESSAGE_ERR = 0x10000000;  // 16^7 = 268,435,456

  /**
   * Server error.
   */

  public static final int SERVER_ERROR = 0x20000000;

  /**
   * Unknown command error.
   */

  public static final int UNKNOWN_COMMAND_ERR = 0x40000000;

  /**
   * Unused error.
   */

  public static final int NOT_SUPPORTED_ERR = 0x80000000;


  ////////////////////////
  // DsServerMgr errors //
  ////////////////////////

  /**
   * Bad URL provided.
   */

  public static final int BAD_URL_PROVIDED_ERR = 0x01000000;

  /**
   * Bad host provided.  This error is unexpected but recoverable.
   */

  public static final int BAD_HOST_PROVIDED_ERR = 0x02000000;

  /**
   * Bad port provided.  This error is unexpected but recoverable.
   */

  public static final int BAD_PORT_PROVIDED_ERR = 0x04000000;

  /**
   * Service denied error.
   */

  public static final int SERVICE_DENIED_ERR = 0x08000000;

  /**
   * No service available error.
   */

  public static final int NO_SERVICE_AVAILABLE_ERR = 0x00100000;

  /**
   * Next error???
   */

  public static final int NEXT_ERR = 0x00200000;


  ///////////////////////////////////////////////////////////////////
  // Reserved server commands -- used to get information about the //
  // server itself.  These are sent in the "type" field of the     //
  // message, when the message has a category equal to             //
  // DsServerMsg::SERVER_STATUS_CATEGORY.  All clients can use     //
  // these commands with the DsServerMgr.  Other commands should   //
  // be defined as part of the client/server protocol.             //
  ///////////////////////////////////////////////////////////////////

  ///////////////////////
  // DsServer commands //
  ///////////////////////

  /**
   * "Is alive" command.  The server returns an empty message.
   */

  public static final int IS_ALIVE_CMD = 0;

  /**
   * Get number of clients command.  The server returns an
   * integer message.
   */

  public static final int GET_NUM_CLIENTS_CMD = 1;

  /**
   * Server shutdown command.  The server returns an empty message,
   * then calls exit(0).
   */

  public static final int SHUTDOWN_CMD = 2;


  //////////////////////////
  // DsServerMgr commands //
  //////////////////////////

  /**
   * Get number of servers command.  The server returns an integer
   * message.
   */

  public static final int GET_NUM_SERVERS_CMD = 3;

  /**
   * Get server information command.  The server returns an integer
   * and a formatted string which is the list of servers.
   */

  public static final int GET_SERVER_INFO_CMD = 4;

  /**
   * Get failure information command.  The server returns an integer
   * and a formatted string which is the failure list.
   */

  public static final int GET_FAILURE_INFO_CMD = 5;

  /**
   * Get denied services command.  The server returns an integer
   * and a formatted string which is the executable list.
   */

  public static final int GET_DENIED_SERVICES_CMD = 6;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message of the given message type and subtype.
   *
   * @param   msg_type     the message type.
   * @param   msg_subtype  the message subtype.
   */

  public DsServerMsg(int msg_type, int msg_subtype)
  {
    super(msg_type, msg_subtype);

    setMode(-1);
    setFlags(0);
    setMajorVersion(1);
    setMinorVersion(0);
    setSerialNumber(-1);
    //in DsMessage.cc this is set to 0
    setCategory(GENERIC_CATEGORY);
  }

  /************************************
   * Creates a new DS server message from a generic DsMessage that is
   * "known" to really be a DsServerMsg.
   *
   * @param  msg   the generic message to convert.
   *
   * @throws IOException
   *           if there is a problem creating the new message
   *             object from the message bytes of the original
   *             message.
   */

  public DsServerMsg(DsMessage msg)
    throws IOException
  {
    super(msg);
  }

  /************************************
   * Creates a DsServer message from data read from the given input
   * stream
   *
   * @param  stream    stream for reading the data.
   *
   * @throws IOException if there is a problem with the stream.
   */

  public DsServerMsg(CSerializableInputStream stream)
    throws IOException
  {
    super(stream);
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Retrieves an enumeration of the error strings in the message.
   * The enumeration contains String objects.
   *
   * @return  an enumeration of the error strings in the message.
   */

  public Enumeration getErrorStrings()
  {
    Vector string_vector = new Vector();

    Enumeration parts_enum = getPartsByType(ERR_STRING_PART);

    while (parts_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)parts_enum.nextElement();
      ErrorStringPart error_str_part =
        new ErrorStringPart(part);

      String error_string = error_str_part.getErrorString();

      string_vector.addElement(error_string);
    }

    return string_vector.elements();
  }
}
