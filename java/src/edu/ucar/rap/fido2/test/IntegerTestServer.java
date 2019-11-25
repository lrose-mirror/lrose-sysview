// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:44 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IntegerTestServer
//
//  $Id: IntegerTestServer.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.test;

import edu.ucar.rap.fido2.server.*;
import edu.ucar.rap.fido2.task.*;
import edu.ucar.rap.fido2.util.*;
import java.util.*;

public class IntegerTestServer
{
  //  Start the initiator
  private Initiator initiator = new Initiator();
  private Proactor proactor = new Proactor();
  private List tasks = new ArrayList();

  class TaskThread implements Runnable
  {
    Task task;
    boolean verbose = false;
    int intInput;

    TaskThread( Task task, boolean verbose )
    {
      this.task = task;
      this.verbose = verbose;
      Integer integer = (Integer)task.getInput();
      intInput = integer.intValue();
    }

    public void run()
    {
      TaskCompletionHandler handler = new NotifyCompletionHandler();
      task.setCompletionHandler( handler );

      synchronized( task )
      {
        try
        {
          InputQueue.getQueue().enqueue( task );
          task.wait();
        }
        catch( InterruptedException ie )
        {
        }
      }
      Integer output = (Integer)task.getOutput();
      if( output != null )
      {
        task.logInfo( "IntegerTestServer", "Output: "+ output + " (should be " + ( ( intInput ) * ( intInput ) ) + ")." );
      }
      else
      {
        task.logError( "IntegerTestServer", "Task had no output." );
      }
      if( verbose )
      {
        task.dumpLog();
      }
    }
  }

  public void runTasks( boolean multithreaded, boolean verbose )
  {
    try
    {
      //  start initiator and proactor
      try
      {
        Scheduler scheduler =  new ThreadPoolScheduler( 4 );
        initiator.setScheduler( scheduler );
      }
      catch( Exception e )
      {
        System.err.println( "Couldn't create scheduler: " + e.getMessage() );
      }
      initiator.startInitiator();
      proactor.startProactor();

      for( int i = 0; i < 100; i++ )
      {
        Integer input = new Integer( i + 1 );
        Task task = new Task( input );
        task.logDebug( "IntegerTestServer", "Created new task." );
        tasks.add( task );

        TaskThread taskThread = new TaskThread( task, verbose );
        if( multithreaded )
        {
          Thread t = new Thread( taskThread );
          t.start();
        }
        else
        {
          taskThread.run();
        }
      }

      try
      {
        Thread.sleep( 30000 );
      }
      catch( InterruptedException ie ) {}
    }
    catch( Throwable t )
    {
      System.err.println( "IntegerTestServer caught unexpected exception: " + t );
      System.err.println( "IntegerTestServer shutting down." );
    }
    finally
    {
      initiator.stopInitiator();
      proactor.stopProactor();
    }
  }

  public List getTasks()
  {
    return tasks;
  }

  public static void main(String[] args)
  {
    IntegerTestServer server = new IntegerTestServer();
    server.runTasks( true, true );
  }
}
