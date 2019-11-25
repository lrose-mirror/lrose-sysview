// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:19 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// Parameters - main object
//
// singleton
//
// Mike Dixon
//
// Julyt 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;

import edu.ucar.rap.jrp.BooleanParameter;
import edu.ucar.rap.jrp.IntegerParameter;
import edu.ucar.rap.jrp.ParameterManager;
import edu.ucar.rap.jrp.StringParameter;

public class Parameters extends ParameterManager

{
    
  /**
   * Single instance for this class - it is a singleton
   */
    
  private static final Parameters _instance = new Parameters();
  public BooleanParameter debug;
  public BooleanParameter verbose;
  public StringParameter instance;
  public IntegerParameter queryInterval;
  public ProcessParams process;
  public DatasetParams dataset;
  public DiagramParams diagram;
  public FlowlineParams flowline;
  public PolylineParams polyline;
  public TextboxParams textbox;
  public AnnotationParams annotation;
  public AutodumpParams autodump;
  public StatusParams status;
  public BooleanParameter autoSaveEdit;
  public IntegerParameter autoSaveInterval;

  /**
   * get singleton instance
   */
    
  public static Parameters getInstance() {
    return _instance;
  }

  private Parameters() {

    // debug?
    
    debug = new BooleanParameter("debug");
    debug.setLabel("Debugging flag");
    debug.setIgnoreChanges(true);
    debug.setValue(false);
    add(debug);
    
    // verbose?
    
    verbose = new BooleanParameter("verbose");
    verbose.setLabel("Verbose debugging flag");
    verbose.setIgnoreChanges(true);
    verbose.setValue(false);
    add(verbose);

    // instance of this procmap

    instance = new StringParameter("instance");
    instance.setLabel("SysView instance");
    instance.setDescription("Instance name for this SysView app");
    instance.setValue("primary");
    add(instance);
    
    // query interval in secs
    
    queryInterval = new IntegerParameter("queryInterval");
    queryInterval.setLabel("Query interval");
    queryInterval.setDescription("Query interval (secs)");
    queryInterval.setInfo("SysView will query the process, data and other components of the system at regular intervals. This is the interval between queries, in seconds.");
    queryInterval.setValue(120);
    add(queryInterval);

   // process parameters
	
    process = new
      ProcessParams("process", "Process params", getNextDepth());
    process.setDescription("Edit the process parameters");
    process.setInfo("These parameters control how the information about the processes is interpreted on the diagram.");
    add(process);
    
    // dataset parameters
    
    dataset = new
      DatasetParams("dataset", "Dataset params", getNextDepth());
    dataset.setDescription("Edit the dataset parameters");
    dataset.setInfo("These parameters control how the information about the datasets is interpreted on the diagram.");
    add(dataset);
    
    // diagram parameters
    
    diagram = new
      DiagramParams("diagram", "Diagram params", getNextDepth());
    diagram.setDescription("Edit the diagram parameters");
    add(diagram);
    
    // flowline parameters
    
    flowline = new
      FlowlineParams("flowline", "Flowline params", getNextDepth());
    flowline.setDescription("Edit the flowline parameters");
    add(flowline);
    
    // polyline parameters
    
    polyline = new
      PolylineParams("polyline", "Polyline params", getNextDepth());
    polyline.setDescription("Edit the polyline parameters");
    add(polyline);
    
    // textbox parameters
    
    textbox = new
      TextboxParams("textbox", "Textbox params", getNextDepth());
    textbox.setDescription("Edit the textbox parameters");
    add(textbox);
    
    // annotation parameters
    
    annotation = new
      AnnotationParams("annotation", "Annotation params", getNextDepth());
    annotation.setDescription("Edit the annotation parameters");
    add(annotation);
    
    // autodump parameters
    
    autodump = new
      AutodumpParams("autodump", "Autodump params", getNextDepth());
    autodump.setDescription("Edit the autodump parameters");
    add(autodump);

    // status parameters
    
    status = new
      StatusParams("status", "Status params", getNextDepth());
    status.setDescription("Edit the Status parameters");
    add(status);
    
    // auto save diagram in edit mode?
    
    autoSaveEdit = new BooleanParameter("autoSaveEdit");
    autoSaveEdit.setLabel("Auto save");
    autoSaveEdit.setDescription
      ("Automatically save the diagram file in edit mode");
    autoSaveEdit.setInfo
      ("A .bak file will be saved at the specified interval. The file will be removed when a save is manually requested. If the file exists on startup, the user will be prompted about whether to use the .bak file instead of the main diagram file.");
    autoSaveEdit.setIgnoreChanges(true);
    autoSaveEdit.setValue(false);
    autoSaveEdit.setValue(true);
    add(autoSaveEdit);

    autoSaveInterval = new IntegerParameter("autoSaveInterval");
    autoSaveInterval.setLabel("Auto-save interval");
    autoSaveInterval.setDescription("Interval for auto save of diagram file (minutes)");
    autoSaveInterval.setValue(1);
    add(autoSaveInterval);

    // activate the frame for the gui

    activateFrame();

  }

}
