// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:13:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcmapInfoList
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
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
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

import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.util118.CSerializableInputStream;
import edu.ucar.rap.util118.CSerializableOutputStream;
import edu.ucar.rap.util118.ProcmapReply;
import edu.ucar.rap.util118.ProcmapRequest;
import edu.ucar.rap.util118.SkuHeader;
import edu.ucar.rap.util118.UnixDate;


/**************************************************************
 * Class representing a list of ProcmapInfo objects.  This is generally
 * used when requesting process status from the process mapper or
 * from XML status files.
 *
 * @author Nancy Rehak
 * @see edu.ucar.rap.util118.ProcmapInfo
 *
 * CHANGE from old util118:  ProcmanInfo is now a vector
 */

public class ProcmapInfoList extends Vector
{
  /**
   * List of ProcmapInfo objects.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */

 /**
   * The logger for the class
   */

  private static Logger _logger = Logger.getLogger(ProcmapInfoList.class.getName());

//  private Vector _list;


  /********************************
   * "Null" constructor.  This creates an empty list of ProcmapInfo
   * objects.
   */

  public ProcmapInfoList()
  {
//    _list = new Vector();
  }


  /********************************
   * Loads the information for all processes registered with the
   * process mapper located on each host in Vector hosts
   *
   */

  public void load(Vector hosts) throws UnknownHostException, IOException
  {
    Enumeration host_enum = hosts.elements();

    while (host_enum.hasMoreElements()) {
      Object obj = host_enum.nextElement();
      if (obj instanceof String) {
        load((String)obj);
      }
    }
  }

  /********************************
   * Loads the information for all processes registered with the process mapper
   * located on each host in Vector hosts, catching any exceptions and
   * continuing with the rest of the hosts.
   *
   * @param  hosts  a Vector of hosts to load process info from
   */
  public void loadSafely(Vector hosts) {
    Enumeration host_enum = hosts.elements();
    
    while (host_enum.hasMoreElements()) {
      Object obj = host_enum.nextElement();
      if (obj instanceof String) {
        try {
          load((String)obj);
        } catch (UnknownHostException e) {
          System.err.println("Unknown host: " + (String)obj);
	      } catch (java.net.SocketException e) {
          System.err.println("Socket exception: " + (String)obj);
        } catch (IOException e) {
          System.err.println("IOException - ProcmapInfoList.loadSafely");
          System.err.println("  Host: " + (String)obj);
          e.printStackTrace();
        }
      }
    }
  }

  /********************************
   * Loads the information for all processes registered with the
   * default process mapper.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load() throws UnknownHostException, IOException
  {
    Parameters p = Parameters.getInstance();
    String host = p.process.procmapHost.getValue();//.getProperty("rap.util118.procmap_host", "localhost").trim();
    int port = p.process.procmapPort.getValue();
    //Integer.getInteger("rap.util118.procmap_port",5433).intValue();

    load(host, port);
  }

  /********************************
   * determines the latest XML process status file for this host
   * then after verifying that it is not older than the maxAge
   * param, it is parsed and all processes are added to 'this'.
   *
   * @param host
   *          The host to load process status for
   *
   */
  public void loadXML(final String host)
  {
    _logger.log(Level.INFO, "Entered ProcmapInfoList.loadXML()");

    // Check if we are relaying the request through other hosts
    int i;
    String relayHosts = null;
    String procHost = host;
    if ((i = host.indexOf(":")) != -1) {
      procHost = host.substring(i+1);
      relayHosts = host.substring(0,i);
    }


    // get parameter instance
    Parameters p = Parameters.getInstance();

    String dir = p.status.xmlStatusLocation.getValue();

    //calculate full path (with filename - but no time in the filename yet.
    // example file name: processes_tamc-webcontent2_20071203_234007.xml
    
    final String partialFileName = "processes_" + procHost + "_";

    // find all the files that potential match:
    // need to create this simple class & define our accept method.
    FilenameFilter fileFilter = new FilenameFilter() {
      public boolean accept(File dir, String name) {
        return (name.endsWith(".xml") && (name.startsWith(partialFileName)));
      }
    };

    File [] files = new File(dir).listFiles(fileFilter);
    List<File> fileList = Arrays.asList(files);
    _logger.log(Level.INFO, "Looking for process status files for " + procHost);
    _logger.log(Level.INFO, "Found " + fileList.size() + " matching files.");
    if (fileList.size() == 0)
    {
       _logger.log(Level.WARNING, "NO matching process XML status files found @ " + dir + " Looking for " + partialFileName + "*.xml");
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

    //find the latest file & make sure it is not too old or
    // todo: give up & throw an exception (IOException? or create my own: http://java.sun.com/docs/books/tutorial/essential/exceptions/creating.html ).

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
                                   + procHost +") is too old: " + timeDiff + " secs");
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
      System.err.println("ERROR - ProcmapInfoList:");
      System.err.println("  Parsing XML param file");
      System.err.println("  " + latestFile + " is not well-formed.");
      System.err.println("  " + e.getMessage());
      e.printStackTrace();
      return;
    }
    // IOException indicates reading error
    catch (IOException e) {
      System.err.println("ERROR - ProcmapInfoList");
      System.err.println("  Parsing XML param file");
      System.err.println("  " + latestFile + " is not well-formed.");
      System.err.println("  " + e.getMessage());
      e.printStackTrace();
      return;
    }

    if (!_setFromDoc(doc, new UnixDate(fileTime), host)) {
      System.err.println("ERROR - ProcmapInfoList._doReadFromXml()");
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
      Element processStatusElement = (Element) iterator.next();
      try {
        addProcessFromXml(processStatusElement, fileTime, host);
      }
      catch (Exception e) {
        System.err.println("ERROR - ProcmapInfoList._setFromDoc");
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
  // here is an example of the XML element that addProcessFromXml should be receiving
 <process hostname="tamc-webcontent2" name="DataMapper" instance="primary" user="aoaws">
    <monitor_time>1197061803</monitor_time>
    <procmap_uptime>1784687</procmap_uptime>
    <pid>3566</pid>
    <max_reg_interval>120</max_reg_interval>
    <heartbeat_time>1197061797</heartbeat_time>
    <start_time>1195277118</start_time>
    <n_reg>29258</n_reg>
    <status>0</status>
    <status_str>Listening, port: 5434</status_str>
  </process>
 */
  /********************************
   * The processStatusElement is parsed, and a new
   * ProcmapInfo object is created from the element and added to 'this'
   *
   * @param processStatusElement
   * @param fileTime
   *
   */

  private void addProcessFromXml( final Element processStatusElement, final UnixDate fileTime, final String originalHost ) throws
                                                                       DataConversionException {
    //pull out the relevant tags, and pass them to the ProcmapInfo constructor
    final String host = processStatusElement.getAttributeValue("hostname");
    final String name = processStatusElement.getAttributeValue("name");
    final String instance = processStatusElement.getAttributeValue("instance");
    final String user = processStatusElement.getAttributeValue("user");

    int pid = 0;
    int heartbeat_time = 0;
    int start_time = 0;
    int max_reg_interval = 0;
    int status = 0;
    //int last_registered = 0;
    int n_reg = 0;
    String status_str = "";

    List children = processStatusElement.getChildren();
    Iterator itt = children.iterator();
    while (itt.hasNext()) {
        Element child = (Element) itt.next();
        final String childName = child.getName();
        if (childName.equals("pid"))
          pid = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("heartbeat_time"))
          heartbeat_time = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("start_time"))
          start_time = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("max_reg_interval"))
          max_reg_interval = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("status"))
          status = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("n_reg"))
          n_reg = Integer.valueOf( child.getTextNormalize());
        else if (childName.equals("status_str"))
          status_str = child.getTextNormalize();
    }

    ProcmapInfo info = new ProcmapInfo(pid, heartbeat_time, start_time,
                     max_reg_interval, status,
                     n_reg,
                     name, instance,
                     originalHost, user, status_str,fileTime);

     this.addElement(info);

  }

  /********************************
   * Loads the information for all processes registered with the
   * process mapper on the specified host.
   *
   * @param host   process mapper host name.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load(String host) throws UnknownHostException, IOException
  {
    // get parameter instance
    Parameters p = Parameters.getInstance();

    if (p.status.useLocalXML.getValue()) {
        loadXML(host);
    }
    else {
      int port = Parameters.getInstance().process.procmapPort.getValue();//Integer.getInteger("rap.util118.procmap_port",
                 //                     5433).intValue();

      load(host, port);
    }
  }


  /********************************
   * Loads the information for all processes registered with the process
   * mapper on the specified host and port. The host may  a colon separated
   * list of relay hosts used to access the host.
   *
   * @param host   process mapper host name or a colon separated list of hosts
   *               through which to relay.
   * @param port   process mapper port number.
   *
   * @exception UnknownHostException
   *               if the host name is not known by the system.
   * @exception IOException
   *               if there is any error reading the information
   *               from the socket.
   */

  public void load(String host, int port)
    throws UnknownHostException, IOException
  {
    Socket procmap_socket = null;
    String relayHosts = null;

    // Check if we are relaying the request through other hosts
    int i;
    String rawHost = host;
    if ((i = host.indexOf(":")) != -1) {
      relayHosts = host.substring(i+1);
      host = host.substring(0,i);
    }

    try
    {
      // Try to connect to the process mapper
      procmap_socket = new Socket(host, port);

      // Send the request to the process mapper
      ProcmapRequest request = new ProcmapRequest();
      if (relayHosts != null) {
        request.setRelayHosts(relayHosts);
      }

      CSerializableOutputStream output_stream =
	new CSerializableOutputStream(procmap_socket.getOutputStream());

      request.send(output_stream);

      // Process the response from the process mapper.

      CSerializableInputStream input_stream =
	new CSerializableInputStream(procmap_socket.getInputStream());

      load(input_stream, rawHost);

    }
    finally
    {
      // Close the socket

      if (procmap_socket != null)
        procmap_socket.close();
    }
  }


  /********************************
   * Loads the information for all processes as received on the given input stream.  The input
   * stream is generally a socket connection with a process mapper. The new ProcmapInfo objects'
   * host attributes are set to show that they originated from the given host name. This avoids the
   * potential confusion when a procmap is contacted at a certain host name, but its info is tagged
   * under a different (local or CNAME) name.
   *
   * @param stream    the InputStream object with the process information.
   * @param hostname  the String full name of the host from which we are querying.
   *
   * @exception UnknownHostException
   *                  if the host name is not known by the system.
   * @exception IOException
   *                  if there is any error reading the information
   *                  from the socket.
   */

  public void load(CSerializableInputStream stream, String hostname ) throws IOException
  {
    // Pull all of the information off of the stream

    SkuHeader header = new SkuHeader(stream);

    ProcmapReply reply = new ProcmapReply(stream);

    ProcmapInfo info;

    for (int i = 0; i < reply.getNProcesses(); i++)
    {
      info = new ProcmapInfo(stream);
      info.setHost( hostname );
      this.addElement(info);
    }
  }  // end of load()


  /************************
   * Remove all elements from the ProcmapInfo list.
   */

  public void removeAllElements()
  {
    this.removeAllElements();
  }  // end of removeAllElements()


  /**************************
   * Find the first occurrence of the indicated process in the list.
   *
   * @param name        process name.
   * @param instance    process instance.
   * @param hostIp      process host IP.
   *
   * @return            the desired ProcmapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */
  public ProcmapInfo findProcess(String name, String instance, String hostIp)
  {
    ProcmapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements())
    {
      info = (ProcmapInfo)list_enum.nextElement();

      String infoHostIp = new String("");

      try {
        infoHostIp = InetAddress.getByName(info.getHost()).getHostAddress();
      }
      catch (UnknownHostException e) {
        System.err.println("Skipping hostIp verification, because " + info.getHost() + " (this is the host in the procmap entry) is not a recognized host.");
        System.err.println("ProcmapInfo : " + info);
        // System.err.println(e);
      }
      finally {
        if ( (infoHostIp.length() == 0 || infoHostIp.equals(hostIp)) &&
            info.getName().equals(name) &&
            info.getInstance().equals(instance)) {
          return(info);
        }
      }
    }  // endwhile

    return(null);

  }  // end of findProcess()

  /**
   * Find the first occurrence of the indicated process in the list.
   *
   * @param name        a String containing the process name
   * @param instance    a String containing the process instance
   *
   * @return            the desired ProcmapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */
  public ProcmapInfo findProcess(String name, String instance) {

    ProcmapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements()) {
      info = (ProcmapInfo)list_enum.nextElement();
      if (info.getName().equals(name) && info.getInstance().equals(instance)) {
        return(info);
      }
    }

    return(null);
  }
  /**
   * Find the first occurrence of the indicated process in the list.
   *
   * @param host        a String containing the process host
   * @param name        a String containing the process name
   * @param instance    a String containing the process instance
   *
   * @return            the desired ProcmapInfo object, or null if the
   *                      process isn't found in the list.
   *
   * @see edu.ucar.rap.util118.ProcmapInfo
   */
  public ProcmapInfo findProcessByHost(String host, String name, String instance) {

    ProcmapInfo info;
    Enumeration list_enum = this.elements();

    while (list_enum.hasMoreElements()) {
      info = (ProcmapInfo)list_enum.nextElement();
      if (info.getHost().equals(host) &&
          info.getName().equals(name) &&
          info.getInstance().equals(instance)) {
        return(info);
      }
    }

    return(null);
  }
  /****************************
   * Print each of the ProcmapInfo in my list
   *
   */

  public void print()
  {
    ProcmapInfo info;
    Enumeration list_enum = this.elements();

    System.out.println();
    System.out.println("ProcmapInfoList -");
    System.out.println(getNProcesses() + " processes :");

    while (list_enum.hasMoreElements())
    {
       info = (ProcmapInfo)list_enum.nextElement();

       info.print();
    }
  }

  /*****************************
   * Returns the number of processes in the list
   *
   * @return     the number of processes in the list.
   */

  public int getNProcesses()
  {
    return(this.size());
  }

}  // end of class ProcmapInfoList


