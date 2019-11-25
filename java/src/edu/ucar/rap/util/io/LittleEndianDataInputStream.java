// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:45:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.io;

import java.io.*;

/**
 * A data input stream that reads data as little endian.
 *
 * @author David Hahn
 * @date Thu Mar 28 10:51:08 MST 2002
 * @version $Id: LittleEndianDataInputStream.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
 */
public class LittleEndianDataInputStream extends InputStream
{
  private long streamPosition = 0;

  /**
   * The data input stream that will do the real work
   */
  private DataInputStream dataInputStream;

  /**
   * Constructor with an input stream
   */
  public LittleEndianDataInputStream( InputStream is )
  {
    dataInputStream = new DataInputStream( is );
  }

  /**
   * Skip a number of bytes in the stream
   *
   * @param n The number of bytes to skip
   * @return The number of bytes actually skipped
   * @throws IOException
   */
  public int skipBytes( int n ) throws IOException
  {
    return dataInputStream.skipBytes( n );
  }


  /**
   * Find out how many bytes are available to read
   *
   * @return The number of bytes that are available to read
   * @throws IOException
   */
  public int available() throws IOException
  {
    return dataInputStream.available();
  }

  /**
   * Override the abstract class
   */
  public int read( ) throws IOException
  {
    return dataInputStream.read( );
  }

  /**
   * Read a boolean from the stream
   */
  public boolean readBoolean( ) throws IOException
  {
    streamPosition += 1;
    return dataInputStream.readBoolean();
  }

  /**
   * Read a byte from the stream
   */
  public byte readByte( ) throws IOException
  {
    streamPosition += 1;
    return dataInputStream.readByte();
  }

  /**
   * Read an unsigned byte from the stream
   */
  public int readUnsignedByte( ) throws IOException
  {
    streamPosition += 1;
    return dataInputStream.readUnsignedByte();
  }

  /**
   * Read a char from the stream
   */
  public char readChar( ) throws IOException
  {
    streamPosition += 1;
    return dataInputStream.readChar();
  }

  /**
   * Read a short from the stream in little endian format
   */
  public short readShort( ) throws IOException
  {
    streamPosition += 2;

    byte[] bytes = new byte[2];
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    short s = dis.readShort();

    return s;
  }

  /**
   * Read an unsigned short from the stream in little endian format
   */
  public int readUnsignedShort( ) throws IOException
  {
    streamPosition += 2;

    byte[] bytes = new byte[2];
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    int us = dis.readUnsignedShort();

    return us;
  }

  /**
   * Read an integer from the stream in little endian format
   */
  public int readInt( ) throws IOException
  {
    streamPosition += 4;

    byte[] bytes = new byte[4];
    bytes[3] = dataInputStream.readByte();
    bytes[2] = dataInputStream.readByte();
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    int i = dis.readInt();

    return i;
  }

  /**
   * Read a long from the stream in little endian format
   */
  public long readLong( ) throws IOException
  {
    streamPosition += 8;

    byte[] bytes = new byte[8];
    bytes[7] = dataInputStream.readByte();
    bytes[6] = dataInputStream.readByte();
    bytes[5] = dataInputStream.readByte();
    bytes[4] = dataInputStream.readByte();
    bytes[3] = dataInputStream.readByte();
    bytes[2] = dataInputStream.readByte();
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    long l = dis.readLong();

    return l;
  }

  /**
   * Read a float from the stream in little endian format
   */
  public float readFloat( ) throws IOException
  {
    streamPosition += 4;

    byte[] bytes = new byte[4];
    bytes[3] = dataInputStream.readByte();
    bytes[2] = dataInputStream.readByte();
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    float f = dis.readFloat();

    return f;
  }

  /**
   * Read a double from the stream in little endian format
   */
  public double readDouble( ) throws IOException
  {
    streamPosition += 8;

    byte[] bytes = new byte[8];
    bytes[7] = dataInputStream.readByte();
    bytes[6] = dataInputStream.readByte();
    bytes[5] = dataInputStream.readByte();
    bytes[4] = dataInputStream.readByte();
    bytes[3] = dataInputStream.readByte();
    bytes[2] = dataInputStream.readByte();
    bytes[1] = dataInputStream.readByte();
    bytes[0] = dataInputStream.readByte();

    DataInputStream dis = new DataInputStream( new ByteArrayInputStream( bytes ) );
    double d = dis.readDouble();

    return d;
  }

  /**
   * Read a line from the input stream
   */
  public String readLine( ) throws IOException
  {
    return dataInputStream.readLine();
  }

  /**
   * Read UTF from the input stream
   */
  public String readUTF( ) throws IOException
  {
    return dataInputStream.readUTF();
  }

  /**
   * Read UTF from the input stream
   */
  public static String readUTF( DataInput di ) throws IOException
  {
    return DataInputStream.readUTF( di );
  }

  /**
   * Test this class
   */
  public static void main( String[] args ) throws Exception
  {
    DataInputStream             bedin = new DataInputStream( new FileInputStream( "xxx.big" ) );
    LittleEndianDataInputStream ledin = new LittleEndianDataInputStream( new FileInputStream( "xxx.little" ) );

    System.out.println( "little endian: " + ledin.readShort() );
    System.out.println( "little endian: " + ledin.readInt() );
    System.out.println( "little endian: " + ledin.readFloat() );
    System.out.println( "little endian: " + ledin.readLong() );
    System.out.println( "little endian: " + ledin.readDouble() );

    System.out.println( "big endian   : " + bedin.readShort() );
    System.out.println( "big endian   : " + bedin.readInt() );
    System.out.println( "big endian   : " + bedin.readFloat() );
    System.out.println( "big endian   : " + bedin.readLong() );
    System.out.println( "big endian   : " + bedin.readDouble() );
  }
}


