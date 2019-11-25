// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysViewDiagram
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.*;
import java.io.*;

import java.util.Vector;
import java.util.logging.*;

import edu.ucar.rap.sysview.params.Parameters;


/**
 * Class maintaining a list of SysView objects.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.sysview.AnnotationObject
 * @see edu.ucar.rap.sysview.DiagramObject
 * @see edu.ucar.rap.sysview.FlowLineObject
 * @see edu.ucar.rap.sysview.PolylineObject
 * @see edu.ucar.rap.sysview.ProcessObject
 */
public class SysViewDiagram {

  /////////////////////
  // Private members //
  /////////////////////

  /**
   * The SysView software release version
   */
  private static String _version = "";

  /**
   * The singleton SysViewDiagram object.
   */
  private static SysViewDiagram _singleton;

  /**
   * The logger for the class
   */
  private static Logger _logger =
    Logger.getLogger(SysViewDiagram.class.getName());

  /**
   * The current running mode.
   *
   * @see edu.ucar.rap.sysview.SysViewDiagram#RUN_MODE
   * @see edu.ucar.rap.sysview.SysViewDiagram#EDIT_MODE
   */
  private int _mode;

  /**
   * The main diagram.
   */
  private DiagramObject _diagram;

  /**
   * File name to use for saving diagram state if no file name
   * is specified.
   */
  private String _diagramFileName = "diagram.out";

  /**
   * The timer used for querying the process mapper and the data
   * mapper.
   */
  private SysViewQueryTimer _timer = null;

  /**
   * The clock thread used for automatic dumping of the diagrams
   */
  private ClockThread _autoDumpClockThread = null;

  /**
   * The clock thread used for automatic saving of the diagrams in edit mode
   */
  private ClockThread _autoSaveClockThread = null;

  /**
    * The procmap reg thread used for registration with procmap if
    * the auto-dump option is not active
    */
  private ClockThread _procmapRegThread = null;

  /**
   * Flag indicating whether the user is allowed to edit the diagram.
   */
  private boolean _diagramEditable = true;

  /**
   * Flag indicating whether to read xml file instead of old-style Diagram file
   */
  private boolean readXMLDiagram  = true;

  /**
   * Flag indicating whether to run once and exit
   */
  private boolean runOnceAndExit  = false;

  //////////////////////
  // Public constants //
  //////////////////////

  /**
   * Running modes.
   */

  public static final int RUN_MODE = 50;
  public static final int EDIT_MODE = 51;

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Constructor
   */
  private SysViewDiagram() {

    // Create the top-level diagram
    _diagram = new DiagramObject(null);
    _diagram.getFrame().display();

    // Create the Clipboard and Printer
    Clipboard.makeInstance(_diagram);
    Printer.makeInstance();

    setMode(EDIT_MODE);

  }

  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Get the name of the SysView file
   */
  public String getFileName() {
    return _diagramFileName;
  }

  /**
   * Loads the diagram information from the given filename.
   */
  public void loadFromFile(String diagram_file) throws IOException {

    // Save the input file name for later

    _diagramFileName = diagram_file;

    _diagram.loadFromFile(diagram_file);
    _diagram.getFrame().resetNavigationButtons();
    _diagram.show();

    _diagram.getFrame().closeAllChildren();
  }

  /**
   * Dumps the current list state to the current output file.
   *
   * @exception IOException
   *                   if any I/O errors occur while writing the output
   *                     file.
   */
  public void dumpToFile() throws IOException {
    dumpToFile(_diagramFileName);
  }  // end of dumpToFile()

  /**
   * Dumps the current list state to the given output file.
   *
   * @param filename   output file name.
   *
   * @exception IOException
   *                   if any I/O errors occur while writing the output
   *                     file.
   */
  public void dumpToFile(String filename) throws IOException {
    _diagramFileName = filename;
    _diagram.dumpToFile(filename);
  }

  /**
   * Clears all of the current objects out of the object list.
   */
  public void clear() {
    _diagram.removeAllChildren();
  }

  /**
   * Deletes the indicated object from the object list.
   *
   * @param object       object to delete from the list.
   */
  public void deleteObject(SysViewObject object) {
    _diagram.removeChild(object);
  }

  /**
   * Finds the object in the SysView object lists which contains
   * the given point.  If several objects contain the point, returns
   * the one whose location is closest to the given point.
   *
   * @param pt        point used in the search.
   *
   * @return          the closest SysViewObject object which contains
   *                    the given point, or null if no object contains
   *                    the point.
   */
  public SysViewObject findObject(Point pt) {
    return _diagram.findChild(pt);
  }

  /**
   * Looks through the SysView object list and returns the object
   * whose location is closest to the given point.
   *
   * @param pt      point used in the search
   *
   * @return        the closest SysViewObject object, or null if
   *                  there are no objects in the list.
   */
  public SysViewObject findClosestObject(Point pt) {
    return _diagram.findClosestChild(pt);
  }  // end of findClosestObject()

  ///////////////////
  // Query Methods //
  ///////////////////

  /**
   * Query the process mapper and the data mapper to get the
   * current status for all of the processes and data sets in the list.
   */
  public void queryMappers() {
    _diagram.setAllCursors(Cursor.WAIT_CURSOR);
    _diagram.updateStatus();
    _diagram.repaintAll(true);
    _diagram.setAllCursors(Cursor.DEFAULT_CURSOR);
  }

  /**
   * Returns the current dimensions of the canvas.  The returned
   * size will never be less than 300 by 300.
   *
   * @return      the current canvas dimensions.
   */
  public Dimension getDimensions() {
    return _diagram.getDimensions();
  }

  ///////////////////
  // Timer methods //
  ///////////////////

  /**
   * Stops all currently executing threads.
   */
  public void stopAllThreads() {
    stopQuerying();
    stopAutoDump();
    ProcmapReg.getInstance().unregister();

  }

  /**
   * Starts the querying thread
   */
  public void startQuerying() {

    if (Parameters.getInstance().debug.getValue()) {
      System.out.println("Creating new SysViewQueryTimer thread: ");
    }

    if (_timer == null)
    {
    _timer =
      new SysViewQueryTimer(this,
			     Thread.NORM_PRIORITY - 2,
			//     Integer.getInteger("rap.sysview.sleep_secs",
				//		60).intValue()
        Parameters.getInstance().queryInterval.getValue()
      );

    _timer.start();
    }
  }

  /**
   * Stops the querying thread
   */
  public void stopQuerying() {
    if (_timer != null)
    {
      System.out.println("Killing a SysViewQueryTimer thread");

      _timer.setExit(true);
     
    }
     _timer = null;
  }

  /**
   * Perform the autodump.
   *
   * @param  diagram       DiagramObject to export to file
   * @param  directory     directory File into which to place the file
   * @param  HTMLtemplate  File to use as a the HTML template
   */
  public void autoDump(DiagramObject diagram, File directory, File HTMLTemplate)
  {
    if (_mode == RUN_MODE) {
      Printer.getInstance().exportAllPlusHTML(diagram, directory, HTMLTemplate);
    }
  }

  /**
   * Perform the auto save.
   *
   * @param  diagram       DiagramObject to save
   */
  public void autoSave(DiagramObject diagram) throws IOException
  {
    if (_mode != EDIT_MODE) {
      return;
    }
    String backupName = _diagramFileName + ".bak";
    if (Parameters.getInstance().debug.getValue()) {
      System.out.println("Saving diagram to backup file: " + backupName);
    }
    _diagram.dumpToFile(backupName);
  }

  /**
   * Sets the autodump thread based on the properties
   * @param  type  a String indicating the type of automatic dump
   */
  public void startAutoDump(String type) {

    if (_autoDumpClockThread != null) {
      _autoDumpClockThread.setDone();
    }

    if (type.equals("html")) {
      File directory;
      File template;
      StreamTokenizer tokenizer;
      int token, minutes;
      Vector clockTimes = new Vector();
      Parameters p = Parameters.getInstance();

      directory = p.autodump.outdir.getValue();
      template = p.autodump.template.getValue();
      String times;
      int dumpInterval = p.autodump.dumpInterval.getValue();

      if (directory == null) {
      String msg = "Directory for autodump is null!";
      _logger.log(Level.SEVERE, msg);
        return;
      }
      if (template == null) {
        String msg = "HTML template for autodump is null!";
        _logger.log(Level.SEVERE, msg);
        return;
      }

      if (!directory.isDirectory()) {
        if ( !directory.mkdir() ) {
          String msg ="Could not create autodump directory: " + directory;
          _logger.log(Level.SEVERE, msg);
          return;
        }
      }
      if (!template.isFile()) {
        String msg = template.toString() + " is not a file!";
        _logger.log(Level.SEVERE, msg);
        return;
      }

      // load up vector of dump times per hour
      for(minutes = 0; minutes < 60; minutes+=dumpInterval) {
        clockTimes.addElement(minutes);
      }
      
      if( runOnceAndExit )
      {
        _diagram.setMode(RUN_MODE);
        queryMappers();
          Printer.getInstance().exportAllPlusHTML( _diagram, directory, template );
          System.exit(0);
      }
      else
      {
        // Set up the ClockThread
        Object args[] = {_diagram, directory, template};
        _autoDumpClockThread = new ClockThread(this, "autoDump", args,
                                               clockTimes);
        _autoDumpClockThread.start();
      }
    }
  }

  /**
   * Kills the autodump ClockThread
   * @return true if thread was killed, false if there was no thread
   */
  public boolean stopAutoDump() {
    if (_autoDumpClockThread != null && _autoDumpClockThread.isAlive()) {
      _autoDumpClockThread.setDone();
      return true;
    } else {
      return false;
    }
  }

  /**
   * Starts the autosave thread
   */
  public void startAutoSave() {

    if (_autoSaveClockThread != null) {
      _autoSaveClockThread.setDone();
    }

    File directory;
    File template;
    StreamTokenizer tokenizer;
    int token, minutes;

    Parameters p = Parameters.getInstance();
    Vector clockTimes = new Vector();
    
    String times;
    int saveInterval = p.autoSaveInterval.getValue();
    
    // load up vector of dump times per hour
    for(minutes = 0; minutes < 60; minutes += saveInterval) {
      clockTimes.addElement(minutes);
    }

    // Set up the ClockThread
    Object args[] = { _diagram };
    _autoSaveClockThread = new ClockThread(this, "autoSave", args,
                                           clockTimes);
    _autoSaveClockThread.start();

  }

  /**
   * Kills the autosave ClockThread
   * @return true if thread was killed, false if there was no thread
   */
  public boolean stopAutoSave() {
    if (_autoSaveClockThread != null && _autoSaveClockThread.isAlive()) {
      _autoSaveClockThread.setDone();
      return true;
    } else {
      return false;
    }
  }

  /**
   * Start procmap reg thread
   */
  public void startProcmapReg() {
    
    if (_procmapRegThread != null) {
      _procmapRegThread.setDone();
    }
    
    // set up times
    // The times are really not that important
    
    Vector clockTimes = new Vector();
    for (int ii = 0; ii < 59; ii++) {
      clockTimes.addElement(new Integer(ii));
    }
    
    // Set up the thread
    Object args[] = {_diagram};
    _procmapRegThread = new ClockThread(this, "procmapReg", args,
					clockTimes);
    _procmapRegThread.start();
    
  }

  /**
   * Kill the autodump ClockThread
   * @return true if thread was killed, false if there was no thread
   */
  public void stopProcmapReg() {
    if (_procmapRegThread != null && _procmapRegThread.isAlive()) {
      _procmapRegThread.setDone();
    }
  }

  /**
   * reg with procmap
   *
   * @param  diagram       DiagramObject to export to file
   * @param  directory     directory File into which to place the file
   * @param  HTMLtemplate  File to use as a the HTML template
   */
  public void procmapReg( DiagramObject diagram)
  {
    ProcmapReg.getInstance().autoRegister("Registering");
  }
  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Retrieves the singleton SysViewDiagram object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @param version   the String representing the version number to display
   *
   * @return   the singleton SysViewDiagram object.
   */
  public static SysViewDiagram getInstance() {
    if (_singleton == null)
    {
      _singleton = new SysViewDiagram();
    }

    return _singleton;
  }

  /**
   * Sets the software version number.
   *
   * @param version  the String representation of the version number
   */
  public static void setVersion(String version) {
    _version = version;
  }

  /**
   * Gets the software version number.
   *
   * @return the String representation of the version number
   */
  public static String getVersion() {
    return _version;
  }

  /**
   * Sets the current running mode of the diagram.
   *
   * @param mode      the new running mode for the diagram.
   *
   * @see edu.ucar.rap.sysview.SysViewDiagram#RUN_MODE
   * @see edu.ucar.rap.sysview.SysViewDiagram#EDIT_MODE
   */
  public void setMode(int mode) {


    // Handle mode specific processing
    if (mode != _mode)
    {
      switch (mode) {
        case RUN_MODE:
          startQuerying();
          break;

        case EDIT_MODE:
         stopQuerying();
          break;
      }
    }

    // Save the mode
    _mode = mode;

    // Set the mode of the diagram
    _diagram.setMode(_mode);

  }

  /**
   * Get the mode
   */
  public int getMode() {
    return _mode;
  }

  /**
   * Set the query strategy
   */
  /**
   * Set the kind of Diagram file to read - XML or the old way?
   */
   public void setDiagramRead(boolean useXML)
   {
     readXMLDiagram = useXML;
   }

   public boolean getDiagramRead()
   {
     return readXMLDiagram;
   }

   /**
    * Set the exit value to use
    */
    public void setExitValue(boolean runOnce_flag)
    {
      runOnceAndExit = runOnce_flag;
    }

    public boolean getExitValue()
    {
      return runOnceAndExit;
   }
  /**
   * Set the editability of the diagram
   *
   * @param editable 	true/false
   */
  public void editable(boolean editFlag) {
    _diagramEditable = editFlag;

    if (!editFlag)
    {
      setMode(RUN_MODE);
    }
  }

  public boolean editable()
  {
    return _diagramEditable;
  }

}








