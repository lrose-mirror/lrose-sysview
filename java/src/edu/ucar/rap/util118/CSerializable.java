// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.IOException;


/******************************************************************
 * Interface for objects that are serializable in a way that they
 * can be sent to C programs.
 *
 * @author Nancy Rehak
 */

public abstract interface CSerializable
{
  /***********************************
   * Reads the serializable object from the given input stream.
   *
   * @param stream    input stream.
   *
   * @throws IOException
   *               if there is an error reading the data from the stream.
   */

  public abstract void readCSerial(CSerializableInputStream stream)
    throws IOException;


  /***********************************
   * Writes the serializable object to the given output stream.
   *
   * @param stream  output stream.
   *
   * @throws IOException
   *                if there is an error writing the data to the stream.
   */

  public abstract void writeCSerial(CSerializableOutputStream os)
    throws IOException;
}
