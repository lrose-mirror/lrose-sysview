// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:9 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//package edu.ucar.rap.grmm5.client;
package edu.ucar.rap.util.tabSplitter;

//package edu.ucar.rap.datacanvas;


import java.awt.*;
import java.applet.Applet;                                        
import java.util.*;                               
import java.io.*; 
import java.lang.System;

/**                                 
 * Provides a Frame which can add listeners for WindowStateEvents.
 *  Note: At first look it appears that the functionality of this
 *         class is provided in the WindowEvent class. But in reality 
 *         the WindowEvent does not get issued when a Window is closed
 *         programatically, which is what this class handles.
 */  

public abstract class StateFrame extends Frame {              
  private Vector _windowStateListeners;

  public StateFrame() {
    _windowStateListeners = new Vector();
  }

  public StateFrame(String title) {
    super(title);
    _windowStateListeners = new Vector();
  }

  // WindowStateListener
  public void addWindowStateListener(WindowStateListener l) {
    if (_windowStateListeners.contains(l)) {
      System.out.println("Error: Trying to add WindowStateListener to StateFrame more than once!");                    
    }
    else {                                     
      _windowStateListeners.addElement(l);
    }
  }

  public void removeWindowStateListener(WindowStateListener l) {
    if (_windowStateListeners.contains(l)) {
      _windowStateListeners.removeElement(l);
    }
    else {
      System.out.println("Error: Trying to remove WindowStateListener from StateFrame when it is not a registered listener!");
    }
  }

  public void closeFrame() {
    for (int i = 0; i < _windowStateListeners.size(); i++) {
      WindowStateEvent windowEvent = new WindowStateEvent(this);
      windowEvent.setType(WindowStateEvent.CLOSE);

      WindowStateListener listener;
      listener = (WindowStateListener) _windowStateListeners.elementAt(i);
      // System.out.println("Notifying window state listener.");
      listener.windowStateChanged(windowEvent);
    }

    setVisible(false);
  }

  public boolean handleEvent(Event e) {
    if (e.id == Event.WINDOW_DESTROY) {
      closeFrame();
      return true;
    }

    return super.handleEvent(e);
  }
}


