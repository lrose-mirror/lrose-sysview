// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:14:52 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// AutodumpParams
//
// Parameters for autodump option
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import javax.swing.*;

import edu.ucar.rap.jrp.*;

public class AutodumpParams extends CollectionParameter
	    
{

  // public members - the parameters

  public BooleanParameter active;
  public FileParameter outdir;
  public BooleanParameter dated;
  public FileParameter template;
  public StringParameter insertToken;
  public OptionParameter objectInfo;
  public IntegerParameter dumpInterval;

    // constructor
    
  public AutodumpParams(String name, String label, int depth) {

    super(name, label, depth);
    
    // autodump active?
    
    active = new BooleanParameter("active");
    active.setLabel("Autodump active?");
    active.setDescription("Set autodump on?");
    active.setInfo("If true, HTML autodump feature will be set active. Autodump creates images and html files which represent the SysView diagram state. These files are then available for viewing via a browser.");
    active.setValue(false);
    add(active);
    
    // autodump output directory?
    
    outdir = new FileParameter("outdir");
    outdir.setLabel("Output directory");
    outdir.setDescription("Output directory for autodump files");
    outdir.setInfo("The HTML and image files will be written to this directory. See also the 'outdir' parameter.");
    outdir.setValue("/tmp/SysView/autodump");
    outdir.setFileSelectionMode( JFileChooser.DIRECTORIES_ONLY);
    add(outdir);
    
    // autodump dated?
    
    dated = new BooleanParameter("dated");
    dated.setLabel("Dated directories?");
    dated.setDescription("Set autodump into dated mode?");
    dated.setInfo("If true, the autodump files will be written into a subdirectory named from the current date.");
    dated.setValue(true);
    add(dated);
    
    // autodump template file?
    
    template = new FileParameter("template");
    template.setLabel("Template file");
    template.setDescription("HTML template for autodump files");
    template.setInfo("The HTML autodump files are based upon this template. See also the 'insertToken' parameter. The top part of the file, down to the insertToken, is copied to the output file. Then the generated HTML content is inserted. Then the remainder of the file is copied.");
    template.setValue("/tmp/sysview/params/template.html");
    add(template);
    
    // insert token in template file
    
    insertToken = new StringParameter("insertToken");
    insertToken.setLabel("Insert token");
    insertToken.setDescription("Token for insert point in template file");
    insertToken.setInfo("The template file should have a line containing this insert token. The generated HTML content will be inserted into the template at this point - i.e it will replace the insert token.");
    insertToken.setValue("===dynamic-content-is-inserted-here===");
    add(insertToken);
    
    // object info
    
    objectInfo = new OptionParameter("objectInfo");
    objectInfo.setLabel("Object info format");
    objectInfo.setDescription("Format of object information");
    objectInfo.setInfo("The object information can be either provided in HTML or graphical format.");
    {
      String options[] = {"HTML", "graphic"};
      objectInfo.setOptions(options);
    }
    objectInfo.setValue("HTML");
    add(objectInfo);
    
    // dump interval
    
    dumpInterval = new IntegerParameter("dumpInterval");
    dumpInterval.setLabel("Dump interval (mins)");
    dumpInterval.setDescription("How often to dump - in minutes");
    dumpInterval.setInfo("The application will dump HTML files at regular intervals, controlled by this parameter. It will start dumping on the hour, and then regular intervals thereafter.");
    dumpInterval.setValue(15);
    add(dumpInterval);

    // copy the values to the defaults
    
    setDefaultFromValue();

  } 
    
}


