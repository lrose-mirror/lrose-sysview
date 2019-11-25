// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.server.*;
import edu.ucar.rap.fido2.task.*;

public class TestServer
{
  private static TestServer instance;

  private Initiator initiator = new Initiator();
  private Proactor proactor = new Proactor();

  private TestServer()
  {
    initiator.startInitiator();
    proactor.startProactor();
  }

  public void stopServer()
  {
    initiator.stopInitiator();
    proactor.stopProactor();
  }

  public static TestServer getInstance()
  {
    if( instance == null )
    {
      synchronized( TestServer.class )
      {
        if( instance == null )
        {
          instance = new TestServer();
        }
      }
    }
    return instance;
  }

  public Task runTask( Task t )
  {
    //  First make a copy of the task.  Don't need to make a deep
    //  copy because only the task itself needs to be a separate instance
    //  from the task in the client, so the wait/notify will work properly.
    Task task = new Task( t.getInput() );

    TaskCompletionHandler handler = new NotifyCompletionHandler();
    task.setCompletionHandler( handler );

    //  Add the task to the input queue and wait for the results.
    synchronized( task )
    {
      try
      {
        InputQueue.getQueue().enqueue( task );
        task.wait();
      }
      catch( InterruptedException ie )
      {
        System.err.println( "The server is no longer waiting." );
      }
    }

    //  Return the task to the client.
    return task;
  }
}
