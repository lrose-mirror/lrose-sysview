// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

/**
 * Contains static methods to be used in the 'compare' or 'compareTo' methods
 * of various classes.
 *
 * @author Aaron Braeckel
 */
public class CompareUtil
{
  public static final int BEFORE = -1;
  public static final int AFTER = 1;
  public static final int SAME = 0;

  /**
   * Compares its two Strings for order.  Returns a negative integer, zero, or
   * a positive integer as the first argument is less than, equal to, or
   * greater than the second.
   *
   * <p>
   * This method uses the String.CASE_INSENSITIVE_ORDER Comparator and allows
   * for null values.  Null values are returned earlier or later in order
   * depending on the nullFirst argument (true indicates null values are
   * returned before non-null values).
   * </p>
   *
   * @param str1
   * @param str2
   * @param nullFirst if true indicates that null values are ordered before non-null
   * values.  If false, non-null values come before null values (null values are last)
   *
   * @return
   */
  public static int nullCompare( String str1, String str2, boolean caseSensitive, boolean nullFirst )
  {
    boolean null1 = str1 == null;
    boolean null2 = str2 == null;

    //logic optimized to get to the non-null comparison quickly, as this will be
    //the most frequent case
    if( null1 || null2 )
    {
      return compareNullValues( null1, null2, nullFirst );
    }

    if( caseSensitive )
    {
      return str1.compareTo( str2 );
    }
    else
    {
      return String.CASE_INSENSITIVE_ORDER.compare( str1, str2 );
    }
  }

  /**
   * Compares its two Comparables for order.  Returns a negative integer, zero, or
   * a positive integer as the first argument is less than, equal to, or
   * greater than the second.
   *
   * <p>
   * This method uses the String.CASE_INSENSITIVE_ORDER Comparator and allows
   * for null values.  Null values are returned earlier or later in order
   * depending on the nullFirst argument (true indicates null values are
   * returned before non-null values).
   * </p>
   *
   * @param byte1
   * @param byte2
   * @param nullFirst if true indicates that null values are ordered before non-null
   * values.  If false, non-null values come before null values (null values are last)
   *
   * @return
   */
  public static int nullCompare( Comparable obj1, Comparable obj2, boolean nullFirst )
  {
    boolean null1 = obj1 == null;
    boolean null2 = obj2 == null;

    //logic optimized to get to the non-null comparison quickly, as this will be
    //the most frequent case
    if( null1 || null2 )
    {
      return compareNullValues( null1, null2, nullFirst );
    }

    return obj1.compareTo( obj2 );
  }

  protected static int compareNullValues( boolean firstValueNull,
    boolean secondValueNull, boolean nullFirst )
  {
    if( firstValueNull && secondValueNull )
    {
      return SAME;
    }

    if( firstValueNull )
    {
      if( nullFirst )
      {
        return BEFORE;
      }
      else
      {
        return AFTER;
      }
    }
    else if( secondValueNull )
    {
      if( nullFirst )
      {
        return AFTER;
      }
      else
      {
        return BEFORE;
      }
    }
    else
    {
      throw new RuntimeException( "Neither value is null" );
    }
  }
}
