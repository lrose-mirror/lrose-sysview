// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:15:51 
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
 * Class the username under which the client application is running
 *
 * @author margolis@ucar.edu, braeckel@ucar.edu
 */

public class ClientUserPart extends DsMsgPart implements Serializable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * The username
   */

  private String _userName;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new user name part from the given information.
   *
   * @param     the username string.
   */

  public ClientUserPart(String user_name)
  {
    super(DsServerMsg.CLIENT_USER_PART, 0);

    // Save the given information

    setUserName(user_name);

  }

  /************************************
   * Creates a new username part from a generic DsMsgPart that is
   * "known" to really be a ClientUserPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public ClientUserPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);

    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.CLIENT_USER_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
                                         DsServerMsg.CLIENT_USER_PART));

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
    setUserName(stream.readString(getLength()));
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
    stream.println("Client Username part:");
    stream.println("========");

    super.print(stream);

    stream.println("   username string = " + _userName);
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
      stream.writeString(_userName, getLength());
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
   * Sets the user name to the given value.
   *
   * @param user_name     the new user name
   */

  public void setUserName(String user_name)
  {
    // Save the username string

    _userName = user_name;

    // Set the internal length value

    _setLength(_userName.length() + 1);

  }

  /************************************
   * Retrieves the current user name
   *
   * @return  the current user name
   */

  public String getUserName()
  {
    return _userName;
  }

}
