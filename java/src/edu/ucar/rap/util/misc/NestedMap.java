// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2006
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.util.misc;

import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * An OrderedMap which can represent a hierarchical tree.  Each key-value
 * pair represents a tree node, and each key can be associated with a
 * child NestedMap.  This Map implementation provides a means to retrieve
 * the child NestedMap associated with any key, if one exists. Consider
 * the following hierarchical tree:
 * <pre>

   value1         value2                  value3
                    |                       |
           value2a --- value2b     value3a --- value3b
                         |
               value2bX --- value2bY

               * </pre>
               * The above tree would be represented in a NestedMap as follows:
               * <pre>
               *
               * PARENT MAP
               * key1:value1
               * key2:value2
               *   |
               *   |_CHILD MAP associated with 'key2'
               *     key2a:value2a
               *     key2b:value2b
               *       |
               *       |_CHILD MAP associated with 'key2b'
               *         key2bx:value2bX
               *         key2by:value2bY
               *
               * key3:value3
               *   |
               *   |_CHILD MAP associated with 'key3'
               *     key3a:value3a
               *     key3b:value3b
               *
               * </pre>
               * @author margolis@ucar.edu
               * @version 1.0
               */
public class NestedMap extends OrderedMap
{

  /**
   * Associates each key in this Map with its child NestedMap, if one exists
   */
  protected Map _keys2ChildMaps = new HashMap();

  /**
   * Used for serialization/deserialization of a NestedMap
   */
  private static final String ROOT_MAP_ID = "rootMapId";

  public boolean containsKey( Object key )
  {
    return hasKey( this, key );
  }

  private static boolean hasKey( NestedMap nestedMap, Object targetKey )
  {
    if( nestedMap == null )
      return false;

    if( nestedMap.hasKey( targetKey ) )
      return true;

    Map.Entry a = null;
    for( Iterator m = nestedMap.entrySet().iterator(); m.hasNext(); )
    {
      a = (Map.Entry) m.next();
      Object thisKey = a.getKey();

      // Look at child map
      boolean childHasKey = hasKey( nestedMap.getChildMap(thisKey), targetKey );
      if( childHasKey )
        return childHasKey;
    }

    return false;
  }

  private boolean hasKey( Object targetKey )
  {
    return super.containsKey( targetKey );
  }

  protected final Map getChildTree()
  {
    return _keys2ChildMaps;
  }

  public Object getNestedValue( Object key )
  {
    return getNestedValue( this, key );
  }

  private static Object getNestedValue( NestedMap nestedMap, Object key )
  {
    if( nestedMap == null )
      return null;

    Object value = nestedMap.get( key );
    if( value != null )
      return value;

    Map.Entry a = null;
    for( Iterator m = nestedMap.entrySet().iterator(); m.hasNext(); )
    {
      a = (Map.Entry) m.next();
      Object thisKey = a.getKey();

      // Look at child map
      value = getNestedValue( nestedMap.getChildMap(thisKey), key );
      if( value != null )
        return value;
    }

    return null;
  }

  /**
   * Returns the ID of the node which identifies the submitted array of
   * values. For instance, if this NestedMap is structured as follows ...
   * <pre>
   *
   * PARENT MAP
   * key1:value1
   * key2:value2
   *   |
   *   |_CHILD MAP
   *     key2a:value2a
   *     key2b:value2b
   *       |
   *       |_CHILD MAP
   *         key2bx:value2bX
   *         key2by:value2bY

   * </pre>
   * ... then submitting the array {"value1", "value2b"} would return the id "key2b",
   *
   * @param nestedValues String[]
   * @return String
   */
  public Object getNodeIdByValue( Object[] nestedValues )
  {
    if( nestedValues == null || nestedValues.length < 1 )
      return null;

    return getNodeId( nestedValues, this, 0 );
  }

  private static Object getNodeId( Object[] nestedValues, NestedMap nestedMap, int level )
  {
    if( nestedMap == null )
      return null;

    Map.Entry a = null;
    for( Iterator m = nestedMap.entrySet().iterator(); m.hasNext(); )
    {
      a = (Map.Entry) m.next();
      Object key = a.getKey();
      Object value = a.getValue();

      // This value matches the nestedValue at this level
      // For instance: "A" at level 2 == nestedValues{ "X", "Y", A", "Z" }
      //                                                0    1   2    3
      if( value.equals( nestedValues[level] ) )
      {
        // This is the last value of the submitted nestedValues
        if( level == nestedValues.length-1 )
          return key;

        // Keep burrowing into the nestedValues ...
        else
        {
          key = getNodeId( nestedValues, nestedMap.getChildMap(key), level+1 );
          if( key != null )
            return key;
        }
      }
    }

    return null;
  }

  /**
   * Convenience method that returns the keys of all
   * child nodes of the submitted parent node.
   * @param parentKey String
   * @return Object[] : all child node keys, or empty array
   */
  public List getNestedKeys( Object parentKey )
  {
    return getNestedKeys( this, parentKey );
  }

  private static List getNestedKeys( NestedMap nestedMap, Object parentKey )
  {
    List childKeys = new ArrayList();

    NestedMap childMap = nestedMap.getChildMap( parentKey );
    if( childMap == null )
      return childKeys;

    for( Iterator i = childMap.keySet().iterator(); i.hasNext(); )
    {
      Object thisChildKey = i.next();
      childKeys.add( thisChildKey );

      List grandChildKeys = getNestedKeys( childMap, thisChildKey );
      if( !grandChildKeys.isEmpty() )
        childKeys.addAll( grandChildKeys );
    }

    return childKeys;
  }

  /**
   * Returns the child NestedMap for this key, or null if no such child Map exists.
   * This method iterates through all child maps, and children of those children,
   * searching the entire tree for a child map associated with the submitted key.
   *
   * @param key Object
   * @return NestedMap or null
   */
  public NestedMap getChildMap( Object key )
  {
    return getChildMap( this, key );
  }

  /**
   * Iterates through all child Maps, grandchildren, and so on, in the submitted
   * NestedMap; returns the descendant child Map associated with the submitted key,
   * or null if no such Map is found.
   *
   * @param valuesMap NestedMap
   * @param value String
   * @return String
   */
  public static NestedMap getChildMap( NestedMap nestedMap, Object key )
  {
    if( nestedMap == null )
      return null;

    Map keys2ChildMaps = nestedMap._keys2ChildMaps;
    NestedMap targetChildMap = (NestedMap) keys2ChildMaps.get( key );

    // The child map assocaited with this key is not in the submitted map?
    // Look in the submitted map's children...
    if( targetChildMap == null )
    {
      Map.Entry a = null;
      for( Iterator i = keys2ChildMaps.entrySet().iterator(); i.hasNext(); )
      {
        a = (Map.Entry) i.next();
        NestedMap thisChildMap = (NestedMap) a.getValue();

        // Check the child map associated with this key, if any
        targetChildMap = getChildMap( thisChildMap, key );
        if( targetChildMap != null )
          break;
      }
    }

    return targetChildMap;
  }

  /**
   * Given a List of filterNodeKeys, remove from this NestedMap all nodes that do not
   * include one of these filterNodeKeys.  If a parent node, or any of its CHILD nodes,
   * contain one of the listed filterNodeKeys, keep it; otherwise remove it.
   *
   * If an empty List is submitted, this NestedMap is cleared.
   *
   * @param nodeIds List
   */
  public void filter( List filterNodeKeys )
  {
    if( filterNodeKeys.isEmpty() )
      clear();
    else
      filter( this, filterNodeKeys );
  }

  /**
   * Given a List of filterNodeKeys, remove from the NestedMap all nodes that do not
   * include one of these filterNodeKeys.  If a parent node, or any of its CHILD nodes,
   * contain one of the listed filterNodeKeys, keep it; otherwise remove it.
   *
   * @param nodeIds List
   */
  private static void filter( NestedMap nestedMap, List filterNodeKeys )
  {
    if( nestedMap == null )
      return;

    List nodeKeysToRemove = new ArrayList();

    Map.Entry a = null;
    for( Iterator i = nestedMap.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      Object nodeKey = a.getKey();

      List childKeys = nestedMap.getNestedKeys( nodeKey );

      // If neither this node, nor our child nodes, reference
      // any filterNodeKeys, remove this node
      if( !filterNodeKeys.contains(nodeKey) &&
          !childKeys.removeAll(filterNodeKeys) )
      {
        nodeKeysToRemove.add( nodeKey );
      }

      // Check our child Maps
      else
        filter( nestedMap.getChildMap(nodeKey), filterNodeKeys );
    }

    for( Iterator i = nodeKeysToRemove.iterator(); i.hasNext(); )
    {
      nestedMap.remove( i.next() );
    }

    // Remove any references that associate this nestedMap to now-empty child Maps.
    for( Iterator<Map.Entry<Object,NestedMap>> i = nestedMap.getChildTree().entrySet().iterator(); i.hasNext(); )
    {
      // i.next().getValue() is the referenced child Map; if it's empty, remove the reference
      if( i.next().getValue().isEmpty() )
      {
        i.remove();
      }
    }
  }

  public void clear()
  {
    _keys2ChildMaps.clear();

    super.clear();
  }

  public void addChildMap( Object key, NestedMap childMap )
  {
    synchronized( _keys2ChildMaps )
    {
      _keys2ChildMaps.put( key, childMap );
    }
  }

  public Object put( Object key, Object value, NestedMap childMap )
  {
    addChildMap( key, childMap );

    return super.put( key, value );
  }


  /**
   * Returns a NestedMap built from a List that was generated by the serialize() method.
   *
   * @return List
   * @see NestedMap.serialize()
   */
  public static NestedMap deserialize( List serialized )
  {
    String[] mapIds = (String[]) serialized.get(0);
    String[] keys = (String[]) serialized.get(1);
    String[] values = (String[]) serialized.get(2);

    NestedMap rootMap = new NestedMap();
    NestedMap previousMap = rootMap;
    String previousMapId = ROOT_MAP_ID;

    for( int i=0; i < mapIds.length; i++ )
    {
      if( mapIds[i].equals( ROOT_MAP_ID ) )
        previousMap = rootMap;

      else if( !mapIds[i].equals(previousMapId) )
      {
        NestedMap childMap = rootMap.getChildMap( mapIds[i] );
        if( childMap == null )
        {
          childMap = new NestedMap();
          previousMap.addChildMap( mapIds[i], childMap );
        }

        previousMap = childMap;
      }

      previousMap.put( keys[i], values[i] );
      previousMapId = mapIds[i];
    }

    return rootMap;
  }

  /**
   * Returns a List containing three String[] arrays.  The first array holds the mapIds
   * of the parent NestedMap and its child maps; the second array holds the keys; the
   * third holds the values:
   * <pre>
   *    ARRAY 1       ARRAY 2     ARRAY 3
   * [ ROOT_MAP_ID]   [ key1 ]   [ value1 ]
   * [ ROOT_MAP_ID]   [ key2 ]   [ value2 ]
   * [ ROOT_MAP_ID]   [ key3 ]   [ value3 ]
   * [    key3    ]   [ key4 ]   [ value4 ] ... child map of key3 starts here
   * [    key3    ]   [ key5 ]   [ value5 ]
   * [    key5    ]   [ key6 ]   [ value6 ] ... child map of key5 starts here
   * [    key5    ]   [ key7 ]   [ value7 ]
   * [    key3    ]   [ key8 ]   [ value8 ] ... child map of key3 continues here
   * [    key3    ]   [ key9 ]   [ value9 ]
   * [ ROOT_MAP_ID]   [ key10]   [ value10] ... root map continues here
   * [ ROOT_MAP_ID]   [ key11]   [ value11]
   * [    key8    ]   [ key12]   [ value12] ... child map of key11 starts here
   * [    key8    ]   [ key13]   [ value13]
   * </pre>
   * @return List
   */
  public List serialize()
  {
    List mapIds = new ArrayList();
    List keys = new ArrayList();
    List values = new ArrayList();

    buildSerialized( this, ROOT_MAP_ID, mapIds, keys, values );

    List ret = new ArrayList();
    ret.add( (String[]) mapIds.toArray(new String[0]) );
    ret.add( (String[]) keys.toArray(new String[0]) );
    ret.add( (String[]) values.toArray(new String[0]) );

    return ret;
  }

  protected static void buildSerialized( NestedMap nestedMap, String mapId, List mapIds, List keys, List values )
  {
    if( nestedMap == null )
      return;

    Map.Entry a = null;
    String thisKey = null;
    for( Iterator i = nestedMap.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      thisKey = a.getKey().toString();

      mapIds.add( mapId );
      keys.add( thisKey );
      values.add( a.getValue().toString() );

      NestedMap childMap = nestedMap.getChildMap( thisKey );
      buildSerialized( childMap, thisKey, mapIds, keys, values );
    }
  }


  public Object remove( Object key )
  {
    synchronized( _keys2ChildMaps )
    {
      _keys2ChildMaps.remove( key );
    }

    return super.remove( key );
  }

  public void print( int indent )
  {
    System.out.println( toString(indent) );
  }

  public String toString()
  {
    return toString( 0 );
  }

  private String toString( int indent )
  {
    StringBuffer printBuf = new StringBuffer();

    int thisIndent = indent+2;
    StringBuffer indentBuf = new StringBuffer();
    for( int i=0; i < indent; i++ )
    {
      indentBuf.append( " " );
    }
    String indentStr = indentBuf.toString();

    StringBuffer buf = new StringBuffer();
    Map.Entry a = null;
    for( Iterator i = this.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      Object key = a.getKey();

      buf.append( indentStr + "key="+ key +"\n" );
      buf.append( indentStr + "val="+ a.getValue() +"\n" );

      printBuf.append( buf );

      buf = new StringBuffer();
      NestedMap childMap = this.getChildMap( key );
      if( childMap != null )
        printBuf.append( childMap.toString(thisIndent) );
    }

    return printBuf.toString();
  }
}
