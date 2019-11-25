// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:0:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Panel;
import java.awt.TextField;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;


/*****************************************************************
 * Creates a modal dialog box which allows the user to enter a string.
 *
 * @author Nancy Rehak
 */

public class GetStringDialog extends Dialog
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
   * @param title        title for window (describes type of string to
   *                       be entered by the user).
   */

  public GetStringDialog(Frame parent, String title)
  {
    super(parent, title, true);

    // Initialize the response

    _response = "";

    // Create the dialog box

    _text = new TextField(_response, 50);
    add(_text, BorderLayout.CENTER);

    Panel panel = new Panel(new FlowLayout(FlowLayout.CENTER));

    Button apply = new Button("Apply");
    apply.addActionListener(this);
    panel.add(apply);

    Button cancel = new Button("Cancel");
    cancel.addActionListener(this);
    panel.add(cancel);

    add(panel, BorderLayout.SOUTH);

    pack();
    show();
  }


  /********************************
   * Returns the user's response.
   *
   * @return      the user's response (null if the user clicked the
   *                Cancel button or closed the window).
   */

  public String getResponse()
  {
    return(_response);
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
    if (e.getActionCommand().equals("Apply"))
    {
      _response = _text.getText();
    }
    else if (e.getActionCommand().equals("Cancel"))
    {
      _response = null;
    }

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
    // Interpret a window closing event as a "Cancel" choice.

    _response = null;

    dispose();
  }


  public void windowActivated(WindowEvent e) {}
  public void windowClosed(WindowEvent e) {}
  public void windowDeactivated(WindowEvent e) {}
  public void windowDeiconified(WindowEvent e) {}
  public void windowIconified(WindowEvent e) {}
  public void windowOpened(WindowEvent e) {}

}
