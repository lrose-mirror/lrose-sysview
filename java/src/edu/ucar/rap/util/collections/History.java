// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:44:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.collections;

import java.util.ArrayList;
import java.util.List;

/**
 * An object that maintains a forward and backward history of objects.  Forward, back, and similar
 * options may be performed.  All history items after the current item are lost when a new item is
 * added (i.e. when a user of a browser goes to a couple pages, clicks back then browses to a new
 * page some of the forward history is lost)
 *
 * @author braeckel
 *         Date Jan 23, 2007
 */
public class History<E>
{
  private List<E> _history = new ArrayList<E>();
  private int _currentIndex = -1;
  private List<HistoryListener> _listeners = new ArrayList<HistoryListener>();

  /**
   * Move forward in the history
   * @return true if the current index was changed, false otherwise
   */
  public boolean forward()
  {
    //if we're already on the last item, don't do anything
    if( currentItemIsLast() )
    {
      return false;
    }

    setCurrentIndex( _currentIndex + 1 );
    return true;
  }

  /**
   * Move back in the history
   * @return true if the current index was changed, false otherwise
   */
  public boolean back()
  {
    //if we're at the beginning of our history, don't do anything
    if( currentItemIsFirst() )
    {
      return false;
    }

    setCurrentIndex( _currentIndex - 1 );
    return true;
  }

  public void add( E o )
  {
    //concatenate: throw away any future history that is being replaced
    //if the current item is the last item this won't do anything
    if( _history.size() > 0 )
    {
      //have to add 1 to the end because it is an exclusive index
      _history = _history.subList( 0, _currentIndex + 1 );
    }
    _history.add( o );
    setCurrentIndex( _currentIndex + 1 );
  }

  public E getCurrentItem()
  {
    if( _history.size() < 1 )
    {
      return null;
    }
    return _history.get( _currentIndex );
  }

  public void setCurrentItem( E o )
  {
    for( int i = 0; i < _history.size(); i++ )
    {
      E historyObj = _history.get( i );
      if( historyObj == o )
      {
        setCurrentIndex( i );
        break;
      }
    }
  }

  public void replaceItem( int index, E o )
  {
    _history.set( index, o );
  }

  public List<E> getItems()
  {
    //defensive copy
    return new ArrayList<E>( _history );
  }

  public void clear()
  {
    _history.clear();
    setCurrentIndex( -1 );
  }

  public void addHistoryListener( HistoryListener l )
  {
    _listeners.add( l );
  }

  /**
   * Return true if the current history index is the last item in the history
   * @return
   */
  public boolean currentItemIsLast()
  {
    return _history.size() == 0 || _currentIndex == _history.size()-1;
  }

  /**
   * Return true if the current history index is the first item in the history
   * @return
   */
  public boolean currentItemIsFirst()
  {
    return _history.size() == 0 || _currentIndex == 0;
  }

  /**
   * An internal method to update the current item index.  Fires a notification to listeners
   * @param index
   */
  protected void setCurrentIndex( int index )
  {
    _currentIndex = index;
    fireHistoryChanged();
  }

  protected void fireHistoryChanged()
  {
    for( HistoryListener l : _listeners)
    {
      l.historyChanged();
    }
  }
}
