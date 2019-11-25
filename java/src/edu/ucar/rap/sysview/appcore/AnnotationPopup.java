// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:17:41 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * AnnotationPopup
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
 * Popup window for adding a new annotation to the SysView diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */

class AnnotationPopup extends SysViewObjPopup
{
  /////////////////////////////////////
  // Annotation specific text fields //
  /////////////////////////////////////

  /**
   * Text field for entering the annotation text.
   */

  private JTextField _annotationField;
  private JTextField _annotationColorField;
  private JTextField _annotationFontField;

  /*****************************
   * Creates the AnnotationPopup object.
   *
   * @param parent     the parent composite object for this annotation.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AnnotationPopup(SysViewObject parent,
                         JFrame base_frame, String title,
                         JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }


  /***************************
   * Adds the text fields that are specific to annotation objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the annotation text field

    _annotationField = addField(panel, layout, 40, "Annotation: ", null);

    // Add the annotation color field
  Parameters p = Parameters.getInstance();

    _annotationColorField =
      addField(panel, layout, 40, "Color (\"0xrrggbb\"): ",
               p.annotation.textColor.toString());

    // Add the annotation font field

    _annotationFontField =
      addField(panel, layout, 40, "Font: ",
               p.annotation.fontName.getValue());

  }  // end of addTypeSpecificFields()


  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (!(_parent instanceof AnnotationObject)) {
      return;
    }
    AnnotationObject annot = (AnnotationObject)_parent;
   
    super.setDataFields();

    // Set the field values to the current object info
   
    _annotationField.setText(annot.getAnnotation());
    _annotationColorField.setText(annot.getColor());
    _annotationFontField.setText(annot.getFont());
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
    AnnotationObject annot;

    if ( (_parent == null) || !(_parent instanceof AnnotationObject) ) {
      annot = new AnnotationObject((DiagramObject)_parent);
    } else {
      annot = (AnnotationObject)_parent;
    }

    updateFields(annot);

    // Update the annotation information

    String user_entry = _annotationField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    annot.setAnnotation(user_entry.replace('"','\''));
    user_entry = _annotationColorField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0xffffff";
    annot.setColor(user_entry);
    user_entry = _annotationFontField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    annot.setFont(user_entry);

    updateOnTop(annot);
 
    return(annot);

  } 
     
}  // end of class AnnotationPopup


