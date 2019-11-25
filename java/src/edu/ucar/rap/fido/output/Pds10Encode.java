// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:43:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.fido.output;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author David Hahnd + Hank Fisher
 * @version 1.0
 */

public class Pds10Encode
{

  /**
   * This function will encode a float into a three byte value
   * The most significant bit in the encoded value is the sign bit, 1 is
   * negative and 0 is positive.  The remainder of the bits are the floating
   * point value multiplied by 1000.  This is only accurate to 1/1000
   */
  public static int[] encodeThreeByte( double value )
  {
    String bits    = encodeThreeByte_decimalToBinary( value );
    int[]  encoded = new int[3];

    /* convert the string of 24 bits into unsigned bytes */
    encoded[0] = encodeThreeByte_binaryToDecimal( bits.substring(0,8) );
    encoded[1] = encodeThreeByte_binaryToDecimal( bits.substring(8,16) );
    encoded[2] = encodeThreeByte_binaryToDecimal( bits.substring(16,24) );

    /* print the answer */
    System.out.println( "encode[0]: " + encoded[0] );
    System.out.println( "encode[1]: " + encoded[1] );
    System.out.println( "encode[2]: " + encoded[2] );
    return encoded;
  }

  /**
   * Convert a floating point value to a three byte value
   * The most significant bit in the encoded value is the sign bit, 1 is
   * negative and 0 is positive.  The remainder of the bits are the floating
   * point value multiplied by 1000.  This is only accurate to 1/1000
   */
  public static String encodeThreeByte_decimalToBinary( double value )
  {
    long    v       = (long) (value * 1000);
    String  bits    = "";
    boolean signBit = (v < 0);

    if( signBit )
    {
      v = -v;
    }

    for( int i = 0; i < 23; i++ )
    {
      if( v % 2 == 1 )
      {
        bits = "1" + bits;
      }
      else
      {
        bits = "0" + bits;
      }

      v /= 2;
    }

    /* add the sign bit to the front of the string */
    if( signBit )
    {
      bits = "1" + bits;
    }
    else
    {
      bits = "0" + bits;
    }

    return bits;
  }

  /**
   * This function will encode a double into a three byte value
   * The most significant bit in the encoded value is the sign bit, 1 is
   * negative and 0 is positive.  The remainder of the bits are the floating
   * point value multiplied by 1000.  This is only accurate to 1/1000.
   * This method does it directly without using intermediate string values.
   */
  public static int[] encodeThreeByteDirect( double value )
  {
    long longv      = (long)(value);
    int v           = (int)longv;
    boolean signBit = v < 0;
    int[] bits      = new int[ 3 ];

    /* if the value is negative make is positive (we already saved the sign bit) */
    if( signBit )
    {
      v = -v;
      bits[0] = ((v >> 16 ) & 255);
      bits[0] = (bits[0] | 128 );
    }
    else
    {
      bits[0] = ((v >> 16 ) & 255);
    }

    bits[1] = ((v >> 8 ) & 255);
    bits[2] = (v & 255);

    return bits;
  }

  //
  // Take a string of eight bits and convert them into an unsigned integer
  //
  public static int encodeThreeByte_binaryToDecimal( String bits )
  {
    int value = 0;

    for( int i = 0; i < bits.length(); i++ )
    {
      value *= 2;

      if( bits.charAt(i) == '1' )
      {
        value += 1;
      }
    }

    return value;
//    int value    = 0;
//    value = value | bits;
//
//    return value;
  }

  public static void main( String args[] )
  {
    double number;
    if( args.length > 0 )
      number = Double.parseDouble( args[0] );
    else
      number = 75.0;

    int[] result = Pds10Encode.encodeThreeByteDirect( number );
    System.out.println( " "+result[0]+" "+result[1]+" "+result[2] );
  }
}


