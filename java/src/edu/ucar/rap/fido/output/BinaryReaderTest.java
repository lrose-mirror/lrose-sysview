// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:2 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.output;


import java.io.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */

public class BinaryReaderTest
{

  public BinaryReaderTest()
  {

  }
  public static float fswap( int s )
  {
    float swapN;
    int s2 = s;
    s2 = ( ((s&0xff)<<24) | (((s>>8)&0xff)<<16)
           | (((s>>16)&0xff)<<8) | ((s>>24)&0xff) );

    return Float.intBitsToFloat( s2 );
  }
  public static void main( String args[] )
  {
    String fileName = null;
    float data;
    if( args.length > 0 )
      fileName = args[0];
    else
    {
      //fileName = "/d1/fisherh/java/0.P.0.bin";
      fileName = "/d1/fisherh/gribencode/gribencode/grbfiles/0.press.0.bin";
    }
    DataInputStream in;
    int availableBytes;
    try
    {
      in = new DataInputStream( new FileInputStream( fileName ) );
      availableBytes = in.available();
      for( int i = 0; i < availableBytes/4; i++ )
      {
        //data = (float)in.readFloat();
        data = fswap( in.readInt() );
        int hi = 0;
      }

    }
    catch( Throwable t )
    {
      System.out.println( t.getMessage() );
    }
  }
}


