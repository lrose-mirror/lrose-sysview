// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Canvas;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.Panel;
import java.awt.TextField;

import edu.ucar.rap.graphics.DisplayMsgDialog;


/********************************************************************
 * Popup window for adding a new process to the Procview diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.AddObjectPopup
 */

class AddProcessPopup extends AddObjectPopup
{
  //////////////////////////////////
  // Process specific text fields //
  //////////////////////////////////

  /**
   * Text field for entering the process name.
   */

  private TextField _processNameField;

  /**
   * Text field for entering the process instance.
   */

  private TextField _processInstanceField;

  /**
   * Text field for entering the process host name.
   */

  private TextField _processHostField;

  /**
   * Text field for entering the process priority.
   */

  private TextField _priorityField;


  /*****************************
   * Creates the AddProcessPopup object.
   *
   * @param parent     the parent composite object for this process object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AddProcessPopup(ProcviewObject parent,
                         Frame base_frame, String title,
			 Canvas canvas, Graphics graphics, 
                         boolean modal)
  {
    super(parent, base_frame, title, canvas, graphics, modal);
  }


  /***************************
   * Adds the text fields that are specific to process objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(Panel panel, GridBagLayout layout)
  {
    // Add the process name field

    _processNameField = addField(panel, layout, 40,
                                 "Process name: ", null);

    // Add the process instance field

    _processInstanceField = addField(panel, layout, 40,
                                     "Process instance: ", null);

    // Add the process host field

    _processHostField = addField(panel, layout, 40,
                                 "Process host: ", "localhost");

    // Add the process priority field

    _priorityField = addField(panel, layout, 40,
			      "Priority: ",
			      ProcviewObject.PRIORITY_HIGH_STRING);

  }  // end of addTypeSpecificFields()


  /*****************************
   * Creates a new process object based on the user's input into
   * a process object window.
   *
   * @return       the new process object.
   */

  public ProcviewObject createObject()
  {
    ProcessObject process = new ProcessObject(_parent);

    super.updateFields(process);

    // Update the process name

    process.setProcessName(_processNameField.getText());

    // Update the process instance

    process.setProcessInstance(_processInstanceField.getText());

    // Update the process host

    process.setProcessHost(_processHostField.getText());

    // Update the process priority

    try
    {
      process.setPriority(_priorityField.getText());
    }
    catch (InvalidPriorityException e)
    {
      DisplayMsgDialog dialog =
	new DisplayMsgDialog(_frame,
			     "Invalid priority value entered -- Try again");
      
      return (ProcessObject)null;
    }
    
    return(process);

  } // end of createObject()

}  // end of class AddProcessPopup
