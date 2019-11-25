/*
 // *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 // ** Copyright UCAR (c) 1992 - 2012
 // ** University Corporation for Atmospheric Research(UCAR)
 // ** National Center for Atmospheric Research(NCAR)
 // ** Research Applications Laboratory(RAL)
 // ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 // ** 2012/9/11 14:16:41
 // *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 */
package edu.ucar.rap.util.validation;

/**
 * This class is a set of utilities to validate a broad variety of conditions on basic types (float, int, etc.)
 */
public class Validate {

  public static void positive( int num ) throws ValidationException {
    greaterThan( num, 0 );
  }

  public static void greaterThan( int num, int minimum ) throws ValidationException {
    if( num <= minimum ){
      throw new ValidationException( num+ " is not greater than " + minimum );
    }
  }

  public static void greaterThan( int[] nums, int minimum ) throws ValidationException {
    for( int i = 0; i < nums.length; i++ ){
      int num = nums[i];
      if( num <= minimum ){
        throw new ValidationException( "Value at index "+i+" ("+num+ ") is not greater than " + minimum );
      }
    }
  }

  public static void greaterThanOrEqual( int num, int minimum ) throws ValidationException {
    if( num < minimum ){
      throw new ValidationException( num+ " is not greater than or equal to " + minimum );
    }
  }
}
