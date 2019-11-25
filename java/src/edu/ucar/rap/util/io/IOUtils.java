/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2006
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by braeckel on Nov 20, 2007
 */
package edu.ucar.rap.util.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.OutputStream;

public class IOUtils {
  private static final int BUFFER_SIZE = 1024;

  /**
   * Read the given stream and return the bytes
   * @param stream
   * @return
   * @throws IOException
   */
  public static byte[] getBytes( InputStream stream ) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    writeToStream( stream, out );
    return out.toByteArray();
  }
  /**
   * Read the given stream and return the String representation
   * @param stream
   * @return
   * @throws IOException
   */
  public static String getString( InputStream stream ) throws IOException{
    byte[] data = getBytes( stream );
    return new String( data );
  }

  /**
   * Write the contents of the given InputStream completely to an OutputStream
   * @param in
   * @param out
   * @throws IOException
   */
  public static void writeToStream( InputStream in, OutputStream out ) throws IOException
  {
    byte[] buffer = new byte[BUFFER_SIZE];
    int r = 0;

    while ((r = in.read(buffer)) > 0) {
      out.write(buffer,0,r);
    }

    out.flush();
  }

  /**
   * A convenience method for closing an OutputStream, ignoring Exceptions.  This method allows for null OutputStreams.
   * @param os
   */
  public static void closeStream( OutputStream os ){
    if( os == null )
      return;

    try{
      os.close();
    }
    catch( IOException ioe ){
    }
  }

  /**
   * A convenience method for closing an InputStream, ignoring Exceptions.  This method allows for null InputStreams.
   * @param is
   */
  public static void closeStream( InputStream is ){
    if( is == null )
      return;

    try{
      is.close();
    }
    catch( IOException ioe ){
    }
  }

  /**
   * A convenience method for closing a Reader, ignoring Exceptions.  This method allows for null Readers.
   * @param reader
   */
  public static void closeReader( Reader reader ){
    if( reader == null )
      return;

    try{
      reader.close();
    }
    catch( IOException ioe ){
    }
  }
}