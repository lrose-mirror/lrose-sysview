// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ThreadPoolScheduler
//
//  $Id: ThreadPoolScheduler.java,v 1.5 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.server;

import edu.ucar.rap.util.misc.ThreadPool;

/**
 *  This scheduler uses a thread pool to schedule tasks.
 */
public class ThreadPoolScheduler implements Scheduler
{
  /** The prefix for naming the threads in the thread pool. */
  private static final String THREAD_PREFIX = "FIDOTask";

  /** The default minimum number of threads for the thread pool. */
  private static final int DEFAULT_MIN_THREADS = 1;
  /** The default maximum number of threads for the thread pool. */
  private static final int DEFAULT_MAX_THREADS = 5;

  /** The thread pool. */
  private ThreadPool threadPool;

  /**
   *  Create a new ThreadPoolScheduler using the default minimum and maximum
   *  threads.
   */
  public ThreadPoolScheduler() throws Exception
  {
    this( DEFAULT_MIN_THREADS, DEFAULT_MAX_THREADS );
  }

  /**
   *  Create a new ThreadPoolScheduler with a specified maximum
   *  number of threads.
   */
  public ThreadPoolScheduler( int maxThreads ) throws Exception
  {
    this( DEFAULT_MIN_THREADS, maxThreads );
  }

  /**
   *  Create a new ThreadPoolScheduler with a specified minimum and maximum
   *  number of threads.
   */
  public ThreadPoolScheduler( int minThreads, int maxThreads ) throws Exception
  {
    threadPool = new ThreadPool( THREAD_PREFIX, minThreads, maxThreads );
  }

  /**
   *
   */
  public void scheduleTask( TaskRunner taskRunner )
  {
    threadPool.queue( taskRunner );
  }
  
  public void setTimeout( int timeout )
  {
    threadPool.setTimeout( timeout );
  }
}


