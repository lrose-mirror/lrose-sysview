// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:57 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.misc;

import java.util.*;
import java.math.BigInteger;

public class UniqueIDGenerator
{
  // Access to this must be threadsafe!  This is the value of our current
  // counter, which is ultimately the "nextId"!
  private static BigInteger _currentCounter = BigInteger.ONE;

  public UniqueIDGenerator()
  {
  }

  /** Returns a unique id, one that is not already in the JAM's bucket.
   *
   */
  public String getNextUniqueId( Map idKeyedBucket )
  {
    if( idKeyedBucket == null )
      return getNextId();

    String id = getNextId();

    // Start with the random id, and if there's already someone with that id,
    // then generate a different one
    while( idKeyedBucket.get( id ) != null )
    {
      id = getNextId();
    }

    return id;
  }

  /** Returns the next id, though it may possibly be in the JAM's bucket.
   */
  public String getNextId()
  {
    try
    {
      String id = "";

      // Synchronize access to the current counter.  If someone has access, they
      // will finish incrementing, and when done, we getta go, but with a different
      // current counter (this is expected).
      synchronized( _currentCounter )
      {
        id = _currentCounter.toString();
        _currentCounter = _currentCounter.add( BigInteger.ONE );
      }
      return id;
    }
    catch( Exception e )
    {
      e.printStackTrace();
      return "";
    }
  }

  public static void main( String args[] )
  {
    Map idMap = Collections.synchronizedMap( new HashMap() );

    Thread t1 = new Thread( new TestRunner( 1000, idMap ) );
    Thread t2 = new Thread( new TestRunner( 1000, idMap ) );

    t1.start();
    t2.start();
  }

  public static class TestRunner implements Runnable
  {
    private int _howMany = 1;
    private Map _idMap;
    private int _dupCount = 0;

    public TestRunner( int howMany, Map idMap )
    {
      _howMany = howMany;
      _idMap = idMap;
    }

    public void run()
    {
      UniqueIDGenerator idGen = new UniqueIDGenerator();

      try
      {
        int count = 0;
        while( count < _howMany )
        {
          String id = idGen.getNextId();
          System.out.println( Thread.currentThread().getName() + " thread got id = " + id );
          count++;
          if( _idMap.get( id ) != null )
          {
            _dupCount++;
          }
          else
          {
            _idMap.put( id, id );
          }
          Thread.sleep( 20 );
        }

        System.out.println( Thread.currentThread().getName() + " found " + _dupCount + " duplicates." );
      }
      catch( Exception e )
      {
      }
    }
  }
}


