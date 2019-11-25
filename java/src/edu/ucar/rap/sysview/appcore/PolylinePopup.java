// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * PolylinePopup
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*; 
import javax.swing.*; 

import java.util.StringTokenizer;

/********************************************************************
 * Popup window for adding a new polyLine to the SysView diagram
 *
 * @author John Teague
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */

class PolylinePopup extends SysViewObjPopup
{
  /////////////////////////////////////
  // Polyline specific text fields //
  /////////////////////////////////////

  /**
   * Text field for entering the polyLineation text.
   */

  private JTextField _polyLineField;

  /*****************************
   * Creates the PolylinePopup object.
   *
   * @param parent     the parent composite object for this polyLine.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */

  public PolylinePopup(SysViewObject parent,
                       JFrame base_frame, String title,
                       JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }

  // Create the Edit window
  public void createEditWindow(int object_x_loc, int object_y_loc)
  {                                                            
    super.createEditWindow(object_x_loc, object_y_loc);

    // Delete the xLocation and yLocation entry fields

    Component comp;

    for (int i=0; i<getComponentCount(); i++) {
      comp = getComponent(i);
      if (comp instanceof JPanel) {
        JPanel pComp = (JPanel)comp;
        pComp.remove(getXLocationLabel());
        pComp.remove(getXLocationField());
        pComp.remove(getYLocationLabel());
        pComp.remove(getYLocationField());
      }
    }

    pack();
  }
 
  /***************************
   * Adds the text fields that are specific to polyLineation objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the polyLineation text field

    _polyLineField = addField(panel, layout, 40, "Polyline: ", null);
  }  
    
  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (!(_parent instanceof PolylineObject)) {
      return;
    }
    PolylineObject polyLine = (PolylineObject)_parent;
   
    super.setDataFields();

    // Set the field values to the current object info
   
    _polyLineField.setText(polyLine.verticesToString());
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
    PolylineObject polyLine;
    String user_entry;

    if ( (_parent == null) || !(_parent instanceof PolylineObject) ) {
      polyLine = new PolylineObject((DiagramObject)_parent);
    } else {
      polyLine = (PolylineObject)_parent;
    }

    // The parent diagram object of the modified flow line
    DiagramObject objParent = polyLine.getParent();

    // Out with the the old guy
    objParent.removeChild(polyLine);

    // In with the new
    _parent =  new PolylineObject(objParent);
    polyLine = (PolylineObject) _parent;

    StringTokenizer tokenizer = new StringTokenizer(_polyLineField.getText(), ","); 

    while (tokenizer.hasMoreElements())
    {
      int point_x, point_y;

      String point_string = (String)tokenizer.nextElement();

      StringTokenizer point_tokens = new StringTokenizer(point_string, " ");
      String token = null;

      token = point_tokens.nextToken();
      if (token == null) token = "0";
      point_x = Integer.parseInt(token);
      token = point_tokens.nextToken();
      if (token == null) token = "0";
      point_y = Integer.parseInt(token);

      polyLine.addVertex(point_x, point_y);
    }                    

    // Set the description
    user_entry = _descriptionField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "";
    _parent.setDescription(user_entry.replace('"','\''));

    updateOnTop(polyLine);

    objParent.addChild(_parent); 

    return(_parent);
  } 

}  // end of class PolylinePopup


