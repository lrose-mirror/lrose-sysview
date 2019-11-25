// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:16:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
///////////////////////////////////////////////////////////////////////
//
// FlowlineParams
//
// Parameters for flowline details
//
// Mike Dixon
//
// July 2005
//
////////////////////////////////////////////////////////////////////////

package edu.ucar.rap.sysview.params;
import edu.ucar.rap.jrp.*;



public class StatusParams extends CollectionParameter

{

  // public members - the parameters
  public BooleanParameter useLocalXML;
  public StringParameter xmlStatusLocation;
  public IntegerParameter maxAge;

  // constructor

  public StatusParams(String name, String label, int depth) {

    super(name, label, depth);

    // Line color
    // parameters related to whether we query the status over the network or look
    // at local xml files
    useLocalXML = new BooleanParameter("useLocalXML");
    useLocalXML.setValue( false );
    useLocalXML.setLabel("Use Local XML Status Files");
    useLocalXML.setDescription("Status is determined by looking at local XML files");
    useLocalXML.setInfo("Querying the status of process, data, etc. over the network allows momentary network congestion appear as a more critical problem.");

    add( useLocalXML );

    xmlStatusLocation = new StringParameter("xmlStatusLocation");
    xmlStatusLocation.setLabel("Path to XML status files");
    xmlStatusLocation.setDescription("This is the full path to the XML status files.");
    xmlStatusLocation.setValue("/d1/aoaws/data/monitoring/sysview");
    add(xmlStatusLocation);

    maxAge = new IntegerParameter("maxAge");
    maxAge.setLabel("Max. age of an XML status file (sec)");
    maxAge.setDescription("XML status files older than this (sec) will not be used");
    maxAge.setInfo("When parsing XML files to get status information, the time in the filename will be used to determine if they are older than this.");
    maxAge.setValue(60*15);
    add(maxAge);
    
    // copy the values to the defaults

    setDefaultFromValue();

  }

}
