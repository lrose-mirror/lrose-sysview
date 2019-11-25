// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:59:0 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;


/********************************************************************
 * Class representing the main window used by the ProcviewEdit
 * application.
 *
 * @author Nancy Rehak
 */

public class ProcviewBaseFrame extends ProcviewFrame
{
  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * ProcviewBaseFrame constructor.
   *
   * @param title    default title string for the frame.
   * @param diagram  diagram being displayed in the frame.
   */

  public ProcviewBaseFrame(String title, DiagramObject diagram,
			   boolean edit_flag)
  {
    super(title, diagram, edit_flag);
  }  // end of ProcviewBaseFrame()


  /*****************************************************************
   * Constructs the menus for this frame
   */

  protected void constructMenus()
  {
    // Add the menu items to the File menu

    _fileMenu.add(_fileNewItem);
    _fileMenu.add(_fileOpenItem);
    _fileMenu.add(_fileSaveAsItem);
    _fileMenu.add(_fileSaveItem);
    _fileMenu.addSeparator();
    _fileMenu.add(_filePrintItem);
    _fileMenu.addSeparator();
    _fileMenu.add(_fileQuitItem);

    _menuBar.add(_fileMenu);

    // Add the menu items to the Edit menu

    _editMenu.add(_editChangeTitleItem);
    _editMenu.addSeparator();
    _editMenu.add(_editAddProcessItem);
    _editMenu.add(_editAddServerItem);
    _editMenu.add(_editAddFlowLineItem);
    _editMenu.add(_editAddAnnotItem);
    _editMenu.add(_editAddPolylineItem);
    _editMenu.addSeparator();
    _editMenu.add(_editAddDiagramItem);
    _editMenu.addSeparator();
    _editMenu.add(_editShowGridItem);

    _menuBar.add(_editMenu);

    // Add the menu items to the Query menu

    _queryMenu.add(_queryMappersItem);

    _menuBar.add(_queryMenu);

    // Add the menu items to the Run menu

    _runMenu.add(_runEditModeItem);
    _runMenu.add(_runRunModeItem);

    _menuBar.add(_runMenu);

    // Add the menu bar to the frame

    setMenuBar(_menuBar);
  }
  

}
