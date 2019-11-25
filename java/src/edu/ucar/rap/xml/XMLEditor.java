// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:29:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.xml;

import java.io.File;
import java.io.FileWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.jdom2.Attribute;
import org.jdom2.Comment;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.input.SAXBuilder;
import org.jdom2.output.XMLOutputter;
import org.jdom2.output.Format;

import edu.ucar.rap.util.misc.URLUtils;

/**
 * This class will read a template xml file and a templateValues xml file, and generate new
 * xml files which are copies of the template xml file but with place-holder variables replaced
 * with actual values.
 * <p/>
 * To call the main method, use this format:<b/>
 * java edu.ucar.rap.xml.XMLEditor -templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt
 *                                      -inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/jviz.atNCAR.xml
 *                                      -outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/newXmlFile.xml
 *                                      -valuesSetId=YPG
 * <p/>
 * The mapping of the place-holder variables to values is contained in the
 * templateValues xml file.  See edu/ucar/rap/jviz/jvizTemplateValues.txt; sample xml for a
 * templateValueFile is below ...
 * <pre>

    <!-- generate an EPG xml file -->
    <TemplateValuesSet valuesSetId = "EPG">
      <Replacements>
        <Replacement varName = "$ip_address" value = "atec-ingest.rap.ucar.edu:5440:" />
        <Replacement varName = "$mm5_dir" value = "mm5_wsmr" />
        <Replacement varName = "$range_dir" value = "dpg" />
        <Replacement varName = "$radar1_name" value = "EMX" />
      </Replacements>
    </TemplateValuesSet>

 * </pre>
 * @author margolis@ucar.edu
 * @created 6/22/05
 */
public class XMLEditor
{
  private static final Logger _log = Logger.getLogger( XMLEditor.class.getName() );

  private static final String INTERMEDIATE_REPLACEMENT_STR = "!2#4%6&801@3$)(5^7*9";
  private static final String LINE_BREAK = System.getProperty("line.separator");

  /**
   * Elements/attributes expected in the templateValuesFile
   */
  private static final String TEMPLATE_VALUES_SET_ELMT = "TemplateValuesSet";
  private static final String ROOT_TEMPLATE_VALUES_SET_ELMT = "RootTemplateValuesSet";
  private static final String REPLACEMENTS_ELMT = "Replacements";
  private static final String REPLACEMENT_ELMT = "Replacement";
  private static final String VALUES_SET_ID_ATTRIB = "valuesSetId";
  private static final String VARIABLE_NAME_ATTRIB = "varName";
  private static final String VARIABLE_VALUE_ATTRIB = "value";
  private static final String ADOPT_ROOT_ID_ATTRIB = "adoptRootId";// If attribute is absent, 'false' is assumed
  /**
   * Flags that handle full element processing: commenting-in or deleting flagged elements
   */
  private static final String TEMPLATE_VALUES_SET_ID = "TEMPLATE";
  private static final String CUSTOM_ATTRIBUTES_FLAG = "CUSTOM_ATTRIBUTES";
  private static final String CUSTOM_ELEMENT_START_FLAG = "CUSTOM_ELEMENT_START";
  private static final String CUSTOM_ELEMENT_END_FLAG = "CUSTOM_ELEMENT_END";

  private static final String FLAG_SEPARATOR = ".";
  private static final String UNIVERSAL_ID_FLAG = "UNIVERSAL";
  private static final String UNIVERSAL_EXCLUDING = "UNIVERSAL_EXCLUDING";

  // Path to templateValues file which contains mapping of place-holder vars to values.
  private static final String TEMPLATE_VALUES_FILE_ARG = "-templateValuesFile";

  // Path to template file which contains place-holder vars.
  private static final String INPUT_FILE_ARG = "-inputFile";

  // Path to the location of the output file(s) to generate (excluding the file extension suffix)
  private static final String OUTPUT_FILE_ARG = "-outputFile";

  // Identifies which TemplateValuesSet in the templateValues file to use when generating the output file
  private static final String VALUES_SET_ID_ARG = "-valuesSetId";

  public static void printUsage()
  {
    System.err.println( "Usage: XMLEditor\n  -templateValuesFile=[full path to template values file; e.g. {home}/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt]"+
                        "\n  -inputFile=[full path to existing xml file to be edited]"+
                        "\n  -outputFile=[full path to new output file to generate as a result of edits]"+
                        "\n  -valuesSetId=[identifier, defined in the templateValuesFile, indicating which values set to apply during editing]");
  }

  public static void main( String args[] )
  throws Exception
  {
    generateFiles( "jviz" );
    generateFiles( "jviz_wrf" );
  }

  private static void generateFiles( String inputFilePrefix )
  throws Exception
  {
    String[] jvizATEC = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/atec/"+inputFilePrefix+".xml",
                                  "-valuesSetId=ATEC" };
    String[] jvizATC = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/atc/"+inputFilePrefix+".xml",
                                  "-valuesSetId=ATC" };
    String[] jvizCRTC = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/crtc/"+inputFilePrefix+".xml",
                                  "-valuesSetId=CRTC" };
    String[] jvizDPG = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/dpg/"+inputFilePrefix+".xml",
                                  "-valuesSetId=DPG" };
    String[] jvizEPG = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/epg/"+inputFilePrefix+".xml",
                                  "-valuesSetId=EPG" };
    String[] jvizWSMR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/wsmr/"+inputFilePrefix+".xml",
                                  "-valuesSetId=WSMR" };
    String[] jvizYPG = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/"+inputFilePrefix+".xml",
                                  "-valuesSetId=YPG" };
    String[] jvizRTTC = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/rttc/"+inputFilePrefix+".xml",
                                  "-valuesSetId=RTTC" };

    String[] jvizATCatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/atc/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=ATCatNCAR" };
    String[] jvizCRTCatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/crtc/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=CRTCatNCAR" };
    String[] jvizDPGatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/dpg/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=DPGatNCAR" };
    String[] jvizEPGatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/epg/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=EPGatNCAR" };
    String[] jvizWSMRatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/wsmr/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=WSMRatNCAR" };
    String[] jvizYPGatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=YPGatNCAR" };
    String[] jvizRTTCatNCAR = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/rttc/"+inputFilePrefix+".atNCAR.xml",
                                  "-valuesSetId=RTTCatNCAR" };

    String[] jvizATCtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/atc/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=ATCtunnel" };
    String[] jvizCRTCtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/crtc/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=CRTCtunnel" };
    String[] jvizDPGtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/dpg/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=DPGtunnel" };
    String[] jvizEPGtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/epg/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=EPGtunnel" };
    String[] jvizWSMRtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/wsmr/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=WSMRtunnel" };
    String[] jvizYPGtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=YPGtunnel" };
    String[] jvizRTTCtunnel = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/rttc/"+inputFilePrefix+".tunnel.xml",
                                  "-valuesSetId=RTTCtunnel" };

    String[] jvizATCexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/atc/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=ATCexposed" };
    String[] jvizCRTCexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/crtc/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=CRTCexposed" };
    String[] jvizDPGexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/dpg/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=DPGexposed" };
    String[] jvizEPGexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/epg/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=EPGexposed" };
    String[] jvizWSMRexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/wsmr/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=WSMRexposed" };
    String[] jvizYPGexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/ypg/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=YPGexposed" };
    String[] jvizRTTCexposed = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/rttc/"+inputFilePrefix+".exposed.xml",
                                  "-valuesSetId=RTTCexposed" };

    String[] jvizCRTCexternal = new String[] { "-templateValuesFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/jvizTemplateValues.txt",
                                  "-inputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/"+inputFilePrefix+".xml",
                                  "-outputFile=/home/margolis/cvs/java/src/edu/ucar/rap/jviz/crtc/"+inputFilePrefix+".external.xml",
                                  "-valuesSetId=CRTCexternal" };
    process( jvizATEC );
    process( jvizATC );
    process( jvizCRTC );
    process( jvizDPG );
    process( jvizEPG );
    process( jvizWSMR );
    process( jvizYPG );

    process( jvizATCatNCAR );
    process( jvizCRTCatNCAR );
    process( jvizDPGatNCAR );
    process( jvizEPGatNCAR );
    process( jvizWSMRatNCAR );
    process( jvizYPGatNCAR );

    process( jvizATCtunnel );
    process( jvizCRTCtunnel );
    process( jvizDPGtunnel );
    process( jvizEPGtunnel );
    process( jvizWSMRtunnel );
    process( jvizYPGtunnel );

    process( jvizATCexposed );
    process( jvizCRTCexposed );
    process( jvizDPGexposed );
    process( jvizEPGexposed );
    process( jvizWSMRexposed );
    process( jvizYPGexposed );

    process( jvizCRTCexternal );

    if( !inputFilePrefix.equals("jviz_wrf") )
    {
      process( jvizRTTC );
      process( jvizRTTCatNCAR );
      process( jvizRTTCtunnel );
      process( jvizRTTCexposed );
    }

    System.out.println("*** XMLEditor finished ***");
  }
 /*
  public static void main( String[] args )
  throws Exception
  {
    process( args );
    System.out.println("*** XMLEditor finished ***");
  }
*/
  private static void process( String args[] )
  throws Exception
  {
    String templateValuesFile = null;
    String inputFile = null;
    String outputFile = null;
    String valuesSetId = null;

    for( int i=0; i < args.length; i++ )
    {
      String[] keyValue = args[i].split( "=" );
      if( keyValue.length != 2 )
        continue;

      if( keyValue[0].equals( TEMPLATE_VALUES_FILE_ARG ) )
        templateValuesFile = keyValue[1];

      else if( keyValue[0].equals( INPUT_FILE_ARG ) )
        inputFile = keyValue[1];

      else if( keyValue[0].equals( OUTPUT_FILE_ARG ) )
        outputFile = keyValue[1];

      else if( keyValue[0].equals( VALUES_SET_ID_ARG ) )
        valuesSetId = keyValue[1];

      else
        throw new Exception("Argument "+keyValue[0]+" is not an expected argument" );
    }

    if( templateValuesFile == null ||
        inputFile == null ||
        outputFile == null ||
        valuesSetId == null
      )
    {
      printUsage();
      throw new Exception("A required argument is missing; required args are: "+
                          TEMPLATE_VALUES_FILE_ARG +", "+
                          INPUT_FILE_ARG +", "+
                          OUTPUT_FILE_ARG +", "+
                          VALUES_SET_ID_ARG );
    }

    try
    {
      String result = process( templateValuesFile, inputFile, outputFile, valuesSetId );
      System.out.println( result );
    }
    catch( Exception exc )
    {
      printUsage();
      throw exc;
    }
  }

  private static String process( String templateValuesFile, String inputFile, String outputFile, String valuesSetId )
  throws Exception
  {
    /*** Read the templateValueFile ***/
    URL templateValuesURL = URLUtils.getURL( templateValuesFile );
    SAXBuilder builder = new SAXBuilder( false );
    Document templateValuesDoc = builder.build( templateValuesURL );
    Element templateValueFileElmt = templateValuesDoc.getRootElement();

    /*** Read the inputFile ***/
    URL inputFileURL = URLUtils.getURL( inputFile );
    builder = new SAXBuilder( false );
    Document inputFileDoc = builder.build( inputFileURL );
    Element inputFileElmt = inputFileDoc.getRootElement();

    /*** Find the <TemplateValuesSet> element with the submitted valuesSetId attribute ***/
    List templateValuesSetElmts = templateValueFileElmt.getChildren( TEMPLATE_VALUES_SET_ELMT );
    Element templateValuesSet = null;
    for( Iterator i = templateValuesSetElmts.iterator(); i.hasNext(); )
    {
      Element thisElmt = (Element) i.next();
      if( thisElmt.getAttributeValue( VALUES_SET_ID_ATTRIB ).equals(valuesSetId) )
      {
        // If this templateValuesSet defines adjustments to some "root" set, we use the
        // "root" set but update it with this templateValuesSet's alternate settings.
        templateValuesSet = adjustRootTemplateValuesSet( thisElmt, templateValuesSetElmts );
        valuesSetId = templateValuesSet.getAttributeValue( VALUES_SET_ID_ATTRIB );
        break;
      }
    }

    /*** First perform full element processing: commenting-in or deleting flagged elements ***/
    if( !valuesSetId.equals(TEMPLATE_VALUES_SET_ID) )
    {
      processFlaggedElement( inputFileElmt, valuesSetId, builder );
      processFlaggedAttributes( inputFileElmt, valuesSetId );
    }

    if( templateValuesSet == null )
      throw new Exception("No valuesSetId '"+valuesSetId+"' found in templateValuesFile '"+templateValuesFile+"'");


    /*** Generate a file for each <Replacements> element in the templateValuesSet ***/
    List replacementsElmts = templateValuesSet.getChildren( REPLACEMENTS_ELMT );
    StringBuffer retString = new StringBuffer();
    for( Iterator i = replacementsElmts.iterator(); i.hasNext(); )
    {
      Element thisReplacementsElmt = (Element) i.next();

      // We will edit the clonedInputElmt and write it out to disk
      Element clonedInputElmt = (Element) inputFileElmt.clone();

      // Loop through each replacement to make (place-holder var -> value) and edit
      // the clonedInputElmt so that the replacements are made within it.
      List replacements = thisReplacementsElmt.getChildren( REPLACEMENT_ELMT );
      for( Iterator r = replacements.iterator(); r.hasNext(); )
      {
        Element thisReplacement = (Element) r.next();
        String placeholderString = thisReplacement.getAttributeValue( VARIABLE_NAME_ATTRIB );

        //convert the element into its "raw" text form, so we don't have ampersands and other
        //special characters being replaced by their converted form.  For example, if
        //'$test' is replaced by 'teststring&amp;', we don't want to write out 'teststring&'
        //because it is not a valid XML document and not our intended replacement.  We want to
        //take the RAW form ('&amp;') and write that out instead of '&'.  The whole point
        //of JDOM-like libraries is to implicitly convert these, so when we have Elements
        //and Attributes they are all converted.  Write out the Element to its raw form
        //and look for the right attribute's content
        Document doc = new Document();
        doc.setRootElement( (Element)thisReplacement.clone() );
        XMLOutputter outputter = new XMLOutputter();
        StringWriter writer= new StringWriter();
        outputter.output( doc, writer );
        String output = writer.toString();
        int index = output.indexOf( VARIABLE_VALUE_ATTRIB );
        index = output.indexOf( "\"", index ) + 1;
        int endQuoteIndex = output.indexOf( "\"", index );
        String rawAttrText = output.substring( index, endQuoteIndex );

        clonedInputElmt = edit( clonedInputElmt, placeholderString, rawAttrText );
      }

      // Write the edited clonedInputElmt to disk
      File newFile = new File( outputFile );
      write( newFile, (Element) clonedInputElmt.detach() );

      retString.append( "   " + newFile.getAbsolutePath() + "\n" );
    }

    return ( retString.length() > 0 ) ? "XMLEditor created:\n"+retString.toString() : "[No files created]";
  }

  // If this templateValuesSet defines adjustments to some "root" set, we use the
  // "root" set but update it with this templateValuesSet's alternate settings.
  private static Element adjustRootTemplateValuesSet( Element adjustmentValuesSetElmt, List allTemplateValuesSetElmts )
  throws Exception
  {
    Element rootReferenceElmt = adjustmentValuesSetElmt.getChild( ROOT_TEMPLATE_VALUES_SET_ELMT );

    // The submitted adjustmentValuesSetElmt does NOT define adjustments to a root set.
    // It is a complete, independent set itself.
    if( rootReferenceElmt == null )
      return adjustmentValuesSetElmt;

    /*** Loop through the adjustmentValuesSetElmt's <Replacement/> elements and cache them ***/
    Map adjustmtVarName2Value = new HashMap();
    List adjustmentReplacementElmts = adjustmentValuesSetElmt.getChild( REPLACEMENTS_ELMT ).getChildren( REPLACEMENT_ELMT );
    for( Iterator i = adjustmentReplacementElmts.iterator(); i.hasNext(); )
    {
      Element replacemtElmt = (Element) i.next();
      adjustmtVarName2Value.put( replacemtElmt.getAttributeValue(VARIABLE_NAME_ATTRIB),
                                 replacemtElmt.getAttributeValue(VARIABLE_VALUE_ATTRIB) );
    }

    /*** Find the root set ***/
    String rootSetId = rootReferenceElmt.getAttribute( VALUES_SET_ID_ATTRIB ).getValue().trim();
    Element rootValuesSetElmt = null;
    for( Iterator i = allTemplateValuesSetElmts.iterator(); i.hasNext(); )
    {
      Element thisValuesSetElmt = (Element) i.next();
      String thisSetId = thisValuesSetElmt.getAttribute( VALUES_SET_ID_ATTRIB ).getValue().trim();

      if( thisSetId.equals( rootSetId ) )
      {
        rootValuesSetElmt = thisValuesSetElmt;
        break;
      }
    }

    if( rootValuesSetElmt == null )
      throw new Exception( "XMLEditor.adjustRootTemplateValuesSet: could not find root Element '"+rootSetId+"'" );

    /*** Adjust each of the root set's varName:value pairs using the adjustmentValuesSetElmt definitions ***/
    Element rootReplacementsElmt = rootValuesSetElmt.getChild( REPLACEMENTS_ELMT );
    List rootReplacementElmts = rootReplacementsElmt.getChildren( REPLACEMENT_ELMT );
    for( Iterator i = rootReplacementElmts.iterator(); i.hasNext(); )
    {
      Element rootVariableElmt = (Element) i.next();

      // Get the original root variable name
      Attribute rootVarNameAttrib = rootVariableElmt.getAttribute( VARIABLE_NAME_ATTRIB );
      String rootVarName = rootVarNameAttrib.getValue();

      // If this var name is in our list of variables to be adjusted
      if( adjustmtVarName2Value.containsKey( rootVarName ) )
      {
        // Get the original root variable value
        Attribute rootVarValueAttrib = rootVariableElmt.getAttribute( VARIABLE_VALUE_ATTRIB );

        // Update the original root variable value with the adjustment value
        // Also remove the rootVarName from adjustmtVarName2Value
        String adjustmtValue = (String) adjustmtVarName2Value.remove( rootVarName );
        rootVarValueAttrib.setValue( adjustmtValue );
      }
    }

    // Add new vars to our rootValuesSetElmt
    Map.Entry a = null;
    for( Iterator i = adjustmtVarName2Value.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      String newVarName = (String) a.getKey();
      String newVarValue = (String) a.getValue();

      Element newReplacementElmt = new Element( REPLACEMENT_ELMT );
      newReplacementElmt.setAttribute( VARIABLE_NAME_ATTRIB, newVarName );
      newReplacementElmt.setAttribute( VARIABLE_VALUE_ATTRIB, newVarValue );

      rootReplacementsElmt.addContent( newReplacementElmt );
    }

    Element retElement = null;

    // If we are supposed to keep the adjustmentValuesSetElmt, clone the root and assign the correct id
    Attribute adoptRootIdAttrib = rootReferenceElmt.getAttribute( ADOPT_ROOT_ID_ATTRIB );
    if( adoptRootIdAttrib == null || !adoptRootIdAttrib.getBooleanValue() )
    {
      retElement = (Element) ( (Element) rootValuesSetElmt.clone() ).detach();
      String adjustmentId = adjustmentValuesSetElmt.getAttributeValue( VALUES_SET_ID_ATTRIB );
      retElement.setAttribute( VALUES_SET_ID_ATTRIB, adjustmentId );
    }

    // If we are supposed to adopt the root id, simply return the adjusted root element
    else
      retElement = rootValuesSetElmt;

    return retElement;
  }

  /**
   * Look for attributes in the submitted element that are flagged with the valuesSetId.
   * Attributes with such a flag will replace all other attributes which share a root String.
   * For example, if the valuesSetidFlag is ".YPG.", the following shows the element state
   * before and after processFlaggedAttributes is applied:
     <pre>

     BEFORE:
     <!-- CUSTOM_ATTRIBUTES -->
     <SomeElement nickname = "DEFAULTname"
                  nickname.YPG = "YPGname"
                  nickname.EPG.WSMR = "EPG_WSMR_name"
                  address = "100 Main Street"
                  phone = "303-111-2222" />

     AFTER:
     <SomeElement nickname = "YPGname"
                  address = "100 Main Street"
                  phone = "303-111-2222" />

     </pre>
   * Note that the 'nickname.YPG' attribute replaced all other 'nickname*' attributes, and became the
   * root 'nickname' attribute; the 'address' and 'phone' attributes were untouched, because no attribute
   * flags were associated with these attribute roots.
   *
   * @param element Element
   * @param valuesSetId String
   */
  private static void processFlaggedAttributes( Element element, String valuesSetId )
  {
    List toAdd = new ArrayList();
    List toRemove = new ArrayList();

    List attribs = element.getAttributes();
    String attribName = null;
    for( Iterator i = attribs.iterator(); i.hasNext(); )
    {
      Attribute thisAttrib = (Attribute) i.next();
      attribName = thisAttrib.getName();

      // Found an attribute with the "." flag
      if( attribName.indexOf( FLAG_SEPARATOR ) != -1 )
      {
        // We remove all flagged attributes
        toRemove.add( thisAttrib );

        // The rootAttribName = thisAttrib's name, before the first "."
        int separatorIndex = attribName.indexOf( FLAG_SEPARATOR );
        String rootAttribName = attribName.substring( 0, separatorIndex );

        // thisAttrib has our valuesSetId - add it later as the root attrib
        List valuesSetStrings = getValuesSetStrings( attribName );
        if( isAllowed( valuesSetStrings, valuesSetId ) )
        {
          // Remove the original root attrib; thisAttrib becomes the root attrib
          toRemove.add( rootAttribName );
          toAdd.add( new Attribute( rootAttribName, thisAttrib.getValue() ) );
        }
        else if( isExcluded( valuesSetStrings, valuesSetId ) )
        {
          // Remove the original root attrib; do NOT replace this removed attribute
          toRemove.add( rootAttribName );
        }
      }
    }

    for( Iterator i = toRemove.iterator(); i.hasNext(); )
    {
      Object obj = i.next();

      if( obj instanceof Attribute )
        element.removeAttribute( (Attribute) obj );

      else if( obj instanceof String )
        element.removeAttribute( (String) obj );
    }

    for( Iterator i = toAdd.iterator(); i.hasNext(); )
    {
      element.setAttribute( (Attribute) i.next() );
    }
  }

  /**
   * Comment-in or delete elements flagged with CUSTOM_ELEMENT_START and CUSTOM_ELEMENT_END comments.
   * Flagged elements that specify the submitted valuesSetId will be commented-in; others will be deleted.
   * For instance, either of the following blockss will cause the flagged element to be kept if the submitted
   * valuesSetId is "YPG", "WSMR", or "EPG"; otherwise, the flagged element will be removed.
     <pre>

     <!-- CUSTOM_ELEMENT_START.YPG.WSMR.EPG
     <SomeElement>
       <AnotherElement>Commented out</AnotherElement>
     </SomeElement>
     CUSTOM_ELEMENT_END -->

     <!-- CUSTOM_ELEMENT_START.YPG.WSMR.EPG -->
     <SomeElement>
       <AnotherElement>Commented in</AnotherElement>
     </SomeElement>
     <!-- CUSTOM_ELEMENT_END -->

     </pre>
   * This method also handles CUSTOM_ATTRIBUTES flags by calling processFlaggedAttributes appropriately.
   *
   */
  private static void processFlaggedElement( Element element, String valuesSetId, SAXBuilder builder  )
  {
    /*** Process this element ***/
    List content = element.getContent();
    Map toAdd = new HashMap();
    List toRemove = new ArrayList();

    boolean removeElement = false;
    boolean customizeAttribs = false;
    for( int contentIndex=0; contentIndex < content.size(); contentIndex++ )
    {
      Object obj = content.get( contentIndex );

      if( !(obj instanceof Comment) && !removeElement && !customizeAttribs )
        continue;

      // The preceding comment instructed us to customize the attribs of this element
      if( (obj instanceof Element) && customizeAttribs )
      {
        processFlaggedAttributes( (Element) obj, valuesSetId );
        customizeAttribs = false;
      }

      // We're in the midst of removing comments and/or elements
      if( removeElement )
        toRemove.add( obj );

      if( obj instanceof Comment )
      {
        Comment comment = (Comment) obj;
        String commentText = comment.getText();

        boolean hasStartFlag = commentText.indexOf( CUSTOM_ELEMENT_START_FLAG ) != -1;
        boolean hasEndFlag = commentText.indexOf( CUSTOM_ELEMENT_END_FLAG ) != -1;
        customizeAttribs = commentText.indexOf( CUSTOM_ATTRIBUTES_FLAG ) != -1;

        // This comment is not a flag
        if( !hasStartFlag && !hasEndFlag && !customizeAttribs )
          continue;

        toRemove.add( comment );

        //////////////// ATTRIBS FLAG FOUND ////////////////
        if( customizeAttribs )
          continue;

        //////////////// START FLAG FOUND ////////////////
        else if( hasStartFlag )
        {
          String[] commentLines = commentText.split( LINE_BREAK );

          // This START flag does NOT contain our valuesSetId - element should be removed
          List valuesSetStrings = getValuesSetStrings( commentLines[0] );
          if( !isAllowed( valuesSetStrings, valuesSetId ) )
          {
            removeElement = true;
          }

          /*** Entire element is commented out, enclosed by START and END flags ***/
          if( hasEndFlag )
          {
            // Extract the enclosed element from the comment block and add it back in
            if( !removeElement )
            {
              // Rebuild the block, without the START and END comment lines
              int lineBreakLen = LINE_BREAK.length();
              int firstLineBreak = commentText.indexOf( LINE_BREAK );
              int lastCommentStart = commentText.indexOf( CUSTOM_ELEMENT_END_FLAG );

              String uncommentedElmtStr =  commentText.substring( firstLineBreak+lineBreakLen, lastCommentStart );
              try
              {
                Document doc = builder.build( new StringReader( uncommentedElmtStr ) );
                Element uncommentedElmt = (Element) doc.getContent().get(0);
                uncommentedElmt.detach();
                toAdd.put( uncommentedElmt, new Integer(contentIndex) );
              }
              catch( Exception exc )
              {
                exc.printStackTrace();
              }
            }

            // We are done processing this START-element-END block
            removeElement = false;
          }

          /*** Element is commented-in, sandwiched between START and END comments ***/
          else
          {
            // We already added this START flag to the toRemove list ...
          }
        }

        //////////////// INDEPENDENT END FLAG FOUND ////////////////
        else if( hasEndFlag )
        {
          // We already added this END flag to the toRemove list
          // Now we are done processing this START-element-END block
          removeElement = false;
        }
      }
    }

    /*** Add elements ***/
    Map.Entry a = null;
    for( Iterator i = toAdd.entrySet().iterator(); i.hasNext(); )
    {
      a = (Map.Entry) i.next();
      Element elmtToAdd = (Element) a.getKey();
      int contentIndex = ( (Integer) a.getValue() ).intValue();
      content.add( contentIndex, elmtToAdd );
    }

    /*** Remove elements ***/
    for( Iterator r = toRemove.iterator(); r.hasNext(); )
    {
      content.remove( r.next() );
    }

    /*** Process children of this element ***/
    for( Iterator i = element.getChildren().iterator(); i.hasNext(); )
    {
      processFlaggedElement( (Element) i.next(), valuesSetId, builder );
    }
  }

  // In the submitted element, replace all placeholderVars with replacementStrings
  private static Element edit( Element element, String placeholderVar, String replacementString )
  throws Exception
  {
    XMLOutputter outputter = new XMLOutputter();
    String elementString = outputter.outputString( element );

    // We use an intermediate replacement string - otherwise, if the placeholder and the
    // replacementString share a character sequence (e.g. "abc" and "abc_def") we will get
    // in an infinite loop while looking for elementString.indexOf("abc").
    while( elementString.indexOf( placeholderVar ) != -1 )
    {
      elementString = elementString.substring( 0, elementString.indexOf(placeholderVar) ) + // pre-replacement
                      INTERMEDIATE_REPLACEMENT_STR +
                      elementString.substring( elementString.indexOf(placeholderVar) + // post-replacement
                                               placeholderVar.length()
                                             );
    }

    // Now replace the INTERMEDIATE_REPLACEMENT_STR with the submitted replacementString
    while( elementString.indexOf( INTERMEDIATE_REPLACEMENT_STR ) != -1 )
    {
      elementString = elementString.substring( 0, elementString.indexOf(INTERMEDIATE_REPLACEMENT_STR) ) + // pre-replacement
                      replacementString +
                      elementString.substring( elementString.indexOf(INTERMEDIATE_REPLACEMENT_STR) + // post-replacement
                                               INTERMEDIATE_REPLACEMENT_STR.length()
                                             );
    }
    StringReader reader = new StringReader( elementString );
    Document editedDoc = new SAXBuilder( false ).build( reader );
    return editedDoc.getRootElement();
  }

  /**
   * For instance: X.UNIVERSAL_EXCLUDING.CRTC explicitly excludes CRTC
   *
   * @param valuesSetStrings List
   * @param valuesSetId String
   * @return boolean
   */
  private static boolean isExcluded( List valuesSetStrings, String valuesSetId )
  {
    if( valuesSetStrings == null )
      return false;

    // Is the valuesSetId (e.g. "CRTC") excluded?  X.UNIVERSAL_EXCLUDING.CRTC
    return ( valuesSetStrings.contains(UNIVERSAL_EXCLUDING) &&
             valuesSetStrings.contains(valuesSetId) );
  }

  /**
   * For instance, the following allow the valuesSetId "CRTC":
   * <pre>
   *   X.UNIVERSAL_EXCLUDING.ATC
   *   X.CRTC
   *   X.UNIVERSAL
   * </pre>
   *
   * For instance, the following DO NOT allow the valuesSetId "CRTC":
   * <pre>
   *   X.UNIVERSAL_EXCLUDING.CRTC
   *   X.ATC
   * </pre>
   * @param valuesSetStrings List
   * @param valuesSetId String
   * @return boolean
   */
  private static boolean isAllowed( List valuesSetStrings, String valuesSetId )
  {
    if( valuesSetStrings == null )
      return true;

    if( valuesSetStrings.contains(UNIVERSAL_EXCLUDING) )
    {
      // X.UNIVERSAL_EXCLUDING.ATC does not exclude - and thus allows - CRTC
      return !isExcluded( valuesSetStrings, valuesSetId);
    }

    else
    {
      // X.CRTC or X.UNIVERSAL both allow CRTC
      return ( valuesSetStrings.contains(valuesSetId) ||
               valuesSetStrings.contains(UNIVERSAL_ID_FLAG) );
    }
  }

  private static List getValuesSetStrings( String flagString )
  {
    if( flagString == null )
      return null;

    List valuesSetStrings = new ArrayList();
    String[] valuesSetIds = flagString.split("\\" + FLAG_SEPARATOR);
    for( int i=0; i < valuesSetIds.length; i++ )
    {
      valuesSetStrings.add( valuesSetIds[i].trim() );
    }

    return valuesSetStrings;
  }

  private static void write( File xmlFile, Element xmlContent )
  throws Exception
  {
    FileWriter out = new FileWriter( xmlFile, false);

    XMLOutputter outputter = new XMLOutputter();
    outputter.setFormat( Format.getPrettyFormat() );
//    outputter.setIndent( "  " );
//    outputter.setNewlines( false );
    outputter.output( new Document( xmlContent ), out );
  }
}


