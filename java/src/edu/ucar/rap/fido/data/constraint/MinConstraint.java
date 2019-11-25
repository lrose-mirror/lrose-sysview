// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:16 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MinConstraint
//
//  $Id: MinConstraint.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

public class MinConstraint extends DataConstraint implements java.io.Serializable
{
  protected Object min;

  public MinConstraint( String name, Object min )
  {
    super( name );
    setMin( min );
  }

  public Object getMin()
  {
    return min;
  }

  public void setMin( Object newMin )
  {
    min = newMin;
  }

  public String toString()
  {
    return "MinConstraint < " + getName() + ": " + getMin() + " > ";
  }
}


