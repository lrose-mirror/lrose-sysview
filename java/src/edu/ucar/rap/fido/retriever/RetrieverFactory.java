// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  RetrieverFactory
//
//  $Id: RetrieverFactory.java,v 1.7 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.server.*;

/**
 *  This class makes it easy to create a data retriever.
 */
public class RetrieverFactory
{
  /** Package for data retrievers. */
  private static final String RETRIEVER_CLASS_PACKAGE = "edu.ucar.rap.fido.retriever.";
  /** Suffix for retriever classes. */
  private static final String RETRIEVER_CLASS_SUFFIX = "Retriever";
  /** The singleton factory instance. */
  private static RetrieverFactory instance = new RetrieverFactory();

  /**  Create the singleton instance. */
  private RetrieverFactory()
  {
  }

  /**
   *  Create a retriever for a given data type.
   */
  public static IRetriever createRetriever( String dataType )
  {
    IRetriever retriever = null;
    try
    {
      String retrieverClassName = RETRIEVER_CLASS_PACKAGE + dataType + RETRIEVER_CLASS_SUFFIX;
      Class c = Class.forName( retrieverClassName );
      retriever = (IRetriever) c.newInstance();
      if( retriever == null )
      {
        ServerLog.warning( ServerLog.MODULE_RETRIEVER, "Retriever == null, do something else ");
      }
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_RETRIEVER, "Could not create retriever for " + dataType, t );
    }
    return retriever;
  }

  /**
   * Create a retriever using a given class name.  This is useful for creating
   * retrievers that are not in the default package.
   *
   * @param retrieverClassName String The fully qualified class name of the retriever.
   * @return IRetriever
   */
  public static IRetriever createRetrieverByClassName( String retrieverClassName )
  {
    IRetriever retriever = null;
    try
    {
      Class c = Class.forName( retrieverClassName );
      retriever = (IRetriever) c.newInstance();
      if( retriever == null )
      {
        ServerLog.warning( ServerLog.MODULE_RETRIEVER, "Retriever == null, do something else ");
      }
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_RETRIEVER, "Could not create retriever by class name: " +
                       retrieverClassName, t );
    }
    return retriever;
  }

  /**
   *  Create a meta retriever for a given data type.
   */
  public static IMetaRetriever createMetaRetriever( String dataType )
  {
    IMetaRetriever retriever = null;
    try
    {
      String retrieverClassName = RETRIEVER_CLASS_PACKAGE + dataType + RETRIEVER_CLASS_SUFFIX;
      Class c = Class.forName( retrieverClassName );
      retriever = (IMetaRetriever) c.newInstance();
      if( retriever == null )
      {
        ServerLog.warning( ServerLog.MODULE_RETRIEVER, " MetaRetriever is null, fix it " );
      }
    }
    catch( Throwable t )
    {
      ServerLog.error( ServerLog.MODULE_RETRIEVER, "Could not create meta retriever for " + dataType, t );
    }
    return retriever;
  }
}


