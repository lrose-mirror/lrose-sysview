// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:2:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.IOException;
import java.io.OutputStream;


/*******************************************************************
 * Class representing a request message to be sent to the server
 * mapper.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.ServmapReply
 */

public class ServmapRequest extends Servmap
{
  /**
   * Number of extra bytes at the end of the request message.  These
   * bytes must be sent over the output stream to the server mapper
   * when sending a request message.
   */

  private static final int EXTRA_LEN = 32;

  /**
   * Number of bytes in the request message sent to the server
   * mapper.
   */

  private static final int REQUEST_LEN =
    NAME_MAX + NAME_MAX + INSTANCE_MAX + DIR_MAX + 8 + EXTRA_LEN;

  /**
   * Requested server type.
   */

  private String _serverType;

  /**
   * Requested server subtype.
   */

  private String _serverSubtype;

  /**
   * Requested server instance.
   */

  private String _instance;

  /**
   * Requested server data directory.
   */

  private String _dir;

  /**
   * Flag indicating if realtime data is desired.  Set to 0 for false,
   * anything else for true.
   */

  private int _wantRealtime;

  /**
   * Set to requested time if historical data is desired, 0 otherwise.
   * This value must be given in UNIX format (number of seconds since
   * Jan 1, 1970).
   */

  private int _time;


  /**********************************
   * "Null" constructor.  This constructor creates a ServmapRequest
   * object with all null fields.
   */

  public ServmapRequest()
  {
    this("", "", "", "", 0, 0);
  }


  /*********************************
   * Creates a ServmapRequest object with the given field values.
   *
   * @param type      requested server type.
   * @param subtype   requested server subtype.
   * @param instance  requested server instance.
   */

  public ServmapRequest(String type, String subtype, String instance)
  {
    this(type, subtype, instance, "", 0, 0);
  }


  /*********************************
   * Creates a ServmapRequest object with the given field values.
   *
   * @param type            requested server type.
   * @param subtype         requested server subtype.
   * @param instance        requested server instance.
   * @param data_dir        requested server data directory.
   * @param want_realtime   flag indicating if realtime data desired (0 for
   *                          false, true otherwise).
   * @param time            desired data time (in UNIX format) if historical
   *                          data desired, 0 otherwise.
   */

  public ServmapRequest(String type, String subtype, String instance,
			String data_dir,
                        int want_realtime, int time)
  {
    _serverType = type;
    _serverSubtype = subtype;
    _instance = instance;
    _dir = data_dir;
    
    _wantRealtime = want_realtime;
    _time = time;
  }


  /**
   * Send the request structure out on the indicated output stream.
   * This method does all necessary byte-swapping before sending the
   * request to the server mapper.
   *
   * @param stream     OutputStream where the message should be sent.
   *
   * @exception IOException
   *                   if there is any error sending the message out
   *                     on the output stream.
   */

  public void send(CSerializableOutputStream stream) throws IOException
  {
    // Send the message header

    SkuHeader header = new SkuHeader(GET_SERVER_INFO, REQUEST_LEN);
    header.send(stream);

    // Now send the request

    byte[] byte_array;

    // Send the server type, subtype and instance

    stream.writeString(_serverType, NAME_MAX);
    stream.writeString(_serverSubtype, NAME_MAX);
    stream.writeString(_instance, INSTANCE_MAX);

    // Send the server data directory

    stream.writeString(_dir, DIR_MAX);
    
    // Send the "want realtime" flag

    stream.writeInt(_wantRealtime);

    // Send the requested time

    stream.writeInt(_time);

    // Send the extra padding bytes at the end of the structure

    for (int i = 0; i < EXTRA_LEN; i++)
      stream.writeByte(0);

    stream.flush();

  }  // end of send()


  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Sets the requested server type to the given value.
   *
   * @param type     new requested server type.
   */

  public void setType(String type)
  {
    _serverType = type;
  }


  /**
   * Sets the requested server subtype to the given value.
   *
   * @param subtype     new requested server subtype.
   */

  public void setSubtype(String subtype)
  {
    _serverSubtype = subtype;
  }


  /**
   * Sets the requested server instance to the given value.
   *
   * @param instance     new requested server instance.
   */

  public void setInstance(String instance)
  {
    _instance = instance;
  }


  /**
   * Sets the requested server data directory to the given value.
   *
   * @param data_dir     new requested server data directory.
   */

  public void setDataDirectory(String data_dir)
  {
    _dir = data_dir;
  }


  /**
   * Returns the current requested server type.
   *
   * @return   the requested server type.
   */

  public String getType()
  {
    return(_serverType);
  }


  /**
   * Returns the current requested server subtype.
   *
   * @return   the requested server subtype.
   */

  public String getSubtype()
  {
    return(_serverSubtype);
  }


  /**
   * Returns the current requested server instance.
   *
   * @return   the requested server instance.
   */

  public String getInstance()
  {
    return(_instance);
  }


  /**
   * Returns the current requested server data directory.
   *
   * @return   the requested server data directory.
   */

  public String getDataDirectory()
  {
    return(_dir);
  }
}
