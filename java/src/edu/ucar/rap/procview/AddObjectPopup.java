// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Canvas;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Label;
import java.awt.Panel;
import java.awt.TextField;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;


/********************************************************************
 * Popup window for adding a new object to the Procview diagram.
 * This is a base class that must be extended for each object type.
 *
 * @author Nancy Rehak
 */

abstract class AddObjectPopup extends Dialog
{
  /**
   * The parent composite object to which the new object should be added.
   */

  protected ProcviewObject _parent;

  /**
   * Base frame for the dialog.
   */

  protected Frame _frame;
  
  /**
   * Canvas where the new object should be displayed.
   */

  protected Canvas _canvas;
  
  /**
   * The graphics object to be used when rendering the new object.
   */

  protected Graphics _graphics;

  /**
   * The new object to add to the list.
   */

  protected ProcviewObject _object;

  /**
   * Text field for retrieving the object's X location.
   */

  private TextField _xLocationField;

  /**
   * Text field for retrieving the object's Y location.
   */

  private TextField _yLocationField;

  /**
   * Constraints for positioning text field labels.
   */

  protected GridBagConstraints _labelConstraints;

  /**
   * Constraints for positioning text fields.
   */

  protected GridBagConstraints _fieldConstraints;


  /*****************************
   * Creates the initial AddObjectPopup object.
   *
   * @param parent     the parent composite object for this new object.
   * @param base_frame the parent Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AddObjectPopup(ProcviewObject parent,
                        Frame base_frame, String title,
			Canvas canvas, Graphics graphics,
                        boolean modal)
  {
    super(base_frame, title, modal);

    _parent = parent;
    _frame = base_frame;
    _canvas = canvas;
    _graphics = graphics;
  }


  /******************************
   * Creates the AddObjectPopup dialog window.
   *
   * @param object     the new Procview object being created.
   */

  public void createWindow(int object_x_loc, int object_y_loc)
  {
    // Set the layout manager.

    setLayout(new BorderLayout());

    /*
     * Create the field panel and it's objects
     */

    // Create the layout objects

    GridBagLayout grid_bag_layout = new GridBagLayout();

    _labelConstraints = new GridBagConstraints();
    _labelConstraints.anchor = GridBagConstraints.EAST;
    _labelConstraints.fill = GridBagConstraints.NONE;
    _labelConstraints.gridwidth = 1;

    _fieldConstraints = new GridBagConstraints();
    _fieldConstraints.anchor = GridBagConstraints.WEST;
    _fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
    _fieldConstraints.gridwidth = GridBagConstraints.REMAINDER;

    grid_bag_layout.columnWeights = new double[] { 0.0, 1.0 };

    // Create the panel

    Panel field_panel = new Panel();

    field_panel.setLayout(grid_bag_layout);

    // Add the object specific text fields

    addTypeSpecificFields(field_panel, grid_bag_layout);

    // Add the label for the X location

    Label x_loc_label = new Label("X location: ");

    grid_bag_layout.setConstraints(x_loc_label,
                                   _labelConstraints);
    field_panel.add(x_loc_label);

    // Add the text field for the X location

    _xLocationField = new TextField(String.valueOf(object_x_loc), 5);

    grid_bag_layout.setConstraints(_xLocationField,
                                   _fieldConstraints);
    field_panel.add(_xLocationField);

    // Add the label for the Y location

    Label y_loc_label = new Label("Y location: ");

    grid_bag_layout.setConstraints(y_loc_label,
                                   _labelConstraints);
    field_panel.add(y_loc_label);

    // Add the text field for the Y location

    _yLocationField = new TextField(String.valueOf(object_y_loc), 5);

    grid_bag_layout.setConstraints(_yLocationField,
                                   _fieldConstraints);
    field_panel.add(_yLocationField);

    /*
     * Create the button panel and it's objects
     */

    Panel button_panel =
      new Panel(new FlowLayout(FlowLayout.CENTER));

    // Add the button for indicating that we are ready to add the
    // process.

    Button add_button = new Button("Add");

    add_button.addActionListener
      (new ActionListener()
       {
         public void actionPerformed(ActionEvent event)
         {
           // Create the object based on the user's input.

           ProcviewObject object = createObject();

           // Add the new process to the process list

	   if (object != null)
	   {
	     _parent.addChild(object);

	     // Display the new object.  Don't know why, but doesn't
	     // work if we call repaint() at a higher level.

	     object.repaint(false);
	   }
	   
         }
       });

    button_panel.add(add_button); 

    // Add the button for indicating that we are ready to add the
    // process and dismiss the window.

    Button add_dismiss_button = new Button("Add and Dismiss");

    add_dismiss_button.addActionListener
      (new ActionListener()
       {
         public void actionPerformed(ActionEvent event)
         {
           // Create the object based on the user's input.

           ProcviewObject object = createObject();

           // Add the new process to the process list

	   if (object != null)
	   {
	     _parent.addChild(object);

	     // Display the new object.

	     object.repaint(false);
	   }
	   
           // Dismiss the window

           dispose();
         }
       });

    button_panel.add(add_dismiss_button); 

    // Add the button for indicating that we made a mistake and don't
    // want to add the process

    Button cancel_button = new Button("Cancel");

    cancel_button.addActionListener
      (new ActionListener()
       {
         public void actionPerformed(ActionEvent event)
         {
           dispose();
         }
       });

    button_panel.add(cancel_button); 

    /*
     * Add the panels to the dialog box
     */

    add(field_panel, BorderLayout.CENTER);
    add(button_panel, BorderLayout.SOUTH);

    /*
     * Add a window listener to handle close events.
     */

    addWindowListener(new WindowAdapter()
                      {
                        public void windowClosing(WindowEvent e)
                        {
                          dispose();
                        }
                      });

    /*
     * Pack the objects in the window.
     */

    pack();

  }  // end of AddObjectPopup()


  /***************************
   * Adds the text fields that are specific to the type of object
   * being added to the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected abstract void addTypeSpecificFields(Panel panel,
                                                GridBagLayout layout);


  /*****************************
   * Adds the given field to the given panel using the given information.
   *
   * @param panel                 the panel to which to add the text field.
   * @param layout                the layout manager for the panel.
   * @param field_len             the width of the field to add.
   * @param label                 the label for the field.
   * @param default_text_string   a default text string value for the field,
   *                                or null if there isn't a default.
   *
   * @return                      the added field.
   */

  protected TextField addField(Panel panel, GridBagLayout layout,
                               int field_len, String label_text,
                               String default_text_string)
  {
    TextField field;

    // Add the label for the field

    Label label = new Label(label_text);

    layout.setConstraints(label,
                          _labelConstraints);
    panel.add(label);

    // Add the text field object to the panel

    field = new TextField(field_len);

    if (default_text_string != null)
      field.setText(default_text_string);

    layout.setConstraints(field,
                          _fieldConstraints);
    panel.add(field);

    return(field);
  }


  /*****************************
   * Updates the internal field values based on the user's input.
   * This allows us to get the user's input without making the user
   * hit RETURN in each field.
   */

  public void updateFields(ProcviewObject object)
  {
    String user_entry;
    Integer entered_value;

    // Update the X location

    user_entry = _xLocationField.getText();
    entered_value = new Integer(user_entry);
    object.setXLocation(entered_value.intValue());

    // Update the Y location

    user_entry = _yLocationField.getText();
    entered_value = new Integer(user_entry);
    object.setYLocation(entered_value.intValue());
  }

  
  /*****************************
   * Creates a new Procview object based on the user's input into
   * a Procview object window.
   *
   * @return       the new Procview object.
   */

  protected abstract ProcviewObject createObject();

}  // end of class AddObjectPopup
