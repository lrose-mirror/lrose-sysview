// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:16:11 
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
 * Class representing a generic string message part in a DsServer message.
 *
 * @author Nancy Rehak
 */

public class StringPart extends DsMsgPart implements Serializable
{
  ////////////////
  // Attributes //
  ////////////////

  /**
   * The string.
   */

  private String _string;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new generic string part from the given information.
   *
   * @param string     the string.
   */

  public StringPart(String string)
  {
    super(DsServerMsg.STRING_PART, 0);

    // Save the given information

    setString(string);
  }

  /************************************
   * Creates a new generic string part from a generic DsMsgPart that is
   * "known" to really be a StringPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public StringPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);
    
    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.STRING_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
					 DsServerMsg.STRING_PART));
    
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
    setString(stream.readString(getLength()));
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
    
    stream.println("String part:");
    stream.println("===========");

    super.print(stream);

    stream.println("   string = " + _string);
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
      stream.writeString(_string, getLength());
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
   * Sets the generic string to the given value.
   *
   * @param string     the new string.
   */

  public void setString(String string)
  {
    // Save the string

    _string = string;

    // Set the internal length value

    _setLength(_string.length() + 1);
    
  }
  
  /************************************
   * Retrieves the current generic string.
   *
   * @return  the current string.
   */

  public String getString()
  {
    return _string;
  }
  
}
