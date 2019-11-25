// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:55 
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
 * Popup window for adding a new server to the Procview diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.AddObjectPopup
 */

class AddServerPopup extends AddObjectPopup
{
  /////////////////////////////////
  // Server specific text fields //
  /////////////////////////////////

  /**
   * Text field for entering the server type.
   */

  private TextField _serverTypeField;

  /**
   * Text field for entering the server subtype.
   */

  private TextField _serverSubtypeField;

  /**
   * Text field for entering the server instance.
   */

  private TextField _serverInstanceField;

  /**
   * Text field for entering the server process name.
   */

  private TextField _processNameField;

  /**
   * Text field for entering the server process instance.
   */

  private TextField _processInstanceField;

  /**
   * Text field for entering the server process host.
   */

  private TextField _processHostField;

  /**
   * Text field for entering the server priority.
   */

  private TextField _priorityField;


  /*****************************
   * Creates the AddServerPopup object.
   *
   * @param list       the parent composite object for this server object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AddServerPopup(ProcviewObject parent,
                        Frame base_frame, String title,
			Canvas canvas, Graphics graphics,
                        boolean modal)
  {
    super(parent, base_frame, title, canvas, graphics, modal);
  }


  /***************************
   * Adds the text fields that are specific to server objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(Panel panel, GridBagLayout layout)
  {
    // Add the server type field

    _serverTypeField = addField(panel, layout, 40, "Server type: ", null);

    // Add the server subtype field

    _serverSubtypeField = addField(panel, layout, 40,
                                   "Server subtype: ", null);

    // Add the server instance field

    _serverInstanceField = addField(panel, layout, 40,
                                    "Server instance: ", null);

    // Add the server process name field

    _processNameField = addField(panel, layout, 40,
                                 "Process name: ", null);

    // Add the server process instance field

    _processInstanceField = addField(panel, layout, 40,
                                     "Process instance: ", null);

    // Add the server process host field

    _processHostField = addField(panel, layout, 40,
                                 "Process host: ", "localhost");

    // Add the process priority field

    _priorityField = addField(panel, layout, 40,
			      "Priority: ",
			      ProcviewObject.PRIORITY_HIGH_STRING);

  }  // end of addTypeSpecificFields()


  /*****************************
   * Creates a new server object based on the user's input into
   * a server object window.
   *
   * @return       the new server object.
   */

  public ProcviewObject createObject()
  {
    ServerObject server = new ServerObject(_parent);

    super.updateFields(server);

    // Update the server information

    server.setServerType(_serverTypeField.getText());
    server.setServerSubtype(_serverSubtypeField.getText());
    server.setServerInstance(_serverInstanceField.getText());

    // Update the process information

    server.setProcessName(_processNameField.getText());
    server.setProcessInstance(_processInstanceField.getText());
    server.setProcessHost(_processHostField.getText());

    // Update the server priority

    try
    {
      server.setPriority(_priorityField.getText());
    }
    catch (InvalidPriorityException e)
    {
      DisplayMsgDialog dialog =
	new DisplayMsgDialog(_frame,
			     "Invalid priority value entered -- Try again");
      
      return (ServerObject)null;
    }
    
    return(server);

  } // end of createObject()

}  // end of class AddServerPopup
