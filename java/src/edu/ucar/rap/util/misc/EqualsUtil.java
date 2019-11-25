// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.util.*;

/**
 *  Contains static methods to be used in the 'equals' methods of various classes.
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class EqualsUtil
{
   /**
    *   Returns whether the two submitted objects are equal according to
    *   their 'equals' methods.  If one of the objects, but not both, is
    *   null, returns false.  If both are null, returns true.
    *
    *   @param Object
    *   @param Object
    *   @return boolean 'true'-objects are equal, or both are null
    *                   'false'-objects are not equal, or only one is null
    */
    public static boolean nullEquals (Object x, Object y)
    {
        // Neither are null
        if( null != x && null != y )
        {
            return x.equals(y);
        }

        // Both are null
        if( null == x && null == y )
        {
            return true;
        }

        // Only one is null
        return false;
    }

    public static boolean unorderedEquals( Collection col1, Collection col2 )
    {
      if( col1.size() != col2.size() )
        return false;

      if( col1.size() == 0 )
        return true;

      for( Iterator i = col1.iterator(); i.hasNext(); )
      {
        if( !col2.contains( i.next() ) )
          return false;
      }

      return true;
    }

   /**
    *   Returns whether all elements of the two submitted arrays are equal,
    *   ignoring the order of the elements.
    *   If any element in an array is itself an array, this method returns false.
    *
    *   @param Object[] Array wherein no element is itself an array
    *   @param Object[] Array wherein no element is itself an array
    *   @return boolean 'true'-all elements of arrays are equal (order ignored)
    *                   'false'-not all elements of arrays are equal (order ignored)
    */
    public static boolean unorderedEquals( Object[] array1, Object[] array2 )
    {
        return unorderedEquals( Arrays.asList(array1), Arrays.asList(array2) );
    }
}


