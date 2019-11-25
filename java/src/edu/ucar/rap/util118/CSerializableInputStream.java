// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:33 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.DataInputStream;
import java.io.InputStream;
import java.io.IOException;

import java.util.Date;


/********************************************************************
 * Class for reading C serializable data from an input stream.
 *
 * @author Nancy Rehak
 *
 * @see java.io.DataInputStream
 * @see edu.ucar.rap.util118.CSerializable
 * @see edu.ucar.rap.util118.CSerializableOutputStream
 */

public class CSerializableInputStream extends DataInputStream
{
  /************************************
   * Construct the CSerializableInputStream from the given
   * InputStream object.
   *
   * @param  in      input stream.
   */

  public CSerializableInputStream(InputStream in)
  {
    super(in);
  }
  

  /************************************
   * Read the given object from the input stream.
   *
   * @param  object    object to read.
   *
   * @throws IOException
   *                   if there is an error reading information from the
   *                     stream.
   */

  public void readObject(CSerializable object)
    throws IOException
  {
    object.readCSerial(this);
  }
  
  /********************************
   * Reads a 32-bit integer value from the stream and returns a
   * boolean value of false if the value is 0 or true otherwise.
   *
   * @return               the boolean value of the integer read from
   *                         the stream.
   *
   * @throws IOException   if there is an error reading information off
   *                         of the stream.
   */

  public boolean readCBoolean() throws IOException
  {
    int flag_int;
    
    // Read the integer from the stream

    flag_int = readInt();
    
    // Convert the flag to boolean

    if (flag_int == 0)
      return false;
    
    return true;

  }  // end of readCBoolean()


  /********************************
   * Reads a constant length C string from the stream and returns
   * the equivalent String object.
   *
   * @param string_len     the number of bytes to read off of the input
   *                         stream and convert into a String object.
   *
   * @return               the String object read from the stream.
   *
   * @throws IOException   if there is an error reading information off
   *                         of the stream.
   */

  public String readString(int string_len)
    throws IOException
  {
    String return_string = null;

    // Read the bytes from the stream

    byte[] byte_array = new byte[string_len];

    int total_bytes = 0;
    int bytes_read = 0;

    readFully(byte_array);
    
    // Find the null terminator and set the rest of the
    // array to nulls to get rid of any junk after the true
    // string.

    boolean null_found = false;

    for (int i = 0; i < string_len; i++)
    {
      if (null_found)
        byte_array[i] = 0;
      else
      {
        if (byte_array[i] == 0)
          null_found = true;
      }
    }

    // Create the String object to be returned

    return_string = new String(byte_array);
    return_string = return_string.trim();

    return(return_string);
  }  // end of readString()


  /********************************
   * Reads a Unix date (seconds since Jan 1, 1970) from the stream and returns
   * the equivalent Date object.
   *
   * @return               the Date object read from the stream.
   *
   * @throws IOException   if there is an error reading information off
   *                         of the stream.
   */

  public Date readUnixDate()
    throws IOException
  {
    // Read the unix time from the stream

    long seconds = readInt();
    
    // Create the Date object to be returned

    return new Date(seconds * 1000L);

  }  // end of readUnixDate()


}  // end of class CSerializableInputStream
