// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatasetPopup
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import javax.swing.*;

import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.sysview.extensions.IMapInfoConst;
import edu.ucar.rap.sysview.extensions.IMapInfoConstListCellRenderer;

/********************************************************************
 * Popup window for adding a new data set to the SysView diagram
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.sysview.SysViewObjPopup
 */

class DatasetPopup extends SysViewObjPopup
{
  /////////////////////////////////
  // Data set specific text fields //
  /////////////////////////////////

  /**
   * Text field for entering the data type.
   */

  private JTextField _dataTypeField;

  /**
   * Text field for entering the data dir
   */

  private JTextField _dataDirField;

  /**
   * Text field for entering the datamap process host.
   */

  private JTextField _dmProcessHostField;

    /**
   * Text field for specifying (overriding) the late time
   */

  private JComboBox _lateReferenceCombo;

  /**
   * Text field for specifying (overriding) the late time
   */
  
  private JTextField _lateDataSecsField;

  /**
   * Text field for specifying (overriding) the very late time
   */

  private JTextField _veryLateDataSecsField;

  /**
   * Text field for entering the dataset priority.
   */

  private JTextField _priorityField;

  /**
   * Text field for entering an infoLink
   */
  private JTextField _infoLinkField;

  /*****************************
   * Creates the DatasetPopup object.
   *
   * @param list       the parent composite object for this dataset object.
   * @param base_frame the base Frame for the Dialog object.
   * @param title      the title for the Dialog object.
   * @param canvas     canvas where the new object will be displayed.
   * @param graphics   Graphics object to use when rendering the new object.
   * @param modal      modal flag for the Dialog object.
   */
  
  public DatasetPopup(SysViewObject parent,
                      JFrame base_frame, String title,
                      JPanel canvas, boolean modal)
  {
    super(parent, base_frame, title, canvas, modal);
  }


  /***************************
   * Adds the text fields that are specific to dataset objects to
   * the dialog window.
   *
   * @param panel       the panel to which the text fields should be
   *                      added.
   * @param layout      the layout object to be used when adding the
   *                      text fields.
   */

  protected void addTypeSpecificFields(JPanel panel, GridBagLayout layout)
  {
    // Add the data type field

    _dataTypeField = addField(panel, layout, 40, "Data Type: ", null);

    // Add the data dir field

    _dataDirField = addField(panel, layout, 40,
                                   "Data Dir: ", null);

    // Add the data mapper process host field

    _dmProcessHostField = addField(panel, layout, 40,
                                 "Data Mapper Host: ", "localhost");

    // Add the time reference field
    String[] lateReferenceOptions =
        Parameters.getInstance().dataset.defaultLateReference.getOptions();
    String lateReferenceSelected = Parameters.getInstance().dataset.defaultLateReference.getValue();

    _lateReferenceCombo =
        addJComboBox( panel, layout, 40, "Late Time Reference: ", lateReferenceOptions );
    _lateReferenceCombo.setRenderer( new IMapInfoConstListCellRenderer() );
    _lateReferenceCombo.setSelectedItem( lateReferenceSelected );

    // Add the late data time field
    int lateDataSecs =
        Parameters.getInstance().dataset.defaultLateSecs.getValue();
        //Integer.getInteger("rap.sysview.dataset_late_data_secs",
                           //600).intValue();

    _lateDataSecsField = addField(panel, layout, 40,
                                   "Late Time (secs): ", 
                                   Integer.toString(lateDataSecs));
 
    // Add the very late data time field

    int veryLateDataSecs =
        Parameters.getInstance().dataset.defaultVeryLateSecs.getValue();
      //  Integer.getInteger("rap.sysview.dataset_very_late_data_secs",
        //                   900).intValue();

    _veryLateDataSecsField = addField(panel, layout, 40,
                                       "Very Late Time (secs): ", 
                                       Integer.toString(veryLateDataSecs));
 
    // Add the process priority field

    _priorityField = addField(panel, layout, 40,
			      "Priority: ",
			      SysViewStatus.PRIORITY_HIGH_STRING);

    // Add the infoLink field
    
    _infoLinkField = addField(panel, layout, 40,
                              "Info link for web output: ", "");

  }  // end of addTypeSpecificFields()


  /*****************************
   * Initialize the data fields with
   * current data member values
   */

  protected void setDataFields()
  {
    if (!(_parent instanceof DatasetObject)) {
      return;
    }
    DatasetObject dataset = (DatasetObject) _parent; 

    super.setDataFields();

    // Set the field values to the current object info
  
    _dataTypeField.setText(dataset.getDataType()); 
    _dataDirField.setText(dataset.getDataDir());
    _dmProcessHostField.setText(dataset.getHost());
    _lateReferenceCombo.setSelectedItem( dataset.getLateReference() );
    _lateDataSecsField.setText(Integer.toString(dataset.getLateDataSecs()));
    _veryLateDataSecsField.setText(Integer.toString(dataset.getVeryLateDataSecs()));

    try {
      _priorityField.setText(SysViewStatus.priorityToString(dataset.getPriority()));
    }
    catch (InvalidPriorityException e) {
      e.printStackTrace();
    }
    _infoLinkField.setText(dataset.getInfoLink());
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
    DatasetObject dataset;

    if ( (_parent == null) || !(_parent instanceof DatasetObject) ) {
      dataset = new DatasetObject((DiagramObject)_parent);
    } else {
      dataset = (DatasetObject)_parent;
    }
 
    updateFields(dataset);

    // Update the dataset information

    String user_entry = _dataTypeField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    dataset.setDataType(user_entry);
    user_entry = _dataDirField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    dataset.setDataDir(user_entry);

    // Update the process information

    user_entry = _dmProcessHostField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "Unknown";
    dataset.setHost(user_entry);

    // Update late times
    user_entry = (String)( _lateReferenceCombo.getSelectedItem() );
    dataset.setLateReference( user_entry );
    user_entry = _lateDataSecsField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0";
    dataset.setLateDataSecs(Integer.parseInt(user_entry));
    user_entry = _veryLateDataSecsField.getText();
    if (user_entry == null || user_entry.length() == 0) user_entry = "0";
    dataset.setVeryLateDataSecs(Integer.parseInt(user_entry));

    // Update the dataset priority

    try
    {
      dataset.setPriority(
              SysViewStatus.stringToPriority(_priorityField.getText()));
    }
    catch (InvalidPriorityException e)
    {
      JOptionPane.showMessageDialog
        (_frame,
         "Invalid priority value entered -- Try again",
         "Input error",
         JOptionPane.ERROR_MESSAGE);
      return (DatasetObject)null;
    }
    
    // Update the info link
    dataset.setInfoLink(_infoLinkField.getText());
   
    // Update the on top-ness 
    updateOnTop(dataset);

    // We may need to update the status since the user may have just changed
    // the dataset priority  
    // APD This will probably need to be modified to recalculate the statuses
    // of all parents as well as itself, based on its priority
    if ((dataset.getStatus() == DatasetStatus.RAW_STATUS_DOWN) ||
        (dataset.getStatus() == DatasetStatus.RAW_STATUS_NO_DATA)) {
      //      dataset.setStatus(DatasetStatus.RAW_STATUS_NO_DATA);
    }

    return(dataset);
  }

}


