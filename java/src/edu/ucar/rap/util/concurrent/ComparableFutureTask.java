// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.concurrent.FutureTask;
import java.util.concurrent.Callable;

/**
 * A FutureTask which can compare its wrapped Runnables and Callables. Thus this
 * FutureTask can be a member of a *Priority*Queue, which requires Comparables as
 * members.  The wrapped Runnables and Callables must themselves be Comparable.
 * This class, as a Queueable, can also be a member of a FIFOPriorityBlockingQueue,
 * which maintains FIFO ordering according to its members' queue positions (after
 * other Comparable attributes have been assessed).
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class ComparableFutureTask extends FutureTask implements Comparable, Queueable
{
  private Comparable _wrappedComparable;

  /**
   * Position of this task in a queue, *relative* to other tasks
   * in that queue.  Used by FIFOPriorityBlockingQueue to ensure that
   * command position is maintained when command priorities are equal.
   */
  private double _queuePosition = Double.NaN;

  public ComparableFutureTask( Callable callable )
  {
    super( callable );

    if( !(callable instanceof Comparable) )
      throw new RuntimeException( "ComparableFutureTask must wrap a Comparable; received a "+
                                  callable.getClass().getName() );

    _wrappedComparable = (Comparable) callable;
  }

  public ComparableFutureTask(Runnable runnable, Object result)
  {
    super(runnable, result);

    if( !(runnable instanceof Comparable) )
      throw new RuntimeException( "ComparableFutureTask must wrap a Comparable; received a "+
                                  runnable.getClass().getName() );

    _wrappedComparable = (Comparable) runnable;
  }

  /**
   * Position of this task in a queue, *relative* to other tasks
   * in that queue.  Used by FIFOPriorityBlockingQueue to ensure that
   * command position is maintained when command priorities are equal.
   */
  public double getQueuePosition()
  {
    return _queuePosition;
  }

  /**
   * Position of this task in a queue, *relative* to other tasks
   * in that queue.  Used by FIFOPriorityBlockingQueue to ensure that
   * command position is maintained when command priorities are equal.
   */
  public void setQueuePosition( double qp )
  {
    _queuePosition = qp;
  }

  private Comparable getWrappedComparable()
  {
    return _wrappedComparable;
  }

  /**
   * If the submitted object is a ComparableFutureTask, compare this class's
   * wrapped Comparable to the submitted class's wrapped Comparable.  If the
   * submitted object is some other type of Comparable, compare this class's
   * wrapped Comparable to the submitted Comparable.  If the submitted object
   * is not Comparable, return 0.
   * <p/>
   * NOTE that this method does not explicitly compare queue position, even
   * though this class implements Queueable.  It is the responsibility of the
   * queue which contains this class to assess queue position (see
   * FIFOPriorityBlockingQueue).
   *
   * @param o Object
   * @return int
   */
  public int compareTo( Object o )
  {
    // Submitted object is not a Comparable
    if( !(o instanceof Comparable) )
      return 0;

    Comparable otherComparable = null;

    /*** Submitted object is a ComparableFutureTask ***/
    if( o instanceof ComparableFutureTask )
    {
      ComparableFutureTask otherFutureTask = (ComparableFutureTask) o;
      otherComparable = otherFutureTask.getWrappedComparable();
    }

    /*** Submitted object is not a ComparableFutureTask ***/
    else
      otherComparable = (Comparable) o;

    return getWrappedComparable().compareTo( otherComparable );
  }
}


