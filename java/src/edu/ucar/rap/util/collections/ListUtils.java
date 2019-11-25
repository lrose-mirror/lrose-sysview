// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.collections;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author braeckel
 *         Date Aug 24, 2006
 */
public class ListUtils
{
  /**
   * Removes all duplicate instances from the given List.  Note that this uses == to do
   * comparisons, so different references to the same object will be removed
   * @param list
   */
  public static void removeDuplicateInstances( List list )
  {
    List duplicateList = new ArrayList( list );
    list.clear();
    OUTER_LOOP:
    for( Object obj : duplicateList )
    {
      //go through all the previously added instances
      for( Object previouslyAddedObj : list )
      {
        //if this reference is already in the final List, don't add it
        if( obj == previouslyAddedObj )
        {
          continue OUTER_LOOP;
        }
      }
      list.add( obj );
    }
  }

  /**
   * Searches through the List for a reference to the given object.  In other words, if any
   * object in the List == the given object, then true is returned
   * @param list
   * @param ref
   * @return
   */
  public static boolean containsReference( List list, Object ref )
  {
    for( Object item : list )
    {
      if( item == ref )
      {
        return true;
      }
    }
    return false;
  }

  /**
   * Given a List of original results with correct ordering and a subset of this List that
   * is now unordered, walk through the original List and order the items in the subset
   * as they are in the original List.
   *
   * This is a potentially slow algorithm, in that each item of the superset is checked against
   * the items in the subset to determine whether it is a member of the subset.  Therefore,
   * this is roughly an n-squared algorithm.
   *
   * NOTE: if an item in the subset is not present in the superset (it is not a true subset)
   * it will not be returned in the results
   *
   * @param orderedSupersetList an ordered List that is a superset of unorderedSubsetList
   * @param unorderedSubsetList an unordered List that is a subset of orderedSupersetList
   * @return a List in the same order as orderedSupersetList, but with only the elements in unorderedSubsetList
   */
  public static List restoreSupersetOrder( List orderedSupersetList, List unorderedSubsetList )
  {
    List finalResults = new ArrayList(unorderedSubsetList.size());

    //use an identity map to check membership quickly
    Map identitySubsetMap = new IdentityHashMap(unorderedSubsetList.size());
    //populate the map with items in the subset
    for( Object subsetItem : unorderedSubsetList )
    {
      identitySubsetMap.put( subsetItem, subsetItem );
    }

    for( Object supersetElem : orderedSupersetList )
    {
      if( identitySubsetMap.get( supersetElem ) != null )
      {
        finalResults.add( supersetElem );
      }
    }

    if( finalResults.size() != unorderedSubsetList.size() )
    {
      throw new IllegalStateException( "Problem!!!  # of returned elements should always be the same as the subset List size" );
    }
    return finalResults;
  }
}
