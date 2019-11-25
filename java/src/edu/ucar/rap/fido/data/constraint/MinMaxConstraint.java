// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:19:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  MinMaxConstraint
//
//  $Id: MinMaxConstraint.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

import edu.ucar.rap.fido.db.*;

public class MinMaxConstraint extends DataConstraint implements java.io.Serializable
{
  protected Object min;
  protected Object max;

  public MinMaxConstraint( edu.ucar.rap.fido.data.constraint.ConstraintType constraintType, Object min, Object max )
  {
    super( constraintType );
    setMin( min );
    setMax( max );
  }

  public MinMaxConstraint( String name, Object min, Object max )
  {
    super( name );
    setMin( min );
    setMax( max );
  }

  public Object getMin()
  {
    return min;
  }

  public void setMin( Object newMin )
  {
    min = newMin;
  }

  public void setMax( Object newMax )
  {
    max = newMax;
  }

  public Object getMax()
  {
    return max;
  }

  public String toString()
  {
    return "MinMaxConstraint < " + getName() + ": " + getMin() + ", " + getMax() + " > ";
  }
}


