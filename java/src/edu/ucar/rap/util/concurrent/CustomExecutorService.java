// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;

/**
 * Implementation of ThreadPoolExecutor that provides a means to use custom-built
 * FutureTasks to wrap submitted Callables and Runnables.  To use your own FutureTask
 * as a wrapper, extend this class and over-ride the createTask(...) methods. See
 * ComparingExecutorService as an example.
 * <p/>
 * This class provides a convenience constructor to create single-threaded
 * CustomExecutorServices.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public abstract class CustomExecutorService extends ThreadPoolExecutor
{
  /**
   * Constructs a single-threaded ExecutorService with the submitted BlockingQueue
   * @param queue BlockingQueue
   */
  public CustomExecutorService( BlockingQueue<Runnable> queue )
  {
    this(1, 1, 0L, TimeUnit.MILLISECONDS, queue);
  }

  public CustomExecutorService(int corePoolSize,
                                   int maximumPoolSize,
                                   long keepAliveTime,
                                   TimeUnit unit,
                                   BlockingQueue<Runnable> workQueue)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue);
  }

  public CustomExecutorService(int corePoolSize,
                                    int maximumPoolSize,
                                    long keepAliveTime,
                                    TimeUnit unit,
                                    BlockingQueue<Runnable> workQueue,
                                    ThreadFactory threadFactory)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory);
  }

  public CustomExecutorService(int corePoolSize,
                                    int maximumPoolSize,
                                    long keepAliveTime,
                                    TimeUnit unit,
                                    BlockingQueue<Runnable> workQueue,
                                    RejectedExecutionHandler handler)
  {
    super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, handler);
  }

  public CustomExecutorService(int corePoolSize,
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
   * Returns a <tt>FutureTask</tt> for the given runnable and default value.
   */
  protected abstract <T> FutureTask<T> createTask(Runnable runnable, T value);

  /**
   * Returns a <tt>FutureTask</tt> for the given callable task.
   */
  protected abstract <T> FutureTask<T> createTask(Callable<T> callable);

  public Future<? > submit(Runnable task)
  {
    if (task == null)throw new NullPointerException();
    FutureTask<Object> ftask = createTask(task, null);
    execute( (Runnable) ftask);
    return ftask;
  }

  public<T> Future<T> submit(Runnable task, T result)
  {
    if (task == null)throw new NullPointerException();
    FutureTask<T> ftask = createTask(task, result);
    execute(ftask);
    return ftask;
  }

  public<T> Future<T> submit(Callable<T> task)
  {
    if (task == null)throw new NullPointerException();
    FutureTask<T> ftask = createTask(task);
    execute(ftask);
    return ftask;
  }

  public<T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks)
  throws InterruptedException
  {
    if (tasks == null)
      throw new NullPointerException();
    List<Future<T>> futures = new ArrayList<Future<T>> (tasks.size());
    boolean done = false;
    try
    {
      for (Callable<T> t : tasks)
      {
        FutureTask<T> f = createTask(t);
        futures.add(f);
        execute(f);
      }
      for (Future<T> f : futures)
      {
        if (!f.isDone())
        {
          try
          {
            f.get();
          }
          catch (CancellationException ignore)
          {
          }
          catch (ExecutionException ignore)
          {
          }
        }
      }
      done = true;
      return futures;
    }
    finally
    {
      if (!done)
        for (Future<T> f : futures)
          f.cancel(true);
    }
  }

  public<T> List<Future<T>> invokeAll(Collection<? extends Callable<T>> tasks,
                                      long timeout, TimeUnit unit)
  throws InterruptedException
  {
    if (tasks == null || unit == null)
      throw new NullPointerException();
    long nanos = unit.toNanos(timeout);
    List<Future<T>> futures = new ArrayList<Future<T>> (tasks.size());
    boolean done = false;
    try
    {
      for (Callable<T> t : tasks)
        futures.add(createTask(t));

      long lastTime = System.nanoTime();

      // Interleave time checks and calls to execute in case
      // executor doesn't have any/much parallelism.
      Iterator<Future<T>> it = futures.iterator();
      while (it.hasNext())
      {
        execute( (Runnable) (it.next()));
        long now = System.nanoTime();
        nanos -= now - lastTime;
        lastTime = now;
        if (nanos <= 0)
          return futures;
      }

      for (Future<T> f : futures)
      {
        if (!f.isDone())
        {
          if (nanos <= 0)
            return futures;
          try
          {
            f.get(nanos, TimeUnit.NANOSECONDS);
          }
          catch (CancellationException ignore)
          {
          }
          catch (ExecutionException ignore)
          {
          }
          catch (TimeoutException toe)
          {
            return futures;
          }
          long now = System.nanoTime();
          nanos -= now - lastTime;
          lastTime = now;
        }
      }
      done = true;
      return futures;
    }
    finally
    {
      if (!done)
        for (Future<T> f : futures)
          f.cancel(true);
    }
  }
}


