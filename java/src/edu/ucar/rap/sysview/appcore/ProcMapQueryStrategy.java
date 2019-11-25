// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:20:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/*
 * ProcMapQueryStrategy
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

import edu.ucar.rap.sysview.extensions.IMapInfoConst;
import edu.ucar.rap.sysview.extensions.ProcmapInfo;
import edu.ucar.rap.sysview.extensions.ProcmapInfoList;
import edu.ucar.rap.sysview.params.Parameters;
import edu.ucar.rap.util118.UnixDate;

public class ProcMapQueryStrategy extends QueryStrategy implements IMapInfoConst
{

  public ProcMapQueryStrategy()
  {
  }


  /**
   * Returns a "StatusInfoList" given a list of hosts
   */
  public static Vector executeQuery( Vector hosts, Vector configInfos )
  {
    TreeMap pHostHash = new TreeMap();
    Enumeration e = hosts.elements();
    while( e.hasMoreElements() )
    {
      String host = (String)e.nextElement();
      pHostHash.put( host, "foo" ); // keys must be unique; ignore the value
    }
    Vector pHosts = new Vector();
    Iterator it = pHostHash.keySet().iterator();
    while( it.hasNext() )
    {
      pHosts.addElement( it.next() );
    }

    ProcmapInfoList procInfoList = new ProcmapInfoList();
    procInfoList.loadSafely(pHosts);

    if ( Parameters.getInstance().verbose.getValue())
    {
      procInfoList.print();
    }

    return procInfoList;
  }


  public void updateStatus( SysViewStatus _status, Vector info )
  {
    ProcessStatus status = (ProcessStatus) _status;

    if( info == null || info.size() == 0 )
    {
      status.setRawStatus( status.RAW_STATUS_DOWN );
      status.setGraphicStatus();
      return;
    }

    ProcmapInfoList infoList = (ProcmapInfoList)info;

    ProcessObject process = status.getProcess();
//    TreeMap onePMI = (TreeMap)infoList.findProcessByHost( process.getHostName(), process.getProcessName(),
    TreeMap onePMI = (TreeMap)infoList.findProcessByHost( process.getHost(), process.getProcessName(),
                                             process.getProcessInstance());
    if( onePMI == null )
    {
      if (Parameters.getInstance().verbose.getValue()) {
	System.err.println( "WARNING: ProcMapQueryStrategy.updateStatus() Cant find myself in info list!" );
	System.err.println( "         " + process.getHost() + "   " +
			    process.getProcessName() + " : " + process.getProcessInstance() );
      }
      status.setRawStatus( status.RAW_STATUS_DOWN );
      status.setGraphicStatus();
      return;
    }

    lastQueryResults = onePMI;

    // Save the data mapper information
    status.setStatusInfo( onePMI );

    Date heartbeat_time = (Date)onePMI.get( KEY_HB_TIME );
    Date lastRegistration_time = (Date) onePMI.get( KEY_LAST_REG_TIME );

    if (heartbeat_time == null)
    {
      status.setRawStatus( status.RAW_STATUS_DOWN );
    }
    else
    {
      // If the last registration time is more recent than the heartbeat
      // time, use it instead
      if (lastRegistration_time != null
          && heartbeat_time.before(lastRegistration_time))
      {
        heartbeat_time = lastRegistration_time;
      }
      Integer reg_interval_Int = (Integer)onePMI.get( KEY_MAX_REG_INTERVAL );
      long reg_interval = reg_interval_Int.longValue();

      //if there is a fileTime associated with this process, then it's info was retrieved from
      // an XML status file, and we need to use the file time as 'now' instead of the actual now
      //This is because files are only generated every 5 minutes, so data will usually appear late
      //  if we use the actual current time.
      UnixDate fileTime = ((ProcmapInfo)onePMI).getFileTime();
      Date now;
      if (fileTime != null)
        now = fileTime;
      else
        now = new Date();

      Date reg_time = new Date(now.getTime() - reg_interval);

      if (heartbeat_time.before(reg_time))
      {
        status.setRawStatus( status.RAW_STATUS_LATE );
      }
      else
      {
        status.setRawStatus( status.RAW_STATUS_OK );
      }
    }

    status.setGraphicStatus();
  }
}


