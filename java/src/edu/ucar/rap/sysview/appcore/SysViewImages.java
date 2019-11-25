// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.sysview.appcore;

import java.lang.Boolean;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.util.*;
import java.util.logging.*;

import edu.ucar.rap.graphics.GenericComponent;
import edu.ucar.rap.graphics.ImageUtilities;


/**
 * Class for providing icon imaxges for SysView
 *
 * @author Mike Dixon
 */
public class SysViewImages
{

  /**
   * Images - static on the class
   */

  private static Image _mainImage = null;
  private static Image _okImage = null;
  private static Image _impairedImage = null;
  private static Image _disabledImage = null;
  private static Image _downImage = null;
  private static Image _arrowImage = null;

  private static GenericComponent _dummy = new GenericComponent();
  
  /**
   * Get the OK image
   */
  
  public static Image getOk() {
    
    if (_okImage == null) {

      // create image if it does not exist
      
      String okImagePath = "/edu/ucar/rap/sysview/images/diagram_ok.png";
      _okImage = ImageUtilities.downloadImageFromRes(_dummy, okImagePath);
      if (_okImage == null) {
        String msg = "Could not load OK image resource:" + okImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
      
    }
    
    return _okImage;

  }

  /**
   * Get the MAIN image
   */
  
  public static Image getMain() {
    
    if (_mainImage == null) {

      // create image if it does not exist
      
      String mainImagePath = "/edu/ucar/rap/sysview/images/sysview.png";
      _mainImage = ImageUtilities.downloadImageFromRes(_dummy, mainImagePath);
      if (_mainImage == null) {
        String msg = "Could not load MAIN image resource:" + mainImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
      
    }
    
    return _mainImage;

  }

  /**
   * Get the DOWN image
   */
  
  public static Image getDown() {
    
    if (_downImage == null) {

      // create image if it does not exist
      
      String downImagePath = "/edu/ucar/rap/sysview/images/diagram_down.png";
      _downImage = ImageUtilities.downloadImageFromRes(_dummy, downImagePath);
      if (_downImage == null) {
        String msg = "Could not load DOWN image resource:" + downImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
    }
    
    return _downImage;

  }

  
  /**
   * Get the DISABLED image
   */
  
  public static Image getDisabled() {
    
    if (_disabledImage == null) {

      // create image if it does not exist
      
      String disabledImagePath =
        "/edu/ucar/rap/sysview/images/diagram_disabled.png";
      _disabledImage =
        ImageUtilities.downloadImageFromRes(_dummy, disabledImagePath);
      if (_disabledImage == null) {
        String msg = "Could not load DISABLED image resource:"
          + disabledImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
    }
    
    return _disabledImage;

  }

  /**
   * Get the IMPAIRED image
   */
  
  public static Image getImpaired() {
    
    if (_impairedImage == null) {

      // create image if it does not exist
      
      String impairedImagePath =
        "/edu/ucar/rap/sysview/images/diagram_impaired.png";
      _impairedImage =
        ImageUtilities.downloadImageFromRes(_dummy, impairedImagePath);
      if (_impairedImage == null) {
        String msg = "Could not load IMPAIRED image resource:" +
          impairedImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
    }
    
    return _impairedImage;

  }

  /**
   * Get the ARROW image
   */
  
  public static Image getArrow() {
    
    if (_arrowImage == null) {

      // create image if it does not exist
      
      String arrowImagePath = "/edu/ucar/rap/sysview/images/arrow.png";
      _arrowImage =
        ImageUtilities.downloadImageFromRes(_dummy, arrowImagePath);
      if (_arrowImage == null) {
        String msg = "Could not load ARROW image resource:" + arrowImagePath
          + ". Verify that the full image path is located in"
          + " a subdirectory of the java CLASSPATH.";
        Logger logger = Logger.getLogger(DiagramObject.class.getName());
        logger.warning(msg);
      }
    }
    
    return _arrowImage;

  }

}
