// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:42 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.client.*;
import edu.ucar.rap.fido2.task.*;
import java.util.*;

public class TestTaskSender implements ITaskSender
{
  public TestTaskSender()
  {
  }

  public void sendTask( Task task )
  {
    //  Send the task to the server.
    //
    //  task ====> Server,  task goes to the server
    //  serverTask <===== Server, server sends back serverTask
    //
    Task serverTask = TestServer.getInstance().runTask( task );
    //  So copy the output and the log list from the serverTask
    //  to the task.
    task.setOutput( serverTask.getOutput() );
    List serverLogList = serverTask.getLogList();
    Iterator iter = serverLogList.iterator();
    while( iter.hasNext() )
    {
      TaskLogItem logItem = (TaskLogItem)iter.next();
    }
    IncomingQueue.getQueue().enqueue( task );
  }
}
