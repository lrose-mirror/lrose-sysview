// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:14:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.didss;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.Serializable;

import java.util.Enumeration;
import java.util.NoSuchElementException;
import java.util.Vector;

import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;
import edu.ucar.rap.util118.SkuHeader;


/********************************************************************
 * Class representing a DS message.
 *
 * @author Nancy Rehak
 */

public class DsMessage implements Serializable
{

  /**
   * The default setting for the type
   */
  public static final int DEFAULT_TYPE = -1;


  /**
   * The default setting for the sub type
   */
  public static final int DEFAULT_SUB_TYPE = -1;

  /**
   * The default setting for the sub type
   */
  public static final int DEFAULT_MODE = -1;

  /**
   * The default setting for the sub type
   */
  public static final int DEFAULT_FLAGS = 0;

  /**
   * The default setting for the sub type
   */
  public static final int DEFAULT_SERIAL_NUM = -1;

  ///////////////////////////
  // Constant data lengths //
  ///////////////////////////

  /**
   * The number of bytes in the message header structure when the
   * message is passed between processes.
   */

  public static final int NUM_HEADER_BYTES = 64;

  /**
   * The number of spare integers at the end of the message
   * header structure when the message is passed between processes.
   */

  public static final int NUM_SPARE_HEADER_INTS = 6;


  ///////////////////
  // Header fields //
  ///////////////////

  /**
   * The message type.
   */

  protected int _type;

  /**
   * The message subtype.
   */

  protected int _subType;

  /**
   * The message mode.
   */

  protected int _mode;

  /**
   * A bit mask of message flags.
   */

  protected int _flags;

  /**
   * Major message protocol version.
   */

  protected int _majorVersion;

  /**
   * Minor message protocol version.
   */

  protected int _minorVersion;

  /**
   * Message serial number -- used for matching request message
   * with reply messages.
   */

  protected int _serialNum;

  /**
   * Message category.
   */

  protected int _category;

  /**
   * Message error number.
   */

  protected int _error;


  ///////////////////
  // Message parts //
  ///////////////////

  /**
   * The message parts in the message.
   */

  protected Vector _parts;


  //////////////////
  // Input buffer //
  //////////////////

  /**
   * The input bytes for the message.  This is needed so that
   * we can find the message part data using the offset value.
   */

  protected byte[] _messageBytes;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Creates a new, blank message.
   */

  public DsMessage()
  {
    this( DEFAULT_TYPE, DEFAULT_SUB_TYPE, DEFAULT_MODE, DEFAULT_FLAGS, 1, 0, DEFAULT_SERIAL_NUM, 0, 0);
  }

  /************************************
   * Creates a new, blank message with the given message type and subtype.
   *
   * @param    msg_type      the message type for the new message.
   * @param    msg_subtype   the message subtype for the new message.
   */

  public DsMessage(int msg_type, int msg_subtype)
  {
    this(msg_type, msg_subtype, DEFAULT_MODE, DEFAULT_FLAGS, 1, 0, DEFAULT_SERIAL_NUM, 0, 0);
  }

  /************************************
   * Creates a new message with the given header information.
   *
   * @param type               the message type
   * @param subtype            the message subtype
   * @param mode               the message mode
   * @param flags              the message flags
   * @param major_version      the message major version
   * @param minor_version      the message minor version
   * @param serial_num         the message serial number
   * @param category           the message category
   * @param error              the message error value
   */

  public DsMessage(int type,
		   int subtype,
		   int mode,
		   int flags,
		   int major_version,
		   int minor_version,
		   int serial_num,
		   int category,
		   int error)
  {
    _parts = new Vector();

    setHeaderAttributes(type, subtype, mode, flags,
			major_version, minor_version,
			serial_num, category, error);
  }

  /************************************
   * Creates a new DS message from a generic DsMessage that is
   * "known" to really be a DsMessage.
   *
   * @param  msg   the generic message to convert.
   *
   * @throws IOException
   *           if there is a problem creating the new message
   *             object from the message bytes of the original
   *             message.
   */

  public DsMessage(DsMessage msg)
    throws IOException
  {
    _type = msg._type;
    _subType = msg._subType;
    _mode = msg._mode;
    _flags = msg._flags;
    _majorVersion = msg._majorVersion;
    _minorVersion = msg._minorVersion;
    _serialNum = msg._serialNum;
    _category = msg._category;
    _error = msg._error;

    _parts = msg._parts;

    _messageBytes = msg._messageBytes;

  }

  /************************************
   * Constructs a new DsMessage object from data read from
   * an InputStream.
   *
   * @param stream      InputStream object to read the fields from.
   */

  public DsMessage(CSerializableInputStream stream) throws IOException
  {
    this(0, 0, 0, 0, 0, 0, 0, 0, 0);

    loadMessage(stream);
  }


  ///////////////////////////////
  // Data loading from streams //
  ///////////////////////////////

  /************************************
   * Loads the message information from the given stream.  Overwrites any
   * current message information.
   *
   * @param stream    input stream object to read the message from.
   */

  public void loadMessage(CSerializableInputStream stream) throws IOException
  {
    // Clear the message parts

    _parts.removeAllElements();

    // Read the SKU header

    SkuHeader sku_header = new SkuHeader(stream);

    // Read the message data into the byte stream

    _messageBytes = new byte[sku_header.getLength()];

    stream.readFully(_messageBytes, 0, sku_header.getLength());

    // Read the message information from the byte array

    loadMessage(_messageBytes);

  }

  /************************************
   * Loads the message information from the given byte array.  Overwrites any
   * current message information.
   *
   * @param byte_array   input byte array object to read the message from.
   */

  public void loadMessage(byte[] byte_array) throws IOException
  {
    // Clear the message parts

    _parts.removeAllElements();

    // Create a stream for the byte array

    CSerializableInputStream stream =
      new CSerializableInputStream(new ByteArrayInputStream(byte_array));

    // Read the message header

    setType(stream.readInt());

    setSubType(stream.readInt());
    setMode(stream.readInt());
    setFlags(stream.readInt());
    setMajorVersion(stream.readInt());
    setMinorVersion(stream.readInt());
    setSerialNumber(stream.readInt());
    setCategory(stream.readInt());
    setError(stream.readInt());

    int num_parts = stream.readInt();

    stream.skipBytes(NUM_SPARE_HEADER_INTS * 4);

    // Read the following message parts

    for (int i = 0; i < num_parts; i++)
    {
      DsMsgPart part = new DsMsgPart(byte_array, i);
      _parts.addElement(part);
    }
  }


  /////////////////////////////
  // Data writing to streams //
  /////////////////////////////

  /************************************
   * Writes the message information to the given stream.
   *
   * @param stream    output stream object to write the message to.
   */

  public void write(CSerializableOutputStream stream) throws IOException
  {
    // Write the SKU header

    SkuHeader sku_header = new SkuHeader(_type, getMessageSize());
    sku_header.send(stream);

    // Write the header information

// System.out.println("Sending type: " + _type);
    stream.writeInt(_type);
// System.out.println("Sending subType: " + _subType);
    stream.writeInt(_subType);
// System.out.println("Sending mode: " + _mode);
    stream.writeInt(_mode);
// System.out.println("Sending flags: " + _flags);
    stream.writeInt(_flags);
// System.out.println("Sending majorVersion: " + _majorVersion);
    stream.writeInt(_majorVersion);
// System.out.println("Sending minorVersion: " + _minorVersion);
    stream.writeInt(_minorVersion);
// System.out.println("Sending serialNum: " + _serialNum);
    stream.writeInt(_serialNum);
// System.out.println("Sending category: " + _category);
    stream.writeInt(_category);
// System.out.println("Sending error: " + _error);
    stream.writeInt(_error);
// System.out.println("Sending parts.size(): " + _parts.size());
    stream.writeInt(_parts.size());

    for (int i = 0; i < NUM_SPARE_HEADER_INTS; i++)
      stream.writeInt(0);

    // Write the message part headers

    Enumeration part_enum = _parts.elements();

    while (part_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)part_enum.nextElement();

      part.writeHeader(stream);
    }

    // Write the message part data

    part_enum = _parts.elements();

    while (part_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)part_enum.nextElement();

      part.writeData(stream);
    }

  }


  ////////////////////
  // Access methods //
  ////////////////////

  /************************************
   * Sets the message header attributes.  Does not affect the message parts
   * currently contained in the message.
   *
   * @param type               the message type
   * @param subtype            the message subtype
   * @param mode               the message mode
   * @param flags              the message flags
   * @param major_version      the message major version
   * @param minor_version      the message minor version
   * @param serial_num         the message serial number
   * @param category           the message category
   * @param error              the message error value
   */

  public void setHeaderAttributes(int type,
				  int subtype,
				  int mode,
				  int flags,
				  int major_version,
				  int minor_version,
				  int serial_num,
				  int category,
				  int error)
  {
    setType(type);
    setSubType(subtype);
    setMode(mode);
    setFlags(flags);
    setMajorVersion(major_version);
    setMinorVersion(minor_version);
    setSerialNumber(serial_num);
    setCategory(category);
    setError(error);
  }


  /************************************
   * Sets the part offsets to the correct values based on the current
   * message information.
   */

  public void setPartOffsets()
  {
    int offset = NUM_HEADER_BYTES +
      (getNumParts() * DsMsgPart.NUM_HEADER_BYTES);

    Enumeration parts_enum = _parts.elements();

    while (parts_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)parts_enum.nextElement();

      part.setOffset(offset);

      offset += part.getPaddedLength();
    }

  }

  /************************************
   * Returns the message size in bytes.
   *
   * @return    the message size.
   */

  public int getMessageSize()
  {
    int msg_size = NUM_HEADER_BYTES;

    Enumeration parts_enum = _parts.elements();

    while (parts_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)parts_enum.nextElement();

      msg_size += DsMsgPart.NUM_HEADER_BYTES + part.getPaddedLength();

      // part.print(System.out);
      // System.out.println("    Part has size: " + (DsMsgPart.NUM_HEADER_BYTES + part.getPaddedLength()));
    }

    return msg_size;
  }


  /************************************
   * Returns the message type.
   *
   * @return    the message type.
   */

  public int getType()
  {
    return _type;
  }


  /************************************
   * Sets the message type.
   *
   * @param  type    the message type.
   */

  public void setType(int type)
  {
    _type = type;
  }


  /************************************
   * Returns the message subtype.
   *
   * @return    the message subtype.
   */

  public int getSubType()
  {
    return _subType;
  }


  /************************************
   * Sets the message subtype.
   *
   * @param  subtype  the message subtype.
   */

  public void setSubType(int subtype)
  {
    _subType = subtype;
  }


  /************************************
   * Returns the message mode.
   *
   * @return    the message mode.
   */

  public int getMode()
  {
    return _mode;
  }


  /************************************
   * Sets the message mode.
   *
   * @param  mode  the message mode.
   */

  public void setMode(int mode)
  {
    _mode = mode;
  }


  /************************************
   * Returns the message flags bitmask.
   *
   * @return    the message flags bitmask.
   */

  public int getFlags()
  {
    return _flags;
  }


  /************************************
   * Sets the message flags bitmask.
   *
   * @param  flags  the message flags bitmask.
   */

  public void setFlags(int flags)
  {
    _flags = flags;
  }


  /************************************
   * Returns the message major version.
   *
   * @return    the message major version.
   */

  public int getMajorVersion()
  {
    return _majorVersion;
  }


  /************************************
   * Sets the message major version.
   *
   * @param  major_version   the message major version.
   */

  public void setMajorVersion(int major_version)
  {
    _majorVersion = major_version;
  }


  /************************************
   * Returns the message minor version.
   *
   * @return    the message minor version.
   */

  public int getMinorVersion()
  {
    return _minorVersion;
  }


  /************************************
   * Sets the message minor version.
   *
   * @param   minor_version   the message minor version.
   */

  public void setMinorVersion(int minor_version)
  {
    _minorVersion = minor_version;
  }


  /************************************
   * Returns the message serial number.
   *
   * @return    the message serial number.
   */

  public int getSerialNumber()
  {
    return _serialNum;
  }


  /************************************
   * Sets the message serial number.
   *
   * @param   serial_num   the message serial number.
   */

  public void setSerialNumber(int serial_num)
  {
    _serialNum = serial_num;
  }


  /************************************
   * Returns the message category.
   *
   * @return    the message category.
   */

  public int getCategory()
  {
    return _category;
  }


  /************************************
   * Sets the message category.
   *
   * @param   category    the message category.
   */

  public void setCategory(int category)
  {
    _category = category;
  }


  /************************************
   * Returns the message error value.
   *
   * @return    the message error value.
   */

  public int getError()
  {
    return _error;
  }

  /************************************
   * Checks for an error flag in the message.
   *
   * @return  true if the error flag is set, false otherwise.
   */

  public boolean hasError()
  {
    return _error != 0;
  }

  /************************************
   * Sets the message error_value.
   *
   * @param  error    the message error value.
   */

  public void setError(int error)
  {
    _error = error;
  }


  /************************************
   * Returns the number of parts in the message.
   *
   * @return    the number of parts in the message.
   */

  public int getNumParts()
  {
    return _parts.size();
  }


  ////////////////////////////////////////////////
  // Methods for manipulating the message parts //
  ////////////////////////////////////////////////

  /************************************
   * Checks to see if the given part exists in the message.
   *
   * @return    true if the part exists, false otherwise.
   */

  public boolean partExists(int part_type)
  {
    Enumeration part_enum = _parts.elements();

    while (part_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)part_enum.nextElement();

      if (part.getDataType() == part_type)
	return true;
    }

    return false;
  }


  /************************************
   * Returns an enumeration of the parts in the message.
   *
   * @return    an enumeration of the message parts.
   */

  public Enumeration getParts()
  {
    return _parts.elements();
  }


  /************************************
   * Returns a Vector of the parts in the message.
   *
   * @return    a Vector of the message parts.
   */

  public Vector getPartsVector()
  {
    return _parts;
  }


  /************************************
   * Returns an enumeration of the parts in the message with the given
   * part type.
   *
   * @return    an enumeration of the DsMsgPart objects in this message
   *               with the given part type.
   */

  public Enumeration getPartsByType(int part_type)
  {
    return new DsMessagePartTypeEnum(this, part_type);
  }


  /************************************
   * Removes all of the parts in a message.
   */

  public void removeAllParts()
  {
    _parts.removeAllElements();
  }


  /************************************
   * Removes all of the parts of the given type in a message.
   */

  public void removeAllParts(int part_type)
  {
    Enumeration part_enum = _parts.elements();

    while (part_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)part_enum.nextElement();

      if (part.getDataType() == part_type)
	_parts.removeElement(part);
    }

  }


  /************************************
   * Adds the given message part to the message
   *
   * @param    part    the message part to add to the message.
   */

  public void addPart(DsMsgPart part)
  {
    _parts.addElement(part);
    setPartOffsets();
  }


  /************************************
   * Inserts the given message part at the given index in the message
   *
   * @param    part    the message part to insert into the message.
   * @param    index   the index for the message part.
   */

  public void insertPartAt(DsMsgPart part, int index)
  {
    _parts.insertElementAt(part, index);
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /************************************
   * Prints the message header to the given stream.
   */

  public void printHeader(PrintStream stream)
  {
    stream.println();
    stream.println("DsMessage header:");
    stream.println("   type = " + _type);
    stream.println("   subtype = " + _subType);
    stream.println("   mode = " + _mode);
    stream.println("   flags = " + _flags);
    stream.println("   major version = " + _majorVersion);
    stream.println("   minor version = " + _minorVersion);
    stream.println("   serial number = " + _serialNum);
    stream.println("   category = " + _category);
    stream.println("   error value = " + _error);
    stream.println("   num parts = " + _parts.size());
    stream.println();

  }

  /************************************
   * Prints the message to the given stream.
   */

  public void print(PrintStream stream)
  {
    // Print the message header

    printHeader(stream);

    // Print the message parts

    Enumeration parts_enum = _parts.elements();
    int part_num = 1;

    while (parts_enum.hasMoreElements())
    {
      DsMsgPart part = (DsMsgPart)parts_enum.nextElement();

      stream.println();
      stream.println("part number " + part_num);

      part.print(stream);

      part_num++;
    }

  }

}


/*****************************************************
 * Private class implementing the Enumeration interface for
 * the enumeration based on part type.
 */

class DsMessagePartTypeEnum implements Enumeration
{
  private int _partType;
  private DsMessage _message;
  private int _index;

  DsMessagePartTypeEnum(DsMessage message, int part_type)
  {
    _message = message;
    _partType = part_type;

    _index = 0;
  }

  public boolean hasMoreElements()
  {
    Vector parts = _message.getPartsVector();

    for (int i = _index; i < parts.size(); i++)
    {
      DsMsgPart part = (DsMsgPart)parts.elementAt(i);

      if (part.getDataType() == _partType)
      {
	_index = i;

	return true;
      }

    }

    return false;
  }

  public Object nextElement()
  {
    if (hasMoreElements())
    {
      Vector parts = _message.getPartsVector();

      _index++;
      return parts.elementAt(_index - 1);
    }

    throw(new NoSuchElementException());
  }

}
