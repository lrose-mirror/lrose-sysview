// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 15:58:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.procview;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;

import java.io.IOException;

import java.net.UnknownHostException;

import java.util.Date;

import edu.ucar.rap.util118.ProcmapInfoList;
import edu.ucar.rap.util118.ServmapInfoList;


/********************************************************************
 * Class maintaining a list of Procview objects.
 *
 * @author Nancy Rehak
 *
 * @see edu.ucar.rap.procview.AnnotationObject
 * @see edu.ucar.rap.procview.DiagramObject
 * @see edu.ucar.rap.procview.FlowLineObject
 * @see edu.ucar.rap.procview.PolylineObject
 * @see edu.ucar.rap.procview.ProcessObject
 * @see edu.ucar.rap.procview.ServerObject
 */

public class ProcviewDiagram
{
  //////////////////////
  // Public constants //
  //////////////////////

  /**
   * Running modes.
   */

  public static final int RUN_MODE = 50;
  public static final int EDIT_MODE = 51;
  

  /////////////////////
  // Private members //
  /////////////////////

  /**
   * The singleton ProcviewDiagram object.
   */

  private static ProcviewDiagram _singleton;
  
  /**
   * The current running mode.
   *
   * @see edu.ucar.rap.procview.ProcviewDiagram#RUN_MODE
   * @see edu.ucar.rap.procview.ProcviewDiagram#EDIT_MODE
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

  private String _procviewFile;

  /**
   * The timer used for querying the process mapper and the server
   * mapper.
   */

  private ProcviewQueryTimer _timer = null;
  
  /**
   * Last time the mappers were queried.
   */

  private Date _lastQueryTime;
  
  /**
   * Flag indicating whether the user is allowed to edit the diagram.
   */

  private boolean _diagramEditable = true;
  

  //////////////////
  // Constructors //
  //////////////////

  /*******************************
   * Constructor
   *
   * @param default_title      default instance for the diagram, the
   *                             user can change this.
   */

  protected ProcviewDiagram(String default_title)
  {
    // Save the needed information

//    _instance = default_title;
    
    // Set the default diagram file name

    _procviewFile = "diagram.out";

    // Create the diagram

    _diagram = new DiagramObject((ProcviewObject)null);

    setMode(EDIT_MODE);
    
  }


  /////////////////////
  // Utility methods //
  /////////////////////

  /*******************************
   * Loads the diagram information from the given filename.
   */

  public void loadFromFile(String diagram_file) throws IOException
  {
    // Save the input file name for later output

    _procviewFile = diagram_file;

    _diagram.loadFromFile(diagram_file);
  }
  

  /**************************
   * Dumps the current list state to the current output file.
   *
   * @exception IOException
   *                   if any I/O errors occur while writing the output
   *                     file.
   */

  public void dumpToFile() throws IOException
  {
    dumpToFile(_procviewFile);
  }  // end of dumpToFile()


  /**************************
   * Dumps the current list state to the given output file.
   *
   * @param filename   output file name.
   *
   * @exception IOException
   *                   if any I/O errors occur while writing the output
   *                     file.
   */

  public void dumpToFile(String filename) throws IOException
  {
    _procviewFile = filename;

    _diagram.dumpToFile(filename);
  }  // end of dumpToFile()


  /*******************************
   * Clears all of the current objects out of the object list.
   */

  public void clear()
  {
    _diagram.removeAllChildren();
  }


  /********************************
   * Deletes the indicated object from the object list.
   *
   * @param object       object to delete from the list.
   */

  public void deleteObject(ProcviewObject object)
  {
    _diagram.removeChild(object);
  }


  /********************************
   * Finds the object in the Procview object lists which contains
   * the given point.  If several objects contain the point, returns
   * the one whose location is closest to the given point.
   *
   * @param pt        point used in the search.
   *
   * @return          the closest ProcviewObject object which contains
   *                    the given point, or null if no object contains
   *                    the point.
   */

  public ProcviewObject findObject(Point pt)
  {
    return _diagram.findChild(pt);
  }


  /*******************************
   * Looks through the Procview object list and returns the object
   * whose location is closest to the given point.
   *
   * @param pt      point used in the search
   *
   * @return        the closest ProcviewObject object, or null if
   *                  there are no objects in the list.
   */

  public ProcviewObject findClosestObject(Point pt)
  {
    return _diagram.findClosestChild(pt);
  }  // end of findClosestObject()


  /****************************
   * Repaints all of the objects, including sub-diagrams, for the 
   * diagram.
   */

  public void repaint()
  {
    _diagram.repaintAll(true);
  }
  

  ///////////////////
  // Query Methods //
  ///////////////////

  /*********************************
   * Query the process mapper and the server mapper to get the
   * current status for all of the processes and servers in the list.
   */

  public void queryMappers()
  {
    // Query the server mapper

    queryServmap();

    // Query the process mapper

    queryProcmap();

  }


  /*********************************
   * Query the the server mapper to get the current status for all
   * of the servers in the list.
   */

  public void queryServmap()
  {
    ServmapInfoList info_list = new ServmapInfoList();

    try
    {
      // Load the info list

      info_list.load();

      _lastQueryTime = new Date();
    
    }
    catch (UnknownHostException e)
    {
      System.err.println(e);

      info_list = null;
    }
    catch (IOException e)
    {
      System.err.println(e);

      info_list = null;
    }

    // Update the diagram information

    updateStatus(info_list);
  }


  /*********************************
   * Query the the process mapper to get the current status for all
   * of the processes in the list.
   */

  public void queryProcmap()
  {
    ProcmapInfoList info_list = new ProcmapInfoList();

    try
    {
      // Load the info list

      info_list.load();

      _lastQueryTime = new Date();
    
    }
    catch (UnknownHostException e)
    {
      System.err.println(e);

      info_list = null;
    }
    catch (IOException e)
    {
      System.err.println(e);

      info_list = null;
    }

    // Update the diagram information

    updateStatus(info_list);
  }


  /*******************************
   * Update the current status of the list objects based on information
   * received from a status source.
   *
   * @param status_info   status information received from a status
   *                        source.
   */

  public void updateStatus(Object status_info)
  {
    _diagram.updateStatus(status_info);
  }  // end of updateStatus()


  /**************************
   * Returns the current dimensions of the canvas.  The returned
   * size will never be less than 300 by 300.
   *
   * @return      the current canvas dimensions.
   */

  public Dimension getDimensions()
  {
    return _diagram.getDimensions();
  }


  ///////////////////
  // Timer methods //
  ///////////////////

  public void startQuerying()
  {
    _timer =
      new ProcviewQueryTimer(this,
			     Thread.NORM_PRIORITY - 2,
			     Integer.getInteger("rap.procview.sleep_secs",
						5).intValue());
    
    _timer.start();
  }
  
  public void stopQuerying()
  {
    if (_timer != null)
    {
      _timer.stop();
      
      _timer = null;
    }
  }
  
				   
  ////////////////////
  // Access methods //
  ////////////////////

  /********************************
   * Retrieves the singleton ProcviewDiagram object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @return   the singleton ProcviewDiagram object.
   */

  public static ProcviewDiagram getInstance()
  {
    if (_singleton == null)
    {
      _singleton = new ProcviewDiagram("Procview");

    }
    
    return _singleton;
  }
  

  /********************************
   * Retrieves a string representing the last time the mappers were
   * queried.
   *
   * @return   the last time the mappers were queried.
   */

  public Date getLastQueryTime()
  {
    return _lastQueryTime;
  }
  

  /********************************
   * Sets the current running mode of the diagram.
   *
   * @param mode      the new running mode for the diagram.
   *
   * @see edu.ucar.rap.procview.ProcviewDiagram#RUN_MODE
   * @see edu.ucar.rap.procview.ProcviewDiagram#EDIT_MODE
   */

  public void setMode(int mode)
  {
    // Save the mode

    _mode = mode;

    // Set the mode of the diagram

    _diagram.setMode(_mode);
    
    // Handle mode specific processing

    switch (_mode)
    {
    case RUN_MODE :
      startQuerying();
      break;
      
    case EDIT_MODE :
      stopQuerying();
      break;
    }
    
  }
  

}  // end of class ProcviewDiagram
