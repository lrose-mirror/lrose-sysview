// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * Clipboard
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Point;

import java.util.Enumeration;

/**
 * Class containing a SysView object to be used as a clipboard.
 *
 * @author Arnaud Dumont
 *
 * @see edu.ucar.rap.sysview.AnnotationObject
 * @see edu.ucar.rap.sysview.DiagramObject
 * @see edu.ucar.rap.sysview.FlowLineObject
 * @see edu.ucar.rap.sysview.PolylineObject
 * @see edu.ucar.rap.sysview.ProcessObject
 */
public class Clipboard {

  /////////////////////
  // Private members //
  /////////////////////

  /**
   * The singleton Clipboard object.
   */

  private static Clipboard _singleton;
  
  /**
   * The clipboard's virtual diagram.
   */

  private DiagramObject _clipboard;

  /** 
   * The top DiagramObject of the SysView workspace
   */

  private DiagramObject _topDiagram;

  //////////////////
  // Constructors //
  //////////////////

  /**
   * Constructor
   * 
   */
  protected Clipboard(DiagramObject topDiagram) {
    // Save a reference to the workspace diagram
    this._topDiagram = topDiagram;

    // Create the clipboard diagram
    _clipboard = new DiagramObject(_topDiagram);
  }

  /**
   * Retrieves the singleton Clipboard object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @return   the singleton Clipboard object.
   */
  public static Clipboard makeInstance(DiagramObject diagram) {
    if (_singleton == null) {
      _singleton = new Clipboard(diagram);
    }
    
    return _singleton;
  }  

  /////////////////////
  // Utility methods //
  /////////////////////

  /**
   * Repaints all of the objects, including sub-diagrams, for the 
   * diagram.
   */
  // APD
  //  public void repaint() {
  //    _topDiagram.repaintAll(true);
  //  }
  
  /**
   * Clears all of the current objects out of the object list.
   */
  public void clear() {
    _clipboard.removeAllChildren();
  }

  //////////////////
  // Copy Methods //
  //////////////////

  /**
   * Copies an object on to the clipboard
   *
   * @param  object  the SysViewObject to copy
   */
  public void copy(SysViewObject object) {
    // copy the object
    SysViewObject copy = object.copy(); 

    // clear the clipboard
    _clipboard.removeAllChildren();

    // put it on the clipboard
    _clipboard.addChild(copy);
  }

  ///////////////////
  // Paste Methods //
  ///////////////////

  /**
   * Pastes a single item, previously copied to the clipboard,
   * to the workspace.
   * @param workspace    diagram into which to paste
   * @param location     the location at which to paste 
   */
  public void paste(DiagramObject workspace, Point location) {
    Enumeration clipboardObjects = _clipboard.getChildren();

    if(!clipboardObjects.hasMoreElements()) {
      // nothing to paste
      System.err.println("Nothing to paste!");
      return;
    }

    // get the object from the clipboard
    SysViewObject object = (SysViewObject)clipboardObjects.nextElement();

    // make a copy of the object at the new specified location
    object.setLocation(location);
    SysViewObject copy = object.copy();

    // remove the copy's popup menu from the old parent canvas (where it gets
    // placed by default during the copy() procedure).
    copy.removePopup();

    // add the copy to the workspace
    copy.setParent(workspace);
    workspace.addChild(copy);

    // reassign the popup menu to the new workspace
    copy.addPopup();
  }
				   
  ////////////////////
  // Access methods //
  ////////////////////

  /**
   * Retrieves the singleton Clipboard object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @return   the singleton Clipboard object.
   */
  public static Clipboard getInstance() {
    if (_singleton == null) {
      System.err.println("No Clipboard Instance has yet been created.");
      System.exit(0);
    }
    
    return _singleton;
  }  

}







