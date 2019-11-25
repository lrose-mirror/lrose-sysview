// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:11 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IRetrieverLog
//
//  $Id: IRetrieverLog.java,v 1.4 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

/**
 *
 */
public interface IRetrieverLog
{
  //  Error types.
  static final String MISSING_PARAMETER = "MISSING_PARAMETER";
  static final String MISSING_CONSTRAINT = "MISSING_CONSTRAINT";
  static final String SERVER_ERROR = "SERVER_ERROR";

  //  Error messages.
  static final String MISSING_PARAMETER_MESSAGE = "The request did not contain a {0} parameter.";
  static final String MISSING_CONSTRAINT_MESSAGE = "The request did not contain a {0} constraint.";
  static final String SERVER_ERROR_MESSAGE = "The server couldn't complete the request: {0}.";
  static final String GENERIC_MESSAGE = "{0}";
}


