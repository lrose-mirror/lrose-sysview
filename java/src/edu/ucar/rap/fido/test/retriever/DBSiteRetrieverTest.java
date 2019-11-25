// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.test.retriever;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.retriever.*;
import edu.ucar.rap.msg.*;
import junit.framework.TestCase;

public class DBSiteRetrieverTest extends TestCase
{

  public DBSiteRetrieverTest( String name )
  {
    super( name );
  }

  public void setUp()
  {

  }

  public void test01_RetrieveMeta()
  {
    RangeSurfaceRetriever retriever = new RangeSurfaceRetriever();

    Msg request = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_META_DATA );
    Constraints constraints = new Constraints();
    ValueLikeConstraint lc = new ValueLikeConstraint( RangeSurfaceRetriever.DB_SITE_CODE, "%dpg%" );
    constraints.addConstraint( lc );
    request.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );
    Msg response = request.createResponse();
    retriever.retrieveMeta( request, response );
    DataSet ds = (DataSet)response.get( FIDOMsgConst.KEY_DATA );
    assertTrue( ds != null );
    System.out.println( ds );
  }
}


