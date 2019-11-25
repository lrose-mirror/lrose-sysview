// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.dataWrapper;

public class LinearSearch
{

  /**
   * Find the index of the given String in the source String array.  If not
   * found, -1 is returned
   * @param source
   * @param strToFind
   * @return the index of the strToFind in the array.  -1 is returned if the array does
   *   not contain it
   */
  public static int findString( String[] source, String strToFind ){
    if ( strToFind != null && !strToFind.equals("") )
    {
      for ( int i = 0; i < source.length; i++ )
      {
        if ( source[i].equals( strToFind ) )
        {
          return i;
        }
      }
    }
    return -1;
  }

  /**
   * Find the index of the given Object in the source array.  If not
   * found, -1 is returned.  A NullPointerException will be thrown if the object to find
   * is null
   * @param source
   * @param objToFind
   * @return the index of the objToFind in the array.  -1 is returned if the array does
   *   not contain it
   */
  public static int indexOf( Object[] source, Object objToFind ){
    if( objToFind == null )
    {
      for( int i = 0; i < source.length; i++ )
      {
        if( source[ i ] == null )
        {
          return i;
        }
      }
    }
    else
    {
      for( int i = 0; i < source.length; i++ )
      {
        if( objToFind.equals( source[ i ] ) )
        {
          return i;
        }
      }
    }
    return -1;
  }

  /**
   * Find whether or not the given String in the source String array.  If not
   * found, missingValue is returned.  If found, the given strToFind is returned
   * @param source
   * @param strToFind
   * @param missingValue
   * @return
   */
  public static String validateString( String[] source, String strToFind, String missingValue ){
    int index = findString( source, strToFind );
    if( index == -1 ){
      return missingValue;
    }
    return strToFind;
  }
}
