// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:46:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//package edu.ucar.rap.grmm5.client;
package edu.ucar.rap.util.tabSplitter;

//package edu.ucar.rap.datacanvas;


import java.awt.*;
import java.applet.Applet;

/**
 * A class for toggling the open state of a window.
 */
public class WindowStateButton extends StateButton implements WindowStateListener {
    private StateFrame _window = null;

    public WindowStateButton(Component parent, String title, boolean toggle) {
      
      super(parent, title, toggle);

      if (!toggle) {
        System.err.println("Error: WindowStateButton MUST be able to toggle.");
      }
    }

    public WindowStateButton(Component parent, String title,
                             boolean toggle, int width) {

      super(parent, title, toggle, width);

      if (!toggle) {
        System.err.println("Error: WindowStateButton MUST be able to toggle.");
      }
    }

    public void handleAction(Event e) {
      super.handleAction(e);

      if (_window == null) {
        System.err.println("Error: WindowStateButton toggled with no window.");
        return;
      }

      _window.setVisible(_pressed);
    }

    public void setWindow(StateFrame window) {
      if (_window != null) {
        _window.removeWindowStateListener((WindowStateListener) this);
      }

      _window = window;
      _window.addWindowStateListener((WindowStateListener) this);
      _window.setVisible(_pressed);
    }

    public Window getWindow() {
      return _window;
    }

    public void clearWindow() {
      if (_window != null) {
        _window.dispose();
        _window = null;
        reset();
      }
    }

    public void closeWindow() {
      if (_window != null) {
        _window.setVisible(false);
        reset();
      }
    }

    public void windowStateChanged(WindowStateEvent e) {
      if (e.getType() == WindowStateEvent.CLOSE) {
        unIndent();
      }
    }
}


