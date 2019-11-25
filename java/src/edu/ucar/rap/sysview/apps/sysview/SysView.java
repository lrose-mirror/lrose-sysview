// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:23:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * SysView
 *
 * Current code version
 *
 * Jan 2009
 *
 */

package edu.ucar.rap.sysview.apps.sysview;

import java.util.logging.Level;
import java.util.logging.Logger;

import edu.ucar.rap.sysview.appcore.ProcmapReg;
import edu.ucar.rap.sysview.appcore.SysViewDiagram;
import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.log.Log;

/**
 * The main class for the SysView application.
 * SysView is the editor program used for creating diagrams
 * for the SysView program.
 */
class SysView
{

  // The SysView software release version
  private static String VERSION = "3.0";

  private static Logger logger = Logger.getLogger(SysView.class.getName());

  /**
   * The main routine for the application.
   */
  public static void main(String args[])
  {

    try {

      /**
       * Must initialize environment variables singleton, assumes existence of .env_vars.xml
       * in the user home directory - class in util
       */
      // this supresses the logging from the EnvironmentVariables class.  Please do not uncomment this,
      // unless you fix the issue with EnvironmentVariables creating log files
      Log log = Log.getInstance();
      log.setLogToScreen( false );
      log.setLogToMsg( false );
      log.setLogToDB( false );
      log.setLogToFile( false );

      EnvironmentVariables.init(args);

      SysViewDiagram mainDiagram;
      String params_path = null;
      String diagram_file = null;
      String instance_name = null;
      boolean debug_flag = false;
      boolean verbose_flag = false;
      boolean run_flag = false;
      boolean edit_flag = true;
      boolean readxml_flag = true;
      boolean runOnceAndExit_flag = false;

      // Process the command line arguments

      for (int i = 0; i < args.length; i++) {

        if (args[i].equals("-diagram")) {

          diagram_file = args[i+1];
          i++;

        } else if (args[i].equals("-instance")) {

          instance_name = args[i+1];
          i++;

        } else if (args[i].equals("-help") ||
		   args[i].equals("-h")) {

          print_usage();
          System.exit(0);

        } else if (args[i].equals("-debug") ||
		   args[i].equals("-d")) {

          debug_flag = true;

        } else if (args[i].equals("-verbose") ||
		   args[i].equals("-v")) {

          verbose_flag = true;

        } else if (args[i].equals("-noedit")) {

          edit_flag = false;

        } else if (args[i].equals("-params"))     {
          params_path = args[i+1];
          i++;

        } else if (args[i].equals("-run")) {

          run_flag = true;

        } else if (args[i].equals("-readold")) {

	  // for backward compatibility with pre-XML diagram files
          readxml_flag = false;

        } else if (args[i].equals("-runOnceAndExit")) {

	  // Kludge to allow Sysview to run once and exit

          run_flag = false;
          runOnceAndExit_flag = true;
	  
        } else {

          System.err.println("Unrecognized command line argument: " + args[i]);
          print_usage();
          System.exit(0);

        }

      }

      SysViewDiagram.setVersion(VERSION);
      if (debug_flag) {
	System.err.println("SysView starting, version: " + VERSION);
      }

      if (params_path != null) {
	if (debug_flag) {
	  String msg = "Getting parameters from file " + params_path;
	  System.err.println(msg);
	  logger.info(msg);
	}
        // Read in the parameters
        Parameters p = Parameters.getInstance();
        p.setParameterFilePath( params_path );
        p.initFromXml();

      }

      if (debug_flag) {
	Parameters.getInstance().debug.setValue(true);
      }

      if (verbose_flag) {
	Parameters.getInstance().debug.setValue(true);
	Parameters.getInstance().verbose.setValue(true);
      }

      if (instance_name != null) {
	Parameters.getInstance().instance.setValue(instance_name);
      }

      // Create the main diagram
      mainDiagram = SysViewDiagram.getInstance();

      // Set format to read
      mainDiagram.setDiagramRead(readxml_flag);

      // Set whether to run once and exit
      mainDiagram.setExitValue(runOnceAndExit_flag);

      // load the main diagram

      if (diagram_file != null) {
	if (Parameters.getInstance().debug.getValue()) {
	  String msg = "Getting diagram from file " + diagram_file;
	  System.err.println(msg);
	  logger.info(msg);
	}
        try {
          mainDiagram.loadFromFile(diagram_file);
        }
        catch (Throwable t) {
          logger.log(Level.SEVERE, "Sysview.main() Can't read diagram file " + diagram_file, t );
        }
      }

      // Set run mode

      if (run_flag)  {
        mainDiagram.setMode(SysViewDiagram.RUN_MODE);
      } else {
        mainDiagram.setMode(SysViewDiagram.EDIT_MODE);
      }

      // Set edit mode

      mainDiagram.editable(edit_flag);

      // create procmap registration object
      
      Parameters params = Parameters.getInstance();
      ProcmapReg pmap = ProcmapReg.getInstance();
      pmap.setProcName("SysView");
      pmap.setProcInstance(params.instance.getValue());
      
      // Set the auto dump parameters
      String dumpType;
      if ((dumpType = params.autodump.objectInfo.getValue()) != null) {
          mainDiagram.startAutoDump(dumpType.trim().toLowerCase());
      }
      else {
        mainDiagram.startProcmapReg();
      }

      // initiate auto-save
      if (edit_flag && params.autoSaveEdit.getValue()) {
        mainDiagram.startAutoSave();
      }

    }

    catch(Throwable t) {
      logger.log(Level.SEVERE, "Error while launching Sysview", t);
    }

  }


  private static void print_usage() {

    System.out.println("Usage:");
    System.out.println("  java -jar sysview.jar [options]");
    System.out.println();
    System.out.println("  options:");
    System.out.println("     -d, -debug               : Display debug messages");
    System.out.println("     -diagram <diagram_file>  : Specifies the diagram");
    System.out.println("                                file to be used (default is");
    System.out.println("                                no diagram file)");
    System.out.println("     -h or -help              : Display usage and exit");
    System.out.println("     -instance <instance>     : Specifies the instance");
    System.out.println("                                for registration with procmap");
    System.out.println("     -noedit                  : Starts the program up in");
    System.out.println("                                run mode and never allows");
    System.out.println("                                the user to enter edit mode.");
    System.out.println("     -params <parameter_file> : Specifies the parameter");
    System.out.println("                                file to be used (default is");
    System.out.println("                                no parameter file -- use");
    System.out.println("                                all default parameters)");
    System.out.println("     -run                     : Starts the program up in");
    System.out.println("                                run mode.  The default is");
    System.out.println("                                to start up in edit mode.");
    System.out.println("     -readold                 : Allows the program to read");
    System.out.println("                                in an old-style diagram file");
    System.out.println("                                (non-XML)");
    System.out.println("     -runOnceAndExit          : Allows Sysview to run one query,");
    System.out.println("                                dump to web file, and exit");
    System.out.println("     -v, -verbose             : Display verbose debug messages");

  }

}  // end of class SysView


