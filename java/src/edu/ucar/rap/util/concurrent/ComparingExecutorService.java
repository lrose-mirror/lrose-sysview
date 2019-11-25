// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:31 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * Implementation of CustomExecutorService that wraps Callables and Runnables in
 * ComparableFutureTasks. This allows the executor to use a *Priority*BlockingQueue
 * (which will compare the ComparableFutureTasks).
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class ComparingExecutorService extends CustomExecutorService
{
  /**
   * Constructs a single-threaded ExecutorService with a PriorityBlockingQueue
   * @param queue BlockingQueue
   */
  public ComparingExecutorService()
  {
    this( new PriorityBlockingQueue() );
  }

  /**
   * Constructs a single-threaded ExecutorService with the submitted BlockingQueue
   * @param queue BlockingQueue
   */
  public ComparingExecutorService( BlockingQueue<Runnable> queue )
  {
    super(queue);
  }

  public ComparingExecutorService(int corePoolSize,
                                   int maximumPoolSize,
                                   long keepAliveTime,
                                   TimeUnit unit,
                                   BlockingQueue<Runnable> workQueue)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
  }

  public ComparingExecutorService(int corePoolSize,
                                    int maximumPoolSize,
                                    long keepAliveTime,
                                    TimeUnit unit,
                                    BlockingQueue<Runnable> workQueue,
                                    ThreadFactory threadFactory)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory);
  }

  public ComparingExecutorService(int corePoolSize,
                                    int maximumPoolSize,
                                    long keepAliveTime,
                                    TimeUnit unit,
                                    BlockingQueue<Runnable> workQueue,
                                    RejectedExecutionHandler handler)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, handler);
  }

  public ComparingExecutorService(int corePoolSize,
                                    int maximumPoolSize,
                                    long keepAliveTime,
                                    TimeUnit unit,
                                    BlockingQueue<Runnable> workQueue,
                                    ThreadFactory threadFactory,
                                    RejectedExecutionHandler handler)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
  }

  /**
   * Returns a <tt>ComparableFutureTask</tt> for the given runnable and default value.
   * The submitted Runnable must be Comparable or the wrapping ComparableFutureTask
   * will throw a RuntimeException.
   */
  protected<T> FutureTask<T> createTask(Runnable runnable, T value)
  {
    return new ComparableFutureTask(runnable, value);
  }

  /**
   * Returns a <tt>ComparableFutureTask</tt> for the given callable task.
   * The submitted Callable must be Comparable or the wrapping ComparableFutureTask
   * will throw a RuntimeException.
   */
  protected<T> FutureTask<T> createTask(Callable<T> callable)
  {
    return new ComparableFutureTask(callable);
  }
}


