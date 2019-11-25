// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:50 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Canvas;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.Panel;
import java.awt.TextField;


/********************************************************************
 * Popup window for adding a new annotation to the Procview diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.util118.AddObjectPopup
 */

class AddAnnotationPopup extends AddObjectPopup
{
  /////////////////////////////////////
  // Annotation specific text fields //
  /////////////////////////////////////

  /**
   * Text field for entering the annotation text.
   */

  private TextField _annotationField;
  private TextField _annotationColorField;
  private TextField _annotationFontField;


  /*****************************
   * Creates the AddAnnotationPopup object.
   *
   * @param parent     the parent composite object for this annotation.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public AddAnnotationPopup(ProcviewObject parent,
                            Frame base_frame, String title,
			    Canvas canvas, Graphics graphics,
                            boolean modal)
  {
    super(parent, base_frame, title, canvas, graphics, modal);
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

  protected void addTypeSpecificFields(Panel panel, GridBagLayout layout)
  {
    // Add the annotation text field

    _annotationField = addField(panel, layout, 40, "Annotation: ", null);

    // Add the annotation color field

    _annotationColorField =
      addField(panel, layout, 40, "Color (\"0xrrggbb\"): ",
               System.getProperty("rap.procview.annotation_color",
                                  "0x000000"));

    // Add the annotation font field

    _annotationFontField =
      addField(panel, layout, 40, "Font: ",
               System.getProperty("rap.procview.annotation_font",
                                  "Dialog-plain-12"));

  }  // end of addTypeSpecificFields()


  /*****************************
   * Creates a new annotation object based on the user's input into
   * an annotation object window.
   *
   * @return       the new annotation object.
   */

  public ProcviewObject createObject()
  {
    AnnotationObject annot = new AnnotationObject(_parent);

    super.updateFields(annot);

    // Update the annotation information

    annot.setAnnotation(_annotationField.getText());
    annot.setColor(_annotationColorField.getText());
    annot.setFont(_annotationFontField.getText());

    return(annot);

  } // end of updateFields()

}  // end of class AddAnnotationPopup
