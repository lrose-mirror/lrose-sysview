// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:49 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import edu.ucar.rap.util.event.ThrowableListener;

/**
 * A queue for tasks to be run on a separate thread.  All implementations of
 * this class should be thread-safe on all methods.
 * @author Aaron Braeckel
 *
 */

public interface TaskQueue {

  public void queueTask( Runnable task );

  public long getNumExecutedTasks();

  /**
   * Add a ThrowableListener to this queue that is notified when Throwables
   * (Exceptions or Errors, typically) are thrown by a task being executed by
   * this queue.  This allows external monitoring of exceptional conditions
   * @param l
   */
  public void addThrowableListener( ThrowableListener l );

  /**
   * Remove the given ThrowableListener from this queue
   * @param l
   * @return true if the listener was removed
   */
  public boolean removeThrowableListener( ThrowableListener l );
}
