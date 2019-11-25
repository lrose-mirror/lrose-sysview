// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.HashMap;
import java.util.Map;

import java.util.logging.Logger;
import java.util.Iterator;
import java.util.Set;

/**
 * Keeps a Map of CommandExecutors requested by other classes.  Requests are made with
 * getExecutor( String executorId ) - if a CommandExecutor for this ID has not yet been
 * constructed, one is constructed and added to the Map before being returned; otherwise,
 * the existing CommandExecutor associated with this ID is returned from the Map.
 * <p/>
 * This allows various groups of classes to share a single CommandExecutor, and to be able
 * to shutdown this shared executor at will without affecting the executors shared by other
 * groups of classes.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 * @see edu.ucar.rap.util.concurrent.Command
 * @see edu.ucar.rap.util.concurrent.CommandExecutor
 */
public class CommandExecutorFactory
{
  private static final Logger _log = Logger.getLogger(CommandExecutorFactory.class.getName());

  /**
   * ID of the default CommandExecutor
   */
  private static final String DEFAULT_POOL = "DEFAULT_POOL";

  private static CommandExecutorFactory _instance;

  private Map<String,CommandExecutor> _id2Executor = new HashMap();

  private CommandExecutorFactory() {}

  private static CommandExecutorFactory getInstance()
  {
    if (_instance == null)
      _instance = new CommandExecutorFactory();

    return _instance;
  }

  /**
   * If a CommandExecutor for this ID has not yet been  constructed, one is constructed
   * and added to the Map before being returned; otherwise,  the existing CommandExecutor
   * associated with the submitted ID is returned from the Map.
   *
   * @param executorId String
   * @return CommandExecutor
   */
  public static CommandExecutor getExecutor( String executorId )
  {
    return getInstance().get( executorId );
  }

  /**
   * Calls getExecutor( DEFAULT_POOL )
   *
   * @return CommandExecutor
   */
  public static CommandExecutor getExecutor()
  {
    return getExecutor( DEFAULT_POOL );
  }

  /**
   * Resume all CommandExecutors
   */
  public static void resume()
  {
    getInstance().resumeAll();
  }

  /**
   * Resume the specified CommandExecutor
   *
   * @param executorId String
   */
  public static void resume( String executorId )
  {
    getInstance().resumeOne( executorId );
  }

  /**
   * Shut down all CommandExecutors immediately.
   * Waits a maximum of waitTimeMs for shutdown to complete before returning.
   * Shuts down the DEFAULT_POOL last.
   *
   * @param waitTimeMs long
   */
  public static void shutdown( long waitTimeMs )
  {
    getInstance().shutdownAll( waitTimeMs );
  }

  /**
   * Shut down the specified CommandExecutor immediately.
   * Waits a maximum of waitTimeMs for shutdown to complete before returning.
   *
   * @param executorId String
   * @param waitTimeMs long
   */
  public static void shutdown( String executorId, long waitTimeMs )
  {
    getInstance().shutdownOne( executorId, waitTimeMs );
  }

  /**************** PRIVATE METHODS ****************/
  private CommandExecutor get( String executorId )
  {
    CommandExecutor executor = null;

    synchronized( _id2Executor )
    {
      executor = instantiate( executorId );
    }

    return executor;
  }

  private CommandExecutor instantiate( String executorId )
  {
    CommandExecutor executor = _id2Executor.get( executorId );
    if( executor == null )
    {
      executor = new CommandExecutor( executorId );
      _id2Executor.put( executorId, executor );
    }

    return executor;
  }

  private void resumeOne( String executorId )
  {
    // Put a newly-instantiated executor in the Map.
    synchronized( _id2Executor )
    {
      _id2Executor.remove( executorId );
      instantiate( executorId );
    }
  }

  private void resumeAll()
  {
    synchronized( _id2Executor )
    {
      Set executorIds = _id2Executor.keySet();
      String thisId = null;
      for( Iterator<String> i = executorIds.iterator(); i.hasNext(); )
      {
        thisId = i.next();
        _id2Executor.put( thisId, new CommandExecutor(thisId) );
      }
    }
  }

  private void shutdownOne( String executorId, long waitTimeMs )
  {
    // Ensure that this executor is in the Map so subsequent attempts
    // to use it will access a "shutdown" executor, and thus fail.
    synchronized( _id2Executor )
    {
      CommandExecutor executor = instantiate( executorId );
      executor.shutdown( waitTimeMs );
    }
  }

  private void shutdownAll( long waitTimeMs )
  {
    synchronized( _id2Executor )
    {
      Map.Entry<String,CommandExecutor> a = null;
      for( Iterator i = _id2Executor.entrySet().iterator(); i.hasNext(); )
      {
        a = (Map.Entry<String,CommandExecutor>) i.next();
        // Shut down all but the DEFAULT POOL
        if( a.getKey().equals( DEFAULT_POOL ) )
          continue;

        a.getValue().shutdown( waitTimeMs );
      }

      // Now shut down the DEFAULT_POOL
      get( DEFAULT_POOL ).shutdown(waitTimeMs );
    }
  }
}


