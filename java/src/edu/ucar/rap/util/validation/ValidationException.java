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

public class ValidationException extends Exception {
  public ValidationException() {
    super();
  }

  public ValidationException(Throwable cause) {
    super( cause );
  }

  public ValidationException(String message) {
    super( message );
  }

  public ValidationException(String message, Throwable cause) {
    super( message, cause );
  }
}
