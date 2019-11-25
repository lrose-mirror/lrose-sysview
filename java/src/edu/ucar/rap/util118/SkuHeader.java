// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.IOException;

/******************************************************************
 * Class for manipulating sockutil headers.
 *
 * @author Nancy Rehak
 */

public class SkuHeader implements CSerializable
{
  /**
   * Number of bytes in the header as it is sent over the socket.
   */

  public static final int HEADER_LEN = 20;

  /**
   * Code byte value used to flag a "new" header format.
   */

  private static final int CODE_BYTE = 240;

  /**
   * Message type identifier.
   */

  private int _msgId;

  /**
   * Message length in bytes, not including this header length.
   */

  private int _length;

  /**
   * Message sequence number.
   */

  private int _seqNo;

  /**************************
   * Construct an SkuHeader object with the given field values.
   *
   * @param msg_id      message type identifier.
   * @param length      message length in bytes, not including the
   *                      header length.
   */

  public SkuHeader(int msg_id, int length)
  {
    _msgId = msg_id;
    _length = length;
    _seqNo = 0;
  }


  /**************************
   * Construct an SkuHeader object using the information on the
   * given input stream.  Times out if nothing is received over the
   * socket for 60 seconds.
   *
   * @param stream       InputStream object to use for reading the
   *                       header information.
   *
   * @throws IOException if there is an error reading from the socket or
   *                       if we timeout on the socket.
   */

  public SkuHeader(CSerializableInputStream stream) throws IOException
  {
    readCSerial(stream);
  }

  //////////////////////////////////
  // CSerializable implementation //
  //////////////////////////////////

  /***********************************
   * Reads the serializable object from the given input stream.
   *
   * @param stream    input stream.
   *
   * @throws IOException
   *               if there is an error reading the data from the stream.
   */

  public void readCSerial(CSerializableInputStream stream)
    throws IOException
  {
    // Read the 'code' bytes off the front of the message. The code is 8 bytes containing "f0".
    stream.readInt();
    stream.readInt();

    // Now read in the header information
    _msgId = stream.readInt();
    _length = stream.readInt();
    _seqNo = stream.readInt();

    // At this point, the stream should have been read up to the start
    // of the first part. Pass it on to those who will read the part(s).
    // Note: We used to block until all of the message length was available
    //       according to the available() method, but this does not work for
    //       all types of streams on all platforms. Now, we Leave the tracking
    //       of byte loading to those who will read the rest of the stream.
  }

  /***********************************
   * Writes the serializable object to the given output stream.
   *
   * @param os  output stream.
   *
   * @throws IOException
   *                if there is an error writing the data to the stream.
   */

  public void writeCSerial(CSerializableOutputStream os)
    throws IOException
  {
    // Put out the byte stream indicating this is a new header type

    for (int i = 0; i < 8; i++)
    {
      os.writeByte(CODE_BYTE);
    }

    // Send the message id

    os.writeInt(_msgId);

    // Send the message length

    os.writeInt(_length);

    // Send the sequence number

    _seqNo++;
    os.writeInt(_seqNo);

    os.flush();

  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /**************************
   * Sends the header structure out on the indicated output stream.
   * Does all necessary byte-swapping before sending the information.
   *
   * NOTE:  This method should not be used anymore.  It has been
   *        replaced by the CSerializable interface.
   *
   * @param stream   OutputStream object to use for writing the header
   *                   information.
   */

  public void send(CSerializableOutputStream stream) throws IOException
  {
    writeCSerial(stream);
  }  // end of send()


  ////////////////////
  // Access methods //
  ////////////////////

  /**************************
   * Retrieves the message length from the header.
   *
   * @return the message length.
   */

  public int getLength()
  {
    return _length;
  }

}  // end of class SkuHeader
