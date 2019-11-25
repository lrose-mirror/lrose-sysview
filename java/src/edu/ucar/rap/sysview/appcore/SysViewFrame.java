// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewFrame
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

import java.util.Enumeration;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Vector;
import java.util.logging.*;

import java.text.SimpleDateFormat;
import java.io.IOException;
import java.io.File;

import edu.ucar.rap.graphics.ImageUtilities;

import edu.ucar.rap.sysview.params.*;
import edu.ucar.rap.jrp.*;

/**
 * Class representing the main window used by the SysViewEdit
 * application.
 *
 * @author Nancy Rehak, Arnaud Dumont
 */
public abstract class SysViewFrame extends JFrame implements WindowListener {

  /**
   * parameters - singleton
   */

  protected Parameters _params = Parameters.getInstance();
  
  /**
   * The object list for the diagram being displayed in the canvas.
   */
  protected DiagramObject _diagram;

  /**
   * Pointer to this object itself used by internal classes.
   */
  protected SysViewFrame _frame;

  /**
   * The menu bar.
   */

  protected JMenuBar _menuBar;

  /**
   * menus and items
   */

  protected JMenu _quitMenu;
  protected JMenu _paramsMenu;
  protected JMenu _diagramMenu;
  protected JMenu _exportMenu;
  protected JMenu _editMenu;
  protected JMenu _queryMenu;

  protected JCheckBoxMenuItem _editShowGridItem;

  protected JMenu _modeMenu;
  private JRadioButton _modeRunButton;
  private JRadioButton _modeEditButton;
  
  /**
   * Container for all printable information. Excludes menu bar and scrollbars
   */
  private JPanel _printableArea;

  /**
   * Navigation button panel
   */
  protected Container _navigationPanel;

  /**
   * The canvas used for drawing the SysView diagram.
   */
  protected SysViewCanvas _canvas;

  /**
   * The logger for the class
   */
  private static Logger _logger
    = Logger.getLogger(SysViewFrame.class.getName());

  /**
   * Flag indicating whether to display the last query time
   */

  private boolean _displayLastQueryTime;
  
  /**
   * The last query time heading
   */
  private JLabel _lastQueryTimeHeading;

  /**
   * The last query time label
   */
  private JLabel _lastQueryTimeLabel;

  /**
   * The last query time panel, for both labels
   */
  private JPanel _lastQueryTimePanel;

  /**
   * Font to use for rendering the latest query time string.
   */
  private static Font _lastQueryTimeFont =
      Font.decode(Parameters.getInstance().diagram.lastQueryTimeFont.getValue());

    //Font.getFont("rap.sysview.last_query_time_font",
      //           new Font("Helvetica", Font.BOLD, 12));
  
  /**
   * Help button
   */
  private JButton _helpButton;

  /**
   * Current iconified/deiconified status
   */
  private boolean _iconified = false;

  //////////////////
  // Constructors //
  //////////////////
  
  /**
   * SysViewFrame constructor.
   *
   * @param title      a String title for the frame
   * @param diagram    the DiagramObject being displayed in the frame
   * @param display_last_query_time
   *                   flag indicating whether to display the last query time
   */
  public SysViewFrame(String title, DiagramObject diagram,
		      boolean display_last_query_time) {

    setTitle("SysView Version " +
             SysViewDiagram.getVersion() +
             "     " + title);

    setLocation(20, 20);

    // Save the needed information
    _diagram = diagram;
    _frame = this;

    // Create the window icon
    
    Image icon_image = SysViewImages.getMain();
    MediaTracker media_tracker = new MediaTracker(this);
    media_tracker.addImage(icon_image, 0);
    try {
      media_tracker.waitForID(0);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }
    setIconImage(icon_image);
    
    // Create the query time label and help button
    _displayLastQueryTime = display_last_query_time;
    
    if (_displayLastQueryTime)
    {
      _lastQueryTimeHeading = new JLabel(" Last Query: ");
      _lastQueryTimeHeading.setFont(_lastQueryTimeFont);
      _lastQueryTimeLabel = new JLabel("None performed");
      _lastQueryTimeLabel.setFont(_lastQueryTimeFont);
      _lastQueryTimePanel = new JPanel();
      _lastQueryTimePanel.add(_lastQueryTimeHeading);
      _lastQueryTimePanel.add(_lastQueryTimeLabel);
    }
    
    _helpButton = new JButton("Help");
    // _helpButton.setIsButton(true);
    _helpButton.setVisible(false); // help button only appears on web dump
    // helpButton.addActionListener(this); Make this do something someday -APD

    // Create the menu bar, add the menus

    _menuBar = new JMenuBar();
    setJMenuBar(_menuBar);
    _addFileMenu();
    _addParamsMenu();
    _addDiagramMenu();
    _addExportMenu();
    _addEditMenu();
    _addQueryMenu();
    _addModeMenu();

     // Create a container with the navigation, query status string, and canvas
    
    _printableArea = new JPanel();
    GridBagLayout layout = new GridBagLayout();
    _printableArea.setLayout(layout);
    getContentPane().add(_printableArea);

    //     JScrollPane scrollPane = new JScrollPane();
    //     scrollPane.add(_printableArea);
    //     getContentPane().add(scrollPane);

    // add navigation buttons and canvas to printable area

    _populatePrintableArea(diagram);

    // Start off with the grid turned on

    diagram.setGridState(true);
    
    addWindowListener(this);

  }

  /**
   * Adds navigation buttons for traversing the diagrams to the navigation
   * button panel
   */
  protected abstract Container addNavigationButtons();

  /**
   * Regenerates the navigation button names and layout based on the current
   * labels of the diagrams. This is a recursive method.
   */
  protected void resetNavigationButtons() {

    // Save the current layout for the navigation panel
    GridBagLayout layout = (GridBagLayout)_printableArea.getLayout();
    GridBagConstraints constraints = layout.getConstraints(_navigationPanel);

    // Remove it
    _printableArea.remove(_navigationPanel);
    _navigationPanel = null;

    // Create a new navigation panel and add it using the old layout
    _navigationPanel = addNavigationButtons();
    _printableArea.add(_navigationPanel, constraints);

    // re-layout all containers
    _navigationPanel.invalidate();
    validate();
    repaint();

    // regenerate the navigation buttons of all children diagrams
    Enumeration child_enum = _diagram.getChildren();
    while (child_enum.hasMoreElements()) {
      SysViewObject obj = (SysViewObject)child_enum.nextElement();
      if (obj instanceof DiagramObject) {
        ((DiagramObject)obj).getFrame().resetNavigationButtons();
      }
    }
  }

  /**
   * Add quit menu
   */
 
  private void _addFileMenu() {
    
    _quitMenu = new JMenu("Quit");
    _quitMenu.setMnemonic('Q');
    _menuBar.add(_quitMenu);
    
    JMenuItem quit = new JMenuItem("Quit");
    quit.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          SysViewDiagram.getInstance().stopAllThreads();
          dispose();
          System.exit(0);
        }
      });
    _quitMenu.add(quit);
    
  }

  /**
   * Add params menu
   */
 
  private void _addParamsMenu() {
    
    _paramsMenu = _params.createMenu("Params");
    _paramsMenu.setMnemonic('P');
    _menuBar.add(_paramsMenu);
    _params.setParentComponent(this);

  }

  /**
   * Add diagram menu
   */
 
  private void _addDiagramMenu() {
    
    JrpDummyComponent dc = new JrpDummyComponent();
    _diagramMenu = new JMenu("Diagram");
    _diagramMenu.setMnemonic('D');
    _menuBar.add(_diagramMenu);

    Image newImage = JrpImageLoad.getFromRes
      (dc, "/edu/ucar/rap/jrp/images/new_file.png");
    ImageIcon newIcon = new ImageIcon(newImage);
    JMenuItem fileNewItem = new JMenuItem("New", newIcon);
    fileNewItem.setMnemonic('N');
    fileNewItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          SysViewDiagram diagram = SysViewDiagram.getInstance();
          diagram.clear();
          _diagram.repaintAll(true);
          setTitle("SysView");
        }
      });
    _diagramMenu.add(fileNewItem);

   Image openImage = JrpImageLoad.getFromRes
      (dc, "/edu/ucar/rap/jrp/images/open.png");
    ImageIcon openIcon = new ImageIcon(openImage);
    JMenuItem fileOpenItem = new JMenuItem("Open", openIcon);
    fileOpenItem.setMnemonic('O');
    fileOpenItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          String fileName = SysViewDiagram.getInstance().getFileName();
          JFileChooser chooser = new JFileChooser(fileName);
          int state = chooser.showOpenDialog(null);
          File file = chooser.getSelectedFile();
          if (file != null && state == JFileChooser.APPROVE_OPTION) {
            SysViewDiagram diagram = SysViewDiagram.getInstance();
            diagram.clear();
            try {
              diagram.loadFromFile(file.getPath());
            } catch (Throwable t) {
              _logger.log
                (Level.WARNING,
                 "SysViewFrame.actionPerformed(...) with _fileOpen: ", t);
            }
            _diagram.repaintAll(true);
          }
        }
      });
    _diagramMenu.add(fileOpenItem);
    
    Image saveImage = JrpImageLoad.getFromRes
      (dc, "/edu/ucar/rap/jrp/images/save.png");
    ImageIcon saveIcon = new ImageIcon(saveImage);
    JMenuItem fileSaveItem = new JMenuItem("Save", saveIcon);
    fileSaveItem.setMnemonic('S');
    fileSaveItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          SysViewDiagram diagram = SysViewDiagram.getInstance();
          try {
            diagram.dumpToFile();
          } catch (IOException ioe) {
            _logger.log
              (Level.WARNING,
               "SysViewFrame.actionPerformed(...) with _fileSave:", ioe);
          }
        }
      });
    _diagramMenu.add(fileSaveItem);

    JMenuItem fileSaveAsItem = new JMenuItem("Save As");
    fileSaveAsItem.setMnemonic('A');
    fileSaveAsItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          String fileName = SysViewDiagram.getInstance().getFileName();
          JFileChooser chooser = new JFileChooser(fileName);
          int state = chooser.showSaveDialog(null);
          File file = chooser.getSelectedFile();
          if (file != null && state == JFileChooser.APPROVE_OPTION) {
            SysViewDiagram diagram = SysViewDiagram.getInstance();
            try {
              diagram.dumpToFile(file.getPath());
            } catch (IOException ioe) {
              _logger.log
                (Level.WARNING,
                 "SysViewFrame.actionPerformed(...) with _fileSaveAs:", ioe);
            }
          }
        }
      });
    _diagramMenu.add(fileSaveAsItem);

  } // addDiagramMenu

  /**
   * Add export menu
   */
  
  private void _addExportMenu() {
    
    _exportMenu = new JMenu("Export", true);
    _exportMenu.setMnemonic('X');
    _menuBar.add(_exportMenu);

    JMenuItem filePrintItem = new JMenuItem("Print");
    filePrintItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
          Printer.getInstance().print(_frame);
          _canvas.setCursor(Cursor.getDefaultCursor());
        }
      });
    _exportMenu.add(filePrintItem);

    JMenuItem fileExportDiagramItem = new JMenuItem("Export diagram");
    fileExportDiagramItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
          Printer.getInstance().export(_frame);
          _canvas.setCursor(Cursor.getDefaultCursor());
        }
      });
    _exportMenu.add(fileExportDiagramItem);

    JMenuItem fileExportAllItem = new JMenuItem("Export all diagrams");
    fileExportAllItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
          Printer.getInstance().exportAll(_frame);
          _canvas.setCursor(Cursor.getDefaultCursor());
        }
      });
    _exportMenu.add(fileExportAllItem);

    JMenuItem fileExportAllHtml = new JMenuItem("Export all with HTML");
    fileExportAllHtml.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
          Printer.getInstance().exportAllPlusHTML(_frame);
          _canvas.setCursor(Cursor.getDefaultCursor());
        }
      });
    _exportMenu.add(fileExportAllHtml);

  }
  
  /**
   * Add edit menu
   */
  private void _addEditMenu() {

    _editMenu = new JMenu("Edit");
    _editMenu.setMnemonic('E');
    _menuBar.add(_editMenu);

    JMenuItem editChangeTitleItem = new JMenuItem("Change Title ...");
    editChangeTitleItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.setLabel();
          _diagram.getFrame().resetNavigationButtons();
          validate();
          // Repaint this diagram's canvas and its parent, if it exists
          repaint();
          if (_diagram.getParent() != null) {
            _diagram.getParent().repaint(true);
          }
        }
      });
    _editMenu.add(editChangeTitleItem);

    JMenuItem editChangeHostsItem = new JMenuItem("Change All Hosts ...");
    editChangeHostsItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.setHosts();
        }
      });
    _editMenu.add(editChangeHostsItem);

    _editMenu.addSeparator();

    JMenuItem editAddProcessItem = new JMenuItem("Add Process ...");
    editAddProcessItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.PROCESS_OBJECT);
        }
      });
    _editMenu.add(editAddProcessItem);

    JMenuItem editAddDatasetItem = new JMenuItem("Add Data Set ...");
    editAddDatasetItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.DATASET_OBJECT);
        }
      });
    _editMenu.add(editAddDatasetItem);

    _editMenu.addSeparator();

    JMenuItem editAddTextBoxItem = new JMenuItem("Add Text Box ...");
    editAddTextBoxItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.TEXTBOX_OBJECT);
        }
      });
    _editMenu.add(editAddTextBoxItem);

    JMenuItem editAddAnnotItem = new JMenuItem("Add Annotation...");
    editAddAnnotItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.ANNOTATION_OBJECT);
        }
      });
    _editMenu.add(editAddAnnotItem);

    JMenuItem editAddFlowLineItem = new JMenuItem("Add Flow Line");
    editAddFlowLineItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.FLOW_LINE_OBJECT);
        }
      });
    _editMenu.add(editAddFlowLineItem);

    JMenuItem editAddPolylineItem = new JMenuItem("Add Polyline");
    editAddPolylineItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.POLYLINE_OBJECT);
        }
      });
    _editMenu.add(editAddPolylineItem);

    JMenuItem editAddDiagramItem = new JMenuItem("Add Sub-diagram");
    editAddDiagramItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          _diagram.addChild(SysViewObject.DIAGRAM_OBJECT);
         }
      });
    _editMenu.add(editAddDiagramItem);

    _editMenu.addSeparator();

    _editShowGridItem = new JCheckBoxMenuItem("Show Grid", true);
    _editShowGridItem.addItemListener(new ItemListener() {
        public void itemStateChanged(ItemEvent event) {
          _diagram.setGridState(_editShowGridItem.getState());
        }
      });
    _editMenu.add(_editShowGridItem);

  }

  /**
   * Add query menu
   */
 
  private void _addQueryMenu() {

    _queryMenu = new JMenu("Query");
    _queryMenu.setMnemonic('U');
    _menuBar.add(_queryMenu);

    JMenuItem queryMappersItem = new JMenuItem("Query Mappers");
    queryMappersItem.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
          SysViewDiagram.getInstance().queryMappers();
        }
      });
    _queryMenu.add(queryMappersItem);
    
  }

  /**
   * Add run mode menu
   */

  private void _addModeMenu() {

    _modeMenu = new JMenu("Run-mode");
    _modeMenu.setMnemonic('M');
    _menuBar.add(_modeMenu);

    JPanel panel = new JPanel(new BorderLayout());
    _modeRunButton = new JRadioButton("Run");
    _modeEditButton = new JRadioButton("Edit");
    panel.add(_modeRunButton, BorderLayout.NORTH);
    panel.add(_modeEditButton, BorderLayout.SOUTH);
    _modeMenu.add(panel);
    
    ButtonGroup group = new ButtonGroup();
    group.add(_modeRunButton);
    group.add(_modeEditButton);

    _modeRunButton.setSelected(false);
    _modeEditButton.setSelected(true);
    
    _modeRunButton.addItemListener(new ItemListener() {
        public void itemStateChanged(ItemEvent event) {
          if (_modeRunButton.isSelected()) {
            SysViewDiagram.getInstance().setMode(SysViewDiagram.RUN_MODE);
          } else {
            SysViewDiagram.getInstance().setMode(SysViewDiagram.EDIT_MODE);
          }
        }
      });
    
  }

  /**
   * Populate the printable area
   */

  private void _populatePrintableArea(DiagramObject diagram) {
    
    GridBagConstraints constraints = new GridBagConstraints();

    _navigationPanel = addNavigationButtons();
    constraints.gridx = 0;
    constraints.gridy = 0;
    constraints.gridheight = 2;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(10,5,0,5);
    _printableArea.add(_navigationPanel, constraints);

    if (_displayLastQueryTime)
    {
      constraints.gridx = 1;
      constraints.gridy = 0;
      constraints.gridheight = 1;
      constraints.anchor = GridBagConstraints.SOUTH;
      constraints.insets = new Insets(10,5,0,5);
      _printableArea.add(_lastQueryTimePanel, constraints);
    }
    
    constraints.gridx = 2;
    constraints.gridy = 0;
    constraints.gridheight = 1;
    constraints.anchor = GridBagConstraints.NORTHEAST;
    constraints.insets = new Insets(10,5,0,10);
    _printableArea.add(_helpButton, constraints);

    _canvas = new SysViewCanvas(diagram);
    constraints.gridx = 0;
    constraints.gridwidth = 3;
    constraints.gridy = 2;
    constraints.fill = GridBagConstraints.BOTH;
    constraints.anchor = GridBagConstraints.CENTER;
    constraints.weightx = 10;
    constraints.weighty = 10;
    _printableArea.add(_canvas, constraints);

  }

  /**
   * Set up the menus, etc. to implement the given mode.
   *
   * @param mode     the running mode to implement.
   *
   * @see edu.ucar.rap.sysview.RUN_MODE
   * @see edu.ucar.rap.sysview.EDIT_MODE
   */
  public void setMenuMode(int mode) {

    switch (mode) {

      case SysViewDiagram.EDIT_MODE: {
        if (_diagramMenu != null) {
          _diagramMenu.setEnabled(true);
        }
        if (_modeEditButton != null) {
          _modeEditButton.setSelected(true);
        }
        if (_editMenu != null) {
          _editMenu.setEnabled(true);
        }
        if (_queryMenu != null) {
          _queryMenu.setEnabled(true);
        }
        break;
      }

      case SysViewDiagram.RUN_MODE: {
        if (_diagramMenu != null) {
          _diagramMenu.setEnabled(false);
        }
        if (_modeRunButton != null) {
          _modeRunButton.setSelected(true);
        }
        if (_editMenu != null) {
          _editMenu.setEnabled(false);
        }
        if (_queryMenu != null) {
          _queryMenu.setEnabled(false);
        }
        break;
      }

    }
  }

  /**
   * Sets the last query time display in the diagram's frame.
   *
   * @param  query_time  The time of the last query.
   */
  public void setLastQueryTime(Date query_time) {

    if (!_displayLastQueryTime)
      return;
    
    // get a calendar initialized to the current datetime
    GregorianCalendar calendar = new GregorianCalendar();
    calendar.setTime(query_time);
    
    // Convert the current date to UTC. (in case it isn't, by default)
    calendar.add(java.util.Calendar.MILLISECOND,
		 -(calendar.get(java.util.Calendar.ZONE_OFFSET) +
		   calendar.get(java.util.Calendar.DST_OFFSET)));
    
    //  Format the date into a string.
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
    String timeString = formatter.format(calendar.getTime());

    _lastQueryTimeLabel.setText(timeString);
    _lastQueryTimeLabel.invalidate();
    _lastQueryTimeLabel.validate();
    _lastQueryTimeLabel.repaint();
    _printableArea.invalidate();
    _printableArea.validate();
    invalidate();
    validate();
    repaint();
  }

  /**
   * Brings up the window in which this frame lives and lays out the components
   * in the frame's canvas. This is required for components to be sized and
   * layed out properly.
   */
  public void display() {
    // show the frame and layout the components
    // super.show();
    setVisible(true);
    _canvas.validate();
    _canvas.repaint();
  }

  /**
   * Displays the parent frame of this sub-frame.
   */
  public abstract void showParent();

  /**
   * Displays the parent frame of this sub-frame with the given name.
   */
  public abstract void showParent(String name);

  /**
   * Shows the Frame of the top level Diagram.
   */
  public abstract void showTopLevel();

  /**
   * Closes all of the sub-frames
   */
  public void closeAllChildren() {
    Enumeration children = _diagram.getChildren();
    while (children.hasMoreElements()) {
      Object obj = children.nextElement();
      if (obj instanceof DiagramObject) {
        ((DiagramObject)obj).getFrame().setVisible(false);
        ((DiagramObject)obj).getFrame().closeAllChildren();
      }
    }
  }

  ////////////////////
  // Access Methods //
  ////////////////////

  /**
   * Returns the canvas into which all SysViewObjects are painted
   *
   * @return  a reference to this frame's SysViewCanvas
   */
  public SysViewCanvas getCanvas() {
    return _canvas;
  }

  /**
   * Returns the diagram who's objects this frame is showing
   *
   * @return  a reference to the DiagramObject represented in this frame
   */
  public DiagramObject getDiagram() {
    return _diagram;
  }

  /**
   * Returns the printable area of this frame for printing or export
   *
   * @return  a Panel containing all relevant printable information
   */
  public JPanel getPrintableArea() {
    return _printableArea;
  }

  /**
   * Returns a vector of the iconButtons for this frame. The buttons are in the
   * order in which they were added to the navigation panel.
   *
   * @return  a Vector of JButton objects
   */
  public Vector getNavigationButtons() {
    Vector vector = new Vector();
    try {
      Component[] components = ((Container)_navigationPanel).getComponents();
      // skip the first component, as it is the label
      for ( int i = 1; i < components.length; i++) {
        if (components[i] instanceof JButton) {
          vector.addElement(components[i]);
        }
      }
    } catch (Throwable t) {
      _logger.log(Level.WARNING, "SysviewFrame.getNavigationButtons", t);
    }

    return vector;
  }

  /**
   * Returns a reference to the help button.
   */
  public JButton getHelpButton() {
    return _helpButton;
  }

  /**
   * Returns the Frame of the top level Diagram.
   *
   * @return  the SysViewMainFrame which is the top level frame
   */
  public abstract SysViewMainFrame getTopLevel();

  /**
   * Gets the iconified/deiconified status of this window
   *
   * @return  true if the window is currently iconified, false otherwise
   */
  public boolean isIconified() {
    return _iconified;
  }

  public void windowActivated(WindowEvent e) {}
  public void windowDeactivated(WindowEvent e) {}
  public void windowOpened(WindowEvent e) {}
  public void windowClosed(WindowEvent e) {
    setVisible(false);
  }
  public abstract void windowClosing(WindowEvent e);
  public void windowIconified(WindowEvent e) {
    _iconified = true;
  }
  public void windowDeiconified(WindowEvent e) {
    _iconified = false;
  }

  // set height and width of window

  public void setHeight(int height) {
    setSize(getWidth(), height);
  }

  public void setWidth(int width) {
    setSize(width, getHeight());
  }

   
}



