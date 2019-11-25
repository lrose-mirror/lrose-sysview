// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:57 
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
 * Popup window for adding a new diagram to the Procview diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.AddObjectPopup
 */

class AddDiagramPopup extends AddObjectPopup
{
  //////////////////////////////////
  // Process specific text fields //
  //////////////////////////////////

  /**
   * Text field for entering the window width.
   */

  private TextField _windowWidthField;

  /**
   * Text field for entering the window height.
   */

  private TextField _windowHeightField;

  /**
   * Text field for entering the diagram okay image file name.
   */

  private TextField _imageOkayField;

  /**
   * Text field for entering the diagram impaired image file name.
   */

  private TextField _imageImpairedField;

  /**
   * Text field for entering the diagram down image file name.
   */

  private TextField _imageDownField;

  /**
   * Text field for entering the diagram priority.
   */

  private TextField _priorityField;

  /**
   * Text field for entering the diagram label.
   */

  private TextField _labelField;


  /*****************************
   * Creates the AddDiagramPopup object.
   *
   * @param parent     the parent composite object for this process object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AddDiagramPopup(ProcviewObject parent,
                         Frame base_frame, String title,
			 Canvas canvas, Graphics graphics, 
                         boolean modal)
  {
    super(parent, base_frame, title, canvas, graphics, modal);
  }


  /***************************
   * Adds the text fields that are specific to diagram objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(Panel panel, GridBagLayout layout)
  {
    // Add the window size fields

    _windowWidthField = addField(panel, layout, 40,
                                 "Window width: ", "300");
    _windowHeightField = addField(panel, layout, 40,
				  "Window height: ", "300");

    // Add the image filename fields

    _imageOkayField = addField(panel, layout, 40,
			       "Image for okay status: ", "diagram_okay.gif");
    _imageImpairedField = addField(panel, layout, 40,
				   "Image for impaired status: ",
				   "diagram_impaired.gif");
    _imageDownField = addField(panel, layout, 40,
			       "Image for down status: ", "diagram_down.gif");

    // Add the diagram priority field

    _priorityField = addField(panel, layout, 40,
			      "Diagram priority: ",
			      ProcviewObject.PRIORITY_HIGH_STRING);

    // Add the label field

    _labelField = addField(panel, layout, 40,
			   "Label: ", "");
    
  }  // end of addTypeSpecificFields()


  /*****************************
   * Creates a new diagram object based on the user's input into
   * a diagram object window.
   *
   * @return       the new diagram object.
   */

  public ProcviewObject createObject()
  {
    DiagramObject diagram = new DiagramObject(_parent);

    super.updateFields(diagram);

    // Update the window size

    diagram.setWindowWidth(Integer.parseInt(_windowWidthField.getText()));
    diagram.setWindowHeight(Integer.parseInt(_windowHeightField.getText()));

    // Update the images

    diagram.setOkayImage(_imageOkayField.getText());
    diagram.setImpairedImage(_imageImpairedField.getText());
    diagram.setDownImage(_imageDownField.getText());

    // Update the priority

    try
    {
      diagram.setPriority(_priorityField.getText());
    }
    catch (InvalidPriorityException e)
    {
      diagram.dispose();
      
      DisplayMsgDialog dialog =
	new DisplayMsgDialog(_frame,
			     "Invalid priority value entered -- Try again");
      
      return (DiagramObject)null;
    }
    
    // Update the label

    diagram.setLabel(_labelField.getText());
    
    return(diagram);

  } // end of createObject()

}  // end of class AddDiagramPopup
