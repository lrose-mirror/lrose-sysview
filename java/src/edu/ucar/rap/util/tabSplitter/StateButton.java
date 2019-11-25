// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:18 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//package edu.ucar.rap.grmm5.client;
package edu.ucar.rap.util.tabSplitter;

//package edu.ucar.rap.datacanvas;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.applet.Applet;

public class StateButton extends Canvas {
    Component _parent;
    String _title;
    Font f;
    FontMetrics fm;
    int height;
    int width;
    int x_text,y_text;
    boolean _pressing,_pressed;
    boolean _toggle;
    boolean _enabled;
    Color top_color,bottom_color,text_color,background_color;

    Vector _actionListeners = null;

    public StateButton(Component parent, String title, boolean toggle) {
        _actionListeners = new Vector();
        _parent = parent;
        _title=title;
        //Debug.println("parent is "+_parent);
        f= _parent.getFont();
        //Debug.println("font is "+f);
        fm = getFontMetrics(f);
        height = (int)(1.5*fm.getHeight());
        width = (int)(1.3*fm.stringWidth(_title));
        //Debug.println("button size is "+width+", "+height);
        y_text = height/2 + fm.getHeight()/3;
        //Debug.println("prefered size is "+getPreferredSize());
        //Debug.println("title defines size as "+width+" "+height);
        resize(width,height);
        _enabled=true;
        _pressed=false;
        _pressing=false;
        _toggle=toggle;
        background_color = Color.lightGray;
    }

     public StateButton(Component parent, String title, boolean toggle, int width) {
        this(parent, title, toggle);
        this.width = width;
        resize(width, height);
     }

     public void setBackground(Color c) {
        background_color = c;
     }

    public void setLabel(String title) {
        _title=title;
        repaint();
    }

    public String getLabel() {
        return _title;
    }

    public boolean isPressed() {
      return _pressed;
    }

    public void reset() {
        _pressed=false;
        _pressing=false;
        repaint();
    }

    public void enable() {
        _enabled=true;
        repaint();
    }

    public void disable() {
        _enabled=false;
        repaint();
    }

    public void indent() {
        //forces indentation of the button (no other actions)
        _pressed=true;
        repaint();
    }

    public void unIndent() {
        //forces the button to pop out (no other actions)
        _pressed = false;
        repaint();
    }

    public void paint(Graphics g) {
        g.setColor(background_color);
        g.fillRect(0,0,width,height);
        g.setColor(Color.black);
        //draw shadows
        if(_pressing || _pressed) {
            top_color = Color.black;
            bottom_color = Color.white;
         } else {
            top_color = Color.white;
            bottom_color = Color.black;
         }
         g.setColor(top_color);
         g.drawLine(2,1,width-2,1);  //top
         //g.drawLine(2,2,width-2,2);  //top
         g.drawLine(1,height-2,1,1);   //left side
         g.setColor(bottom_color);
         //g.drawLine(2,height-1,width-2,height-1);  //bottom
         g.drawLine(2,height-2,width-2,height-2);  //bottom
         g.drawLine(width-2,height-2,width-2,2); //right side
        x_text = width/2 - fm.stringWidth(_title)/2;
        if(_enabled) {
            text_color = Color.black;
        } else {
            text_color = Color.gray;
        }
        g.setColor(text_color);
        g.drawString(_title,x_text,y_text);
    }

    public boolean mouseUp(Event e,int x, int y) {
        if(_enabled) {
          if(_toggle) {
            _pressed = ! _pressed;
          }

          _pressing = false;
          handleAction(e);
          repaint();
          return true;
        }
        else {
            return false;
        }
    }

    public boolean mouseDown(Event e,int x, int y) {
        if(_enabled) {
        _pressing=true;
        repaint();
        return true;
        } else {
            return false;
        }
    }

    public void handleAction(Event e) {
      _parent.action(e, this);

      ActionEvent actionEvent = new ActionEvent(this,
                                                ActionEvent.ACTION_PERFORMED,
                                                "ButtonPressed");
      for (int i = 0; i < _actionListeners.size(); i++) {
        ActionListener listener;
        listener = (ActionListener) _actionListeners.elementAt(i);
        listener.actionPerformed(actionEvent);
      }
    }

  public void addActionListener(ActionListener l) {
    if (_actionListeners.contains(l)) {
      System.out.println("Error: Trying to add ActionListener to StateButton more than once!");
    }
    else {
      _actionListeners.addElement(l);
    }
  }

  public void removeActionListener(ActionListener l) {
    if (_actionListeners.contains(l)) {
      _actionListeners.removeElement(l);
    }
    else {
      System.out.println("Error: Trying to remove ActionListener from StateButton when it is not a registered listener!");
    }
  }
}


