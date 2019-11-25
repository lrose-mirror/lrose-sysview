// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DiagramPopup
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
 * Popup window for adding a new diagram to the SysView diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */

class DiagramPopup extends SysViewObjPopup
{
  //////////////////////////////////
  // Process specific text fields //
  //////////////////////////////////

  /**
   * Text field for entering the window width.
   */
  private JTextField _windowWidthField;

  /**
   * Text field for entering the window height.
   */
  private JTextField _windowHeightField;

  /**
   * Text field for entering the diagram priority.
   */
  private JTextField _priorityField;

  /**
   * Text field for entering the diagram label.
   */
  private JTextField _labelField;

  /**
   * Text field for entering an infoLink
   */
  private JTextField _infoLinkField;

  /**
   * The diagram object associated with this popup
   * (not the parent diagram, the parent's child)
   */
  private DiagramObject _associatedDiagram = null;

  /**
   * Creates the DiagramPopup object.
   *
   * @param parent     the parent composite object for this process object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */
  public DiagramPopup(SysViewObject parent,
                      JFrame base_frame, String title,
                      JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }


  /**
   * Adds the text fields that are specific to diagram objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */
  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the window size fields

    _windowWidthField = addField(panel, layout, 40,
                                 "Window Width: ", "300");
    _windowHeightField = addField(panel, layout, 40,
				  "Window Height: ", "300");

    // Add the diagram priority field
    
    _priorityField = addField(panel, layout, 40,
			      "Diagram priority: ",
			      SysViewStatus.PRIORITY_HIGH_STRING);

    // Add the label field

    _labelField = addField(panel, layout, 40,
			   "Label: ", "");
    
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
    if (!(_parent instanceof DiagramObject)) {
      return;
    }
    DiagramObject diagram = (DiagramObject)_parent;

    super.setDataFields();

    _windowWidthField.setText(Integer.toString(diagram.getWindowWidth()));
    _windowHeightField.setText(Integer.toString(diagram.getWindowHeight()));
    _labelField.setText(diagram.getLabel());
    _infoLinkField.setText(diagram.getInfoLink());
    _priorityField.setText(diagram.getPriorityString());
  }    

  /**
   * Creates a new SysView object based on the user's input into
   * a SysView object window.
   *
   * @return       the new SysView object.
   */
  protected SysViewObject createObject() {

    int windowWidth, windowHeight;
    int priority;
    String label, infoLink, description;

    // get the window size
    String user_entry = _windowWidthField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    windowWidth = Integer.parseInt(user_entry);

    user_entry = _windowHeightField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    windowHeight = Integer.parseInt(user_entry);

    // get the priority
    try {
      priority = SysViewStatus.stringToPriority(_priorityField.getText());
    } catch (InvalidPriorityException e) {
      JOptionPane.showMessageDialog
        (_frame,
         "Invalid priority value entered -- Try again",
         "Input error",
         JOptionPane.ERROR_MESSAGE);
      return (DiagramObject)null;
    }
    
    // get the label
    user_entry = _labelField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    label = user_entry.replace('"','\'');
    
    // get the info link
    user_entry = _infoLinkField.getText();
    if (user_entry != null && user_entry.length() > 0) {
      infoLink = user_entry;
    } else {
      infoLink = new String("");
    }

    // get the description
    description = _descriptionField.getText().replace('"','\'');

    // Create the diagram object
    DiagramObject diag = new 
      DiagramObject((DiagramObject)_parent, 
                    100, 100, 0, 0, windowWidth, windowHeight,
                    priority, SysViewStatus.STATUS_DOWN,
                    label, infoLink, description);
    
    return diag;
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
    DiagramObject diagram;

    if (_associatedDiagram == null) {
      if ((_parent == null) || !(_parent instanceof DiagramObject)) {
         _associatedDiagram = new DiagramObject((DiagramObject)_parent);
      } else {
         _associatedDiagram = (DiagramObject)_parent;
      }
    } 

    diagram = _associatedDiagram;
    updateFields(diagram);

    // Update the window size

    String user_entry = _windowWidthField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    diagram.setWindowWidth(Integer.parseInt(user_entry));
    user_entry = _windowHeightField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    diagram.setWindowHeight(Integer.parseInt(user_entry));

    // Update the priority

    try
    {
      diagram.setPriority
        (SysViewStatus.stringToPriority(_priorityField.getText()));
    }
    catch (InvalidPriorityException e)
    {
      diagram.dispose();
      JOptionPane.showMessageDialog
        (_frame,
         "Invalid priority value entered -- Try again",
         "Input error",
         JOptionPane.ERROR_MESSAGE);
      return (DiagramObject)null;
    }
    
    // Update the label
    user_entry = _labelField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    if (user_entry != diagram.getLabel()) { 
      diagram.setLabel(user_entry.replace('"','\''));
      diagram.getFrame().resetNavigationButtons();
      updateOnTop(diagram);
      if (diagram.getParent() != null) {
        diagram.getParent().repaint(true);
      }    
    }
  
    // Update the infoLink
    user_entry = _infoLinkField.getText();
    if (user_entry != null && user_entry.length() > 0) {
      diagram.setInfoLink(user_entry);
    } else {
      diagram.setInfoLink(new String(""));
    }

    return(diagram);
  } // end of updateObject()

}  // end of class DiagramPopup




