// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:18:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * DataMapQueryStrategy
 *
 * Version 2.0
 *
 * 11 Oct 2002
 *
 */

package edu.ucar.rap.sysview.appcore;

import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.TreeMap;
import java.util.Vector;

import edu.ucar.rap.sysview.extensions.DataMapperProxy;
import edu.ucar.rap.sysview.extensions.DatamapInfo;
import edu.ucar.rap.sysview.extensions.DatamapInfoList;
import edu.ucar.rap.sysview.extensions.IMapInfoConst;
import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.util118.UnixDate;

public class DataMapQueryStrategy extends QueryStrategy implements IMapInfoConst
{

  public DataMapQueryStrategy()
  {
  }

  /**
   * Returns a "StatusInfoList" given a list of hosts
   */
  public static Vector executeQuery( Vector hosts, Vector configInfos )
  {
    TreeMap dHostHash = new TreeMap();
    Enumeration e = hosts.elements();
    while( e.hasMoreElements() )
    {
    String host = (String)e.nextElement();
      dHostHash.put( host, "foo" ); // keys must be unique; ignore the value
    }
    Vector dHosts = new Vector();
    Iterator it = dHostHash.keySet().iterator();
    while( it.hasNext() )
    {
      dHosts.addElement( it.next() );
    }

    DatamapInfoList dataInfoList = new DatamapInfoList();
    // get parameter instance
    Parameters p = Parameters.getInstance();

    if (p.status.useLocalXML.getValue()) {
        dataInfoList.loadXMLSafely(dHosts);
    }
    else {
      DataMapperProxy dmProxy = new DataMapperProxy();
      dmProxy.requestUpdateStatusSafely(dataInfoList, dHosts);
    }

    if (Parameters.getInstance().verbose.getValue())
    {
      dataInfoList.print(System.out);
    }

    return dataInfoList;
  }

  public void updateStatus( SysViewStatus _status, Vector info )
  {
    DatasetStatus status = (DatasetStatus) _status;

    if( info == null || info.size() == 0 )
    {
      status.setRawStatus( status.RAW_STATUS_DOWN );
      status.setGraphicStatus();
      return;
    }

    DatamapInfoList infoList = (DatamapInfoList) info;

    DatasetObject dataset = status.getDataSet();
    //System.out.println("updating datasetstatus for: "  + dataset.getHostName() + " " + dataset.getDataType() + " : " + dataset.getDataDir() );
//    DatamapInfo oneDMI = infoList.findData( dataset.getHostName(), dataset.getDataType(),
    DatamapInfo oneDMI = infoList.findData( dataset.getHost(), dataset.getDataType(),
                                          dataset.getDataDir());
    if( oneDMI == null )
    {
      if (Parameters.getInstance().verbose.getValue()) {
	System.err.println( "WARNING: DataMapQueryStrategy.updateStatus() Cant find myself in info list!" );
	System.err.println( "         <" + dataset.getHost() + "> <" +
			    dataset.getDataType() + ">:<" + dataset.getDataDir() +">");
      }
      status.setRawStatus( status.RAW_STATUS_DOWN );
      status.setGraphicStatus();
      return;
    }

    lastQueryResults = oneDMI;

    // Save the data mapper information
    status.setStatusInfo( oneDMI );

    // Determine the datamap status based on the datamap info
    Date last_data = oneDMI.getTime( status.getLateReference() );

    //if there is a fileTime associated with this process, then it's info was retrieved from
     // an XML status file, and we need to use the file time as 'now' instead of the actual now
     //This is because files are only generated every 5 minutes, so data will usually appear late
     //  if we use the actual current time.
     UnixDate fileTime = ((DatamapInfo)oneDMI).getFileTime();
     Date now;
     if (fileTime != null)
       now = fileTime;
     else
       now = new Date();
    
    int lateDataSecs = status.getLateDataSecs();
    int veryLateDataSecs = status.getVeryLateDataSecs();

    Date late_data = new Date(now.getTime() - lateDataSecs*1000);
    Date very_late_data = new Date(now.getTime() - veryLateDataSecs*1000);

    if (last_data == null || last_data.before(very_late_data))
    {
      status.setRawStatus( status.RAW_STATUS_VERY_LATE_DATA );
    }
    else if (last_data.before(late_data))
    {
      status.setRawStatus( status.RAW_STATUS_LATE_DATA );
    }
    else
    {
      status.setRawStatus( status.RAW_STATUS_OK );
    }
    status.setGraphicStatus();
  }

}


