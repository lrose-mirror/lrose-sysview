// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:17 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import java.util.Date;


/********************************************************************
 * Class for writing C serializable data to an output stream.
 *
 * @author Nancy Rehak
 *
 * @see java.io.DataOutputStream
 * @see edu.ucar.rap.util118.CSerializable
 * @see edu.ucar.rap.util118.CSerializableInputStream
 */

public class CSerializableOutputStream extends DataOutputStream
{
  /************************************
   * Construct the CSerializableOutputStream from the given
   * OutputStream object.
   *
   * @param  out     output stream.
   */

  public CSerializableOutputStream(OutputStream out)
  {
    super(out);
  }
  

  /************************************
   * Write the given object to the output stream.
   *
   * @param  object    object to write.
   *
   * @throws IOException
   *                   if there is an error writing information to the stream
   */

  public void writeObject(CSerializable object)
    throws IOException
  {
    object.writeCSerial(this);
  }
  

  /********************************
   * Writes a 32-bit integer value representing the given boolean value
   * to the stream.
   *
   * @param  flag   the boolean value to write to the output stream.
   *
   * @throws IOException
   *                if there is an error writing information to the stream.
   */

  public void writeCBoolean(boolean flag) throws IOException
  {
    if (flag)
      writeInt(1);
    else
      writeInt(0);
  }  // end of writeCBoolean()


  /************************************
   * Writes a constant length C string to the stream.  The string will
   * be truncated if it is too long or padded with nulls if it is too short.
   *
   * @param string        String object to write on the outout stream.
   * @param string_len    number of bytes to write for the string.
   *
   * @throws IOException  if there is an error writing information to
   *                        the stream.
   */

  public void writeString(String string, int string_len)
    throws IOException
  {
    byte[] byte_array;

    byte_array = string.getBytes();
    write(byte_array, 0,
	  Math.min(string.length(), string_len));
    
    for (int i = string.length(); i < string_len; i++)
      writeByte(0);

  }  // end of writeString()


  /************************************
   * Writes a Date object in UNIX format (seconds since Jan 1, 1970) to the
   * stream.
   *
   * @param date    the date to write to the stream.
   *
   * @throws IOException
   *                if there is an error writing information to the stream.
   */

  public void writeUnixDate(Date date)
    throws IOException
  {
    long seconds = date.getTime() / 1000;
    
    writeInt((int)seconds);
    
  }  // end of writeUnixDate()


}  // end of class CSerializableOutputStream
