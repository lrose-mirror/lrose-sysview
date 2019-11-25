// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:55:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.widget;

/**
 * History implementation using two Stacks of HyperlinkEvents, one for back and
 * one for forward.
 * @author Aaron Braeckel
 *
 */

import java.util.Stack;
import javax.swing.event.HyperlinkEvent;

/**
 * History implementation (using two Stacks) for the WebBrowser. The History
 * class remembers two stacks of recently visited pages (forward and backward
 * direction) in addition to the currently displayed page.
 */
public class WebBrowserHistory
{
  /**
   * Stack of visited pages in backward direction
   */
  protected Stack _history = new Stack();

  /**
   * Stack of visited pages in forward direction
   */
  protected Stack _future = new Stack();

  /**
   * URL of currently displayed page (<tt>null</tt> if none)
   */
  protected HyperlinkEvent _current;

  /**
   * Add a page to this history object. The new page will become the
   * current page (but successive duplicate entries are ignored).
   */
  public void add (HyperlinkEvent url)
  {
    if (_current != null && !_current.equals(url))
      _history.push(_current);

    _future.removeAllElements();		// drop forward stack
    _current = url;
  }

  /**
   * Return the _current page in the _history (or <tt>null</tt> if there
   * is not yet a _current page).
   */
  public HyperlinkEvent getCurrent ()
  {
    return _current;
  }

  /**
   * Return whether the backward history is non-empty.
   */
  public boolean canBack ()
  {
    return !_history.empty();
  }

  /**
   * Move one step back in the history and return the corresponding page
   * (which will become the new current page).
   * @throws EmptyStackException if the backward history stack is empty
   */
  public HyperlinkEvent back ()
  {
    HyperlinkEvent result = (HyperlinkEvent) _history.pop();

    _future.push(_current);
    return _current = result;
  }

  /**
   * Return whether the forward history is non-empty.
   */
  public boolean canForward ()
  {
    return !_future.empty();
  }

  /**
   * Move one step forward in the history and return the corresponding
   * page (which will become the new current page).
   * @throws EmptyStackException if the forward history stack is empty
   */
  public HyperlinkEvent forward ()
  {
    HyperlinkEvent result = (HyperlinkEvent) _future.pop();

    _history.push(_current);
    return _current = result;
  }
}
