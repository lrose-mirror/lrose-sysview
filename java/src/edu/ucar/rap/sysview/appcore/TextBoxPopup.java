// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * TextBoxPopup
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;

import edu.ucar.rap.sysview.params.Parameters;

/********************************************************************
 * Popup window for adding a new textbox to the SysView diagram
 *
 * @author John Teague
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */

class TextBoxPopup extends SysViewObjPopup
{
  /////////////////////////////////////
  // TextBox specific text fields //
  /////////////////////////////////////

  /**
   * Text field for entering the textbox text.
   */

  private JTextArea _textBox;

  private JTextField _textboxColorField;
  private JTextField _textboxFontField;
  private JTextField _textboxWidthField;
  private JTextField _textboxHeightField;


  /*****************************
   * Creates the TextBoxPopup object.
   *
   * @param parent     the parent composite object for this textbox.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public TextBoxPopup(SysViewObject parent,
                      JFrame base_frame, String title,
                      JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }


  /***************************
   * Adds the text fields that are specific to textbox objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the textbox text field

    JLabel label = new JLabel("Text : ");
    layout.setConstraints(label, _labelConstraints);
    panel.add(label);    

    _textBox = new JTextArea("", 8, 40);
    layout.setConstraints(_textBox, _fieldConstraints);
    panel.add(_textBox);

    // Add the textbox color field

    _textboxColorField =
      addField(panel, layout, 40, "Fill Color : ",
               Parameters.getInstance().textbox.fillColor.toString());

    // Add the textbox font field

    _textboxFontField =
      addField(panel, layout, 40, "Font: ",
               Parameters.getInstance().textbox.fontName.getValue());

    // Add the object width field
    int width = Parameters.getInstance().textbox.defaultWidth.getValue();

    _textboxWidthField =
      addField(panel, layout, 40, "Width : ",
               Integer.toString(width));

    // Add the object height field
    int height = Parameters.getInstance().textbox.defaultHeight.getValue();

    _textboxHeightField =
      addField(panel, layout, 40, "Height : ",
               Integer.toString(height));

  }  // end of addTypeSpecificFields()


  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (!(_parent instanceof TextBoxObject)) {
      return;
    }
    TextBoxObject textbox = (TextBoxObject)_parent;
   
    super.setDataFields();

    // Set the field values to the current object info
   
    _textBox.setText(textbox.getText());
    _textboxColorField.setText(textbox.getFillColor());
    _textboxFontField.setText(textbox.getFont());
    _textboxWidthField.setText(Integer.toString(textbox.objectWidth()));
    _textboxHeightField.setText(Integer.toString(textbox.objectHeight()));
  }

  /************************************************
   * Update the parent dataset object based on the user's input into
   * a dataset object window.
   * Note the object could be "new" or "old" (create/edit).
   *
   * @return       the new dataset object.
   */

  protected SysViewObject updateObject()
  {
    TextBoxObject textbox;

    if ( (_parent == null) || !(_parent instanceof TextBoxObject) ) {
      textbox = new TextBoxObject((DiagramObject)_parent);
    } else {
      textbox = (TextBoxObject)_parent;
    }

    updateFields(textbox);

    // Update the textbox information


    String user_entry = _textboxWidthField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    textbox.objectWidth(Integer.parseInt(user_entry));
    user_entry = _textboxHeightField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "10";
    textbox.objectHeight(Integer.parseInt(user_entry));
    user_entry = _textboxColorField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0xffffff";
    textbox.setFillColor(user_entry);
    user_entry = _textboxFontField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    textbox.setFont(user_entry);
    user_entry = _textBox.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    textbox.setText(user_entry.replace('"','\''));

    updateOnTop(textbox);

    return(textbox);

  } 
     
}  // end of class TextBoxPopup


