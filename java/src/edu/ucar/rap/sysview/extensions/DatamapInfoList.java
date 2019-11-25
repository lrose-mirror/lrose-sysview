// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:13:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DatamapInfoList
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.extensions;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.TimeZone;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.jdom2.DataConversionException;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;

import edu.ucar.rap.didss.DsMessage;
import edu.ucar.rap.didss.DsMsgPart;
import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.util118.UnixDate;

/**************************************************************
 * Class representing a list of DatamapInfo objects.  This is generally
 * used when requesting data set status from the Data Mapper.
 *
 * @author John Teague
 * @see edu.ucar.rap.util118.DatamapInfo
 *
 * CHANGE from old util118:  DatamapInfo is now a vector
 */

public class DatamapInfoList extends Vector
{
  /**
   * List of DatamapInfo objects.
   *
   * @see edu.ucar.rap.util118.DatamapInfo
   */

 /**
   * The logger for the class
   */

  private static Logger _logger = Logger.getLogger(ProcmapInfoList.class.getName());

//  private Vector _list;

  /********************************
   * "Null" constructor.  This creates an empty list of DatamapInfo
   * objects.
   */

  public DatamapInfoList()
  {
//    _list = new Vector();
  }

  /**
   * Loads the information for all datasets as included in the given message. The new DatamapInfo
   * objects' host attributes are set to show that they originated from the given host name. This
   * avoids the potential confusion when a procmap is contacted at a certain host name, but its info
   * is tagged under a different (local or CNAME) name.
   *
   * @param rspMsg    the DsMessage object containing the dataset information.
   * @param hostname  the String full name of the host from which we are querying.
   * @return
   * @throws IOException
   */
  public int add(DsMessage rspMsg, String hostname )
    throws IOException
  {
     // Traverse the list of DsMsgParts
     // creating a DatamapInfo object for each,
     // adding the DatamapInfo to my list

     Enumeration part_enum = rspMsg.getParts();
     while (part_enum.hasMoreElements())
     {
       DsMsgPart part = (DsMsgPart)part_enum.nextElement();

       DatamapInfo dmapInfo = new DatamapInfo(part);
       dmapInfo.setHostname( hostname );

       this.addElement(dmapInfo);
     }

     return getNDataSets();
  }


  /************************
   * Remove all elements from the DatamapInfo list.
   */

  public void removeAllElements()
  {
    this.removeAllElements();
  }  // end of removeAllElements()


  /**************************
   * Find the first occurrence of the indicated data mapper info in the list.
   *
   * @param datatype    data type
   * @param dir        data dir
   *
   * @return            the desired DatamapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.DatamapInfo
   */
  public DatamapInfo findData(String datatype, String dir) {
    DatamapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements())
    {
      info = (DatamapInfo)list_enum.nextElement();
      if (info.getDataType().equals(datatype) &&
          info.getDataDir().equals(dir)) {
        return(info);
      }
    }  // endwhile

    return(null);

  }  // end of findData()


  /**************************
   * Find the first occurrence of the indicated data mapper info in the list.
   *
   * @param host        data host name
   * @param datatype    data type
   * @param dir         data dir
   *
   * @return            the desired DatamapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.DatamapInfo
   */
  public DatamapInfo findData(String host, String datatype, String dir) {
    DatamapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements())
    {
      info = (DatamapInfo)list_enum.nextElement();
      //      System.err.println("Trying to match ("+host+","+datatype+","+dir+") in ("+info.getHostname()+","+info.getDataType()+","+info.getDataDir()+")");
      if (info.getDataType().equals(datatype) &&
          info.getDataDir().equals(dir) &&
          info.getHostname().equals(host)) {
        return(info);
      }
    }

    return(null);
  }


  /*****************************
   * Returns the number of data sets for which I have info
   *
   * @return     the number of data sets in the list
   */

  public int getNDataSets()
  {
    return(this.size());
  }

  /*****************************
   * Print myself (and my list) to stream
   *
   * @parm	print stream
   */

  public void print(PrintStream stream)
  {
    stream.println("DatamapInfoList :");
    stream.println("Num Data Sets : " + getNDataSets());
    stream.println();

    DatamapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements())
    {
      info = (DatamapInfo)list_enum.nextElement();
      info.print(stream);
    }
  }

  /**************************
   * Dump all of my DatamapInfo objects (buffer dump)
   *
   */

  public void dump()
  {
    System.out.println();
    System.out.println("Dumping " + getNDataSets() + " data bufs");

    DatamapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements())
    {
      info = (DatamapInfo)list_enum.nextElement();
      info.dump();
    }
  }

  /* the function name is a misnomer.  I thought I would need to catch exceptions here, but
     it seems I don't.
   */
  public void loadXMLSafely( final Vector hosts ) {

    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements()) {
      Object obj = host_enum.nextElement();
      if (obj instanceof String) {
          loadXML((String)obj);
      }
    }
  }

 /********************************
   * determines the latest XML dataset status file for this host
   * then after verifying that it is not older than the maxAge
   * param, it is parsed and all processes are added to 'this'.
   *
   * @param host
   *          The host to load process status for
   *
   */

  private void loadXML(final String host ) {

    _logger.log( Level.INFO, "Entered DatamapInfoList.loadXML()");

    // get parameter instance
    Parameters p = Parameters.getInstance();

    String dir = p.status.xmlStatusLocation.getValue();


    // Check if we are relaying the request through other hosts
    int i;
    String relayHosts = null;
    String dataHost = host;
    if ((i = host.indexOf(":")) != -1) {
      dataHost = host.substring(i+1);
      relayHosts = host.substring(0,i);
    }

    //calculate full path (with filename - but no time in the filename yet.
    // example file name: datasets_tamc-data2_20071221_220005.xml

    final String partialFileName = "datasets_" + dataHost + "_";

    // find all the files that potential match:
    // need to create this simple class & define our accept method.
    FilenameFilter fileFilter = new FilenameFilter() {
      public boolean accept(File dir, String name) {
        return (name.endsWith(".xml") && (name.startsWith(partialFileName)));
      }
    };

    File [] files = new File(dir).listFiles(fileFilter);
    List<File> fileList = Arrays.asList(files);
    _logger.log(Level.INFO, "Looking for dataset status files for " + dataHost);
    _logger.log(Level.INFO, "Found " + fileList.size() + " matching files.");
    if (fileList.size() == 0)
    {
       _logger.log(Level.WARNING, "NO matching dataset XML status files found @ " + dir + " Looking for " + partialFileName + "*.xml");
       return;
    }
    //need to sort files by mod time. (latest first)
    class ModTimeComparator  implements java.util.Comparator {
      public int compare(Object o1, Object o2) {
        File f1 = (File) o1;
        File f2 = (File) o2;
        return (int) (f2.lastModified() - f1.lastModified());
      }
}
    Collections.sort(fileList, new ModTimeComparator());

    //_logger.log(Level.INFO, "latest file: " + fileList.get(0) + " ");

    //find the latest file & make sure it is not too old or give up
   // todo: & throw an exception (IOException? or create my own: http://java.sun.com/docs/books/tutorial/essential/exceptions/creating.html ).

    // get the date & time from the file
    final String latestFile = fileList.get(0).toString();
    final Integer fileYear = Integer.valueOf( latestFile.substring(latestFile.length()-19,latestFile.length()-15) );
    // month is zero based so subtract 1
    final Integer fileMonth = Integer.valueOf( latestFile.substring(latestFile.length()-15,latestFile.length()-13) )-1;
    final Integer fileDay = Integer.valueOf( latestFile.substring(latestFile.length()-13,latestFile.length()-11) );
    final Integer fileHour = Integer.valueOf( latestFile.substring(latestFile.length()-10,latestFile.length()-8) );
    final Integer fileMinute = Integer.valueOf( latestFile.substring(latestFile.length()-8,latestFile.length()-6) );
    final Integer fileSecond = Integer.valueOf( latestFile.substring(latestFile.length()-6,latestFile.length()-4) );

    Calendar rightNow = Calendar.getInstance( TimeZone.getTimeZone("GMT"));
    Calendar fileTime = Calendar.getInstance( TimeZone.getTimeZone("GMT"));
    fileTime.set(fileYear,fileMonth,fileDay,fileHour,fileMinute,fileSecond);

    final Long timeDiff = (rightNow.getTimeInMillis() - fileTime.getTimeInMillis())/1000;
    if (timeDiff > p.status.maxAge.getValue())
    {
        _logger.log(Level.WARNING, "Latest file (" + latestFile + ") for host ("
                                   + dataHost +") is too old: " + timeDiff + " secs");
      return;
    }

    //load up the XML file into a Document object
    SAXBuilder builder = new SAXBuilder();
    Document doc;

    try {
      doc = builder.build(latestFile);
      // If there are no well-formedness errors,
      // then no exception is thrown
    }
    // JDOMException indicates a well-formedness error
    catch ( JDOMException e) {
      System.err.println("ERROR - DatamapInfoList:");
      System.err.println("  Parsing XML param file");
      System.err.println("  " + latestFile + " is not well-formed.");
      System.err.println("  " + e.getMessage());
      e.printStackTrace();
      return;
    }
    // IOException indicates reading error
    catch (IOException e) {
      System.err.println("ERROR - DatamapInfoList");
      System.err.println("  Parsing XML param file");
      System.err.println("  " + latestFile + " is not well-formed.");
      System.err.println("  " + e.getMessage());
      e.printStackTrace();
      return;
    }

    if (!_setFromDoc(doc, new UnixDate(fileTime), host)) {
      System.err.println("ERROR - DatamapInfoList._doReadFromXml()");
      return;
    }
    
  }

   /********************************
   * Loops over each process in the document, and calls
   * addProcessFromXml for that XML element
   *
   * @param doc
   *          The XML doc that holds the process status info
   *
   * @param fileTime
   * @return true on sucess, false on failure
   */

  private boolean _setFromDoc( final Document doc, final UnixDate fileTime, final String host )
  {
     //loop over each process,
    Element root = doc.getRootElement();
    List children = root.getChildren();
    Iterator iterator = children.iterator();
    while (iterator.hasNext()) {
      Element datasetStatusElement = (Element) iterator.next();
      try {
        addDatasetFromXml(datasetStatusElement, fileTime, host);
      }
      catch (Exception e) {
        System.err.println("ERROR - DatamapInfoList._setFromDoc");
        System.err.println("  Problem with XML");
        System.err.println(e.getMessage());
        System.err.println("-------------------------------------");
        e.printStackTrace();
        return false;
      }
    }

    return true;
  }

  /*
  // here is an example of the XML element that addDatasetFromXml should be receiving
  <dataset hostname="tamc-data2" datatype="cgm" dir="rip4/d1">
    <monitor_time>1198273202</monitor_time>
    <latest_time>1198260000</latest_time>
    <forecast_lead_time>259200</forecast_lead_time>
    <last_reg_time>1198263091</last_reg_time>
    <start_time>1198238571</start_time>
    <end_time>1198263090</end_time>
    <nfiles>102</nfiles>
    <total_bytes>7.10405e+08</total_bytes>
  </dataset>
 */
  /********************************
   * The datasetStatusElement is parsed, and a new
   * ProcmapInfo object is created from the element and added to 'this'
   *
   * @param datasetStatusElement
   * @param fileTime
   *
   */
  private void addDatasetFromXml( final Element datasetStatusElement, final UnixDate fileTime, final String originalHost ) throws
                                                                                                DataConversionException {
    //pull out the relevant tags, and pass them to the ProcmapInfo constructor
    final String hostname = datasetStatusElement.getAttributeValue("hostname");
    final String dataType = datasetStatusElement.getAttributeValue("datatype");
    final String dir = datasetStatusElement.getAttributeValue("dir");

    int startTime = 0;
    int endTime = 0;
    int latestTime = 0;
    int lastRegTime = 0;
    float nfiles = 0;
    float totalBytes = 0;
    String ipaddr = "";

    String status = "";

    List children = datasetStatusElement.getChildren();
    Iterator itt = children.iterator();
    while (itt.hasNext()) {
        Element child = (Element) itt.next();
        final String childName = child.getName();
        if (childName.equals("start_time"))
          startTime = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("end_time"))
          endTime = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("last_reg_time"))
          lastRegTime = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("latest_time"))
          latestTime = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("nfiles"))
          nfiles = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("total_bytes"))
          totalBytes = (float)(Double.parseDouble(child.getTextNormalize()));  //need to do this one a bit differently because total_bytes can be in scientific notation
    }

    //todo: verify that it is ok to leave ipaddr & status set to the empty string.
    DatamapInfo info = new  DatamapInfo(startTime, endTime,
                      latestTime, lastRegTime,
                      nfiles, totalBytes,
                      originalHost, ipaddr,
                      dataType, dir, status, fileTime);

     this.addElement(info);

  }

}  // end of class DatamapInfoList


