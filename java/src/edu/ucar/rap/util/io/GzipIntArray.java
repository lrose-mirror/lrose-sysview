// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.io;

import edu.ucar.rap.util.log.*;
import java.io.*;
import java.util.zip.*;

/**
 *
 *
 * @author David Hahn
 * @date Wed May 7 14:53:47 MDT 2003
 * @version $Id: GzipIntArray.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class GzipIntArray
{
  /**
   * Test the functionality of this class.
   *
   * @param args
   */
  public static void main( String[] args ) throws Exception
  {
    int[]  data   = new int[] { 1, 5, 5, 5, 5, 5, 5, 8, 9, 10, 11, 12 };
    byte[] cData  = compressIntegerArray( data );
    int[]  ucData = uncompressIntegerArray( cData, data.length );

    {
      DataOutputStream fout = new DataOutputStream( new FileOutputStream( "/tmp/original_ints.gz" ) );
      for( int i = 0; i < data.length; i++ )
      {
        fout.writeInt( data[i] );
      }
    }

    {
      DataOutputStream fout = new DataOutputStream( new FileOutputStream( "/tmp/compressed_ints.gz" ) );
      fout.write( cData );
    }

    {
      DataOutputStream fout = new DataOutputStream( new FileOutputStream( "/tmp/uncompressed_ints.gz" ) );
      for( int i = 0; i < ucData.length; i++ )
      {
        fout.writeInt( ucData[i] );
      }
    }
  }


  /**
   * Compress an integer array into a byte array
   *
   * @param data The array of integers
   * @return The array of bytes
   */
  public static byte[] compressIntegerArray( int[] data )
  {
    try
    {
      ByteArrayOutputStream bout  = new ByteArrayOutputStream();
      GZIPOutputStream      gout  = new GZIPOutputStream( bout );
      DataOutputStream      dout  = new DataOutputStream( gout );
      byte[]                cData = null;

      for( int i = 0; i < data.length; i++ )
      {
        dout.writeInt( data[i] );
      }
      dout.flush();
      dout.close();
      cData = bout.toByteArray();

      return cData;
    }
    catch( Throwable t )
    {
      Log.error( "Could not compress integer array", t );
      return null;
    }
  }


  /**
   * Un-compress an array of bytes into an integer array
   *
   * @param data The compressed data
   * @return An array of integers
   */
  public static int[] uncompressIntegerArray( byte[] data, int length )
  {
    try
    {
      ByteArrayInputStream bin    = new ByteArrayInputStream( data );
      GZIPInputStream      gin    = new GZIPInputStream( bin );
      DataInputStream      din    = new DataInputStream( gin );
      int[]                ucData = new int[ length ];

      for( int i = 0; i < ucData.length; i++ )
      {
        ucData[i] = din.readInt();
      }

      return ucData;
    }
    catch( Throwable t )
    {
      Log.error( "Could not uncompress into an integer array", t );
      return null;
    }
  }
}
