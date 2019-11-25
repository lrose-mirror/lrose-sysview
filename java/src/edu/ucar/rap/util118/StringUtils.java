// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/24 15:3:23
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util118;

import java.util.Collection;

/**
 * Static string utilities
 * @author braeckel
 *         Date Apr 30, 2007
 */
public class StringUtils
{
  /**
   * Return the text in a string between startStr and endStr.  For example if this method was called
   * with a string of "123456789" and the start was "123" and the end was "89", "4567" would be returned
   *
   * If the given string does not contain one of the start or end strings or any of the strings are
   * null the empty string is returned
   *
   * @param str
   * @param startStr
   * @param endStr
   * @return
   */
  public static String contents( String str, String startStr, String endStr )
  {
    if( str == null || startStr == null || endStr == null ) return "";

    int startIndex = str.indexOf( startStr );
    int endIndex = str.indexOf( endStr );
    if( startIndex == -1 || endIndex == -1 ) return "";

    return str.substring( (startIndex + startStr.length() ), endIndex );
  }

  /**
   * Turns "9.0" or "9.1.1" into "9"
   * @param version
   * @return
   */
  public static String stripMinorVersionNumber( String version ){
    int firstIndex = version.indexOf( "." );
    if( firstIndex < 0 ){
      throw new IllegalArgumentException( "Could not find a period in the version '"+version+"'");
    }
    return version.substring( 0, firstIndex );
  }

  /**
   * Find the index of the last digit in the given string.  In the case of "10ms" this would return
   * @param text
   * @return
   */
  public static int findLastDigit(String text) {
    int i;
    for( i = 0; i < text.length(); i++ )
    {
      if( !Character.isDigit( text.charAt( i ) ) )
      {
        break;
      }
    }
    return i;
  }

  /**
   * Build a delimited String.  An array of { "Hello", "String", "World" } with a separator of "==" would result in
   *   "Hello==String==World".  The same array with a separator of ", " would result in "Hello, String, World"
   * @param strs
   * @param separator
   * @return
   */
  public static String toDelimitedString(String[] strs, String separator){
    StringBuilder builder = new StringBuilder();
    for( int i = 0; i < strs.length; i++ ){
      String str = strs[i];
      builder = builder.append( str );
      if( i != strs.length - 1 ){
        builder = builder.append( separator );
      }
    }
    return builder.toString();
  }

  /**
   * Build a delimited String.  A List of { "Hello", "String", "World" } with a separator of "==" would result in
   *   "Hello==String==World".  The same List with a separator of ", " would result in "Hello, String, World"
   * @param strs
   * @param separator
   * @return
   */
  public static String toDelimitedString(Collection strs, String separator){
    String[] arr = (String[])strs.toArray( new String[strs.size()] );
    return toDelimitedString( arr, separator );
  }
}
