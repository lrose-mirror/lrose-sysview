// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * FlowLinePopup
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
 * Popup window for adding a new flowLine to the SysView diagram
 *
 * @author John Teague
 *
 * @see edu.ucar.rap.util118.SysViewObjPopup
 */

class FlowLinePopup extends SysViewObjPopup
{
  /////////////////////////////////////
  // FlowLine specific text fields //
  /////////////////////////////////////

  /**
   * Text field for entering the flowLineation text.
   */

  private JTextField _flowLineField;

  /**
   * Checkbox for flow line direction
   */

  private CheckboxGroup _flowLineCbg;
  private Checkbox _reverseCheckbox;
  private Checkbox _biDirCheckbox;
  private Checkbox _noDirCheckbox;
  private Checkbox _leftCheckbox;
  private Checkbox _rightCheckbox;

  /** 
   * Checkbox labels
   */
  private static final String REVERSE_LABEL = "Reverse Flow Direction";
  private static final String DOUBLE_LABEL = "Bi-directional Flow Direction";
  private static final String NO_DIR_LABEL = "No Direction";
  private static final String LEFT_LABEL = "Flow Left";
  private static final String RIGHT_LABEL = "Flow Right";

  /**
   * Constraints for positioning checkbox group.
   */

  protected GridBagConstraints _cbgConstraints;             

  /*****************************
   * Creates the FlowLinePopup object.
   *
   * @param parent     the parent composite object for this flowLine.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */
  
  public FlowLinePopup(SysViewObject parent,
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

    // Add the arrow direction checkbox group
  
    _flowLineCbg = addCheckBoxGroup();
  
    pack();
  }
 
  /***************************
   * Adds the text fields that are specific to flowLineation objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the flowLineation text field

    _flowLineField = addField(panel, layout, 40, "FlowLine: ", null);
  }  


  /*****************************
   * Add the flow direction check box group
   *
   */

  protected CheckboxGroup addCheckBoxGroup()
  {
    GridBagLayout grid_bag_layout = new GridBagLayout();
    JPanel cbgPanel = new JPanel();
    cbgPanel.setLayout(grid_bag_layout);

    CheckboxGroup cbg = new CheckboxGroup();

    // Reverse flow
    _reverseCheckbox = new Checkbox(REVERSE_LABEL, cbg, false);
    grid_bag_layout.setConstraints(_reverseCheckbox, 
                                   _cbgConstraints);
    cbgPanel.add(_reverseCheckbox);

    // Double flow
    _biDirCheckbox = new Checkbox(DOUBLE_LABEL, cbg, false);
    grid_bag_layout.setConstraints(_biDirCheckbox, 
                                   _cbgConstraints);
    cbgPanel.add(_biDirCheckbox);

    // No flow
    _noDirCheckbox = new Checkbox(NO_DIR_LABEL, cbg, false);
    _cbgConstraints.gridwidth = GridBagConstraints.REMAINDER;  // last in row
    grid_bag_layout.setConstraints(_noDirCheckbox, 
                                   _cbgConstraints);
    cbgPanel.add(_noDirCheckbox);

    // Left flow
    _leftCheckbox = new Checkbox(LEFT_LABEL, cbg, false);
    _cbgConstraints.gridwidth = GridBagConstraints.RELATIVE;  // next to last in new row
    grid_bag_layout.setConstraints(_leftCheckbox, 
                                   _cbgConstraints);
    cbgPanel.add(_leftCheckbox);

    // Right flow
    _rightCheckbox = new Checkbox(RIGHT_LABEL, cbg, false);
    grid_bag_layout.setConstraints(_rightCheckbox, 
                                   _cbgConstraints);
    cbgPanel.add(_rightCheckbox);

    // Add the checkbox panel to the dialog box
    add(cbgPanel, BorderLayout.CENTER);
 
    return cbg;
  }
    
  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (!(_parent instanceof FlowLineObject)) {
      return;
    }
    FlowLineObject flowLine = (FlowLineObject)_parent;
   
    super.setDataFields();

    // Set the field values to the current object info
   
    _flowLineField.setText(flowLine.verticesToString());

    // Set the flow line direction
    int arrowHeadType = flowLine.getArrowHeadType();
    if (arrowHeadType == flowLine.ARROW_HEAD_NONE) {
      _flowLineCbg.setSelectedCheckbox(_noDirCheckbox);
    } else if (arrowHeadType == flowLine.ARROW_HEAD_DOUBLE) {
      _flowLineCbg.setSelectedCheckbox(_biDirCheckbox);
    } else if (arrowHeadType == flowLine.ARROW_HEAD_HEAD) {
      _flowLineCbg.setSelectedCheckbox(_leftCheckbox);
    } else if (arrowHeadType == flowLine.ARROW_HEAD_TAIL) {
      _flowLineCbg.setSelectedCheckbox(_rightCheckbox);
    }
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
    FlowLineObject flowLine;
    String user_entry;

    if ( (_parent == null) || !(_parent instanceof FlowLineObject) ) {
      flowLine = new FlowLineObject((DiagramObject)_parent);
    } else {
      flowLine = (FlowLineObject)_parent;
    }

    // The parent diagram object of the modified flow line
    DiagramObject objParent = flowLine.getParent();

    // Out with the the old guy
    objParent.removeChild(flowLine);

    // In with the new
    _parent =  new FlowLineObject(objParent);
    flowLine = (FlowLineObject)_parent;

    StringTokenizer tokenizer = new StringTokenizer(_flowLineField.getText(), ",");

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

      flowLine.addVertex(point_x, point_y);
    }       
              
    // Set the description
    user_entry = _descriptionField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "";
    _parent.setDescription(user_entry.replace('"','\''));
    
    // Set flow line wrt the directional checkbox
    Checkbox cb = _flowLineCbg.getSelectedCheckbox();
    if (cb != null) {

      String cbLabel = cb.getLabel(); 
      if (cbLabel.equals(REVERSE_LABEL)) {
        flowLine.reverseArrowHead();
      }
      else if (cbLabel.equals(DOUBLE_LABEL)) {
        flowLine.setArrowHeadType(FlowLineObject.ARROW_HEAD_DOUBLE);
      }
      else if (cbLabel.equals(NO_DIR_LABEL)) {
        flowLine.setArrowHeadType(FlowLineObject.ARROW_HEAD_NONE);
      }
      else if (cbLabel.equals(LEFT_LABEL)) {
        flowLine.flowLeft();
      }
      else if (cbLabel.equals(RIGHT_LABEL)) {
        flowLine.flowRight();
      }

    }

    updateOnTop(flowLine);

    objParent.addChild(_parent); 

    return(_parent);
  } 
     
  protected void setGridBagConstraints()
  {
    super.setGridBagConstraints();

    _cbgConstraints = new GridBagConstraints();
    _cbgConstraints.anchor = GridBagConstraints.WEST;
    _cbgConstraints.fill = GridBagConstraints.NONE;
    _cbgConstraints.gridwidth = 1;
  }

}  // end of class FlowLinePopup







