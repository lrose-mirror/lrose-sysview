// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 20:1:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.graphics;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.Label;
import java.awt.Panel;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;


/*************************************************************
 * Creates a modal dialog box which presents a question to the user
 * and waits for the user to respond "yes" or "no".
 *
 * @author Nancy Rehak (taken from class notes)
 */

public class AskDialog extends Dialog
  implements ActionListener, WindowListener
{
  /**
   * User's response.
   */

  boolean _response;       // false


  /*********************
   * Constructor.
   *
   * @param frame          parent frame for dialog box.
   * @param question       question to present to the user.
   */

  public AskDialog(Frame frame, String question)
  {
    super(frame, true);    // modal dialog with no title
    setResizable(false);
    addWindowListener(this);

    add(new Label(question), BorderLayout.CENTER);

    Panel p = new Panel();
    p.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
    Button yes = new Button("Yes");
    Button no = new Button("No");
    yes.addActionListener(this);
    no.addActionListener(this);
    p.add(yes);
    p.add(no);
    add(p, BorderLayout.SOUTH);

    pack();
    setSize(300, 200);    // Needed to fix bug on Motif
    setLocation(250, 150);
  }


  /*******************************
   * Returns the user's response.
   *
   * @return       the user's response.
   */

  public boolean getResponse()
  {
    return(_response);
  }


  /********************************
   * Returns the window insets.  This is called by the java virtual
   * machine when rendering the window.
   *
   * return       the window insets.
   */

  public Insets getInsets()
  {
    // set a nice inner margin
    Insets i = super.getInsets();

    return(new Insets(i.top + 24, i.left + 24,
                      i.bottom + 24, i.right + 24));
  }


  ///////////////////////////////////
  // ActionListener Implementation //
  ///////////////////////////////////

  /********************************
   * Handles action events.
   *
   * @param e       the action event that occurred.
   */

  public void actionPerformed(ActionEvent e)
  {
    if (e.getActionCommand().equals("Yes"))
      _response = true;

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
    dispose();     // _response remains false
  }


  public void windowActivated(WindowEvent e) {}
  public void windowClosed(WindowEvent e) {}
  public void windowDeactivated(WindowEvent e) {}
  public void windowDeiconified(WindowEvent e) {}
  public void windowIconified(WindowEvent e) {}
  public void windowOpened(WindowEvent e) {}

}
