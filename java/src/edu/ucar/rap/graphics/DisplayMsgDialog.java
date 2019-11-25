// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:47 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Panel;

import java.awt.TextField;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;


/*****************************************************************
 * Creates a modal dialog box which displays a message to the user
 * until the user clicks the Okay button.
 *
 * @author Nancy Rehak
 */

public class DisplayMsgDialog extends Dialog
  implements ActionListener, WindowListener
{
  /**
   * Text field for retrieving string from user.
   */

  TextField _text;

  /**
   * String entered by the user.
   */

  String _response;


  /**************************
   * Constructor.
   *
   * @param parent       parent frame for creating dialog.
   * @param msg          message to be displayed for the user.
   */

  public DisplayMsgDialog(Frame parent, String msg)
  {
    super(parent, "Message", true);

    // Create the dialog box

    _text = new TextField(msg, msg.length());
    add(_text, BorderLayout.CENTER);

    Panel panel = new Panel(new FlowLayout(FlowLayout.CENTER));

    Button okay = new Button("Okay");
    okay.addActionListener(this);
    panel.add(okay);

    add(panel, BorderLayout.SOUTH);

    pack();
    show();
  }


  ///////////////////////////////////
  // ActionListener implementation //
  ///////////////////////////////////

  /***********************
   * Handle action events.
   *
   * @param e         the action event that occurred.
   */

  public void actionPerformed(ActionEvent e)
  {
    dispose();
  }


  ///////////////////////////////////
  // WindowListener Implementation //
  ///////////////////////////////////

  /**********************************
   * Handle the window closing event.
   *
   * @param e         the window closing event.
   */

  public void windowClosing(WindowEvent e)
  {
    // Interpret a window closing event as a "Okay" choice.

    dispose();
  }


  public void windowActivated(WindowEvent e) {}
  public void windowClosed(WindowEvent e) {}
  public void windowDeactivated(WindowEvent e) {}
  public void windowDeiconified(WindowEvent e) {}
  public void windowIconified(WindowEvent e) {}
  public void windowOpened(WindowEvent e) {}

}
