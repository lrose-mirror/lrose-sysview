// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:20:28 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MaxConstraint
//
//  $Id: MaxConstraint.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

public class MaxConstraint extends DataConstraint implements java.io.Serializable
{
  protected Object max;

  public MaxConstraint( String name, Object max )
  {
    super(name);
    setMax(max);
  }

  public void setMax(Object newMax)
  {
    max = newMax;
  }

  public Object getMax()
  {
    return max;
  }

  public String toString()
  {
    return "MaxConstraint < " + getName() + ": " + getMax() + " > ";
  }
}


