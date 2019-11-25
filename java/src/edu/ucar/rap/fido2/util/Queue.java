// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:35:30 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Queue
//
//  $Id: Queue.java,v 1.3 2012/09/06 18:03:27 gaydos Exp $
//
package edu.ucar.rap.fido2.util;

import java.util.*;

/**
 *   This class implements a queue with a consumer, which takes
 *   objects from the queue and passes them to a queue handler.
 */
public class Queue
{
  /** The actual queue. */
  private LinkedList inputQueue = new LinkedList();
  /** The consumer, which will run in its own thread. */
  private QueueConsumer consumer = new QueueConsumer( this );
  /** The queue handler, which will receive objects from the queue. */
  private IQueueHandler iqh = null;

  /**
   *  Create a new Queue instance.
   *
   * @param iqh The queue handler.
   */
  public Queue( IQueueHandler iqh )
  {
    this.iqh = iqh;

    //  Start the consumer thread.
    Thread t = new Thread( consumer );
    t.setDaemon( true );
    t.start();
  }

  /**
   *  Get the number of objects in the queue.
   *
   * @return
   */
  public synchronized int size()
  {
    return inputQueue.size();
  }

  /**
   *  Remove all objects from the queue.
   */
  public synchronized void clear()
  {
    inputQueue.clear();
  }

  /**
   *  Stop the consumer thread.
   */
  public synchronized void stopConsumer()
  {
    consumer.stop();
  }

  /**
   *  Put an Object at the end of the queue.
   *
   * @param task
   */
  public synchronized void enqueue( Object task )
  {
    inputQueue.addLast( task );
    notifyConsumer();
  }

  /**
   *  Pop the next Object at the front of the queue.
   *
   * @return
   */
  private synchronized Object dequeue()
  {
    Object task = null;
    try
    {
      task = inputQueue.removeFirst();
    }
    catch( NoSuchElementException nsee )
    {
      task = null;
    }
    return task;
  }

  /**
   *  Determine whether the queue contains any objects.
   *
   * @return True if the queue contains objects, false otherwise.
   */
  private boolean hasObject()
  {
    return size() > 0;
  }

  /**
   *  Clean up the resources before deleting.
   */
  public void finalize()
  {
    consumer.stop();
  }

  /**
   *  Wake up the consumer thread.
   */
  private void notifyConsumer()
  {
    this.notifyAll();
  }

  /**
   *  This class implements the consumer, which takes objects
   *  of the queue and passes them to the queue handler.
   */
  private class QueueConsumer implements Runnable
  {
    /** Flag indicating whether the thread should be stopped. */
    private boolean stopMe = false;
    /** The queue. */
    private Queue q;

    /**
     *  Create a new QueueConsumer instance.
     *
     * @param q The queue.
     */
    private QueueConsumer( Queue q )
    {
      this.q = q;
    }

    /**
     *  Run the consumer thread.
     */
    public void run()
    {
      while( ! stopMe )
      {
        try
        {
          if( ! q.hasObject() )
          {
            synchronized( q )
            {
              if( ! q.hasObject() )
              {
                try
                {
                  q.wait();
                }
                catch( InterruptedException ignore )
                {
                }
              }
            }
          }
          else
          {
            Object o = q.dequeue();
            if( o != null )
            {
              q.iqh.handleQueueObject( o );
            }
          }
        }
        catch( Throwable t )
        {
          t.printStackTrace(); // log me !!
        }
      }
    }

    /**
     *  Stop the consumer thread.
     */
    public void stop()
    {
      synchronized( q )
      {
        stopMe = true;
        q.notifyAll();
      }
    }
  }

  /**
   *  Test the queue.
   *
   * @param args
   */
  public static void main( String[] args )
  {
    try
    {
      IQueueHandler iqh = new IQueueHandler() {
        public void handleQueueObject( Object o )
        {
          System.out.println( "Handling Queue Object " + o );
        }
      };
      Queue q = new Queue( iqh );
      Object o = new Integer( 1 );
      System.out.println( "About to Queue Object " + o );
      q.enqueue( o );
      Thread.sleep( 100 );
      q.enqueue( o );
      q.enqueue( o );
      q.enqueue( o );
      Thread.sleep( 100 );
      q.enqueue( o );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }
}


