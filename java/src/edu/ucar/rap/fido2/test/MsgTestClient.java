// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido2.client.*;
import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.msg.*;

public class MsgTestClient
{
  private TaskProcessor processor = new TaskProcessor( new SocketTaskSender() );
  private TaskReceiver receiver = new TaskReceiver();

  public MsgTestClient()
  {
  }

  private void testDirList()
  {
    FIDORequest request = FIDORequestFactory.createDirListRequest( DataType.RANGESURFACE );
    request.put( FIDOMsgConst.KEY_DIR_NAME, "/d1/" );
    Msg msg = request.getMsg();
    Task task = new Task( msg );
    TaskCompletionHandler handler = new NotifyCompletionHandler();
    task.setCompletionHandler( handler );

    synchronized( task )
    {
      OutgoingQueue.getQueue().enqueue( task );
      try
      {
        task.wait();
      }
      catch( InterruptedException ignore ) {}
    }

    task.dumpLog();
    Msg msg2 = (Msg)task.getOutput();
    String [] dirList = (String [])msg2.get( FIDOMsgConst.KEY_DIR_LIST );
    for( int i = 0; i < dirList.length; i++ )
    {
      System.out.println( dirList[ i ] );
    }
  }

  private void testGetData()
  {
    FIDORequest request = FIDORequestFactory.createGetDataRequest( DataType.RANGESURFACE );
    request.setSiteCode( "dpg_s1" );
    Msg msg = request.getMsg();
    Task task = new Task( msg );
    TaskCompletionHandler handler = new NotifyCompletionHandler();
    task.setCompletionHandler( handler );

    synchronized( task )
    {
      OutgoingQueue.getQueue().enqueue( task );
      try
      {
        task.wait();
      }
      catch( InterruptedException ignore ) {}
    }
    task.dumpLog();
    Msg msg2 = (Msg)task.getOutput();
    FIDOResponse response = new FIDOResponse( msg2 );
    DataSet ds = response.getDataSet();

    System.out.println( ds.toString() );
  }

  private void runTasks()
  {
    try
    {
      processor.startProcessor();
      receiver.startTaskReceiver();

      testDirList();
      testGetData();
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }

  public static void main( String [] args )
  {
    MsgTestClient client = new MsgTestClient();
    client.runTasks();
  }
}
