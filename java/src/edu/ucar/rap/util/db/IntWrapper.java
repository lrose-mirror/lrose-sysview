// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.db.IntWrapper.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Java's primitive int is not a Class; this is.
// Java's class Integer is immutable; this isn't.
// Needed by javaUtils.db.JDBC_Connection.

package edu.ucar.rap.util.db;

import java.io.Serializable;

public class IntWrapper implements Serializable
{
  private int theValue;

  public IntWrapper( int i )
  {
    theValue = i;
  }

  public void setValue( int i )
  {
    theValue = i;
  }
  
  public int getValue()
  {
    return theValue;
  }

  public int hashCode()
  {
  	return theValue;
  }

  public boolean equals( Object o )
  {
    if( ! ( o instanceof IntWrapper )) return false;
    if( ((IntWrapper)o).getValue() == getValue())
    {
      return true;
    }
    return false;
  }
}




