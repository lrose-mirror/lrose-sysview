// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:45:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  PollMeisterThread
//
//  $Id: PollMeisterThread.java,v 1.14 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import java.util.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.util.misc.ThreadPool;

/**
 *  This class implements the poll meister thread, which runs
 *  poll meister tasks at regular intervals.
 */
public class PollMeisterThread implements Runnable, IConfigurable
{
  /**  Prefix for all poll meister tasks. */
  private static final String TASK_THREAD_PREFIX = "PollMeisterTask";

  /**  Amount of time to wait in the loop (in ms). */
  private static final int SLEEP_TIME = 1000;

  /**  The singleton instance. */
  private static PollMeisterThread instance;

  /**  The minimum number of threads. */
  private int minThreads;

  /**  The maximum number of threads. */
  private int maxThreads;

  /**  Multiply db_sleep_count by SLEEP_TIME to determine the database task interval. */
  private int dbSleepCount;

  /**  Multiply file_sleep_count by SLEEP_TIME to determine the file task interval. */
  private int fileSleepCount;

  /** When set to true, the poll meister thread will stop. */
  private boolean stop = false;

  /** The list of poll meister tasks. */
  private ArrayList pollMeisterTasks = new ArrayList();

  /** The thread pool. */
  private ThreadPool taskThreadPool;

  /**
   *  Create a new PollMeisterThread instance.
   */
  private PollMeisterThread()
  {
  }

  /**
   *  Get the singleton instance.
   */
  public static PollMeisterThread getInstance()
  {
    if( instance == null )
    {
      instance = new PollMeisterThread();
      instance.init();
    }
    return instance;
  }

  /**
   *  initialize the poll meister thread.
   */
  public void init()
  {
    try
    {
      configure();
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Creating thread pool. " );
      taskThreadPool = new ThreadPool( TASK_THREAD_PREFIX, minThreads, maxThreads );
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_UPDATE, "Couldn't create thread pool.", t );
    }
  }

  /**
   *  Run the poll meister thread.
   */
  public void run()
  {
    try
    {
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Starting poll meister thread." );

      int dbCount = 0;
      int fileCount = 0;

      while( ! stop )
      {
        sleep( SLEEP_TIME );

        boolean doDb = false;
        boolean doFile = false;

        // See if it is time to run the database tasks.
        if( ( dbCount % dbSleepCount ) == 0 )
        {
          doDb = true;
        }

        // See if it is time to run the file tasks.
        if( ( fileCount % fileSleepCount ) == 0 )
        {
          doFile = true;
        }

        if( doDb || doFile )
        {
          synchronized( pollMeisterTasks )
          {
            Iterator iter = pollMeisterTasks.iterator();
            while( iter.hasNext() )
            {
              IPollMeisterTask task = (IPollMeisterTask)iter.next();
              if( ( ( task instanceof DBPollMeisterTask ) && doDb ) ||
                  ( ( task instanceof FilePollMeisterTask ) && doFile ) )
              {
                ServerLog.debug( ServerLog.MODULE_UPDATE, "Scheduling task: " + task.getDataType() );
                taskThreadPool.queue( task );
              }
            }
          }
        }

        dbCount++;
        fileCount++;
      }

    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_UPDATE, "Caught exception.", t );
    }
    finally
    {
      ServerLog.debug( ServerLog.MODULE_UPDATE, "Stopping poll meister thread." );
    }
  }

  /**
   *  Add a poll meister task.
   *
   *  @param task The task to add.
   */
  public void addTask( IPollMeisterTask task )
  {
    ServerLog.debug( ServerLog.MODULE_UPDATE, "Adding task: " + task.getDataType() + " Thread: " + Thread.currentThread() );
    //  Run the task once before adding to pollMeisterTasks
//    if( task instanceof FilePollMeisterTask )
//    {
//    }
    synchronized( pollMeisterTasks )
    {
      //task.run();
      pollMeisterTasks.add( task );
    }
  }

  /**
   *  Remove a poll meister task.
   *
   *  @param task The task to remove.
   */
  public void removeTask( IPollMeisterTask task )
  {
    ServerLog.debug( ServerLog.MODULE_UPDATE, "Removing task: " + task.getDataType() );
    synchronized( pollMeisterTasks )
    {
      pollMeisterTasks.remove( task );
    }
  }

  /**
   *  Stop the poll meister thread.
   */
  public void stop()
  {
    stop = true;
  }

  /**
   *  Sleep for a given amount of time.
   *
   *  @param ms The amount of time to sleep in milliseconds.
   */
  private void sleep( long ms )
  {
    try
    {
      Thread.sleep( ms );
    }
    catch( Throwable ignore ) {}
  }

  /**
   *  Configure the Pollmeister thread.
   */
  public void configure()
  {
    ServerSettings settings = ServerSettings.getInstance();
    dbSleepCount = settings.getValueInt( ServerSettings.POLLMEISTER_SLEEP_TIME_DB_NAME );
    fileSleepCount = settings.getValueInt( ServerSettings.POLLMEISTER_SLEEP_TIME_FILE_NAME );
    minThreads = settings.getValueInt( ServerSettings.POLLMEISTER_MIN_THREADS_NAME );
    maxThreads = settings.getValueInt( ServerSettings.POLLMEISTER_MAX_THREADS_NAME );
  }

  /**
   *  Get a string representation of the configuration.
   */
  public String getConfiguration()
  {
    StringBuffer conBuf = new StringBuffer();
    conBuf.append( "PollMeisterThread configuration:\n" );
    conBuf.append( "  Minimum Threads: " + minThreads + "\n" );
    conBuf.append( "  Maximum Threads: " + maxThreads + "\n" );
    conBuf.append( "  DB Sleep Time: " + dbSleepCount + "\n" );
    conBuf.append( "  File Sleep Time: " + fileSleepCount + "\n" );
    return conBuf.toString();
  }
}


