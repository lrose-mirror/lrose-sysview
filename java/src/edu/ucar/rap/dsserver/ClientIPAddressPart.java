// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:44 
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
 * Class the ipaddress under which the client application is running
 *
 * @author margolis@ucar.edu, braeckel@ucar.edu
 */

public class ClientIPAddressPart extends DsMsgPart implements Serializable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * The ipaddress
   */

  private String _ipAddress;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new ip address part from the given information.
   *
   * @param     the ipaddress string.
   */

  public ClientIPAddressPart(String ip_address)
  {
    super(DsServerMsg.CLIENT_IPADDR_PART, 0);

    // Save the given information

    setIpAddress(ip_address);

  }

  /************************************
   * Creates a new ipaddress part from a generic DsMsgPart that is
   * "known" to really be a ClientIPAddressPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public ClientIPAddressPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);

    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.CLIENT_IPADDR_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
                                         DsServerMsg.CLIENT_IPADDR_PART));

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
    setIpAddress(stream.readString(getLength()));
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
    stream.println("Client IP address part:");
    stream.println("========");

    super.print(stream);

    stream.println("   ipaddress string = " + _ipAddress);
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
      stream.writeString(_ipAddress, getLength());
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
   * Sets the ip address to the given value.
   *
   * @param ip_address     the new ip address
   */

  public void setIpAddress(String ip_address)
  {
    // Save the ipaddress string

    _ipAddress = ip_address;

    // Set the internal length value

    _setLength(_ipAddress.length() + 1);

  }

  /************************************
   * Retrieves the current ip address
   *
   * @return  the current ip address
   */

  public String getIpAddress()
  {
    return _ipAddress;
  }

}
