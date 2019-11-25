// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:4:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118.compress;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

import edu.ucar.rap.util118.Convert;


/******************************************************************
 * Class containing general run-length encoding methods.
 */

public class Rle
{
  //////////////////
  // Constructors //
  //////////////////

  /*********************************
   * Creates a new run-length encoding object using the default flag value.
   *
   * @param byte_value   byte value to be converted.
   */

  public Rle()
  {
    // Do nothing
  }
  

  /////////////////////
  // Utility methods //
  /////////////////////

  /*********************************
   * Uncompresses the given buffer using the run-length encoding
   * algorithm.
   *
   * @param compressed_data   the compressed data buffer.
   *
   * @return   the uncompressed version of the data buffer.
   */

  public byte[] uncompress(byte[] compressed_data)
  {
    byte[] data = null;
    
    ByteArrayInputStream byte_stream =
      new ByteArrayInputStream(compressed_data);
    DataInputStream data_stream = new DataInputStream(byte_stream);
      
    try
    {
      int rle_flag = data_stream.readInt();
      int key = data_stream.readInt();
      int nbytes_array = data_stream.readInt();
      int nbytes_full = data_stream.readInt();
      int nbytes_coded = data_stream.readInt();
      
      int bytes_read = 0;
      int output_index = 0;
    
      data = new byte[nbytes_full];
	
      while (bytes_read < nbytes_coded)
      {
	byte data_byte = data_stream.readByte();
	int data_byte_int = Convert.toUnsigned(data_byte);
	bytes_read++;
	
	if (data_byte_int == key)
	{
	  byte count = data_stream.readByte();
	  int count_int = Convert.toUnsigned(count);
	  bytes_read++;
	  
	  data_byte = data_stream.readByte();
	  bytes_read++;
	    
	  for (int i = 0; i < count_int; i++)
	    data[output_index++] = data_byte;
	  
	}
	else
	{
	  data[output_index++] = data_byte;
	}
	  
      } /* endwhile - bytes_read < nbytes_coded */
	
    }
    catch (IOException io)
    {
      System.out.println(io.getMessage());
      io.printStackTrace();
    }
    
    return data;
  }
  

} // end of class Rle
