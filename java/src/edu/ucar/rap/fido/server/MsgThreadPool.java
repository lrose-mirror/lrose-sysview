// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:44:43 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MsgThreadPool
//
//  $Id: MsgThreadPool.java,v 1.9 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.server;

import edu.ucar.rap.util.misc.ThreadPool;

/**
 *  This class handles thread pooling for FIDO server messages.  The public interface
 *  consists of two static methods: queue() and stopThreads().
 */
public class MsgThreadPool implements IConfigurable
{
  /** Prefix for naming message threads. */
  private static String MSG_THREAD_PREFIX = "FIDOMsg";

  /** The singleton instance. */
  private static MsgThreadPool instance;

  /** The message thread pool. */
  private ThreadPool threadPool;

  /** The maximum number of message threads. */
  private int maxThreads;

  /** The minimum number of message threads. */
  private int minThreads;

  /**
   *  Get the singleton instance.
   */
  public static MsgThreadPool getInstance()
  {
    if( instance == null )
    {
      instance = new MsgThreadPool();
      instance.init();
    }
    return instance;
  }

  /**
   *  Create the singleton instance.
   */
  private MsgThreadPool()
  {
  }

  /**
   *  Initialize the message thread pool.
   */
  private void init()
  {
    configure();
    try
    {
      threadPool = new ThreadPool( MSG_THREAD_PREFIX, minThreads, maxThreads );
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_MSG_HANDLER, "Couldn't create thread pool.", t );
    }
  }

  /**
   *  Configure the message thread pool.
   */
  public void configure()
  {
    ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Configuring MsgThreadPool" );
    ServerSettings settings = ServerSettings.getInstance();
    int mint = settings.getValueInt( ServerSettings.MESSAGES_MIN_THREADS_NAME );
    if( threadPool != null && mint != minThreads )
    {
      ServerLog.warning( ServerLog.MODULE_MSG_HANDLER, "Cannot change minimum number of threads." );
    }
    else
    {
      minThreads = mint;
    }

    int maxt = settings.getValueInt( ServerSettings.MESSAGES_MAX_THREADS_NAME );
    if( threadPool != null && maxt < maxThreads )
    {
      ServerLog.warning( ServerLog.MODULE_MSG_HANDLER, "Cannot reduce maximum number of threads." );
    }
    else
    {
      maxThreads = maxt;
      if( threadPool != null )
      {
        try
        {
          threadPool.setThreadMaximum( maxThreads );
        }
        catch( Throwable t )
        {
          ServerLog.error( ServerLog.MODULE_MSG_HANDLER, "Couldn't set thread maximum", t );
        }
      }
    }
  }

  /**
   *  Get a string representaion of the configuration.
   */
  public String getConfiguration()
  {
    StringBuffer conBuf = new StringBuffer();
    conBuf.append( "MsgThreadPool configuration:\n" );
    conBuf.append( "  Minimum Threads: " + minThreads + "\n" );
    conBuf.append( "  Maximum Threads: " + maxThreads + "\n" );
    return conBuf.toString();
  }

  /**
   *  Get the thread pool.
   */
  private ThreadPool getThreadPool()
  {
    return threadPool;
  }

  /**
   *  Schedule a Runnable for execution.
   */
  public static void queue( Runnable task )
  {
    ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Queueing message task" );
    ThreadPool threadPool = MsgThreadPool.getInstance().getThreadPool();
    ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Entering synchronized section 1." );
    synchronized( threadPool )
    {
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Entered synchronized section 1." );
      threadPool.queue( task );
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Exiting synchronized section 1." );
    }
  }

  /**
   *  Stop threads.
   */
  public static void stopThreads()
  {
    ServerLog.debug( ServerLog.MODULE_MSG_HANDLER, "Stopping all task" );
    ThreadPool threadPool = MsgThreadPool.getInstance().getThreadPool();
    ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Entering synchronized section 2." );
    synchronized( threadPool )
    {
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Entered synchronized section 2." );
      threadPool.stopThreads();
      ServerLog.verbose( ServerLog.MODULE_MSG_HANDLER, "Exiting synchronized section 2." );
    }
  }
}


