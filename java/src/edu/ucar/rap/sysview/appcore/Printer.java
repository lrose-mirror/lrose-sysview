// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:19:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * Printer
 *
 * Version 2.0
 *
 * 11 Oct 2002
 */

package edu.ucar.rap.sysview.appcore;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.awt.*;
import javax.swing.*;
import java.awt.image.BufferedImage;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Enumeration;
import java.util.SimpleTimeZone;

import java.util.logging.*;

import java.io.*;

import java.net.URLEncoder;

import java.text.SimpleDateFormat;

import com.sun.media.jai.codec.*;
import com.sun.media.jai.codecimpl.*;

import edu.ucar.rap.sysview.params.Parameters;

/**
 * Printer is a Singleton class for handling all printing
 * and graphic exporting of SysView diagrams
 *
 * @version     1.0 6 Jan 2001
 * @author      Arnaud Dumont
 */
public class Printer {

  /*
   * File type extensions
   */
  private static final String FILE_PNG = "png";
  private static final String FILE_GIF = "gif";
  private static final String FILE_JPEG = "jpg";
  private static final String FILE_SUN = "ras";
  private static final String FILE_XBM = "xbm";
  private static final String FILE_PSD = "psd";
  private static final String FILE_HTML = "html";
  private Object[] _graphicFileTypes = { FILE_PNG, FILE_JPEG, FILE_SUN,
                                         FILE_XBM, FILE_PSD };
  private String _saveFileType = FILE_PNG;
  private String _loadFileType = FILE_PNG;

  private static Logger _logger = Logger.getLogger(Printer.class.getName());

  /*
   * The singleton Printer object.
   */
  private static Printer _singleton;

  /**
   * No argument constructor.
   */
  protected Printer() {}

  /**
   * Retrieves the singleton Printer object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @return   the singleton Printer object.
   */
  public static Printer makeInstance() {
    if (_singleton == null) {
      _singleton = new Printer();
    }

    return _singleton;
  }

  /**
   * Retrieves the singleton Printer object.  If the object
   * hasn't been constructed yet, it is constructed here.
   *
   * @return   the singleton Printer object.
   */
  public static Printer getInstance() {
    if (_singleton == null) {
      String msg = "No Printer Instance has yet been created.";
      _logger.severe(msg);
    }

    return _singleton;
  }

  /**
   * Brings up a print menu for the user, then prints the specified Frame's
   * contents to this printer.
   *
   * @param  frame The SysViewFrame who's content to print
   */
  public void print(SysViewFrame frame) {
    // Display the print dialog box for the user.
    PrintJob job = frame.getToolkit().getPrintJob(frame, frame.getTitle(),
                                                  null);

    // See if the user cancelled the print job
    if (job == null) {
      return;
    }

    // Now get the printing graphics object
    Graphics print_graphics = job.getGraphics();

    // Check for any errors.  This should NEVER be null.
    if (print_graphics == null) {
      String msg = "getGraphics() returned null graphics object for printing.  Something is VERY WRONG!";
      _logger.severe(msg);
      return;
    } else {
      // Now send the contents of the printable area to the printer
      try {
        Rectangle clip = print_graphics.getClipBounds();
        frame.getCanvas().doLayout();
        paintAll(frame.getPrintableArea(), print_graphics);
      } finally {
        print_graphics.dispose();
      }
    }
    job.end();
  }

  /**
   * Prompts the user for a graphic file format and filename, then exports
   * the printable area of the Frame to this file.
   *
   * @param  frame  the Frame to export to file
   */
  public void export(SysViewFrame frame) {

    SysViewCanvas canvas = frame.getCanvas();
    DiagramObject diagram = frame.getDiagram();
    File file;
    Image image;

    // Bring up a dialog boxes for chosing filetype and filename
    if (!getFileTypeFromUsr(frame, FileDialog.SAVE)) {
      return;
    }
    if ((file = getFileFromUsr(frame, FileDialog.SAVE,
                               "Export " + frame.getTitle()
                               + " to " + _saveFileType + " as:")) == null) {
      return;
    }

    // set the hourglass cursor
    canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));

    // Get an image of the printable area and draw it into a BufferedImage
    image = getImage(diagram);
    BufferedImage image2 = new BufferedImage( image.getWidth(null),
                                              image.getHeight(null), 
                                              BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = image2.createGraphics();
    g2.drawImage(image, null, null);

    // Save the image to a file
    try {
      OutputStream output = 
        new BufferedOutputStream( new FileOutputStream(file.toString() ) );
      ImageEncoder encoder = ImageCodec.createImageEncoder("PNG", output, null);
      encoder.encode(image2);
      output.close();
    } catch ( Exception e ) {
      _logger.log(Level.WARNING,  "Printer.export : Can't write png", e );
    }

    // reset the cursor
    canvas.setCursor(Cursor.getDefaultCursor());
  }

  /**
   * Prompts the user for a graphic file format and filename, then exports
   * the printable areas of all Frames to files.
   *
   * @param  frame  the Frame in which the user invoked the command
   */
  public void exportAll(SysViewFrame frame) {
    ProcmapReg.getInstance().autoRegister("exportAll");

    SysViewCanvas canvas = frame.getCanvas();
    DiagramObject topDiagram = frame.getTopLevel().getDiagram();
    File directory;

    // Get the file type and directory
    if (!getFileTypeFromUsr(frame, FileDialog.SAVE)) {
      return;
    }
    if ((directory = getDirFromUsr(frame, FileDialog.SAVE,
                                   "Export all to directory:")) == null) {
      return;
    }

    // Set the hourglass cursor and ecursively export all subdiagrams.
    canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
    exportRecursive(topDiagram, directory, null);
    canvas.setCursor(Cursor.getDefaultCursor());
  }

  /**
   * Prompts the user for a graphic file format, output filename, and HTML
   * template file, then exports the printable areas of all Frames to files
   * and creates similarly named html files with built in hyperlinks.
   *
   * @param  frame  the Frame in which the user invoked the command
   */
  public void exportAllPlusHTML(SysViewFrame frame) {

    ProcmapReg.getInstance().autoRegister("exportAllPlusHTML");

    SysViewCanvas canvas = frame.getCanvas();
    DiagramObject topDiagram = frame.getTopLevel().getDiagram();
    File directory;
    File template;

    // Get the file type, directory, and html template
    if (!getFileTypeFromUsr(frame, FileDialog.SAVE)) {
      return;
    }
    if ((directory = getDirFromUsr(frame, FileDialog.SAVE,
                                   "Export all to directory:")) == null) {
      return;
    }
    if ((template = getFileFromUsr(frame, FileDialog.LOAD,
                                   "HTML template to use:")) == null) {
      return;
    }

    // Set the hourglass cursor and recursively export all subdiagrams.
    canvas.setCursor(new Cursor(Cursor.WAIT_CURSOR));
    exportRecursive(topDiagram, directory, template);
    canvas.setCursor(Cursor.getDefaultCursor());
  }

  /**
   * Recursively exports DiagramObjects and their children to graphic files
   * of the given type in a subdirectory of the given directory. This version
   * of the method defaults to a PNG export in a subdirectory stamped with the
   * current time's stamp.
   *
   * @param  diagram       DiagramObject to export to file
   * @param  directory     directory File into which to place the file
   * @param  HTMLTemplate  File to use as a the HTML template
   */
  public void exportAllPlusHTML(DiagramObject diagram, File directory,
                                File HTMLTemplate) {

    ProcmapReg.getInstance().autoRegister("exportAllPlusHTML");

    Parameters p = Parameters.getInstance();

      // compute time for saving data - backtrack to last even minute

    SimpleTimeZone tz = new SimpleTimeZone(0, "UTC");
    Calendar cal = Calendar.getInstance(tz);
    long utime = cal.getTime().getTime() / 1000;
    int year = cal.get(Calendar.YEAR);
    int month = cal.get(Calendar.MONTH) + 1;
    int day = cal.get(Calendar.DAY_OF_MONTH);
    int hour = cal.get(Calendar.HOUR_OF_DAY);
    int min = cal.get(Calendar.MINUTE);
    int sec = 0;

    String timeStr = new
      String( NFormat.i4.format(year) +
             NFormat.i2.format(month) +
             NFormat.i2.format(day) +
             NFormat.i2.format(hour) +
             NFormat.i2.format(min) +
             NFormat.i2.format(sec));


    //Float arrowhead_angle = new Float(p.flowline.arrowHeadAngle.getValue());
    // See if a dated subdirectory is required
    String dateDir = "";
    Boolean makeDated = p.autodump.dated.getValue(); //System.getProperty("rap.sysview.autodump_dated", "false");
    if (makeDated) {
      dateDir = timeStr;
    }

    // create a directory for the output
    File subdirectory = new File(directory + File.separator + dateDir);
    if (!subdirectory.isDirectory()) {
      try {
        if ( !subdirectory.mkdir() ) {
          String msg = "Could not create directory: " + subdirectory;
          _logger.severe(msg);
          return;
        }
      } catch (SecurityException se) {
        _logger.severe("Permission denied when trying to make directory " 
                  + subdirectory + "!");
        return;
      }
    }

    // export the diagrams to the new directory
    if (exportRecursive(diagram, subdirectory, HTMLTemplate)) {
      return;
    }
    subdirectory = null;

    // if we have dated subdirectories, update the latest data info file,
    // keeping 5 previous dirs

    if (!dateDir.equals("")) {
      String newCurrFile = dateDir + File.separator + diagram.getLabel();
      updateLatestDataInfo(directory, newCurrFile, ".html",
                           utime, year, month, day, hour, min, sec);
    }
  }

  /**
   * Recursively exports DiagramObjects and their children Diagrams to graphic
   * files of the given type in the given directory. Also exports non-Diagram
   * children to graphic or html files, if the rap.sysview.autodump_object_info
   * environmental parameter is set to "graphic" or "html."
   *
   * @param  diagram       DiagramObject to export to file
   * @param  directory     directory File into which to place the file
   * @param  HTMLTemplate  File to use as a the HTML template
   * @return false on success, true on failure
   */
  public boolean exportRecursive(DiagramObject diagram, File directory,
                                 File HTMLTemplate) {
    
   ProcmapReg.getInstance().autoRegister("exportRecursive");

    String graphicFileName = encode(diagram.getUniqueName()) 
                             + "." + _saveFileType;
    String graphicFileNameWithPath = directory.toString() + File.separator 
                                    + diagram.getUniqueName() 
                                    + "." + _saveFileType;

    //Image image = getImage(diagram);
    BufferedReader in = null;
    BufferedWriter out = null;
    String line = null;
    int headerOffset = 0;

    // See if Dataset and Process info should be generated, and in what format
    boolean dumpInfoGraphic = false;
    boolean dumpInfoHTML = false;
    String info = Parameters.getInstance().autodump.objectInfo.getValue();
          //System.getProperty("rap.sysview.autodump_object_info","false");
    if (info.trim().toLowerCase().equals("graphic")) {
      dumpInfoGraphic = true;
    } else if (info.trim().toLowerCase().equals("html")) {
      dumpInfoHTML = true;
    }

    // See if an infoLink help button should be shown for this diagram
    String infoLink = diagram.getInfoLink();
    JButton infoLinkButton = null;
    if (infoLink.length() > 1) {
      infoLinkButton = diagram.getFrame().getHelpButton();
      infoLinkButton.setVisible(true);
    }

    // Get an image of the printable area and draw it into a BufferedImage
    Image image = getImage(diagram);
    BufferedImage image2 = new BufferedImage( image.getWidth(null),
                                              image.getHeight(null), 
                                              BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = image2.createGraphics();
    g2.drawImage(image, null, null);

    // Save the image to a file
    try {
      OutputStream output = 
        new BufferedOutputStream(new FileOutputStream(graphicFileNameWithPath));
      ImageEncoder encoder = ImageCodec.createImageEncoder("PNG", output, null);
      encoder.encode(image2);
      output.close();
    } catch ( Exception e ) {
      _logger.log(Level.WARNING,  "Printer.exportRecursive : Can't write png", e );
    }

    // clean up
    image.flush();
    image = null;
    if (infoLinkButton != null) {
      infoLinkButton.setVisible(false);
    }

    // If an HTML template is specified, set up the reader and writer
    if (HTMLTemplate != null) {
      try {
        in = new BufferedReader(new FileReader(HTMLTemplate));
      } catch (IOException e) {
        String msg = "Specified HTML template file \""
          + HTMLTemplate.toString() + "\" not found.";
        _logger.log(Level.WARNING,  "Printer.exportRecursive " + msg, e );
        return true;
      }
      String outPath = directory.toString() + File.separator
        + diagram.getUniqueName() + ".html";
      try {
        out = new BufferedWriter(new FileWriter(outPath));
      } catch (IOException e) {
        String msg = "Problem with output path: \"" + outPath + "\"";
        _logger.log(Level.WARNING,  "Printer.exportRecursive " + msg, e );
        return true;
      }

      // write the html file up to the image map insertion
      String insertToken = Parameters.getInstance().autodump.insertToken.getValue();
      int i;
      try {
        while ((line = in.readLine()) != null) {
          i = line.toLowerCase().indexOf(insertToken);
          if (i == -1) {
            out.write(line + "\n");
          } else {
            
	    out.write(line.substring(0,i));
            line = line.substring(i+insertToken.length());

	    // Use Javascript to append current date to image so that it will update.
	    // If need to embed quotes in Javascript - use '"' or "'" - see Core Web page 1210
	    out.write("<SCRIPT LANGUAGE=\"JavaScript\"> \n");
	    out.write("var now = new Date(); \n");
	    out.write("document.write(\"<IMG SRC=" + graphicFileName
		      + "?\" + now.getTime() + \"ISMAP USEMAP=#sysviewmap>\");\n");
	    out.write("</SCRIPT> \n");
	    out.write("<MAP NAME=\"sysviewmap\"> \n");
	    
            break;

          }
        }

        // make the navigation header back-links
        Enumeration buttons = diagram.getFrame().getNavigationButtons()
          .elements();
        DiagramObject parent = null;
        while(buttons.hasMoreElements()) {
          JButton button = (JButton)buttons.nextElement();
          String parentName = button.getText();
          Rectangle bounds = button.getBounds();
          if (parent == null) {
            parent = diagram.getTopDiagram();
          } else {
            parent = parent.getChildDiagram(button.getText());
          }

	  // Periodically, the parent pointer is still null at this point.
	  // Check for this and don't process that node.  I'm not sure what
	  // is causing this, but this seems to work.  I'm leaving in a warning
	  // just to record that there might be a problem that someone should
	  // follow up on.  
	  if (parent == null)
	  {
	    System.err.println("*** Warning: Parent is null, skipping navigation button");
	    continue;
	  }
	  
          out.write("  <AREA SHAPE=\"rect\" "
                    + "COORDS=\""+ (bounds.x + 5) + "," + (bounds.y + 10) + ","
                    + (bounds.x + bounds.width + 5) + ","
                    + (bounds.y + bounds.height + 10)
                    + "\" HREF=\"./" + encode(parent.getUniqueName()) + ".html"
                    + "\"> \n");
          if ((bounds.y + bounds.height) > headerOffset) {
            headerOffset = (bounds.y + bounds.height);
          }
        }

        // make the help button link if a help page is provided
        if (infoLinkButton != null) {
          Rectangle bounds = infoLinkButton.getBounds();
          out.write("  <AREA SHAPE=\"rect\" "
                    + "COORDS=\""+ (bounds.x) + "," + (bounds.y) + "," 
                    + (bounds.x + bounds.width) + "," 
                    + (bounds.y + bounds.height) 
                    + "\" HREF=\"" + infoLink +  "\"> \n");
        }
      } catch (IOException e) {
        _logger.log(Level.WARNING,  "Printer.exportRecursive Can't make navigation header backlinks", e );
        return true;
      }
    }

    // Loop over all of the children of this diagram
    Enumeration children = diagram.getChildren();
    while (children.hasMoreElements())
    {
      SysViewObject object = (SysViewObject) children.nextElement();

      // If the object is a diagram
      if (object instanceof DiagramObject) {
        if (exportRecursive((DiagramObject) object, directory, HTMLTemplate)) {
          return true;
        }
        // If we are writing an html file, send it the link info.
        if (HTMLTemplate != null) {
          try {
            Rectangle box = object.getBoundingBox();
            out.write("  <AREA SHAPE=\"rect\" COORDS=\"" + (box.x + 5) + ","
                      + (box.y+headerOffset+20) + "," + (box.x+box.width+5) + ","
                      + (box.y+headerOffset+20+box.height) + "\" HREF=\"./"
                      + encode(((DiagramObject)object).getUniqueName())
                      + ".html" + "\"> \n");
          } catch (IOException e) {
            _logger.log(Level.WARNING,  "Printer.exportRecursive Can't make imagemap tag", e );
            return true;
          }
        }
      }

      // If the object is a Dataset or a Process and we are dumping object info
      else if ((HTMLTemplate != null) && (dumpInfoGraphic || dumpInfoHTML)
               && (object instanceof DatasetObject
                   || object instanceof ProcessObject)) {
        DatasetObject dataset = null;
        InfoDialog datasetInfoDialog = null;
        ProcessObject process = null;
        InfoDialog processInfoDialog = null;
        JFrame parentFrame = ((SysViewObject)object).getParent().getFrame();
        String infoFile;
        String infoFileURL;

        // Generate the output file names
        if (object instanceof DatasetObject)
        {
          dataset = (DatasetObject)object;
          infoFile = directory.toString() + File.separator
            + dataset.getUniqueName().replace('/','@');
          infoFileURL = encode(dataset.getUniqueName().replace('/','@'));
        }
        else
        {
          process = (ProcessObject)object;
          infoFile = directory.toString() + File.separator
            + process.getUniqueName().replace('/','@');
          infoFileURL = encode(process.getUniqueName().replace('/','@'));
        }

        // If we are dumping object info as an image
        if (dumpInfoGraphic) {
          Image infoImage;
          Object dialog;
          infoFileURL = infoFileURL + "." + _saveFileType;

          // generate the InfoDialog image
          if (dataset != null) {
            // BEWARE: the creation of a DatasetInfoDialog allocates memory
            // which can never be cleaned up. I could not find a way to work
            // around this leak in the java 1.1.8 VM or native classes. The
            // leak occurs in the creation of the Frame and setting of layout.
            datasetInfoDialog = new InfoDialog(parentFrame, dataset);
            infoImage =
              datasetInfoDialog.createImage(datasetInfoDialog.getSize().width,
                                            datasetInfoDialog.getSize().height);

            // force the native peer
            if (infoImage == null) {
              parentFrame.addNotify();
              parentFrame.validate();
              parentFrame.pack();
              parentFrame.doLayout();
              datasetInfoDialog.addNotify();
              datasetInfoDialog.validate();
              datasetInfoDialog.pack();
              datasetInfoDialog.doLayout();
              infoImage =
                datasetInfoDialog.createImage(datasetInfoDialog.getSize().width,
                                              datasetInfoDialog.getSize().height);
            }

            // track the image generation
            try {
              MediaTracker tracker = new MediaTracker(datasetInfoDialog);
              tracker.addImage(infoImage, 0);
              tracker.waitForID(0);
            } catch (InterruptedException e) {
              e.printStackTrace();
            }

            // get the graphics of this image and paint the info dialog into it
            Graphics g = infoImage.getGraphics();
            try {
              Rectangle clip = g.getClipBounds();
              paintAll(datasetInfoDialog, g);
            } finally {
              g.dispose();
            }

          } else {
            // BEWARE: the creation of a DatasetInfoDialog allocates memory
            // which can never be cleaned up. I could not find a way to work
            // around this leak in the java 1.1.8 VM or native classes. The
            // leak occurs in the creation of the Frame and setting of layout.
            processInfoDialog = new InfoDialog(parentFrame, process);
            infoImage =
              processInfoDialog.createImage(processInfoDialog.getSize().width,
                                            processInfoDialog.getSize().height);

            // force the native peer
            if (infoImage == null) {
              parentFrame.addNotify();
              parentFrame.validate();
              parentFrame.pack();
              parentFrame.doLayout();
              processInfoDialog.addNotify();
              processInfoDialog.validate();
              processInfoDialog.pack();
              processInfoDialog.doLayout();
              infoImage =
                processInfoDialog.createImage(processInfoDialog.getSize().width,
                                              processInfoDialog.getSize().height);
            }

            // track the image generation
            try {
              MediaTracker tracker = new MediaTracker(processInfoDialog);
              tracker.addImage(infoImage, 0);
              tracker.waitForID(0);
            } catch (InterruptedException e) {
              e.printStackTrace();
            }

            // get the graphics of this image and paint the info dialog into it
            Graphics g = infoImage.getGraphics();
            try {
              Rectangle clip = g.getClipBounds();
              paintAll(processInfoDialog, g);
            } finally {
              g.dispose();
            }

            image2 = new BufferedImage(image.getWidth(null),
                                       image.getHeight(null), 
                                       BufferedImage.TYPE_INT_ARGB);
            g2 = image2.createGraphics();
            g2.drawImage(image, null, null);

            try {
              OutputStream output =
                new BufferedOutputStream(
                        new FileOutputStream(graphicFileNameWithPath));
              ImageEncoder encoder = 
                ImageCodec.createImageEncoder("PNG", output, null);
              encoder.encode(image2);
              output.close();
            } catch (Exception e) {
              _logger.log(Level.WARNING,  "Printer.exportRecursive Can't write png", e );
            }
          }

           // clean up system resources associated with the info dialogs
           if (datasetInfoDialog != null) {
             datasetInfoDialog.dispose();
             datasetInfoDialog = null;
           } else if (processInfoDialog != null) {
             processInfoDialog.dispose();
             processInfoDialog = null;
           }
           infoImage.flush();
           infoImage = null;
         }

         //  If we are dumping object info as HTML
         else if (dumpInfoHTML) {
           FileWriter writer = null;
           BufferedWriter infoOut = null;
           infoFileURL = infoFileURL + ".html";
           // generate an html file for the info text
           try {
             writer = new FileWriter(infoFile + ".html");
             infoOut = new BufferedWriter(writer);
             if (dataset != null) {
               infoOut.write(
                       InfoDialog.getInfoAsHTML(dataset));
             } else if (process != null) {
               infoOut.write(
                       InfoDialog.getInfoAsHTML(process));
             }
           } catch (IOException e) {
             _logger.log(Level.WARNING,  "Printer.exportRecursive Can't write object info", e );
             return true;
           } finally {
             try {
               writer.flush();
               infoOut.flush();
               writer.close();
               infoOut.close();
             }
             catch (IOException e)
             {
               _logger.log(Level.WARNING,  "Printer.exportRecursive Can't free resources", e );
             }
           }
           writer = null;
           infoOut = null;
         }

         // Create the hyperlink in the image map
         try {
           Rectangle box = object.getBoundingBox();
           out.write("  <AREA SHAPE=\"rect\" COORDS=\"" + (box.x + 5) + ","
                     + (box.y+headerOffset+20) + "," + (box.x+box.width+5) + ","
                     + (box.y+headerOffset+20+box.height) + "\" HREF=\"./"
                     + infoFileURL + "\"> \n");
         } catch (IOException e) {
           _logger.log(Level.WARNING,  "Printer.exportRecursive Can't make imagemap tag", e );
           return true;
         }

         // clean up system resources
         if (dataset != null) {
           dataset = null;
         } else if (process != null) {
           process = null;
         }
       }
     }

     // If an HTML template was specified, finish the html output
     // and close the reader and writer.
     if( HTMLTemplate != null ) {
       try {
         out.write("</MAP>\n" + line + "\n");
         while ((line = in.readLine()) != null) {
           out.write(line + "\n");
         }
       } catch (IOException e) {
         _logger.log(Level.WARNING,  "Printer.exportRecursive Can't make MAP tag", e );
         //e.printStackTrace();
         return true;
       } finally {
         try {
           in.close();
         }
         catch (IOException e)
         {
               _logger.log(Level.WARNING,  "Printer.exportRecursive Can't free resources", e );
         }
         try {
           out.close();
         }
         catch (IOException e)
         {
               _logger.log(Level.WARNING,  "Printer.exportRecursive Can't free resources", e );
         }
       }
     }

     return false;
   }

   /////////////////////
   // Utility Methods //
   /////////////////////

   /**
    * Gets a properly laid out Image of the given container.
    *
    * @param   diagram  the Diagram from which to generate an Image
    * @return  an Image
    */
   private Image getImage(DiagramObject diagram) {

    SysViewCanvas canvas = diagram.getCanvas();
    Container printableArea = diagram.getFrame().getPrintableArea();
    Image image = printableArea.createImage(printableArea.getSize().width,
                                            printableArea.getSize().height);

    // If the Frame in which this diagram lives has never been "shown,"
    // there will not yet be a native peer for the component. We must
    // then force the creation of a peer before the diagram can be rendered
    // This is a kludge, but I have found no other documented way to do it.
    if (image == null) {
      SysViewFrame frame = diagram.getFrame();
      frame.addNotify();
      frame.validate();
      printableArea.addNotify();
      printableArea.validate();
      canvas.doLayout();
      image = printableArea.createImage(printableArea.getSize().width,
                                        printableArea.getSize().height);
    }

    // Track the creation of the image so we don't operate on it
    // before it is complete.
    try {
      MediaTracker tracker = new MediaTracker(printableArea);
      tracker.addImage(image, 0);
      tracker.waitForID(0);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

    // get the graphics of this image and paint the printableArea into it
    Graphics g = image.getGraphics();
    try {
      Rectangle clip = g.getClipBounds();
      paintAll(printableArea, g);
    } finally {
      g.dispose();
    }

    return image;
  }

  /**
   * Recursively calls the paint method on all heavyweight components in the
   * given container. The clipping rectangle and bounds calculations are done
   * recursively for all heavyweight subcomponents. This is the only way to
   * force them to be drawn in the same graphics context, since the Container
   * paint() method explicitly leaves out heavyweight containers.
   *
   * @param  container  the Container whose components to draw
   * @param  g          the Graphics object into which to draw the components
   */
  private void paintAll(Container container, Graphics g) {
    Component comp;
    Rectangle compBounds;
    Graphics gCopy;

    // Loop over each Component in this container,
    Component[] components = container.getComponents();
    for (int i = components.length - 1; i >= 0; i--) {
      comp = components[i];

      // if the component exists and is visible,
      if (comp != null && comp.isVisible()) {

               compBounds = comp.getBounds();

               // make a copy of the graphics context with a new clipping rectangle
               gCopy = g.create(compBounds.x, compBounds.y,
                                compBounds.width, compBounds.height);
               if (gCopy != null) {
                 try {

                   // If this component is a heavyweight panel or scrollpane, call
                   // this method recursively to draw the container's components
                   if (!comp.isLightweight()) {// instanceof JPanel || comp instanceof JScrollPane ) {
                     ((Container)comp).getLayout().layoutContainer((Container)comp);

                     gCopy.setColor(g.getColor());
                     gCopy.setFont(comp.getFont());

                     // ask this container to paint its components into it
                     paintAll((Container)comp, gCopy);
                   }

                   // Otherwise, just paint the component
                   else {
                     comp.paint(gCopy);
                   }
                 } finally {
                   gCopy.dispose();
                   gCopy = null;
                 }
               }
             }
    }
  }

  /**
   * Prompts the user for the file to load or save to, and verifies that it
   * is valid.
   * @param  frame  the SysViewFrame parent of the filechooser
   * @param  mode   an Integer specifying whether this is a load or save
   * @param  title  the String to use as a title to the file chooser
   * @return File   the File specified by the user
   */
  private File getFileFromUsr(SysViewFrame frame, int mode, String title) {

    final int op = mode;
    FileDialog dialog;
    String fileString;
    File file;

    // Show the file chooser dialog
    dialog = new FileDialog(frame, title, op);
/*    dialog.setFilenameFilter( new FilenameFilter() {
      public boolean accept(File dir, String name) {
        return name.endsWith(((op == FileDialog.SAVE)?
                              _saveFileType:_loadFileType));
      }
    });
 */
    if (op == FileDialog.SAVE) {
      dialog.setFile(encode(frame.getDiagram().getLabel())
                     + "_" + getUTCDate() + "." + _saveFileType);
    }
    
    if( title.equals( "HTML template to use:" ) )
      dialog.setFile(Parameters.getInstance().autodump.template.toString());

    dialog.setVisible(true);

    // Check for a cancelation
    if ((fileString = dialog.getFile()) == null) {
      return null;
    }

    // combine directory and file
    if (dialog.getDirectory() != null) {
      fileString = dialog.getDirectory() + fileString;
    }
    file = new File(fileString);

    // Check that the selected file exists and is a file.
    if (mode == FileDialog.LOAD) {
      if (!file.isFile()) {
        String msg = "Selection: \"" + file.toString() + "\" is not a file!";
        _logger.severe(msg);
        return null;
      }
    }

    return file;
  }

  /**
   * Prompts the user for a directory to load from or save to, and verifies
   * that it is valid. If the directory does not exist, it is created.
   *
   * @param  frame  the SysViewFrame parent of the filechooser
   * @param  mode   an Integer specifying whether this is a load or save
   * @param  title  the String to use as a title to the file chooser
   * @return File   the File specified as the directory by the user
   */
  private File getDirFromUsr(SysViewFrame frame, int mode, String title) {

    FileDialog dialog;
    String dirString;
    File directory;

    // Show the file chooser dialog
      JFileChooser chooser = new JFileChooser();
      chooser.setDialogTitle("Select directory for output");
      chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
      int state = chooser.showOpenDialog(null);
      File dir = chooser.getSelectedFile();
      if (dir != null &&
          state == JFileChooser.APPROVE_OPTION) {
        return dir;
      }
    return null;
  /* This didn't seem to allow the user to select a directory.  Maybe because FileDialog is deprecated,
     so I replaced it with a JFileChooser (Paul)
   */
    /*
      dialog = new FileDialog(frame, title, FileDialog.SAVE);
    dialog.setFilenameFilter( new FilenameFilter() {
      public boolean accept(File dir, String name) {
        return (name.endsWith(File.separator));
      }
    });
    if (mode == FileDialog.SAVE) {
      dialog.setFile(getUTCDate() + File.separator);
    }
    dialog.setVisible(true);

    // Check for a cancelation
    if ((dirString = dialog.getFile()) == null) {
      return null;
    }

    // combine directory and file
    if (dialog.getDirectory() != null) {
      dirString = dialog.getDirectory() + dirString;
    }

    // Check that the selected directory exists and is a directory.
    if (!(directory = new File(dirString)).isDirectory()) {
      if (mode == FileDialog.SAVE) {
        try {
          if ( !directory.mkdir() ) {
            String msg = "Could not create directory: " + directory;
            _logger.severe(msg);
            return null;
          }
        } catch (SecurityException se) {
          _logger.severe("Permission denied when trying to make directory " 
                    + directory + "!");
          return null;
        }
      } else {
        String msg = "Selection: \"" + directory.toString() + "\" is not a directory!";
        _logger.severe(msg);
        return null;
      }
    }

    return directory;
    */
  }

  /**
   * Prompts the user for the fileType to load or save to and saves this value
   * in the _saveFileType member variable.
   *
   * @param  frame  the SysViewFrame parent of the filechooser
   * @param  mode   an Integer specifying whether this is a load or save
   * @return true if the user specified a file type, false if they canceled
   */
  private boolean getFileTypeFromUsr(SysViewFrame frame, int mode) {

    final int op = mode;
    String fileType = ((op == FileDialog.SAVE)?_saveFileType:_loadFileType);
    final Dialog dialog = new Dialog(frame, "File Type", true);

    // Lay out the checkboxes for each file type.
    JPanel content = new JPanel();
    content.setLayout(new GridLayout(_graphicFileTypes.length +2, 0, 5, 5));
    if (op == FileDialog.SAVE) {
      content.add(new JLabel("  Export as file type:  "));
    } else {
      content.add(new JLabel("  Import file type:  "));
    }
    final CheckboxGroup group = new CheckboxGroup();
    for ( int i = 0; i < _graphicFileTypes.length; i++) {
        content.add(new Checkbox((String)_graphicFileTypes[i], group,
                                 ((fileType == null)?
                                  ((String)_graphicFileTypes[i]).equals("png")
                                 :((String)_graphicFileTypes[i]).equals(fileType))));
    }
    content.add(new JLabel(" "));
    dialog.add(content, "Center");

    // Lay out the confirmation buttons.
    JPanel buttons = new JPanel();
    buttons.setLayout(new FlowLayout(FlowLayout.CENTER));
    Button okButton = new Button("OK");
    Button cancelButton = new Button("Cancel");
    okButton.addActionListener( new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (op == FileDialog.SAVE) {
          _saveFileType = group.getSelectedCheckbox().getLabel();
        } else {
          _loadFileType = group.getSelectedCheckbox().getLabel();
        }
        dialog.dispose();
      }
    });
    cancelButton.addActionListener( new ActionListener() {
      public void actionPerformed(ActionEvent event) {
        if (op == FileDialog.SAVE) {
          _saveFileType = null;
        } else {
          _loadFileType = null;
        }
        dialog.dispose();
      }
    });
    buttons.add(okButton);
    buttons.add(cancelButton);
    dialog.add(buttons, "South");

    dialog.pack();
    dialog.setVisible(true);

    // Check for a cancelation
    if (op == FileDialog.SAVE) {
      return (_saveFileType == null)?false:true;
    } else {
      return (_loadFileType == null)?false:true;
    }
  }

  /**
   * Updates the _latest_data_info file in the given directory.
   *
   * @param  directory  directory File into which to place the file
   * @param  newFile    the String name of the new file
   * @param  extension  the String to use as an extension to the file
   */
  public void updateLatestDataInfo(File directory, String newFile, String extension,
                                   long utime,
                                   int year, int month, int day,
                                   int hour, int min, int sec)
  {
    String infoPath =
      new String(directory + File.separator + "_latest_data_info");
    File infoFile = new File(infoPath);
     BufferedWriter out;

    // check for the existence of the given directory
    if (!directory.isDirectory()) {
      String msg = "Printer.updateLatestDataInfoFile(): \"" + directory.toString() + "\" is not a directory!";
      _logger.severe(msg);
      return;
    }

    // Format the arguments
    newFile = newFile.trim();
    if (extension.trim().startsWith(".")) {
      extension = extension.trim().substring(1);
    } else {
      extension = extension.trim();
    }

    // Set up the UTC calendar
    GregorianCalendar calendar = new GregorianCalendar();
    calendar.set(java.util.Calendar.ZONE_OFFSET,
                 calendar.get(java.util.Calendar.ZONE_OFFSET)
                 + calendar.get(java.util.Calendar.ZONE_OFFSET));
    calendar.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));

    // Write the new info file
    if (!directory.canWrite()) {
      String msg = "Printer.updateLatestDataInfoFile(): \""
                         + directory.toString() + "\" is not writeable.";
      _logger.severe(msg);
      return;
    }

    try {
      out = new BufferedWriter(new FileWriter(infoFile));
      out.write(utime + " " +
                NFormat.i4.format(year) + " " +
                NFormat.i2.format(month) + " " +
                NFormat.i2.format(day) + " " +
                NFormat.i2.format(hour) + " " +
                NFormat.i2.format(min) + " " +
                NFormat.i2.format(sec) + "\n");
      out.write(extension + "\n");
      out.write(newFile + "\n");
      out.write(newFile + "." + extension + "\n");
      out.write("0" + "\n");
      out.close();
    } catch (Exception e) {
      _logger.log(Level.WARNING, "Printer.updateLatestDataInfo Can't write file", e );
      //ioe.printStackTrace();
    }
    // write the new-style XML file

    String xmlPath = new String(infoPath + ".xml");
    File xmlFile = new File(xmlPath);

    try {
      BufferedWriter xml = new BufferedWriter(new FileWriter(xmlFile));
      xml.write("<latest_data_info>\n");
      xml.write("  <unix_time>" + utime + "</unix_time>\n");
      xml.write("  <year>" + NFormat.i4.format(year) + "</year>\n");
      xml.write("  <month>" + NFormat.i2.format(month) + "</month>\n");
      xml.write("  <day>" + NFormat.i2.format(day) + "</day>\n");
      xml.write("  <hour>" + NFormat.i2.format(hour) + "</hour>\n");
      xml.write("  <min>" + NFormat.i2.format(min) + "</min>\n");
      xml.write("  <sec>" + NFormat.i2.format(sec) + "</sec>\n");
      xml.write("  <rel_data_path>"
                + newFile + "." + extension +
                "</rel_data_path>\n");
      xml.write("  <file_ext>" + extension + "</file_ext>\n");
      xml.write("  <data_type>html</data_type>\n");
      xml.write("  <user_info1>" + newFile + "</user_info1>\n");
      xml.write("  <user_info2>"
                + newFile + "." + extension +
                "</user_info2>\n");
      xml.write("  <is_forecast>false</is_forecast>\n");
      xml.write("  <writer>sysview</writer>\n");
      xml.write("</latest_data_info>\n");
      xml.close();
    } catch (IOException ioe) {
      ioe.printStackTrace();
    }


  }

  /**
   * Converts the current date/time into UTC and returns this date/time
   * formatted as a String of the form: <P>
   *
   * yyyyMMDDHHmmss<P>
   * where:<P>
   * yyyy = year, e.g. 2001 <P>
   * MM = month, e.g. 03 <P>
   * DD = day, e.g. 31 <P>
   * HH = hour, e.g. 18 <P>
   * mm = minute, e.g. 45 <P>
   * ss = second, e.g. 02 <P>
   */
  private String getUTCDate() {

    GregorianCalendar calendar = new GregorianCalendar();

    // Convert the current date to UTC.
    calendar.set(java.util.Calendar.ZONE_OFFSET,
                 calendar.get(java.util.Calendar.ZONE_OFFSET)
                 + calendar.get(java.util.Calendar.ZONE_OFFSET));
    calendar.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));

    //  Format the date into a string.
    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
    String timeStamp = formatter.format(calendar.getTime());

    return timeStamp;
  }

  /**
   * Encodes the given string into one which can be resolved by a browser into
   * the actual string.
   *
   * @return a String representation of the argument, URL encoded
   */
  public static String encode(String badLabel) {
    // Since the native system cannot deal with "/" as a file name part,
    // check that they have all been substituted (with a "@"?).
    if (badLabel.indexOf('/') != -1) {
      String msg = "Cannot URL encode strings which contain \"/\":"
                         + badLabel;
      _logger.severe(msg);
      return "";
    }

    // Encode the string
    String label = "unknown";
    try {
      label = URLEncoder.encode(badLabel, "UTF-8");
    }
    catch(Throwable t )
    {
      _logger.log(Level.SEVERE, "Cannot encode badLabel: ", badLabel);
      _logger.log(Level.SEVERE, "Exception: ", t);
    }

    // Since the URLEncoder stupidly replaces " " with "+", we must swap them
    // for "%20" to be compliant with www URL encoding.
    int i = -1;
    while ((i = label.indexOf("+")) != -1) {
      label = label.substring(0,i) + "%20" + label.substring(i+1);
    }
    return label;
  }
}



