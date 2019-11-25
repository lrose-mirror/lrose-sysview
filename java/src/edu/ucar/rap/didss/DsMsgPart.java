// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:14:34 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.didss;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serializable;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;


/********************************************************************
 * Class representing a message part in a DS message.
 *
 * @author Nancy Rehak
 */

public class DsMsgPart implements Serializable
{
  ///////////////////////////
  // Constant data lengths //
  ///////////////////////////

  /**
   * The number of bytes in the message part header structure
   * when the message is passed between processes.
   */

  public static final int NUM_HEADER_BYTES = 24;
  
  /**
   * The number of spare integers at the end of the message part
   * header structure when the message is passed between processes.
   */

  public static final int NUM_SPARE_HEADER_INTS = 3;
  
  /**
   * The padded length is the smallest multiple of this value
   * greater than the length.
   */

  public static final int PAD_BYTES = 8;
  

  //////////////////////
  // Structure fields //
  //////////////////////

  /**
   * The part type.
   */

  protected int _dataType;

  /**
   * The part length in bytes.
   */

  protected int _length;

  /**
   * The part length in bytes, padded to an integral multiple of
   * PAD_BYTES bytes.
   *
   * @see edu.ucar.rap.didss.DsMsgPart#PAD_BYTES
   */

  protected int _paddedLength;
  
  /**
   * The part offset in the assembled message.
   */

  protected int _offset;
  
  /**
   * The uninterpreted data for the part.
   */

  protected byte _buf[];
  

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message part.
   */

  public DsMsgPart()
  {
    setDataType(0);
    _setLength(0);
    setOffset(0);
    _buf = null;
  }


  /************************************
   * Creates a new message part with the given header values and no data.
   *
   * @param   data_type    the message part type
   * @param   offset       the message part offset within the message.
   */

  public DsMsgPart(int data_type, int offset)
  {
    this();
    
    setDataType(data_type);
    setOffset(offset);
  }


  /************************************
   * Creates a new message part with the given header values and data.
   *
   * @param   data_type    the message part type
   * @param   offset       the message part offset within the message.
   * @param   data         the message part data
   */

  public DsMsgPart(int data_type, int offset, byte data[])
  {
    this();
    
    setDataType(data_type);
    setOffset(offset);

    if (data == null)
      _setLength(0);
    else
      _setLength(data.length);
    
    _buf = data;
  }


  /************************************
   * Creates a new message part with the given header values and data.
   *
   * @param   data_type    the message part type
   * @param   data         the message part data
   */

  public DsMsgPart(int data_type, byte data[])
  {
    setDataType(data_type);

    if (data == null)
      _setLength(0);
    else
      _setLength(data.length);
    
    _buf = data;
  }


  /************************************
   * Constructs a new DsMsgPart object from the given DsMessage byte
   * array.  The created part is the part_num part in the message array.
   *
   * @param byte_array     byte array object to read the fields from.
   * @param part_num       the position of the part in the message array.
   */

  public DsMsgPart(byte[] byte_array,
		   int part_num) throws IOException
  {
    // Create an input stream for the message information

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(byte_array));
    
    loadHeader(stream, part_num);
    loadData(stream);
  }

  /************************************
   * Creates a new DsMsgPart that is a copy of the given DsMsgPart.
   */

  public DsMsgPart(DsMsgPart msg_part)
  {
    setDataType(msg_part.getDataType());
    setOffset(msg_part.getOffset());
    if (msg_part._buf == null)
      _setLength(0);
    else
    {
      _setLength(msg_part._buf.length);
      _buf = new byte[msg_part._buf.length];
      System.arraycopy(msg_part._buf, 0, _buf, 0, msg_part._buf.length);
    }
    
  }


  ///////////////////////////////
  // Data loading from streams //
  ///////////////////////////////

  /************************************
   * Loads the message part header information from the given stream.
   * The message part data is not affected by this call.
   *
   * @param stream    input stream object to read the fields from.
   * @param part_num  the part number within the stream.
   */

  public void loadHeader(CSerializableInputStream stream,
			 int part_num)
    throws IOException
  {
    // Move to the correct position in the stream

    if (stream.markSupported())
    {
      stream.reset();
      stream.skip(DsMessage.NUM_HEADER_BYTES +
		  (part_num * NUM_HEADER_BYTES));
    }
    
    // Read the message header

    setDataType(stream.readInt());
    setOffset(stream.readInt());
    _setLength(stream.readInt());
    
    stream.skipBytes(NUM_SPARE_HEADER_INTS * 4);
    
  }


  /************************************
   * Loads the message part data from the given stream.  The message part
   * header information must reflect the attributes of the data to be
   * read.
   *
   * @param stream    input stream object to read the fields from.
   */

  public void loadData(CSerializableInputStream stream) throws IOException
  {
    if (_length == 0)
    {
      _buf = null;
      return;
    }
    
    // Move to the correct position in the stream

    if (stream.markSupported())
    {
      stream.reset();
      stream.skip(_offset);
    }
    
    // Read the data from the stream

    _buf = new byte[_length];
    int bytes_read = stream.read(_buf, 0, _length);
    
  }


  /////////////////////////////
  // Data writing to streams //
  /////////////////////////////

  /************************************
   * Writes the message header information to the given stream.
   *
   * @param stream    output stream object to write the fields to.
   */

  public void writeHeader(CSerializableOutputStream stream) throws IOException
  {
    // System.out.println("Writing part header with length: 24");

    stream.writeInt(_dataType);
    stream.writeInt(_offset);
    stream.writeInt(_length);
    
    for (int i = 0; i < NUM_SPARE_HEADER_INTS; i++)
      stream.writeInt(0);
    
  }
  

  /************************************
   * Writes the message data to the given stream.
   *
   * @param stream    output stream object to write the fields to.
   */

  public void writeData(CSerializableOutputStream stream) throws IOException
  {
    // Load the buffer with the latest part data.

    loadBuffer();
    
    // Make sure there is some buffer data to send

    if (_buf == null) {
      // System.out.println("Skipping part due to null data.");
      return;
    }
    
    // Write the data to the stream

    stream.write(_buf);
    // System.out.println("Writing part data with length: "
    //                    + (_buf.length + _paddedLength - _length) );
    
    for (int i = 0; i < _paddedLength - _length; i++)
      stream.writeByte(0);
  }
  

  //////////////////////
  // Printing methods //
  //////////////////////

  /************************************
   * Prints the message part header to the given stream.
   */

  public void printHeader(PrintStream stream)
  {
    stream.println();
    stream.println("DsMsgPart header:");
    stream.println("   data type = " + _dataType);
    stream.println("   length = " + _length);
    stream.println("   padded length = " + _paddedLength);
    stream.println("   offset = " + _offset);
    if (_dataType == 8) {
      String theError = new String(_buf);
      stream.println("   error string = " + theError);
    }
    stream.println();
    
  }
  
  /************************************
   * Prints the message part to the given stream.
   */

  public void print(PrintStream stream)
  {
    // Print the message part header

    printHeader(stream);
    
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Load the internal buffer based on the data for the part.  This method
   * should be overridden by derived classes so that the buffer will be
   * updated before writing it to a stream.
   */

  protected void loadBuffer()
  {
    // Do nothing by default
  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Retrieve the data type.
   *
   * @return the message part's data type.
   */

  public int getDataType()
  {
    return _dataType;
  }


  /************************************
   * Set the data type.
   *
   * @param  data_type  the message part's data type.
   */

  public void setDataType(int data_type)
  {
    _dataType = data_type;
  }


  /************************************
   * Retrieve the part's data length.
   *
   * @return the message part's data length.
   */

  public int getLength()
  {
    return _length;
  }


  /************************************
   * Sets the part's data length.
   *
   * @param   length  the message part's data length.
   */

  protected void _setLength(int length)
  {
    _length = length;

    if (_length % PAD_BYTES == 0)
      _paddedLength = _length;
    else
      _paddedLength = _length + (PAD_BYTES - (_length % PAD_BYTES));
  }


  /************************************
   * Retrieve the part's padded data length.
   *
   * @return the message part's padded data length.
   */

  public int getPaddedLength()
  {
    return _paddedLength;
  }


  /************************************
   * Retrieve the part's byte offset within the message.
   *
   * @return the message part's byte offset within the message.
   */

  public int getOffset()
  {
    return _offset;
  }


  /************************************
   * Set the part's byte offset within the message.
   *
   * @param   offset   the message part's byte offset within the message.
   */

  public void setOffset(int offset)
  {
    _offset = offset;
  }


  /************************************
   * Get the part's data array.
   *
   * @return   the part's data in a byte array.
   */

  public byte[] getData()
  {
    return _buf;
  }

}
