// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcessPopup
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;

/**
 * Popup window for adding a new process to the SysView diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */
class ProcessPopup extends SysViewObjPopup
{
  //////////////////////////////////
  // Process specific text fields //
  //////////////////////////////////

  /**
   * Text field for entering the process name.
   */
  private JTextField _processNameField;

  /**
   * Text field for entering the process instance.
   */
  private JTextField _processInstanceField;

  /**
   * Text field for entering the process host name.
   */
  private JTextField _processHostField;

  /**
   * Text field for entering the process priority.
   */
  private JTextField _priorityField;

  /**
   * Text field for entering an infoLink
   */
  private JTextField _infoLinkField;

  /**
   * Creates the ProcessPopup object.
   *
   * @param parent     the parent composite object for this process object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */
  public ProcessPopup(SysViewObject parent,
                      JFrame base_frame, String title,
                      JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }
  

  /**
   * Adds the text fields that are specific to process objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */
  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the process name field

    _processNameField = addField(panel, layout, 40,
                                 "Process Name: ", null);
    
    // Add the process instance field

    _processInstanceField = addField(panel, layout, 40,
                                     "Process Instance: ", null);

    // Add the process host field

    _processHostField = addField(panel, layout, 40,
                                 "Process Host: ", "localhost");

    // Add the process priority field

    _priorityField = addField(panel, layout, 40,
			      "Priority: ",
			      SysViewStatus.PRIORITY_HIGH_STRING);

    // Add the infoLink field
    
    _infoLinkField = addField(panel, layout, 40,
                              "Info link for web output: ", "");

  }  // end of addTypeSpecificFields()


  /**
   * Initialize the data fields with 
   * current data member values
   */
  protected void setDataFields()
  {
    if (!(_parent instanceof ProcessObject)) {
      return;
    }
    ProcessObject process = (ProcessObject)_parent;
    
    // Set the field values to the current object info

    super.setDataFields();
    
    _processNameField.setText(process.getProcessName());
    _processInstanceField.setText(process.getProcessInstance());
    _processHostField.setText(process.getHost());
    _priorityField.setText(process.getPriorityString());
    _infoLinkField.setText(process.getInfoLink());
  }

  /**
   * Update the parent dataset object based on the user's input into
   * a dataset object window.
   * Note the object could be "new" or "old" (create/edit).
   *
   * @return       the new dataset object.
   */
  protected SysViewObject updateObject()
  {
    ProcessObject process;

    if ( (_parent == null) || !(_parent instanceof ProcessObject) ) {
      process = new ProcessObject((DiagramObject)_parent);
    } else {
      process = (ProcessObject)_parent;
    }

    updateFields(process);

    // Update the process name

    String user_entry = _processNameField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    process.setProcessName(user_entry);

    // Update the process instance

    user_entry = _processInstanceField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    process.setProcessInstance(user_entry);

    // Update the process host

    user_entry = _processHostField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    process.setHost(user_entry);

    // Update the process priority

    try
    {
      process.setPriority(
              SysViewStatus.stringToPriority(_priorityField.getText()));
    }
    catch (InvalidPriorityException e)
    {
      JOptionPane.showMessageDialog
        (_frame,
         "Invalid priority value entered -- Try again",
         "Input error",
         JOptionPane.ERROR_MESSAGE);
      return (ProcessObject)null;
    }
    
    // Update the info link
    process.setInfoLink(_infoLinkField.getText());
   
    // Update the on top-ness 
    updateOnTop(process);

    return(process);
  }

}  // end of class ProcessPopup


