// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:15:53 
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
 * Class representing a serial number message part in a DsServer message.
 *
 * @author Nancy Rehak
 */

public class SerialPart extends DsMsgPart implements Serializable
{
  ///////////////
  // Constants //
  ///////////////

  /**
   * The number of bytes in the data when read from or written to a stream.
   */

  private static final int NUM_BYTES = 8;
  

  ////////////////
  // Attributes //
  ////////////////

  /**
   * The serial number.
   */

  private int _serialNumber;
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new serial number part from the given information.
   *
   * @param serial_num     the serial number.
   */

  public SerialPart(int serial_num)
  {
    super(DsServerMsg.SERIAL_PART, 0);

    // Save the given information

    _serialNumber = serial_num;
    
    // Set the internal length value

    _setLength(NUM_BYTES);

  }

  /************************************
   * Creates a new serial number part from a generic DsMsgPart that is
   * "known" to really be a SerialPart.
   *
   * @param  msg_part   the generic message part to convert.
   *
   * @throws IllegalArgumentException
   *           if the generic message part is not of the correct type.
   */

  public SerialPart(DsMsgPart msg_part)
    throws IllegalArgumentException
  {
    super(msg_part);
    
    // Check the type of the generic message part

    if (msg_part.getDataType() != DsServerMsg.SERIAL_PART)
      throw(new IllegalArgumentException("msg_part must have data type " +
					 DsServerMsg.SERIAL_PART));
    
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
    setSerialNumber(stream.readInt());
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
    super.print(stream);
    
    stream.println("Serial number part:");
    stream.println("==================");
    stream.println("   serial number = " + _serialNumber);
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
      stream.writeInt(_serialNumber);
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
   * Sets the serial number to the given value.
   *
   * @param serial_num     the new serial number.
   */

  public void setSerialNumber(int serial_num)
  {
    _serialNumber = serial_num;
  }
  
  /************************************
   * Retrieves the current serial number.
   *
   * @return  the current serial number.
   */

  public int getSerialNumber()
  {
    return _serialNumber;
  }
  
}
