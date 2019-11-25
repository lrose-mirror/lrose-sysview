// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.io.*;

/**
 * A data output stream that writes data as little endian.
 *
 * @author David Hahn
 * @date Thu Mar 28 10:51:08 MST 2002
 * @version $Id: LittleEndianDataOutputStream.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class LittleEndianDataOutputStream extends OutputStream
{
  /**
   * The data input stream that will do the real work
   */
  private DataOutputStream dataOutputStream;

  /**
   * Constructor with an input stream
   */
  public LittleEndianDataOutputStream( OutputStream os )
  {
    dataOutputStream = new DataOutputStream( os );
  }

  /**
   * Override the abstract class
   */
  public void write( int x ) throws IOException
  {
    dataOutputStream.write( x );
  }

  /**
   * Write a boolean to the output stream
   */
  public void writeBoolean( boolean x ) throws IOException
  {
    dataOutputStream.writeBoolean( x );
  }

  /**
   * Write a char to the output stream
   */
  public void writeChar( char x ) throws IOException
  {
    dataOutputStream.writeChar( x );
  }

  /**
   * Write a byte to the output stream
   */
  public void writeByte( byte x ) throws IOException
  {
    dataOutputStream.writeByte( x );
  }

  /**
   * Write some chars to the output stream
   */
  public void writeChars( String x ) throws IOException
  {
    dataOutputStream.writeChars( x );
  }

  /**
   * Write a UTF to the output stream
   */
  public void writeUTF( String x ) throws IOException
  {
    dataOutputStream.writeUTF( x );
  }

  /**
   * Write a short to the output stream in little endian format
   */
  public void writeShort( short x ) throws IOException
  {
    ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
    DataOutputStream      dataOut = new DataOutputStream( byteOut );

    dataOut.writeShort( x );
    byte[] bytes = byteOut.toByteArray();

    dataOutputStream.writeByte( bytes[1] );
    dataOutputStream.writeByte( bytes[0] );
  }

  /**
   * Write an integer to the output stream in little endian format
   */
  public void writeInt( int x ) throws IOException
  {
    ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
    DataOutputStream      dataOut = new DataOutputStream( byteOut );

    dataOut.writeInt( x );
    byte[] bytes = byteOut.toByteArray();

    dataOutputStream.writeByte( bytes[3] );
    dataOutputStream.writeByte( bytes[2] );
    dataOutputStream.writeByte( bytes[1] );
    dataOutputStream.writeByte( bytes[0] );
  }

  /**
   * Write a long to the output stream in little endian format
   */
  public void writeLong( long x ) throws IOException
  {
    ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
    DataOutputStream      dataOut = new DataOutputStream( byteOut );

    dataOut.writeLong( x );
    byte[] bytes = byteOut.toByteArray();

    dataOutputStream.writeByte( bytes[7] );
    dataOutputStream.writeByte( bytes[6] );
    dataOutputStream.writeByte( bytes[5] );
    dataOutputStream.writeByte( bytes[4] );
    dataOutputStream.writeByte( bytes[3] );
    dataOutputStream.writeByte( bytes[2] );
    dataOutputStream.writeByte( bytes[1] );
    dataOutputStream.writeByte( bytes[0] );
  }

  /**
   * Write a float to the output stream in little endian format
   */
  public void writeFloat( float x ) throws IOException
  {
    ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
    DataOutputStream      dataOut = new DataOutputStream( byteOut );

    dataOut.writeFloat( x );
    byte[] bytes = byteOut.toByteArray();

    dataOutputStream.writeByte( bytes[3] );
    dataOutputStream.writeByte( bytes[2] );
    dataOutputStream.writeByte( bytes[1] );
    dataOutputStream.writeByte( bytes[0] );
  }

  /**
   * Write a double to the output stream in little endian format
   */
  public void writeDouble( double x ) throws IOException
  {
    ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
    DataOutputStream      dataOut = new DataOutputStream( byteOut );

    dataOut.writeDouble( x );
    byte[] bytes = byteOut.toByteArray();

    dataOutputStream.writeByte( bytes[7] );
    dataOutputStream.writeByte( bytes[6] );
    dataOutputStream.writeByte( bytes[5] );
    dataOutputStream.writeByte( bytes[4] );
    dataOutputStream.writeByte( bytes[3] );
    dataOutputStream.writeByte( bytes[2] );
    dataOutputStream.writeByte( bytes[1] );
    dataOutputStream.writeByte( bytes[0] );
  }

  /**
   * Test this class
   */
  public static void main( String[] args ) throws Exception
  {
    LittleEndianDataOutputStream ledout = new LittleEndianDataOutputStream( new FileOutputStream( "xxx.little" ) );
    DataOutputStream             bedout = new DataOutputStream( new FileOutputStream( "xxx.big" ) );

    ledout.writeShort( (short) 1 );
    ledout.writeInt( 2 );
    ledout.writeFloat( 3F );
    ledout.writeLong( 4L );
    ledout.writeDouble( 5.5 );
    ledout.flush();
    ledout.close();

    bedout.writeShort( (short) 1 );
    bedout.writeInt( 2 );
    bedout.writeFloat( 3F );
    bedout.writeLong( 4L );
    bedout.writeDouble( 5.5 );
    bedout.flush();
    bedout.close();
  }
}


