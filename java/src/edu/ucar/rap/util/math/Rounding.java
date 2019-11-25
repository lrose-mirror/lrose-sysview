// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:24 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.math;

// Stolen off the internet at http://w3.one.net/~monkey/java/rounding/

import java.lang.Math;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.logging.Logger;

public class Rounding
{
  private static final Logger _log = Logger.getLogger( Rounding.class.getName() );

  public static final String EMPTY_STRING = "";
  public static final String DOT = ".";

  // DecimalFormat parts
  private static final String DEC_FORMAT_PREFIX = "0.";
  private static final String POUND = "#";
  private static final String DEC_FORMAT_SUFFIX = "E0";

  public static String toString( double d, int place )
  {
    if( place <= 0 )
    {
      return "" + (int) ( d + ( ( d > 0 ) ? 0.5 : ( -0.5 ) ) );
    }

    String s = "";

    if( d < 0 )
    {
      s += "-";
      d = -d;
    }

    d += ( 0.5 * Math.pow( 10, -place ) );

    if( d > 1 )
    {
      int i = (int) d;
      s += i;
      d -= i;
    }
    else
    {
      s += "0";
    }

    if( d > 0 )
    {
      d += 1.0;

      String f = "" + (int) ( d * Math.pow( 10, place ) );
      s += ( "." + f.substring( 1 ) );
    }

    return s;
  }

  /**
   * Round and return a String representing the submitted value with the
   * submitted number of characters (charCount). If sciNotation = 'true',
   * the returned display will be in scientific notation.
   *
   * NOTE: If the submitted charCount < the number of digits before the decimal
   * in the submitted value (e.g. charCount = 2, value = 777), then return the
   * submitted value rounded to the 1's place.  In other words - never return a
   * String representing a number that is less than the submitted number.
   *
   * @param value : the value to return as a String
   * @param charCount : max. number of characters in the returned String
   * @param sciNotation : should the returned String display scientific
   *        notation?
   *
   * @return String representation of submitted value
   */
  public static String toSizedString( double value, int charCount, boolean sciNotation )
  {
    if( Double.isNaN(value) )
      return EMPTY_STRING;

    value = roundDecimal( value, charCount );
    String display = String.valueOf( value );

    if( display.length(  ) <= charCount )
      return display;

    // If String.valueOf( value ) yielded a display in scientific notation,
    // then Java wants to display this number in scientific notation ...
    if( display.indexOf("E") != -1 )
      sciNotation = true;

    /**
     * SCIENTIFIC NOTATION
     */
    // Build the Decimal Format string: "0.#####E0"
    if( sciNotation )
    {
      StringBuffer formatStringBuf = new StringBuffer( DEC_FORMAT_PREFIX );

      // Adjusting by 4 accounts for "0." and "E0" in the DecimalFormat string.
      // Adjusting by 5 also accounts for a negative sign ("-") in front of the number.
      int adjustment = ( value < 0 ) ? 5 : 4;

      // The exponent itself will have a negative sign if the value is a fraction.
      if( Math.abs(value) < 1 )
        adjustment += 1; // account for the exponent's negative sign.

      for( int i = 0; i < ( charCount - adjustment ); i++ )
      {
        formatStringBuf.append( POUND );
      }

      formatStringBuf.append( DEC_FORMAT_SUFFIX );

      DecimalFormat formatter =
          new DecimalFormat( formatStringBuf.toString(  ) );

      return formatter.format( value );
    }

    /** STANDARD NOTATION */
    // Trim value display down to charCount
    String valueStr = Double.toString( value );

    // If the charCount < the number of digits before the decimal (e.g. if
    // charCount=2, digitsBeforeDecimal=3), then return the submitted value
    // rounded to the 1's place.  In other words - never return a String
    // representing a number that is less than the submitted number.
    int digitsBeforeDecimal = valueStr.split("\\.")[0].length();
    if( charCount < digitsBeforeDecimal )
      return Rounding.toSizedString( value, digitsBeforeDecimal, sciNotation );

    int decimalIndex = valueStr.indexOf( "." );
    if( ( decimalIndex == -1 ) || ( ( decimalIndex + 1 ) >= charCount ) )
    {
      // Show no decimal places, and round the resulting number
      valueStr = valueStr.substring( 0, charCount );

      long roundedNumber = Math.round( Double.parseDouble( valueStr ) );
      display = Long.toString( roundedNumber );
    }
    else // Cut off some of the extraneous decimal places
    {
      display = Rounding.toString( value, ( charCount - decimalIndex ) - 1 );
    }

    return display;
  }

  public static double scale( double val, Integer sigFigs ) {
    if( sigFigs == null ) {
      sigFigs = new Integer( 3 );
    }
    // int size = Math.log10( val );
    return roundDecimal( val, /*size +*/ sigFigs );
  }

  /**
   * Round a double value to a specified number of decimal places.
   * If the number is a decimal beginning with zeros (e.g. 0.037),
   * skip these preceding zeros before rounding.  So:  '1.037' rounded
   * to 2 places yields '1.04'; but '0.037' rounded to 2 places yields
   * '0.037', because the rounding algorithm skips the zero that follows
   * the decimal.
   *
   * This is useful for rounding small decimal numbers without losing precision.
   * For instance, '0.000438849' can be rounded to 2 places with this method to
   * yield '0.00044' rather than the less-precise '0.00'.
   *
   * @param val double
   * @param places int
   * @return double
   */
  public static double roundDecimal( double val, int places )
  {
    char decimalChar = new Character('.');
    char zeroChar = new Character('0');

    String valStr = removeSciNotation( val );
    boolean pastDecimal = false;
    for( int i=0; i < valStr.length(); i++ )
    {
      char thisChar = valStr.charAt( i );

      // We just passed the decimal place
      if( thisChar == decimalChar )
      {
        pastDecimal = true;
        continue;
      }

      // If we found a non-zero number to the left of the decimal place ...
      if( !pastDecimal && thisChar != zeroChar )
        break;

      if( pastDecimal )
      {
        // If we found zeros directly after the decimal place ...
        if( thisChar == zeroChar )
          places++;

        // If we found non-zeros after the decimal place ...
        else
          break;
      }
    }

    return round( val, places );
  }

  /**
   * Round a double value to a specified number of decimal places.
   *
   * @param val
   * @param places the number of decimal places to round to
   *
   * @return val rounded to places decimal places.
   */
  public static double round( double val, int places )
  {
    long factor = (long) Math.pow( 10, places );

    // Shift the decimal the correct number of places
    // to the right.
    val = val * factor;

    // Round to the nearest integer.
    long tmp = Math.round( val );

    // Shift the decimal the correct number of places
    // back to the left.
    return (double) tmp / factor;
  }

  /**
   * Round a float value to a specified number of decimal  places.
   *
   * @param val
   * @param places the number of decimal places to round to.
   *
   * @return val rounded to places decimal places.
   */
  public static float round( float val, int places )
  {
    return (float) round( (double) val, places );
  }

  /**
   * Return the number of significant digits in a String.  For example, if the
   * String is "4.1" the number of sig figs is 1.  Note that this method does not
   * trim off insignificant 0s off the end of the String.  If that behavior is
   * desired, first call removeInsignificantZeros() with the String and pass the
   * result to this method.
   * @param num a String representation of a number
   * @return
   */
  public static int numSignificantFigures( String num )
  {
    BigDecimal bigDecimal = new BigDecimal(num);
    return bigDecimal.scale();
  }

  /**
   * Removes any insignificant 0s after the decimal point on the end of a string.
   * @return
   */
  public static String removeInsignificantZeros( String num )
  {
    int decimalIndex = num.indexOf( "." );

    //if there is no decimal in the number, there is nothing to remove
    if( decimalIndex == -1 )
      return num;

    //find the last index of an insignificant 0
    int curIndex = num.length() - 1;
    //while this index is a 0, and we have not run into the decimal...
    while( num.charAt( curIndex ) == '0' && curIndex > decimalIndex )
    {
      curIndex--;
    }

    //if the string now ends with '.', cut that off too
    if( num.charAt( curIndex ) == '.' )
    {
      curIndex--;
    }
    return num.substring( 0, curIndex + 1 );
  }

  public static String removeSciNotation( double value )
  {
    String valueStr = String.valueOf( value );
    int Eindex = valueStr.indexOf( "E" );
    if( Eindex == -1 )
      return valueStr;

    String exponentStr = valueStr.substring( Eindex+1 );
    int exponent = Integer.parseInt( exponentStr );

    valueStr = valueStr.substring( 0, Eindex );
    int decimalIndex = valueStr.indexOf(".");

    int newDecimalIndex = decimalIndex + exponent;

    // Remove the decimal from the valueStr
    if( decimalIndex > -1 )
      valueStr = valueStr.substring( 0, decimalIndex ) + valueStr.substring( decimalIndex+1 );

    char[] valueChars = valueStr.toCharArray();
    int start = ( newDecimalIndex > 0 ) ? 0 : newDecimalIndex;
    int end   = ( newDecimalIndex > 0 ) ? newDecimalIndex : valueChars.length;

    StringBuffer buf = new StringBuffer();
    for( int i=start; i < end; i++ )
    {
      try
      {
        buf.append( valueChars[i] );
      }
      catch( IndexOutOfBoundsException iob )
      {
        if( i == start )
          buf.append( "0." );

        buf.append( "0" );
      }
    }

    return buf.toString();
  }

  /**
   * When Java subtracts doubles, imprecision can be introduced: 100.01 - 75.05 = 24.960000000000008. This
   * method subtracts the subtrahend from the minuend and returns a precise answer: 100.01 - 75.05 = 24.96.
   *
   * The numDecimalPlaces argument determines the number of decimal places that will be included in the
   * returned double.  It is generally safe to submit numDecimalPlaces=8 to avoid including the imprecision
   * introduced by Java.
   * @param minuend
   * @param subtrahend
   * @return
   */
  public static double subtractPrecisely( double minuend, double subtrahend, int numDecimalPlaces )
  {
    // We shift the decimal place to the right so that all significant digits in the
    // minuend/subtrahend are to the left of the decimal point:  10.056 becomes 10056.
    BigDecimal minuendBig = new BigDecimal( minuend ).movePointRight( numDecimalPlaces );
    BigDecimal subtrahendBig = new BigDecimal( subtrahend ).movePointRight( numDecimalPlaces );

    // This subtraction operation will introduce imprecision to the right of the decimal point.
    // However, because we moved all significant digits in the minuend/subtrahend to the left
    // of the decimal, this imprecision will be isolated to the right of the decimal point.
    /* Instead of:
           100.01 - 75.05 = 24.960000000000008
       ... we have:
           10001 - 7505 = 2496.0000000000008
    */
    double diff = minuendBig.subtract( subtrahendBig ).doubleValue();

    // By rounding, we remove the imprecision that has been isolated to the right of the decimal point.
    // 2496.0000000000008 becomes 2496.  We then movePointLeft to yield the precise answer: 24.96
    BigDecimal roundedDiff = new BigDecimal( Math.rint(diff) ).movePointLeft( numDecimalPlaces );

    return roundedDiff.doubleValue();
  }

  /**
   * This determines the number of decimal places in the submitted minuend and subtrahend, and uses
   * the larger of these two number to call subtractPrecisely(minuend, subtrahend, numDecimalPlaces).
   *
   * Note that the technique for determining the number of decimal places is slow (non-performant),
   * and thus this method should be used sparingly!
   * @param minuend
   * @param subtrahend
   * @return
   */
  public static double subtractPrecisely( Double minuend, Double subtrahend )
  {
    String minuendStr = minuend.toString();
    int minuendPrec = minuendStr.substring( minuendStr.indexOf(DOT) ).length()-1;

    String subtrahendStr = subtrahend.toString();
    int subtrahendPrec = subtrahendStr.substring( subtrahendStr.indexOf(DOT) ).length()-1;

    int numDecimalPlaces = (minuendPrec > subtrahendPrec) ? minuendPrec: subtrahendPrec;

    return subtractPrecisely( minuend, subtrahend, numDecimalPlaces );
  }
}


