// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:3:26 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util118;

import java.io.InputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.io.ByteArrayInputStream;

/** 
 * ByteDump
 *
 * Print a formatted dump of a byte array
 * hex, oct or dec.
 * 
 * @author John Teague
 */

public class ByteDump 
{
  /*
   * The byte array
   */

  private  byte _buf[];

  /*
   * Default dump format is HEX
   * Valid values:
   * 	OCT : 8
   *    DEC : 10
   *    HEX : 16 
   */

  protected int _radix = 16;

  /***********************************
   * Default, NULL constructor
   */

  public ByteDump()
  {
    _buf = null;
  }

  public ByteDump(byte[] buf)
  {
    _buf = buf;
  }

  public ByteDump(byte[] buf, int radix)
  {
    _buf = buf;
    setRadix(radix);
  }

  /*
   * Print the buffer formatted with the specified base
   */
   
  public void print(byte[] buf, int radix)
  {
    if (setRadix(radix)) 
    {
       dumpByteStream();
    }
  }

  /*
   * Print the buffer 
   */

  public void print()
  {
    dumpByteStream();
  }
 
  public void printHex(byte[] buf)
  {
    _buf = buf;
    printHex();
  }

  public void printHex()
  {

    _radix = 16;
    dumpByteStream();
  }

  public void printDec(byte[] buf)
  {
    _buf = buf;
    printDec();
  }

  public void printDec()
  {
    _radix = 10;
    dumpByteStream();
  }

  public void printOct(byte[] buf)
  {
    _buf = buf;
    printOct();
  }

  public void printOct()
  {
    _radix = 8;
    dumpByteStream();
  }

  /* 
   * Get/set buffer
   */

  public byte[] getBuffer()
  {
    return (_buf);
  }
  
  public void setBuffer(byte[] buf)
  {
    _buf = buf;
  }
  
  /*
   * Get/Set radix
   */
  
  public boolean setRadix(int radix)
  {
    if ((radix == 8)  ||
        (radix == 10) || 
        (radix == 16)) 
    {
       _radix = radix;
       return ( true );
    } else {
       System.out.println("Invalid base : " + radix);
       return ( false );
    }
  }

  public int getRadix()
  {
    return (_radix);
  }

  public String radixToString()
  {
    switch (_radix) {
      case 16 : return "hex";
      case 10 : return "dec";
      case  8 : return "oct";
      default : return "";
    }
  } 

  public int radixLen()
  {
    switch (_radix) {
      case 16 : 
        return 2;
      case 10 : 
      case  8 : 
        return 3;
      default :
        return 2;
    }
  }

  /*****************************
   * Dump the byte stream 
   *
   */

  public void dumpByteStream()
  {
    if (_buf == null) { 
      return;
    }

    try 
    {
      CSerializableInputStream byteStream =
        new CSerializableInputStream(new ByteArrayInputStream(_buf));
  
      String _byte;
  
      System.out.println();
      System.out.println("Dump (" + radixToString() + ") :");
      System.out.println("length : " + _buf.length);
  
      int j=0;
      for (int i=0; i < _buf.length; i++)
      {
         if (i%20 == 0) { System.out.println(); }
         int intByte = Convert.toUnsigned(byteStream.readByte());
         _byte = Integer.toString(intByte, _radix);
         for (int k=_byte.length() ; k < radixLen() ; k++ ) { 
           _byte = "0" + _byte;
         }
         
         System.out.print(_byte);
         if (++j == 2) { System.out.print(" "); j=0;}
      }
      System.out.println();

    }
    catch (IOException e)
    {
      System.err.println(e);
    }
  }

}  // end of class ByteDump 
