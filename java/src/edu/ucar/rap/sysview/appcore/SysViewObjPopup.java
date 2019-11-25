// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:20 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewObjPopup
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */
package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;


/********************************************************************
 * Popup window for adding a new object to the SysView diagram.
 * This is a base class that must be extended for each object type.
 *
 * @author Nancy Rehak
 */

abstract class SysViewObjPopup extends JDialog
{
  /**
   * For an ADD, _parent represents the owning composite object
   * For an EDIT, _parent represents the existing object to be
   *    editted
   * I know, this is bad...I will change it if I have time.
   * Should have a "container parent" (a DiagramObject) and
   * a separate "associated object" rather than this double
   * duty.
   */

  protected SysViewObject _parent;

  /**
   * Base frame for the dialog.
   */

  protected JFrame _frame;

  /**
   * Canvas where the new object should be displayed.
   */

  protected JPanel _canvas;

  /**
   * The new object to add to the list.
   */

  protected SysViewObject _object;

  /**
   * Text field for retrieving the object's X location.
   */

  private JTextField _xLocationField;
  private JLabel _xLocationLabel;

  /**
   * Text field for retrieving the object's Y location.
   */

  private JTextField _yLocationField;
  private JLabel _yLocationLabel;

  /**
   * Checkbox for drawing object "on top"
   */

  private JCheckBox _ontopCheckbox;
  private static final String ONTOP_CB_LABEL = "Object on Top";


  /**
   * TextArea for the object description
   */
  private JLabel _descriptionLabel;
  protected JTextArea _descriptionField;

  /**
   * Constraints for positioning text field labels.
   */

  protected GridBagConstraints _labelConstraints;

  /**
   * Constraints for positioning text fields.
   */

  protected GridBagConstraints _fieldConstraints;

  /**
   * Constraints for positioning checkboxes.
   */

  protected GridBagConstraints _cbConstraints;


  /*****************************
   * Creates the initial SysViewObjPopup object.
   *
   * @param parent     the parent composite object for this new object.
   * @param base_frame the parent Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param modal      modal flag for the Dialog object.
   */

  public SysViewObjPopup(SysViewObject parent,
                         JFrame base_frame, String title,
                         JPanel canvas, boolean modal)
  {

    super(base_frame, title, modal);
    _parent = parent;
    _frame = base_frame;
    _canvas = canvas;
  }


  /******************************
   * Creates the SysViewObjPopup dialog window.
   *
   * @param object     the new SysView object being created.
   */

  public void createWindow(int object_x_loc, int object_y_loc)
  {
    // Set the layout manager.

    getContentPane().setLayout(new BorderLayout());

    setGridBagConstraints();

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

    // pack();

  }  // end of createWindow

  // Create the Add window
  public void createAddWindow(int object_x_loc, int object_y_loc)
  {
    createWindow(object_x_loc, object_y_loc);

    addFieldPanel(object_x_loc, object_y_loc);

    addButtonPanel("add");

    pack();
  }

  // Create the Edit window
  public void createEditWindow(int object_x_loc, int object_y_loc)
  {
    createWindow(object_x_loc, object_y_loc);

    addFieldPanel(object_x_loc, object_y_loc);

    addButtonPanel("edit");

    pack();
  }

  //
  // Create the Field panel and its objects
  //

  public void addFieldPanel(int object_x_loc,
                            int object_y_loc)
  {
    // Create the layout objects

    GridBagLayout grid_bag_layout = new GridBagLayout();
    grid_bag_layout.columnWeights = new double[] { 0.0, 1.0 };

    JPanel field_panel = new JPanel();
    field_panel.setLayout(grid_bag_layout);
    // field_panel.setLayout(new BoxLayout(field_panel, BoxLayout.Y_AXIS));

    // Add the object specific text fields
    
    addTypeSpecificFields(field_panel, grid_bag_layout);
    
    // Add the label for the X location

    _xLocationLabel = new JLabel("X Location: ");
    grid_bag_layout.setConstraints(_xLocationLabel,
                                   _labelConstraints);
    field_panel.add(_xLocationLabel);

    // Add the text field for the X location

    _xLocationField = new JTextField(String.valueOf(object_x_loc), 5);
    grid_bag_layout.setConstraints(_xLocationField,
                                   _fieldConstraints);
    field_panel.add(_xLocationField);

    // Add the label for the Y location

    _yLocationLabel = new JLabel("Y Location: ");
    grid_bag_layout.setConstraints(_yLocationLabel,
                                   _labelConstraints);
    field_panel.add(_yLocationLabel);

    // Add the text field for the Y location

    _yLocationField = new JTextField(String.valueOf(object_y_loc), 5);
    grid_bag_layout.setConstraints(_yLocationField,
                                   _fieldConstraints);
    field_panel.add(_yLocationField);

    // Add the on top checkbox
    if (_parent != null) {
      _ontopCheckbox = new JCheckBox(ONTOP_CB_LABEL,
                                     _parent.onTop().booleanValue());
    } else {
      _ontopCheckbox = new JCheckBox(ONTOP_CB_LABEL, true);
    }
    grid_bag_layout.setConstraints(_ontopCheckbox, _cbConstraints);
    field_panel.add(_ontopCheckbox);

    // Add the description label and field
    _descriptionLabel = new JLabel("Description: ");
    grid_bag_layout.setConstraints(_descriptionLabel, _labelConstraints);
    field_panel.add(_descriptionLabel);
    _descriptionField = new JTextArea(_parent.getDescription(), 6, 40);
    grid_bag_layout.setConstraints(_descriptionField, _fieldConstraints);
    field_panel.add(_descriptionField);

    /*
     * Add the panels to the dialog box
     */

    getContentPane().add(field_panel, BorderLayout.NORTH);

  } // End of addFieldPanel

  /*
   * Create the button panel and it's objects
   */

  public void addEditButtonPanel(JPanel button_panel)
  {
    // Confirm edit button
    JButton apply_button = new JButton("Apply");
    apply_button.addActionListener
      (new ActionListener()
        {
          public void actionPerformed(ActionEvent event)
          {
            // Edit the object
            SysViewObject obj = updateObject();
            
            // Do the layout and redraw the object
            obj.doLayout();
            obj.repaint(true);
          }
        }
       );
    
    JButton ok_button = new JButton("OK");
    ok_button.addActionListener
      (new ActionListener()
        {
          public void actionPerformed(ActionEvent event)
          {
            // Edit the object
            SysViewObject obj = updateObject();
            
            // Do the layout and redraw the object
            obj.doLayout();
            obj.repaint(true);
            
            // Close the window
            dispose();
          }
        }
       );
    
    button_panel.add(apply_button);
    button_panel.add(ok_button); 
  } // addEditButtonPanel
  
  public void addAddButtonPanel(JPanel button_panel)
  {
    // Add the button for indicating that we are ready to add the
    // process.
    
    JButton add_button = new JButton("Add");

    add_button.addActionListener
      (new ActionListener()
        {
          public void actionPerformed(ActionEvent event)
          {
            // Create the object based on the user's input.

            SysViewObject object = createObject();

            // Add the new process to the process list

            if (object != null)
            {
              _parent.addChild(object);

              // Do the layout and display the new object.
              // Don't know why, but doesn't
              // work if we call repaint() at a higher level.

              object.doLayout();
              object.repaint(false);
              _parent.repaint(true);
            }
          }
        });

    button_panel.add(add_button);

    // Add the button for indicating that we are ready to add the
    // process and dismiss the window.

    JButton add_dismiss_button = new JButton("Add and Close");

    add_dismiss_button.addActionListener
      (new ActionListener()
        {
          public void actionPerformed(ActionEvent event)
          {
            // Create the object based on the user's input.

            SysViewObject object = createObject();

            // Add the new process to the process list

            if (object != null)
            {
              _parent.addChild(object);

              // Do the layout and display the new object.

              object.doLayout();
              object.repaint(false);
              _parent.repaint(true);
            }

            // Close the window

            dispose();
          }
        });

    button_panel.add(add_dismiss_button);

  } // End of addAddButtonPanel

  /**
   * Adds the given field to the given panel using the given information.
   *
   * @param panel                 the panel to which to add the text field.
   * @param layout                the layout manager for the panel.
   * @param panel_len             the width of the field to add.
   * @param label                 the label for the field.
   * @param options               a default list of string values for the choice
   *                                or null if there isn't a default.
   *
   * @return                      the added choice.
   */
  
  protected JComboBox addJComboBox(JPanel panel, GridBagLayout layout,
                                   int field_len, String label_text,
                                   String[] options)
  {

    JComboBox choice = new JComboBox();

    // Add the label for the field
    JLabel label = new JLabel(label_text);
    layout.setConstraints(label, _labelConstraints);
    panel.add(label);

    // Add the text field object to the panel
    if (options != null)
      for( int i = 0; i < options.length; i++ )
        choice.addItem(options[i]);
    layout.setConstraints(choice, _fieldConstraints);
    panel.add(choice);

    return choice;
  }


  public void addButtonPanel(String type)
  {
    JPanel button_panel =
      new JPanel(new FlowLayout(FlowLayout.CENTER));

    if (type == "add") {
      addAddButtonPanel(button_panel);
    } else if (type == "edit") {
      addEditButtonPanel(button_panel);
    }

    // Add the button for indicating that we made a mistake and don't
    // want to add the process

    JButton cancel_button = new JButton("Cancel");

    cancel_button.addActionListener
      (new ActionListener()
        {
          public void actionPerformed(ActionEvent event)
          {
            dispose();
          }
        });

    button_panel.add(cancel_button);
    getContentPane().add(button_panel, BorderLayout.SOUTH);

  } // End of addButtonPanel


  /***************************
   * Adds the text fields that are specific to the type of object
   * being added to the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected abstract void addTypeSpecificFields(JPanel panel,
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

  protected JTextField addField(JPanel panel, GridBagLayout layout,
                                int field_len, String label_text,
                                String default_text_string)
  {
    JTextField field;

    // Add the label for the field

    JLabel label = new JLabel(label_text);

    layout.setConstraints(label,
                          _labelConstraints);
    panel.add(label);

    // Add the text field object to the panel

    field = new JTextField(field_len);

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
  public void updateFields(SysViewObject object) {
    String user_entry;
    Integer entered_value;

    // Update the X location
    user_entry = _xLocationField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0";
    entered_value = new Integer(user_entry);
    object.setXLocation(entered_value.intValue());

    // Update the Y location
    user_entry = _yLocationField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0";
    entered_value = new Integer(user_entry);
    object.setYLocation(entered_value.intValue());

    // Update the description
    user_entry = _descriptionField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "";
    object.setDescription(user_entry.replace('"','\''));
  }

  protected void setGridBagConstraints()
  {
    _labelConstraints = new GridBagConstraints();
    _labelConstraints.anchor = GridBagConstraints.WEST;
    _labelConstraints.fill = GridBagConstraints.NONE;
    _labelConstraints.gridwidth = 1;

    _fieldConstraints = new GridBagConstraints();
    _fieldConstraints.anchor = GridBagConstraints.EAST;
    _fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
    _fieldConstraints.gridwidth = GridBagConstraints.REMAINDER;

    _cbConstraints = new GridBagConstraints();
    _cbConstraints.anchor = GridBagConstraints.SOUTHWEST;
    _cbConstraints.fill = GridBagConstraints.NONE;
    _cbConstraints.gridwidth = GridBagConstraints.REMAINDER;
  }

  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (_parent == null) {
      return;
    }

    // set my X/Y coord fields

    _xLocationField.setText(Integer.toString(_parent.getXLocation()));
    _yLocationField.setText(Integer.toString(_parent.getYLocation()));

  }

  /*****************************
   * Creates a new SysView object based on the user's input into
   * a SysView object window.
   *
   * @return       the new SysView object.
   */

  protected SysViewObject createObject()
  {
    return (updateObject());
  }

  /************************************************
   * Update the parent dataset object based on the user's input into
   * a dataset object window.
   * Note the object could be "new" or "old" (create/edit).
   *
   * @return       the new dataset object.
   */

  protected abstract SysViewObject updateObject();

  protected void updateOnTop(SysViewObject object)
  {
    // update the "on-top"ness

    object.onTop(new Boolean(_ontopCheckbox.isSelected()));
  }

  // Accessors

  protected JLabel getXLocationLabel()
  {
    return _xLocationLabel;
  }

  protected JLabel getYLocationLabel()
  {
    return _yLocationLabel;
  }

  protected JTextField getXLocationField()
  {
    return _xLocationField;
  }

  protected JTextField getYLocationField()
  {
    return _yLocationField;
  }

}  // end of class SysViewObjPopup


