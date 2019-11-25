// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/4 23:50:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.datamap;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.IOException;

import java.net.Socket;
import java.net.UnknownHostException;

import java.util.Enumeration;
import java.util.Vector;

import edu.ucar.rap.didss.DsMessage;
import edu.ucar.rap.didss.DsMsgPart;

/**************************************************************
 * Class representing a list of DatamapInfo objects.  This is generally
 * used when requesting data set status from the Data Mapper.
 *
 * @author John Teague 
 * @see edu.ucar.rap.util118.DatamapInfo
 */

public class DatamapInfoList
{
  /**
   * List of DatamapInfo objects.
   *
   * @see edu.ucar.rap.util118.DatamapInfo
   */

  private Vector _list;

  /********************************
   * "Null" constructor.  This creates an empty list of DatamapInfo
   * objects.
   */

  public DatamapInfoList()
  {
    _list = new Vector();
  }

  public int set(DsMessage rspMsg)
    throws IOException
  {
     // Clear my list
     removeAllElements();

     return add(rspMsg);
  }

  public int add(DsMessage rspMsg)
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
  
       _list.addElement(dmapInfo); 
     }

     return getNDataSets();
  } 


  /************************
   * Remove all elements from the DatamapInfo list.
   */

  public void removeAllElements()
  {
    _list.removeAllElements();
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
    Enumeration list_enum = _list.elements();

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
    Enumeration list_enum = _list.elements();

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
    return(_list.size());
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
    Enumeration list_enum = _list.elements();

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
    Enumeration list_enum = _list.elements();

    while (list_enum.hasMoreElements())
    {
      info = (DatamapInfo)list_enum.nextElement();
      info.dump();
    }
  }

}  // end of class DatamapInfoList
