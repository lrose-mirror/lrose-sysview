// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:37 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.concurrent;

import java.util.Collection;
import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * A PriorityBlockingQueue which specially handles Queueables.  A Queueable inserted into this
 * queue will have its setQueuePosition assigned.  This queue will then use its Comparator to
 * compare the positions its Queueables, this maintaining FIFO ordering.
 * <pre>
 * 1. The constructor with a Comparator argument is not implemented: this queue only uses its
 *    native QueueableComparator and does not accept others.
 * 2. The constructor with a Collection argument is not implemented, because it does not allow
 *    this class to adopt its native QueueableComparator.
 * 3. Non-Queuebales can be added to this queue, but they will have no queue position assigned
 *    and thus will not respect FIFO ordering.
 * 4. If two objects in this queue are Comparables, the objects' own compareTo methods will be
 *    called to determine their order in the queue; only if this operation returns '0' will the
 *    objects' queue positions be compared.  Thus, all other comparisons take priority over the
 *    queue positions of queue members.
 * </pre>
 * This class was written because java.util.concurrent.PriorityBlockingQueue does not maintain
 * FIFO ordering among members with equal priority.
 *
 * @author margolis@ucar.edu
 * @version 1.0
 */
public class FIFOPriorityBlockingQueue extends PriorityBlockingQueue
{
  private static final Logger _log = Logger.getLogger( FIFOPriorityBlockingQueue.class.getName() );

  private double QUEUE_POSITION = 0;
  private Object POSITION_MONITOR = new Object();
  private static Comparator QUEUEABLE_COMPARATOR = new QueueableComparator();

  public FIFOPriorityBlockingQueue()
  {
    this( 11 );
  }

  public FIFOPriorityBlockingQueue(int initialCapacity)
  {
    super( initialCapacity, QUEUEABLE_COMPARATOR );
  }

  public FIFOPriorityBlockingQueue(int initialCapacity, Comparator comparator)
  {
    throw new RuntimeException("Ctor FIFOPriorityBlockingQueue(initialCapacity, comparator) is not "+
                               "implemented; this queue only uses its native QueueableComparator.");
  }

  public FIFOPriorityBlockingQueue( Collection c )
  {
    throw new RuntimeException("Ctor FIFOPriorityBlockingQueue(Collection) is not implemented; "+
                               "this queue only uses its native QueueableComparator.");
  }

  public boolean offer(Object o)
  {
    boolean offered = super.offer( o );
    if( offered )
      flagPosition( o );

    return offered;
  }

  public boolean offer(Object o, long timeout, TimeUnit unit)
  {
    boolean offered = super.offer( o, timeout, unit );
    if( offered )
      flagPosition( o );

    return offered;
  }

  public void put(Object o)
  {
    flagPosition( o );
    super.put( o );
  }

  public boolean add(Object o)
  {
    boolean added = super.add( o );
    if( added )
      flagPosition( o );

    return added;
  }

  /**
   * Native Comparator for this queue.  If the submitted objects are both Comparables, then
   * their own compareTo methods will be used to determine the compare result; only if this
   * result is '0' will the objects' queue position (their Queueable attributes) be compared.
   * Thus, all other comparisons take priority over the queue positions of queue members.
   */
  private static class QueueableComparator implements Comparator
  {
    public int compare(Object o1, Object o2)
    {
      int compare = 0;

      if( o1 instanceof Comparable && o2 instanceof Comparable )
        compare = ( (Comparable) o1 ).compareTo( (Comparable) o2 );

      // If native comparison of objects yields '0', and the objects
      // are Queueables, compare their position in this queue
      if( compare == 0 && o1 instanceof Queueable && o2 instanceof Queueable )
      {
        Queueable q1 = (Queueable) o1;
        Queueable q2 = (Queueable) o2;

        if( !Double.isNaN( q1.getQueuePosition() ) &&
            !Double.isNaN( q2.getQueuePosition() ) )
        {
          // Compare their relative positions in the queue
          compare = Double.compare( q1.getQueuePosition(), q2.getQueuePosition() );
        }
      }

      return compare;
    }
  }

  private void flagPosition( Object o )
  {
    synchronized( POSITION_MONITOR )
    {
      if( o instanceof Queueable )
        ( (Queueable) o ).setQueuePosition( QUEUE_POSITION++ );
    }
  }
}


