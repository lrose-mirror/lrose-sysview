// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.IOException;
import java.io.OutputStream;


/*******************************************************************
 * Class representing a request message to be sent to the process
 * mapper.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.ProcmapReply
 */

public class ProcmapRequest extends Procmap
{
  /**
   * Number of bytes in the request message sent to the process
   * mapper.
   */

  private static final int REQUEST_LEN =
    NAME_MAX + INSTANCE_MAX;

  /**
   * Number of bytes in the request message sent to the process
   * mapper when relayed through other hosts.
   */

  private static final int RELAY_REQUEST_LEN =
    NAME_MAX + INSTANCE_MAX + RELAY_HOSTS_MAX;

  /**
   * Requested process name.
   */

  private String _name;

  /**
   * Requested process instance.
   */

  private String _instance;

  /**
   * Relay hosts through which to access process host.
   */
  private String _relayHosts = null;

  /**********************************
   * "Null" constructor.  This constructor creates a ProcmapRequest
   * object with all null fields.  This is the object which is sent
   * to the process mapper when you want information about all of the
   * registered processes.
   */

  public ProcmapRequest()
  {
    this("", "");
  }


  /*********************************
   * Creates a ProcmapRequest object with the given field values.
   *
   * @param name      requested process name.
   * @param instance  requested process instance.
   */

  public ProcmapRequest(String name, String instance)
  {
    _name = name;
    _instance = instance;
  }


  /**
   * Send the request structure out on the indicated output stream.
   * This method does all necessary byte-swapping before sending the
   * request to the process mapper.
   *
   * @param stream     OutputStream where the message should be sent.
   *
   * @exception IOException
   *                   if there is any error sending the message out
   *                     on the output stream.
   */

  public void send(CSerializableOutputStream stream) throws IOException
  {

    // Send the correct message header for a standard or relayed message
    if (_relayHosts == null) {
      SkuHeader header = new SkuHeader(GET_INFO, REQUEST_LEN);
      header.send(stream);
    } else {
      SkuHeader header = new SkuHeader(GET_RELAY_INFO, RELAY_REQUEST_LEN);
      header.send(stream);
    }

    // Now send the request
    byte[] byte_array;

    // If this is to be relayed, send the relay hosts
    if (_relayHosts != null) {
      stream.writeString(_relayHosts, RELAY_HOSTS_MAX);
    }

    // Send the process name and instance
    stream.writeString(_name, NAME_MAX);
    stream.writeString(_instance, INSTANCE_MAX);

    stream.flush();

  }  // end of send()

  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the requested process name to the given value.
   *
   * @param name    new requested process name.
   */

  public void setName(String name)
  {
    _name = name;
  }


  /**
   * Sets the requested process instance to the given value.
   *
   * @param instance   new requested process instance.
   */

  public void setInstance(String instance)
  {
    _instance = instance;
  }

  /**
   * Sets the relay hosts to the given value.
   *
   * @param relayHosts  a String containing colon-separated relay hosts
   */
  public void setRelayHosts(String relayHosts)
  {
    _relayHosts = relayHosts;
  }

  /**
   * Returns the current requested process name.
   *
   * @return   the requested process name.
   */

  public String getName()
  {
    return(_name);
  }


  /**
   * Returns the current requested process instance.
   *
   * @return   the requested process instance.
   */

  public String getInstance()
  {
    return(_instance);
  }

  /**
   * Returns the relay hosts.
   *
   * @return the colon-separated relay hosts
   */
  public String getRelayHosts()
  {
    return _relayHosts;
  }

}  // end of class ProcmapRequest






