// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:19:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ValueLikeConstraint
//
//  $Id: ValueLikeConstraint.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

/**
 *  This constraint performs SQL 'like' checking.
 */
public class ValueLikeConstraint extends DataConstraint
{
  private String value;

  public ValueLikeConstraint( String name, String value)
  {
    super(name);
    this.value = value;
  }

  public Object getValue()
  {
    return value;
  }

  public void setValue( String newValue )
  {
    value = (String)newValue;
  }
}


