// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:4 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.dsserver;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serializable;

import edu.ucar.rap.didss.DsMsgPart;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;


/********************************************************************
 * Class the hostname under which the client application is running
 *
 * @author margolis@ucar.edu, braeckel@ucar.edu
 */

public class ClientHostPart extends DsMsgPart implements Serializable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * The hostname
   */

  private String _hostName;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new host name part from the given information.
   *
   * @param     the hostname string.
   */

  public ClientHostPart(String host_name)
  {
    super(DsServerMsg.CLIENT_HOST_PART, 0);

    // Save the given information

    setHostName(host_name);

  }

  /************************************
   * Creates a new hostname part from a generic DsMsgPart that is
   * "known" to really be a ClientHostPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public ClientHostPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);

    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.CLIENT_HOST_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
                                         DsServerMsg.CLIENT_HOST_PART));

    // Read the internal information from the message part

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(_buf));

    try
    {
      readBytes(stream);
    }
    catch (IOException exc)
    {
      exc.printStackTrace();
    }

  }


  ///////////////////
  // Input methods //
  ///////////////////

  /************************************
   * Reads the part information from the given stream.
   *
   * @param stream       stream to read from.
   *
   * @throws IOException if there is an error reading a value from the stream.
   */

  protected void readBytes(CSerializableInputStream stream)
    throws IOException
  {
    setHostName(stream.readString(getLength()));
  }


  ////////////////////
  // Output methods //
  ////////////////////

  /************************************
   * Prints the part information to the given stream.
   *
   * @param stream      stream to use for printing.
   */

  public void print(PrintStream stream)
  {
    stream.println("Client Hostname part:");
    stream.println("========");

    super.print(stream);

    stream.println("   hostname string = " + _hostName);
    stream.println();
  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Loads the message part data buffer from the internal part information.
   */

  protected void loadBuffer()
  {
    // Make the buffer an input stream so we can just write the
    // information into the buffer.

    ByteArrayOutputStream b_stream =
      new ByteArrayOutputStream();

    CSerializableOutputStream stream =
      new CSerializableOutputStream(b_stream);

    // Write the data

    try
    {
      stream.writeString(_hostName, getLength());
    }
    catch (IOException exc)
    {
      exc.printStackTrace();
    }

    // Convert the stream to a byte array

    _buf = b_stream.toByteArray();

  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Sets the host name to the given value.
   *
   * @param host_name     the new host name
   */

  public void setHostName(String host_name)
  {
    // Save the hostname string

    _hostName = host_name;

    // Set the internal length value

    _setLength(_hostName.length() + 1);

  }

  /************************************
   * Retrieves the current host name
   *
   * @return  the current host name
   */

  public String getHostName()
  {
    return _hostName;
  }

}
