// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:20:10 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ConstraintType
//
//  $Id: ConstraintType.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data.constraint;

/**
 *
 */
public class ConstraintType implements IConstraintTypeConst
{
  /** The constraint type. */
  private String constraintType;

  public static final ConstraintType DATETIME = new ConstraintType( CONSTRAINT_DATETIME );
  public static final ConstraintType LATITUDE = new ConstraintType( CONSTRAINT_LATITUDE );
  public static final ConstraintType LONGITUDE = new ConstraintType( CONSTRAINT_LONGITUDE );
  public static final ConstraintType SITE_CNTRY = new ConstraintType( CONSTRAINT_SITE_CNTRY );
  public static final ConstraintType SITE_CODE = new ConstraintType( CONSTRAINT_SITE_CODE );
  public static final ConstraintType SITE_STATE = new ConstraintType( CONSTRAINT_SITE_STATE );
  public static final ConstraintType DIRECTORY = new ConstraintType( CONSTRAINT_DIRECTORY );
  public static final ConstraintType TYPE = new ConstraintType( CONSTRAINT_TYPE );
  public static final ConstraintType AMPLITUDE = new ConstraintType( CONSTRAINT_AMPLITUDE );
  public static final ConstraintType DOMAIN    = new ConstraintType( CONSTRAINT_DOMAIN );
  public static final ConstraintType VERT_COORDINATES = new ConstraintType( CONSTRAINT_VERT_COORDINATES );
  public static final ConstraintType FDDATYPE    = new ConstraintType( CONSTRAINT_FDDATYPE );


  /**
   *  Create a new ConstraintType instance.
   */
  public ConstraintType( String constraintType )
  {
    this.constraintType = constraintType;
  }

  /**
   *  Get a string representation of this constraint type.
   */
  public String toString()
  {
    return constraintType;
  }
}


