// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  QCDecorator
//
//  $Id: QCDecorator.java,v 1.23 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.qc.SamsQC;
import edu.ucar.rap.msg.*;

import java.util.*;

import edu.ucar.rap.fido.output.*;
import edu.ucar.rap.fido.msg.FIDOMsgConst;

/**
 *  This decorator executes Quality Control algorithms on a data set.
 */
public class QCDecorator extends DataSetDecorator
{
  /** The collection of QC algorithms to run on the data set. */
  List qcAlgorithms;

  // Time between levels
  public static final int REPORTING_INTERVAL = 10;

  /**
   *  Construct a new QCDecorator instance.
   *
   *  @param ds The data set to decorate.
   *  @param params The decorator parameters.
   */
  public QCDecorator( IDataSet ds, HashMap params )
  {
    super( ds, params );
    qcAlgorithms = (List)params.get( PARAM_QC_ALGORITHMS );
  }

  /**
   *  Decorate the data set.
   */
  public void decorate( Msg response )
  {
    String alg = null;
    try
    {

      Iterator iter = qcAlgorithms.iterator();

      while (iter.hasNext())
      {
        alg = (String)iter.next();
        // TODO: Dynamically call method that has this string
        // In the meantime just call standard method here.
        if ( alg.equalsIgnoreCase( FIDOMsgConst.VALUE_DECORATOR_SOUNDING_QC ) )
        {
          aspenQC();
        }
        else if ( alg.equalsIgnoreCase( FIDOMsgConst.VALUE_DECORATOR_SAMS_QC ) )
        {
          samsQC();
        }
        else
        {
          response.warning("No Valid QC Algorithm Found!",null);
        }
      }
    }
    catch( Throwable t)
    {
      response.error( "QC Algorithm failed "+alg,  t );
    }
  }

  public void aspenQC()
  {
    //Assuming english units is false in 3rd argument. Calling aspen
    //via the current method implies, that you are using the decorator only,
    //and not wanting to see the CSV output, so you don't care if the
    //csv column are mislabeled (i.e. mph vs. m/s). Supplying the correct
    //3rd argument would give you the correct column header if you care.

    Aspen aspen = new Aspen(component,this.REPORTING_INTERVAL,false);
    aspen.aspenQC();
  }

  public void samsQC()
  {
    SamsQC samsqc = new SamsQC(component);
    samsqc.samsQC();
  }
}


