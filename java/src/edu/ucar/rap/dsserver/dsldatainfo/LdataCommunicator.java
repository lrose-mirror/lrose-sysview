/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2012
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by gaydos on 3/1/13
 */
package edu.ucar.rap.dsserver.dsldatainfo;

import edu.ucar.rap.didss.DsUrl;
import edu.ucar.rap.dsserver.Communicator;
import edu.ucar.rap.dsserver.DsServerMsg;
import edu.ucar.rap.util.time.LatestDataInfo;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * This class uses communication with a DsLdataServer to read and write LdataInfo to a local or remote machine
 * TODO add read operations
 */
public class LdataCommunicator extends Communicator
{

  /**
   * Contact a DsLdataServer to write LdataInfo to a local or remote machine
   * @param info The LdataInfo to write
   * @param url The url of the server to contact
   * @param allowServerMgrContact Allow manager startup of server and port lookup if necessary
   * @throws IOException
   */
  public void writeLdata( LatestDataInfo info, DsUrl url, boolean allowServerMgrContact )
    throws IOException
  {
    List<DsServerMsg> messages = new ArrayList<DsServerMsg>(  );
    messages.add( new OpenDsLdataMsg( info, url ) );
    messages.add( new WriteDsLdataMsg( info ) );
    messages.add( new CloseDsLdataMsg( ) );

    List< DsServerMsg > responses = sendMessages( messages, url, allowServerMgrContact );

    // check for any errors in the message responses
    for ( DsServerMsg response: responses )
    {
      if ( response.hasError() )
      {
        throw new IOException( "Unable to communicate with DSLdataServer!\n" +
                                        response.getErrorStrings().toString() );
      }
    }
  }

  /**
   * Main class for testing
   * @param args
   * @throws Exception
   */
  public static void main ( String[] args ) throws Exception
  {
    LdataCommunicator communicator = new LdataCommunicator();

    LatestDataInfo info = new LatestDataInfo( new URL("file://d1/gaydos/ldatatest" ), new Date( ) );
    info.setFileCreator( "TestApp" );
    info.setFileExtension( "png" );
    info.setDataType( "png" );
    info.setDisplacedDirPath( "test1" );

    communicator.writeLdata( info, new DsUrl( "ldatap:://hagrid::/d1/gaydos/ldatatest" ), false );
  }
}
