// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.CheckboxMenuItem;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Menu;
import java.awt.MenuBar;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PrintJob;
import java.awt.ScrollPane;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.io.IOException;


/********************************************************************
 * Class representing the main window used by the ProcviewEdit
 * application.
 *
 * @author Nancy Rehak
 */

public abstract class ProcviewFrame extends Frame
{
  /**
   * The object list for the diagram being displayed in the canvas.
   */

  protected DiagramObject _diagram;

  /**
   * Pointer to this object itself used by internal classes.
   */

  protected Frame _frame;
  
  /**
   * The menu bar.
   */

  protected MenuBar _menuBar;

  /**
   * The File menu.
   */

  protected Menu _fileMenu;;

  /**
   * The File menu items.
   */

  protected MenuItem _fileNewItem, _fileOpenItem,
                   _fileSaveAsItem, _fileSaveItem,
                   _filePrintItem, _fileQuitItem;

  /**
   * The File menu item listener.
   */

  protected FileMenuListener _fileMenuListener = new FileMenuListener();

  /**
   * The Edit menu.
   */

  protected Menu _editMenu;

  /**
   * The Edit menu items.
   */

  protected MenuItem _editChangeTitleItem,
    _editAddProcessItem, _editAddServerItem,
    _editAddFlowLineItem, _editAddAnnotItem,
    _editAddPolylineItem, _editAddDiagramItem;

  protected CheckboxMenuItem _editShowGridItem;

  /**
   * The Edit menu item listener.
   */

  protected EditMenuListener _editMenuListener = new EditMenuListener();

  /**
   * The Query menu.
   */

  protected Menu _queryMenu;

  /**
   * The Query menu items.
   */

  protected MenuItem _queryMappersItem;

  /**
   * The Query menu item listener.
   */

  protected QueryMenuListener _queryMenuListener = new QueryMenuListener();

  /**
   * The Run menu.
   */

  protected Menu _runMenu;

  /**
   * The Run menu items.
   */

  protected CheckboxMenuItem _runEditModeItem, _runRunModeItem;

  /**
   * The Run menu item listener.
   */

  protected RunMenuListener _runMenuListener = new RunMenuListener();

  /**
   * The canvas used for drawing the Procview diagram.
   */

  protected ProcviewCanvas _canvas;


  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * ProcviewFrame constructor.
   *
   * @param title    default title string for the frame.
   * @param diagram  diagram being displayed in the frame.
   */

  public ProcviewFrame(String title, DiagramObject diagram, boolean edit_flag)
  {
    super(title);
 
    // Save the needed information

    _diagram = diagram;
    
    // Create the menu bar and add all of the menus we will be
    // using.

    _menuBar = new MenuBar();

    _fileMenu = new Menu("File", false);
    _editMenu = new Menu("Edit", false);
    _queryMenu = new Menu("Query", true);
    _runMenu = new Menu("Run", false);

    // Create the file menu items

    _fileNewItem = new MenuItem("New");
    _fileOpenItem = new MenuItem("Open ...");
    _fileSaveAsItem = new MenuItem("Save As ...");
    _fileSaveItem = new MenuItem("Save");
    _filePrintItem = new MenuItem("Print...");
    _fileQuitItem = new MenuItem("Quit");
    
    // Create the edit menu items

    _editChangeTitleItem = new MenuItem("Change Title ...");
    _editAddProcessItem = new MenuItem("Add Process ...");
    _editAddServerItem = new MenuItem("Add Server ...");
    _editAddFlowLineItem = new MenuItem("Add Flow Line");
    _editAddAnnotItem = new MenuItem("Add Annotation...");
    _editAddPolylineItem = new MenuItem("Add Polyline Annotation");
    _editAddDiagramItem = new MenuItem("Add Sub-diagram");
    _editShowGridItem = new CheckboxMenuItem("Show Grid", true);
    
    // Create the query menu items

    _queryMappersItem = new MenuItem("Query Mappers");
    
    // Create the run menu items

    _runEditModeItem = new CheckboxMenuItem("Edit Mode", true);
    _runRunModeItem = new CheckboxMenuItem("Run Mode", false);
    
    // Construct the menus

    constructMenus();
    
    // Add an "ActionListener" to each of the menu items.  This
    // listener allows us to capture and process menu item
    // selection events.

    _fileNewItem.addActionListener(_fileMenuListener);
    _fileOpenItem.addActionListener(_fileMenuListener);
    _fileSaveAsItem.addActionListener(_fileMenuListener);
    _fileSaveItem.addActionListener(_fileMenuListener);
    _filePrintItem.addActionListener(_fileMenuListener);
    _fileQuitItem.addActionListener(_fileMenuListener);

    _editChangeTitleItem.addActionListener(_editMenuListener);
    _editAddProcessItem.addActionListener(_editMenuListener);
    _editAddServerItem.addActionListener(_editMenuListener);
    _editAddFlowLineItem.addActionListener(_editMenuListener);
    _editAddAnnotItem.addActionListener(_editMenuListener);
    _editAddPolylineItem.addActionListener(_editMenuListener);
    _editAddDiagramItem.addActionListener(_editMenuListener);
    _editShowGridItem.addItemListener(_editMenuListener);

    _queryMappersItem.addActionListener(_queryMenuListener);

    _runEditModeItem.addItemListener(_runMenuListener);
    _runRunModeItem.addItemListener(_runMenuListener);

    // Now, create the canvas for drawing the process diagram

    ScrollPane scroll_pane = new ScrollPane();

    _canvas = new ProcviewCanvas(diagram);

    scroll_pane.add(_canvas);
    add(scroll_pane);

    // Start off in the correct mode

    if (edit_flag)
      setMenuMode(ProcviewDiagram.EDIT_MODE);
    else
      setMenuMode(ProcviewDiagram.RUN_MODE);
    
    // Start off with the grid turned on

    diagram.setGridState(true);
    
    // Create the window icon

    Image icon_image =
      getToolkit().getImage(System.getProperty("rap.procview.window_icon",
					       "procview.gif"));
    MediaTracker media_tracker = new MediaTracker(this);
    media_tracker.addImage(icon_image, 0);
    try
    {
      media_tracker.waitForID(0);
    }
    catch (InterruptedException e)
    {
      e.printStackTrace();
    }
    
    setIconImage(icon_image);
    
    // Enable capturing of the window close event and exit
    // when the event is received.

    addWindowListener(new WindowAdapter()
                      {
                        public void windowClosing(WindowEvent event)
                        {
                          dispose();
                          System.exit(0);
                        }
                      });

    _frame = this;
    
  }  // end of ProcviewFrame()


  /*****************************************************************
   * Constructs the menus for this frame
   */

  protected abstract void constructMenus();


  /*****************************************************************
   * Implements the ActionListener for the File menu items.
   * This is where we actually capture the menu selection event and
   * process it.
   *
   * @author Nancy Rehak
   */

  class FileMenuListener implements ActionListener
  {

    /*************************
     * Method called by the Java Virtual Machine when an ActionEvent
     * occurs in the File menu.
     *
     * @param event the event information.
     */

    public void actionPerformed(ActionEvent event)
    {
      MenuItem item = (MenuItem)event.getSource();

      if (item == _fileNewItem)
      {
	ProcviewDiagram diagram = ProcviewDiagram.getInstance();
	
	diagram.clear();
        diagram.repaint();
        setTitle("Procview");
      }
      else if (item == _fileOpenItem)
      {
        // Display the file dialog box

        FileDialog dialog = new FileDialog(_frame,
                                           "Open File",
                                           FileDialog.LOAD);
        dialog.show();

        // Retrieve the selected file name

        String diagram_file;

        if ((diagram_file = dialog.getFile()) != null)
        {
	  ProcviewDiagram diagram = ProcviewDiagram.getInstance();
	  
	  diagram.clear();
	  
          try
          {
            diagram.loadFromFile(diagram_file);
          }
          catch(IOException e)
          {
            System.err.println(e);
          }

          diagram.repaint();
        }
      }
      else if (item == _fileSaveAsItem)
      {
        // Display the file dialog box

        FileDialog dialog = new FileDialog(_frame,
                                           "Save As",
                                           FileDialog.SAVE);

        dialog.show();

        // Retrieve the selected file name

        String diagram_file;

        if ((diagram_file = dialog.getFile()) != null)
        {
          try
          {
            ProcviewDiagram.getInstance().dumpToFile(diagram_file);
          }
          catch (IOException e)
          {
            System.err.println(e);
          }
        }
      }
      else if (item == _fileSaveItem)
      {
        try
        {
          ProcviewDiagram.getInstance().dumpToFile();
        }
        catch (IOException e)
        {
          System.err.println(e);
        }
      }
      else if (item == _filePrintItem)
      {
        // Display the print dialog box for the user.

        PrintJob job = getToolkit().getPrintJob(_frame,
                                                _frame.getTitle(),
                                                null);

        // See if the user cancelled the print job

        if (job == null)
          return;

        // Now get the printing graphics object

        Graphics print_graphics = job.getGraphics();

        // Check for any errors.  This should NEVER be null.

        if (print_graphics == null)
        {
          System.err.println("getGraphics() returned null graphics object for printing.");
          System.err.println("    Something is VERY WRONG!");

          return;
        }

        // Now send the diagram to the printer

        _canvas.printAll(print_graphics);

        // Dispose of the graphics object to reclaim system resources

        print_graphics.dispose();

        job.end();
      }
      else if (item == _fileQuitItem)
      {
        dispose();
        System.exit(0);
      }
    }
  }  // end of class FileMenuListener

  /*****************************************************************
   * Implements the ActionListener for the Edit menu items.
   * This is where we actually capture the menu selection event and
   * process it.
   *
   * @author Nancy Rehak
   */

  class EditMenuListener implements ActionListener, ItemListener
  {

    ///////////////////////////////////
    // ActionListener Implementation //
    ///////////////////////////////////

    /*************************
     * Method called by the Java Virtual Machine when an ActionEvent
     * occurs in the Edit menu.
     *
     * @param event the event information.
     */

    public void actionPerformed(ActionEvent event)
    {
      MenuItem item = (MenuItem)event.getSource();

      if (item == _editChangeTitleItem)
      {
        _diagram.setLabel();
      }
      else if (item == _editAddProcessItem)
      {
        _diagram.addChild(ProcviewObject.PROCESS_OBJECT);
      }
      else if (item == _editAddServerItem)
      {
        _diagram.addChild(ProcviewObject.SERVER_OBJECT);
      }
      else if (item == _editAddFlowLineItem)
      {
	_diagram.addChild(ProcviewObject.FLOW_LINE_OBJECT);
      }
      else if (item == _editAddAnnotItem)
      {
        _diagram.addChild(ProcviewObject.ANNOTATION_OBJECT);
      }
      else if (item == _editAddPolylineItem)
      {
	_diagram.addChild(ProcviewObject.POLYLINE_OBJECT);
      }
      else if (item == _editAddDiagramItem)
      {
	_diagram.addChild(ProcviewObject.DIAGRAM_OBJECT);
      }
      
    }  // end of actionPerformed()


    /////////////////////////////////
    // ItemListener Implementation //
    /////////////////////////////////

    /*************************
     * Method called by the Java Virtual Machine when an ItemEvent
     * occurs in the Run menu.
     *
     * @param event the event information.
     */

    public void itemStateChanged(ItemEvent event)
    {
      CheckboxMenuItem item = (CheckboxMenuItem)event.getItemSelectable();

      if (item == _editShowGridItem)
        _diagram.setGridState(item.getState());

    }  // end of itemStateChanged()

  }  // end of class EditMenuListener

  /*****************************************************************
   * Implements the ActionListener for the Query menu items.
   * This is where we actually capture the menu selection event and
   * process it.
   *
   * @author Nancy Rehak
   */

  class QueryMenuListener implements ActionListener
  {

    /*************************
     * Method called by the Java Virtual Machine when an ActionEvent
     * occurs in the Query menu.
     *
     * @param event the event information.
     */

    public void actionPerformed(ActionEvent event)
    {
      MenuItem item = (MenuItem)event.getSource();

      if (item == _queryMappersItem)
      {
        ProcviewDiagram.getInstance().queryMappers();

	repaint();
      }

    }  // end of actionPerformed()

  }  // end of class QueryMenuListener


  /******************************************************************
   * Implements the ItemListener for the Run menu items.
   * This is where we actually capture the menu selection event and
   * process it.
   *
   * @author Nancy Rehak
   */

  class RunMenuListener implements ItemListener
  {

    /*************************
     * Method called by the Java Virtual Machine when an ItemEvent
     * occurs in the Run menu.
     *
     * @param event the event information.
     */

    public void itemStateChanged(ItemEvent event)
    {
      CheckboxMenuItem item = (CheckboxMenuItem)event.getItemSelectable();

      if (item == _runEditModeItem)
      {
	ProcviewDiagram.getInstance().setMode(ProcviewDiagram.EDIT_MODE);
      }
      else if (item == _runRunModeItem)
      {
	ProcviewDiagram.getInstance().setMode(ProcviewDiagram.RUN_MODE);
      }

    }  // end of itemStateChanged()

  }  // end of class RunMenuListener


  /*************************
   * Set up the menus, etc. to implement the given mode.
   *
   * @param mode     the running mode to implement.
   *
   * @see edu.ucar.rap.procview.RUN_MODE
   * @see edu.ucar.rap.procview.EDIT_MODE
   */

  public void setMenuMode(int mode)
  {
    switch (mode)
    {
    case ProcviewDiagram.EDIT_MODE :
      // Set the correct activation for the run menu items

      _runEditModeItem.setState(true);
      _runRunModeItem.setState(false);

      // Activate the file menu items

      _fileNewItem.setEnabled(true);
      _fileOpenItem.setEnabled(true);
      _fileSaveAsItem.setEnabled(true);
      _fileSaveItem.setEnabled(true);

      // Activate the edit menu

      _editMenu.setEnabled(true);

      // Activate the query menu

      _queryMenu.setEnabled(true);
      break;
      
    case ProcviewDiagram.RUN_MODE :
      // Set the correct activation for the run menu items

      _runEditModeItem.setState(false);
      _runRunModeItem.setState(true);

      // Deactivate the file menu items

      _fileNewItem.setEnabled(false);
      _fileOpenItem.setEnabled(false);
      _fileSaveAsItem.setEnabled(false);
      _fileSaveItem.setEnabled(false);

      // Deactivate the edit menu

      _editMenu.setEnabled(false);

      // Deactivate the query menu

      _queryMenu.setEnabled(false);
      break;
    }
    
  }


  /**
   * Access Methods
   */

  public ProcviewCanvas getCanvas()
  {
    return(_canvas);
  }

}
