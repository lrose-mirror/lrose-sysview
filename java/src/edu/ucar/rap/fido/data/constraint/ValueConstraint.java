// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:32 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ValueConstraint
//
//  $Id: ValueConstraint.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

public class ValueConstraint extends DataConstraint
{
  private Object value;

  public ValueConstraint( edu.ucar.rap.fido.data.constraint.ConstraintType constraintType, Object value )
  {
    super( constraintType );
    this.value = value;
  }

  public ValueConstraint( String name, Object value )
  {
    super( name );
    this.value = value;
  }

  public Object getValue()
  {
    return value;
  }

  public void setValue( Object newValue )
  {
    value = newValue;
  }

  public String toString()
  {
    return "ValueConstraint < " + getName() + ": " + getValue() + " > ";
  }
}


