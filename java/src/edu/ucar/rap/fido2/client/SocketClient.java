// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:7 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  SocketClient
//
//  $Id: SocketClient.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.client;

import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.xml.EnvironmentVariables;

public class SocketClient
{
  private static final int NUM_TASKS = 100;

  private TaskProcessor processor = new TaskProcessor( new SocketTaskSender() );
  private TaskReceiver receiver = new TaskReceiver();
  private int numDone = 0;

  class TaskThread implements Runnable
  {
    Task task;

    TaskThread( Task task )
    {
      this.task = task;
    }

    public void run()
    {
      TaskCompletionHandler handler = new NotifyCompletionHandler();
      task.setCompletionHandler( handler );

      synchronized( task )
      {
        try
        {
          OutgoingQueue.getQueue().enqueue( task );
          task.wait();
        }
        catch( InterruptedException ie )
        {
        }
      }
      edu.ucar.rap.fido2.test.TestInteger testInt = (edu.ucar.rap.fido2.test.TestInteger)task.getInput();
      Integer input = testInt.getInteger();
      Integer output = (Integer)task.getOutput();
      if( output != null )
      {
        task.logInfo( "SocketClient", "Output: "+ output + " (should be " + ( ( input.intValue() ) * ( input.intValue() ) ) + ")." );
      }
      else
      {
        task.logError( "SocketClient", "Task had no output." );
      }
      task.dumpLog();
      incrementNumDone();
    }
  }

  public SocketClient()
  {
  }

  void incrementNumDone()
  {
    numDone++;
  }

  int getNumDone()
  {
    return numDone;
  }

  public void runTasks()
  {
    try
    {
      processor.startProcessor();
      receiver.startTaskReceiver();

      for( int i = 0; i < NUM_TASKS; i++ )
      {
        Integer input = new Integer( i + 1 );
        Task task = new Task( new edu.ucar.rap.fido2.test.TestInteger( input ) );
        task.logDebug( "TestClient", "Created new task." );

        TaskCompletionHandler handler = new NotifyCompletionHandler();
        task.setCompletionHandler( handler );

        Thread t = new Thread( new TaskThread( task ) );
        t.start();
      }

      Thread.sleep( 5000 );
    }
    catch( Throwable t )
    {
      System.err.println( "TestClient caught unexpected exception: " + t );
      t.printStackTrace();
    }
    finally
    {
      processor.stopProcessor();
      receiver.stopTaskReceiver();

      System.out.println( "\nCompleted " + getNumDone() + " out of " + NUM_TASKS );
    }
  }

  public static void main( String [] args )
  {
    EnvironmentVariables.init( args );
    SocketClient client = new SocketClient();
    client.runTasks();
  }
}


