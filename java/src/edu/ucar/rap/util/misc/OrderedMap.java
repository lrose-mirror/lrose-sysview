// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * An implementation of the java.util.Map interface which maintains the mappings in their
 * original entry order.  This implementation uses two LinkedLists - one for Map keys, one
 * for Map values - to maintain order.
 * NOTE: The keySet() and values() methods in this implementation return Collections which
 * are _NOT_ backed by the underlying OrderedMap!
 *
 * @author      Tom Margolis
 * @version     %I%, %G%
 * @since       1.0
 */
public class OrderedMap implements Map, java.io.Serializable
{
  private List _orderedKeys = new ArrayList();
  private List _orderedValues = new ArrayList();

  public void clear()
  {
    _orderedKeys.clear();
    _orderedValues.clear();
  }

  public boolean containsKey( Object key )
  {
    return _orderedKeys.contains(key);
  }

  public boolean containsValue( Object value )
  {
    return _orderedValues.contains(value);
  }

  public Set entrySet()
  {
    return new OrderedMapEntrySet();
  }

  /**
   * Get the KEY-VALUE pair at the submitted index in this OrderedMap
   * Returned array will contain two null values if this Map is empty.
   * Throws IndexOutOfBoundsException if the submitted index is too large.
   */
  public Object[] getEntryAt( int i )
  {
    if( _orderedKeys.isEmpty() )
      return new Object[]{ null, null };

    return new Object[] { _orderedKeys.get(i), _orderedValues.get(i) };
  }

  public Object get( Object key )
  {
    Object ret = null;

    synchronized( _orderedKeys )
    {
      synchronized( _orderedValues )
      {
        /*** Key already exists in Map ***/
        if( _orderedKeys.contains(key) )
        {
          int index = _orderedKeys.indexOf( key );
          ret = _orderedValues.get( index );
        }
      }
    }

    return ret;
  }

  public int hashCode()
  {
    return _orderedKeys.hashCode() + _orderedValues.hashCode();
  }

  public int indexOf( Object key )
  {
    return _orderedKeys.indexOf( key );
  }

  public boolean isEmpty()
  {
    return _orderedKeys.isEmpty();
  }

  /**
   * NOTE: The keySet returned by this method is NOT backed by this OrderedMap!
   * @return keySet : NOT backed by this OrderedMap!
   */
  public Set keySet()
  {
    return new LinkedHashSet( _orderedKeys );
  }

  public Object put( Object key, Object value )
  {
    Object ret = null;
    int index = size();

    synchronized( _orderedKeys )
    {
      synchronized( _orderedValues )
      {
        /*** Key already exists in Map ***/
        if( _orderedKeys.contains(key) )
        {
          index = _orderedKeys.indexOf( key );

          // Remove pre-existing entry
          _orderedKeys.remove( index );
          ret = _orderedValues.remove( index );
        }

        _orderedKeys.add( index, key );
        _orderedValues.add( index, value );
      }
    }

    return ret;
  }

  /**
   * Entries in the submitted map which exist in this map are replaced within this map in their original index position.
   * Entries in the submitted map which do not exist in this map are added to the end of this map.  If the submitted map
   * is also an OrderedMap, the entries added to the end will maintain their order as specified in the submitted OrderedMap.
   */
  public void putAll( Map map )
  {
    synchronized( _orderedKeys )
    {
      synchronized( _orderedValues )
      {
        Map.Entry a = null;
        for( Iterator i = map.entrySet().iterator(); i.hasNext(); )
        {
          a = (Map.Entry) i.next();
          put( a.getKey(), a.getValue() );
        }
      }
    }
  }

  public Object remove( Object key )
  {
    Object ret = null;

    synchronized( _orderedKeys )
    {
      synchronized( _orderedValues )
      {
        if( _orderedKeys.contains(key) )
        {
          int index = _orderedKeys.indexOf( key );

          _orderedKeys.remove( index );
          ret = _orderedValues.remove( index );
        }
      }
    }

    return ret;
  }

  public int size()
  {
    return _orderedKeys.size();
  }

  /**
   * NOTE: The values Collection returned by this method is NOT backed by this OrderedMap!
   * @return values : NOT backed by this OrderedMap!
   */
  public Collection values()
  {
    return new LinkedHashSet( _orderedValues );
  }

  /**************************** INNER CLASSES ****************************/
  private class OrderedMapEntrySet implements Set
  {
    public Iterator iterator()
    {
      return new OrderedMapIterator();
    }

    public int size()
    {
      return OrderedMap.this.size();
    }

    public boolean isEmpty()
    {
      return OrderedMap.this.isEmpty();
    }

    public boolean contains( Object obj )
    {
      return OrderedMap.this.containsKey( obj );
    }

    public boolean equals(Object o)
    {
      return ( o instanceof OrderedMapEntrySet );
    }

    public int hashCode()
    {
      return OrderedMap.this.hashCode();
    }

    public Object[] toArray()
    {
      throw new UnsupportedOperationException();
    }
    public Object[] toArray( Object[] a )
    {
      throw new UnsupportedOperationException();
    }
    public boolean add( Object obj )
    {
      throw new UnsupportedOperationException();
    }
    public boolean remove(Object o)
    {
      throw new UnsupportedOperationException();
    }
    public boolean containsAll(Collection c)
    {
      throw new UnsupportedOperationException();
    }
    public boolean addAll(Collection c)
    {
      throw new UnsupportedOperationException();
    }
    public boolean retainAll(Collection c)
    {
      throw new UnsupportedOperationException();
    }
    public boolean removeAll(Collection c)
    {
      throw new UnsupportedOperationException();
    }
    public void clear()
    {
      throw new UnsupportedOperationException();
    }
  }

  private class OrderedMapEntry implements Map.Entry
  {
    private int _entryIndex = 0;

    protected OrderedMapEntry( int entryIndex )
    {
      _entryIndex = entryIndex;
    }

    public Object getKey()
    {
      Object ret = null;

      try
      {
        ret = _orderedKeys.get( _entryIndex );
      }
      catch( IndexOutOfBoundsException ex ) {}

      return ret;
    }

    public Object getValue()
    {
      Object ret = null;

      try
      {
        ret = _orderedValues.get( _entryIndex );
      }
      catch( IndexOutOfBoundsException ex ) {}

      return ret;
    }

    public int hashCode()
    {
      return getKey().hashCode() + getValue().hashCode();
    }

    public Object setValue( Object value )
    {
      Object oldValue = getValue();

      OrderedMap.this.put( getKey(), value );

      return oldValue;
    }
  }

  private class OrderedMapIterator implements Iterator
  {
    private int _index = 0;
    private int _lastRemovalIndex = -1;

    /**
     * Returns <tt>true</tt> if the iteration has more elements. (In other
     * words, returns <tt>true</tt> if <tt>next</tt> would return an element
     * rather than throwing an exception.)
     *
     * @return <tt>true</tt> if the iterator has more elements.
     */
    public boolean hasNext()
    {
      return( _index < size() );
    }

    /**
     * Returns the next element in the iteration.  Calling this method
     * repeatedly until the {@link #hasNext()} method returns false will
     * return each element in the underlying collection exactly once.
     *
     * @return the next element in the iteration.
     * @exception NoSuchElementException iteration has no more elements.
     */
    public Object next()
    {
      OrderedMapEntry entry = new OrderedMapEntry( _index );
      _index++;

      return entry;
    }

    /**
     *
     * Removes from the underlying collection the last element returned by the
     * iterator (optional operation).  This method can be called only once per
     * call to <tt>next</tt>.  The behavior of an iterator is unspecified if
     * the underlying collection is modified while the iteration is in
     * progress in any way other than by calling this method.
     *
     * @exception UnsupportedOperationException if the <tt>remove</tt>
     *		  operation is not supported by this Iterator.

     * @exception IllegalStateException if the <tt>next</tt> method has not
     *		  yet been called, or the <tt>remove</tt> method has already
     *		  been called after the last call to the <tt>next</tt>
     *		  method.
     */
    public void remove()
    {
      if( _index < 1 )
      {
        throw new IllegalStateException("Cannot remove element before calling iterator.next()");
      }

      if( _lastRemovalIndex == _index-1 )
      {
        throw new IllegalStateException("Cannot remove element if remove() has already been "+
                                        "called after the last call to the next() method" );
      }

      _lastRemovalIndex = _index-1;
      OrderedMapEntry prevEntry = new OrderedMapEntry( _lastRemovalIndex );

      Object removalKey = prevEntry.getKey();
      if( removalKey == null )
        return;

      OrderedMap.this.remove( removalKey );
    }
  }
}


