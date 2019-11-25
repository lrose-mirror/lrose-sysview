// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//
//
//  $Id: DispatchQueue.java,v 1.2 2012/09/25 16:51:55 gaydos Exp $
//

package edu.ucar.rap.util.misc;

import java.util.*;

/**
 *   This class implements a dispatch queue for tasks.  Each task is
 *   associated with an id. The dispatch queue
 *   uses a thread pool to run the tasks.  In addition, the dispatch queue
 *   will not let more than one task for a given id execute at the same time.
 *
 *   The dispatch queue will also check for duplicate tasks (i.e. Tasks of the
 *   same type for the same id.)  Duplicate tasks will not be added to the
 *   queue.
 */
public class DispatchQueue
{
  /** Default number of threads for the thread pool. */
  private static final int DEFAULT_MAX_THREADS = 4;

  /** The thread pool for the job tasks. */
  private ThreadPool threadPool;

  //  The task queue and the set of running ids should be accessed through
  //  the same lock, otherwise deadlock could occur.  So synchronize on
  //  collectionMonitor before adding, removing, or iterating on either of these
  //  collections.

  /** The monitor used for synchronizing the two collections. */
  private Object collectionMonitor = new Object();

  /** The queue of tasks to be run. */
  private LinkedList taskQueue = new LinkedList();

  /** The set of ids of currently running tasks. */
  private Set runningIDs = new HashSet();

  /**
   *  The consumer, which pulls tasks off the queue and hands them off
   *  to the thread pool.
   */
  private QueueConsumer consumer;
  private Thread consumerThread;

  /**
   *  This class adapts a Runnable to work with the DispatchQueue.
   *  This class executes the Runnable, and then notifies the DispatchQueue
   *  when the task completes.
   */
  private final class DispatchQueueTask implements Runnable
  {
    /** The job id. */
    private Object id;
    /** The job task. */
    private Runnable r;

    DispatchQueueTask( Object id, Runnable r )
    {
      this.id = id;
      this.r = r;
    }

    Object getID()
    {
      return id;
    }

    Runnable getRunnable()
    {
      return r;
    }

    public void run()
    {
      r.run();
      notifyDone( id );
    }

    /**
     *  Determine if two instances of DispatchQueueTask are equal.  They are
     *  equal if they both have the same id and the class of the Runnables are
     *  the same.
     *
     * @param o Object
     * @return boolean
     */
    public boolean equals( Object o )
    {
      boolean retval = false;
      if( o instanceof DispatchQueueTask )
      {
        if( id.equals( ((DispatchQueueTask)o).getID() ) &&
            r.getClass().equals( ((DispatchQueueTask)o).getRunnable().getClass() ) )
        {
          retval = true;
        }
      }
      return retval;
    }
  }

  /**
   *   This class works on the task queue, removing the tasks and handing
   *   them off to the thread pool.
   */
  private final class QueueConsumer implements Runnable
  {
    /** Flag indicating whether the thread should be stopped. */
    private boolean stopMe = false;

    /**
     *   Work on the queue.
     */
    public void run()
    {
      //
      //  Loop forever, or until someone sets the stopMe flag.
      //
      while( !stopMe )
      {
        synchronized( collectionMonitor )
        {
          if( ! taskQueue.isEmpty() )
          {
            //   Iterate through the list of tasks, get the id and check it against
            //   the set of running ids, if its not there it is okay to run.  If it
            //   is there then skip it and move on to the next task.
            Iterator iter = taskQueue.iterator();
            while( iter.hasNext() )
            {
              DispatchQueueTask task = ( DispatchQueueTask ) iter.next();

              if( !runningIDs.contains( task.getID() ) )
              {
                //  All clear to run the task.
                //
                //  Remove the task from the queue, add the id to the set
                //  of running ids, and hand the task over to the thread
                //  pool.  The thread pool will take care of actually running
                //  the task when a thread is available.  After completion,
                //  the task will notify the JobDispatchQueue that the task
                //  has completed, thus allowing another task with this id
                //  to be run.
                iter.remove();
                runningIDs.add( task.getID() );
                threadPool.queue( task );
              }

            }
          }


          try
          {
            collectionMonitor.wait();
          }
          catch( InterruptedException ignore )
          {
          }
        }
      }
    }

    /**
     *  Stop the consumer thread.
     */
    public void stop()
    {
      synchronized( collectionMonitor )
      {
        stopMe = true;
        collectionMonitor.notifyAll();
      }
    }

  }


  /**
   *  Create a JobDispatchQueue instance.  This constructor automatically
   *  starts the queue.
   *
   * @throws Exception
   */
  public DispatchQueue() throws Exception
  {
    this( DEFAULT_MAX_THREADS, true );
  }

  /**
   *  Create a JobDispatchQueue instance.  This constructor automatically
   *  starts the queue.
   *
   * @param maxThreads int
   */
  public DispatchQueue( int maxThreads ) throws Exception
  {
    this( maxThreads, true );
  }

  /**
   *  Create a JobDispatchQueue instance.
   *
   * @param maxThreads int The maximum number of threads in the thread pool.
   * @param start boolean If true, then the queue starts automatically.
   * @throws Exception
   */
  public DispatchQueue( int maxThreads, boolean start ) throws Exception
  {
    threadPool = new ThreadPool( "JobDispatchQueue", 1, maxThreads );
    consumer = new QueueConsumer();
    consumerThread = new Thread( consumer );
    consumerThread.setDaemon( true );

    if( start )
    {
      startQueue();
    }
  }

  /**
   *  Start the queue consumer thread.
   */
  public void startQueue()
  {
    consumerThread.start();
  }

  public void stopQueue()
  {
    //  Tell the consumer to stop, this will cause the run loop to terminate.
    consumer.stop();
  }

  /**
   * Add a task to the queue.  The task will only be added if there is not
   * already a duplicate task on the queue.
   *
   * @param id Object
   * @param r Runnable
   * @return True if the task was added, false otherwise.
   */
  public boolean addTask( Object id, Runnable r )
  {
    DispatchQueueTask task = new DispatchQueueTask( id, r );
    boolean retval = false;
    synchronized( collectionMonitor )
    {
      if( ! duplicateTasks( task ) )
      {
        taskQueue.addLast( task );
        collectionMonitor.notifyAll();
        retval = true;
      }
    }
    return retval;
  }

  /**
   *  Checks to see if there is already the same task for the same id.
   *
   * @param task DispatchQueueTask
   * @return boolean Returns true if the task already exists for the id.
   */
  private boolean duplicateTasks( DispatchQueueTask task )
  {
    boolean val = false;
    synchronized( collectionMonitor )
    {
      val = taskQueue.contains( task );
    }
    return val;
  }

  /**
   *  Notify the JobDispatchQueue that a task has completed for a given id.
   *  The queue is then free to start another task for that id.
   *
   * @param id Object The id of the completed task.
   */
  private void notifyDone( Object id )
  {
    synchronized( collectionMonitor )
    {
      // Remove the id from the set
      runningIDs.remove( id );
      collectionMonitor.notifyAll();
    }
  }

  /**
   *  Get the number of tasks currently waiting to be run in the queue.
   *
   * @return int
   */
  public int getQueueSize()
  {
    int val = 0;
    synchronized( collectionMonitor )
    {
      val = taskQueue.size();
    }
    return val;
  }

  /**
   *  Get the number of tasks currently executing.
   */
  public int getNumExecutingTasks()
  {
    int val = 0;
    synchronized( collectionMonitor )
    {
      val = runningIDs.size();
    }
    return val;
  }

}


