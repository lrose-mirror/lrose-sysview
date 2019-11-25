// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:59 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  TestFIDOFrame
//
//  A test client for FIDO.
//
//  $Id: TestFIDOFrame.java,v 1.22 2019/08/29 20:19:39 dumont Exp $
//
package edu.ucar.rap.fido.apps;

import java.awt.*;
import java.util.*;
import java.awt.event.*;
import javax.swing.*;
import com.borland.jbcl.layout.*;

import edu.ucar.rap.util.log.*;
import edu.ucar.rap.msg.*;
import edu.ucar.rap.fido.client.*;
import edu.ucar.rap.fido.db.*;
import edu.ucar.rap.fido.file.*;
import edu.ucar.rap.fido.msg.*;
import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;

//import com.borland.internetbeans.*;
import com.klg.jclass.field.*;
import org.jdom2.*;
import org.jdom2.output.*;
import edu.ucar.rap.xml.EnvironmentVariables;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.unit.StaticUnitConverter;

public class TestFIDOFrame extends JFrame implements IFIDOStateChangedObserver, IFIDOMsgHandler
{
  JPanel contentPane;
  JMenuBar jMenuBar1 = new JMenuBar();
  JMenu jMenuFile = new JMenu();
  JMenuItem jMenuFileExit = new JMenuItem();
  JMenu jMenuHelp = new JMenu();
  JMenuItem jMenuHelpAbout = new JMenuItem();
  JLabel statusBar = new JLabel();
  BorderLayout borderLayout1 = new BorderLayout();
  JPanel serverPanel = new JPanel();
  JPanel jPanel1 = new JPanel();
  VerticalFlowLayout verticalFlowLayout1 = new VerticalFlowLayout();
  JLabel jLabel1 = new JLabel();
  JTextField serverText = new JTextField();
  JLabel jLabel2 = new JLabel();
  JTextField portText = new JTextField();
  JButton clientButton = new JButton();
  XYLayout xYLayout1 = new XYLayout();
  JPanel mainPanel = new JPanel();
  XYLayout xYLayout2 = new XYLayout();
  JPanel dataTypePanel = new JPanel();
  XYLayout xYLayout3 = new XYLayout();
  ButtonGroup buttonGroup1 = new ButtonGroup();
  JButton sendUpdateButton = new JButton();
  JButton sendGetDataButton = new JButton();
  JButton sendPingButton = new JButton();
  JLabel jLabel3 = new JLabel();
  JRadioButton pingMessageRadio = new JRadioButton();
  JPanel pingStrategyPanel = new JPanel();
  JLabel jLabel4 = new JLabel();
  XYLayout xYLayout4 = new XYLayout();
  JRadioButton pingAlwaysRadio = new JRadioButton();
  JScrollPane jScrollPane1 = new JScrollPane();
  JRadioButton logErrorRadio = new JRadioButton();
  JRadioButton logWarningRadio = new JRadioButton();
  JRadioButton logInfoRadio = new JRadioButton();
  JPanel logLevelPanel = new JPanel();
  JLabel jLabel5 = new JLabel();
  XYLayout xYLayout5 = new XYLayout();
  JRadioButton logDebugRadio = new JRadioButton();
  JLabel jLabel6 = new JLabel();
  JTextArea msgResponseTextArea = new JTextArea();
  ButtonGroup buttonGroup2 = new ButtonGroup();
  ButtonGroup buttonGroup3 = new ButtonGroup();

  private static final String START_CLIENT = "Start Client";
  private static final String STOP_CLIENT = "Stop Client";

  FIDOProxy proxy = FIDOProxy.getFIDO();
  Msg mostRecentMsg = null;
  String fidoServer = FIDOProxy.DEFAULT_HOST;
  int fidoPort = FIDOProxy.DEFAULT_PORT;
  String dataType = FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING;
  boolean pseudoData = false;
  boolean serverDebug = false;
  String profilerSiteCode = "dpg_P1";
  String profilerType = "W";

  JButton clearTextButton = new JButton();
  JMenu jMenuDebug = new JMenu();
  JMenuItem jMenuDebugDumpMessage = new JMenuItem();
  JCheckBoxMenuItem jMenuDebugServerDebug = new JCheckBoxMenuItem();
  JLabel jLabel7 = new JLabel();
  JCPopupField startDatePopupField = new JCPopupField();
  JLabel jLabel8 = new JLabel();
  JCPopupField endDatePopupField = new JCPopupField();
  JMenu jMenuData = new JMenu();
  JMenu jMenuDataProfiler = new JMenu();
  JMenu jMenuDataProfilerSiteCode = new JMenu();
  JMenu jMenuDataProfilerType = new JMenu();
  JRadioButtonMenuItem jMenuDataProfilerSiteCode_dpg_P1 = new JRadioButtonMenuItem();
  JRadioButtonMenuItem jMenuDataProfilerSiteCode_dpg_P2 = new JRadioButtonMenuItem();
  JRadioButtonMenuItem jMenuDataProfilerType_W = new JRadioButtonMenuItem();
  JRadioButtonMenuItem jMenuDataProfilerType_T = new JRadioButtonMenuItem();
  ButtonGroup buttonGroupProfilerSiteCode = new ButtonGroup();
  ButtonGroup buttonGroupProfilerType = new ButtonGroup();
  JRadioButton pingNeverRadio = new JRadioButton();
  JCheckBoxMenuItem jMenuDebugAsynchronousMessages = new JCheckBoxMenuItem();
  JCheckBoxMenuItem jMenuDataEnableUpdates = new JCheckBoxMenuItem();
  JButton sendRemoveUpdateButton = new JButton();
  JMenuItem jMenuDebugSatellite = new JMenuItem();
  JMenuItem jMenuDebugDirList = new JMenuItem();
  JComboBox jComboDataType = new JComboBox();
  JCheckBox jCheckPseudoData = new JCheckBox();
  JRadioButton logVerboseDebugRadio = new JRadioButton();
  JMenu jMenuMeta = new JMenu();
  JMenuItem jMenuMetaSounding = new JMenuItem();
  JMenuItem jMenuMetaProfiler = new JMenuItem();
  JMenuItem jMenuMetaPseudoProfiler = new JMenuItem();
  JMenuItem jMenuMetaPseudoSurface = new JMenuItem();
  JMenuItem jMenuDebugDumpMessageXML = new JMenuItem();

  /**Construct the frame*/
  public TestFIDOFrame()
  {
    enableEvents(AWTEvent.WINDOW_EVENT_MASK);
    try
    {
      jbInit();

      serverText.setText( fidoServer );
      portText.setText( "" + fidoPort );
      clientButton.setText( START_CLIENT );
      clientButton.setForeground( Color.green );
      fidoStateChanged( proxy.getFIDOState() );

      Log.getInstance().setLogToDB( false );
      Log.getInstance().setLogToFile( true );
      Log.getInstance().setLogToScreen( true );
      Log.getInstance().setLogLevel( Severity.DEBUG );
      Log.getInstance().setFilePath( EnvironmentVariables.get("LOG_DIR", "." ) );

      proxy.addFIDOStateChangedObserver( this );
      proxy.setPingStrategy( FIDOProxy.PING_STRATEGY_ALWAYS );

      CalendarWrapper cw = new CalendarWrapper();
      endDatePopupField.setValue( cw.getCalendar() );
      cw.add( Calendar.HOUR, -1 );
      startDatePopupField.setValue( cw.getCalendar() );

      buttonGroupProfilerSiteCode.add( jMenuDataProfilerSiteCode_dpg_P1 );
      buttonGroupProfilerSiteCode.add( jMenuDataProfilerSiteCode_dpg_P2 );
      buttonGroupProfilerType.add( jMenuDataProfilerType_W );
      buttonGroupProfilerType.add( jMenuDataProfilerType_T );

      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE );
      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER );
      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING );
      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
      jComboDataType.addItem( FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE );
      dataType = (String)jComboDataType.getSelectedItem();
    }
    catch(Exception e)
    {
      e.printStackTrace();
    }
  }

  /**Component initialization*/
  private void jbInit() throws Exception
  {
    //setIconImage(Toolkit.getDefaultToolkit().createImage(TestFIDOFrame.class.getResource("[Your Icon]")));
    contentPane = (JPanel) this.getContentPane();
    contentPane.setLayout(borderLayout1);
    this.setResizable(false);
    this.setSize(new java.awt.Dimension(496, 634));
    this.setTitle("Test FIDO");
    statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
    statusBar.setText(" ");
    jMenuFile.setText("File");
    jMenuFileExit.setText("Exit");
    jMenuFileExit.addActionListener(new ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuFileExit_actionPerformed(e);
      }
    });
    jMenuHelp.setText("Help");
    jMenuHelpAbout.setText("About");
    jMenuHelpAbout.addActionListener(new ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuHelpAbout_actionPerformed(e);
      }
    });
    serverPanel.setBorder(BorderFactory.createLoweredBevelBorder());
    serverPanel.setLayout(verticalFlowLayout1);
    jLabel1.setText("Server:");
    jPanel1.setLayout(xYLayout1);
    jLabel2.setText("Port:");
    clientButton.setToolTipText("Start the FIDO Client");
    clientButton.setText("Start Client");
    clientButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        clientButton_actionPerformed(e);
      }
    });
    portText.setColumns(5);
    mainPanel.setLayout(xYLayout2);
    dataTypePanel.setLayout(xYLayout3);
    dataTypePanel.setBorder(BorderFactory.createEtchedBorder());
    dataTypePanel.setMaximumSize(new java.awt.Dimension(120, 147));
    dataTypePanel.setToolTipText("");
    sendUpdateButton.setToolTipText("Send Update Notification Message");
    sendUpdateButton.setText("Update");
    sendUpdateButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        sendUpdateButton_actionPerformed(e);
      }
    });
    sendGetDataButton.setToolTipText("Send Get Data Message");
    sendGetDataButton.setText("Get Data");
    sendGetDataButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        sendGetDataButton_actionPerformed(e);
      }
    });
    sendPingButton.setToolTipText("Send Ping Message");
    sendPingButton.setText("Ping");
    sendPingButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        sendPingButton_actionPerformed(e);
      }
    });
    jLabel3.setText("Data Type");
    pingMessageRadio.setText("Message");
    pingMessageRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        pingMessageRadio_actionPerformed(e);
      }
    });
    pingStrategyPanel.setBorder(BorderFactory.createEtchedBorder());
    pingStrategyPanel.setMaximumSize(new java.awt.Dimension(119, 94));
    pingStrategyPanel.setLayout(xYLayout4);
    jLabel4.setText("Ping Strategy");
    pingAlwaysRadio.setSelected(true);
    pingAlwaysRadio.setText("Always");
    pingAlwaysRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        pingAlwaysRadio_actionPerformed(e);
      }
    });
    logErrorRadio.setText("Error");
    logErrorRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        logErrorRadio_actionPerformed(e);
      }
    });
    logWarningRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        logWarningRadio_actionPerformed(e);
      }
    });
    logWarningRadio.setText("Warning");
    logInfoRadio.setText("Info");
    logInfoRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        logInfoRadio_actionPerformed(e);
      }
    });
    logLevelPanel.setBorder(BorderFactory.createEtchedBorder());
    logLevelPanel.setMaximumSize(new java.awt.Dimension(109, 147));
    logLevelPanel.setLayout(xYLayout5);
    jLabel5.setText("Log Level");
    logDebugRadio.setSelected(true);
    logDebugRadio.setText("Debug");
    logDebugRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        logDebugRadio_actionPerformed(e);
      }
    });
    jLabel6.setText("Send Message:");
    clearTextButton.setToolTipText("Clear Text");
    clearTextButton.setText("Clear");
    clearTextButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        clearTextButton_actionPerformed(e);
      }
    });
    jMenuDebug.setText("Debug");
    jMenuDebugDumpMessage.setText("Dump Message");
    jMenuDebugDumpMessage.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugDumpMessage_actionPerformed(e);
      }
    });
    jMenuDebugServerDebug.setText("Server Debug");
    jMenuDebugServerDebug.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugServerDebug_actionPerformed(e);
      }
    });
    mainPanel.setMaximumSize(new java.awt.Dimension(460, 493));
    jLabel7.setText("Start Date:");
    startDatePopupField.setDataProperties(new com.klg.jclass.field.DataProperties(new com.klg.jclass.field.validate.JCDateTimeValidator(null, "yyyy-MM-dd HH:mm:ss", "", new String[] {"yyyy-MM-dd HH:mm:ss"}, false, 2, false, new java.util.GregorianCalendar(2001, 5, 26, 0, 56, 2), 70), new com.klg.jclass.util.value.MutableValueModel(java.util.Calendar.class, null), new com.klg.jclass.field.JCInvalidInfo(true, 1, new java.awt.Color(0, 0, 0, 255), new java.awt.Color(255, 255, 255, 255))));
    startDatePopupField.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        startDatePopupField_actionPerformed(e);
      }
    });
    jLabel8.setText("End Date:");
    endDatePopupField.setDataProperties(new com.klg.jclass.field.DataProperties(new com.klg.jclass.field.validate.JCDateTimeValidator(null, "yyyy-MM-dd HH:mm:ss", "", new String[] {"yyyy-MM-dd HH:mm:ss"}, false, 2, false, new java.util.GregorianCalendar(2001, 5, 26, 0, 56, 43), 70), new com.klg.jclass.util.value.MutableValueModel(java.util.Calendar.class, null), new com.klg.jclass.field.JCInvalidInfo(true, 1, new java.awt.Color(0, 0, 0, 255), new java.awt.Color(255, 255, 255, 255))));
    contentPane.setMaximumSize(new java.awt.Dimension(482, 585));
    jMenuData.setText("Data");
    jMenuDataProfiler.setText("Profiler");
    jMenuDataProfilerSiteCode.setText("Site Code");
    jMenuDataProfilerType.setText("Type");
    jMenuDataProfilerSiteCode_dpg_P1.setText("dpg_P1");
    jMenuDataProfilerSiteCode_dpg_P1.setSelected(true);
    jMenuDataProfilerSiteCode_dpg_P1.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDataProfilerSiteCode_dpg_P1_actionPerformed(e);
      }
    });
    jMenuDataProfilerSiteCode_dpg_P2.setText("dpg_P2");
    jMenuDataProfilerSiteCode_dpg_P2.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDataProfilerSiteCode_dpg_P2_actionPerformed(e);
      }
    });
    jMenuDataProfilerType_W.setText("W");
    jMenuDataProfilerType_W.setSelected(true);
    jMenuDataProfilerType_W.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDataProfilerType_W_actionPerformed(e);
      }
    });
    jMenuDataProfilerType_T.setText("T");
    jMenuDataProfilerType_T.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDataProfilerType_T_actionPerformed(e);
      }
    });
    pingNeverRadio.setText("Never");
    pingNeverRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        pingNeverRadio_actionPerformed(e);
      }
    });
    jMenuDebugAsynchronousMessages.setText("Asynchronous Messages");
    jMenuDebugAsynchronousMessages.setSelected(true);
    jMenuDebugAsynchronousMessages.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugAsynchronousMessages_actionPerformed(e);
      }
    });
    jMenuDataEnableUpdates.setText("Enable Updates");
    jMenuDataEnableUpdates.setSelected(true);
    jMenuDataEnableUpdates.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDataEnableUpdates_actionPerformed(e);
      }
    });
    sendRemoveUpdateButton.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        sendRemoveUpdateButton_actionPerformed(e);
      }
    });
    sendRemoveUpdateButton.setText("Remove");
    sendRemoveUpdateButton.setToolTipText("Remove Update Notifications");
    jMenuDebugSatellite.setText("Get Satellite");
    jMenuDebugSatellite.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugSatellite_actionPerformed(e);
      }
    });
    jMenuDebugDirList.setText("Directory List");
    jMenuDebugDirList.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugDirList_actionPerformed(e);
      }
    });
    jComboDataType.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jComboDataType_actionPerformed(e);
      }
    });
    jComboDataType.setToolTipText("");
    jCheckPseudoData.setText("Pseudo Data");
    jCheckPseudoData.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jCheckPseudoData_actionPerformed(e);
      }
    });
    logVerboseDebugRadio.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        logVerboseDebugRadio_actionPerformed(e);
      }
    });
    logVerboseDebugRadio.setText("Verbose Debug");
    jMenuMeta.setText("Meta");
    jMenuMetaSounding.setText("Get Sounding Meta");
    jMenuMetaSounding.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuMetaSounding_actionPerformed(e);
      }
    });
    jMenuMetaProfiler.setText("Get Profiler Meta");
    jMenuMetaProfiler.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuMetaProfiler_actionPerformed(e);
      }
    });
    jMenuMetaPseudoProfiler.setText("Get PseudoProfiler Meta");
    jMenuMetaPseudoProfiler.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuMetaPseudoProfiler_actionPerformed(e);
      }
    });
    jMenuMetaPseudoSurface.setText("Get PseudoSurface Meta");
    jMenuMetaPseudoSurface.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuMetaPseudoSurface_actionPerformed(e);
      }
    });
    jMenuDebugDumpMessageXML.setText("Dump Message XML");
    jMenuDebugDumpMessageXML.addActionListener(new java.awt.event.ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        jMenuDebugDumpMessageXML_actionPerformed(e);
      }
    });
    jMenuFile.add(jMenuFileExit);
    jMenuHelp.add(jMenuHelpAbout);
    jMenuBar1.add(jMenuFile);
    jMenuBar1.add(jMenuData);
    jMenuBar1.add(jMenuMeta);
    jMenuBar1.add(jMenuDebug);
    jMenuBar1.add(jMenuHelp);
    this.setJMenuBar(jMenuBar1);
    contentPane.add(statusBar, BorderLayout.SOUTH);
    contentPane.add(serverPanel, BorderLayout.NORTH);
    serverPanel.add(jPanel1, null);
    jPanel1.add(serverText, new XYConstraints(57, 1, 178, 29));
    jPanel1.add(jLabel1, new XYConstraints(3, 6, -1, -1));
    jPanel1.add(portText, new XYConstraints(285, 0, 57, 29));
    jPanel1.add(jLabel2, new XYConstraints(244, 5, -1, -1));
    jPanel1.add(clientButton, new XYConstraints(353, 0, -1, -1));
    contentPane.add(mainPanel, BorderLayout.CENTER);
    mainPanel.add(pingStrategyPanel, new XYConstraints(168, 14, 140, 160));
    pingStrategyPanel.add(pingMessageRadio, new XYConstraints(25, 69, -1, -1));
    pingStrategyPanel.add(pingAlwaysRadio, new XYConstraints(25, 37, -1, -1));
    pingStrategyPanel.add(jLabel4, new XYConstraints(20, 9, -1, -1));
    pingStrategyPanel.add(pingNeverRadio, new XYConstraints(25, 101, -1, -1));
    mainPanel.add(dataTypePanel, new XYConstraints(22, 14, 140, 160));
    dataTypePanel.add(jLabel3, new XYConstraints(28, 11, -1, -1));
    dataTypePanel.add(jComboDataType, new XYConstraints(3, 39, -1, -1));
    dataTypePanel.add(jCheckPseudoData, new XYConstraints(12, 81, -1, -1));
    mainPanel.add(logLevelPanel, new XYConstraints(314, 14, 140, 160));
    logLevelPanel.add(jLabel5, new XYConstraints(28, 11, -1, -1));
    logLevelPanel.add(logDebugRadio, new XYConstraints(6, 49, -1, -1));
    logLevelPanel.add(logVerboseDebugRadio, new XYConstraints(6, 24, 124, -1));
    logLevelPanel.add(logInfoRadio, new XYConstraints(6, 74, -1, -1));
    logLevelPanel.add(logWarningRadio, new XYConstraints(6, 99, -1, -1));
    logLevelPanel.add(logErrorRadio, new XYConstraints(6, 124, -1, -1));
    mainPanel.add(jScrollPane1, new XYConstraints(25, 311, 443, 160));
    mainPanel.add(jLabel8, new XYConstraints(30, 227, -1, -1));
    mainPanel.add(jLabel7, new XYConstraints(22, 189, -1, -1));
    mainPanel.add(startDatePopupField, new XYConstraints(111, 185, 345, -1));
    mainPanel.add(endDatePopupField, new XYConstraints(111, 223, 345, -1));
    mainPanel.add(clearTextButton, new XYConstraints(25, 480, -1, -1));
    mainPanel.add(jLabel6, new XYConstraints(6, 267, -1, -1));
    mainPanel.add(sendPingButton, new XYConstraints(122, 262, 69, -1));
    mainPanel.add(sendGetDataButton, new XYConstraints(198, 262, 99, -1));
    mainPanel.add(sendUpdateButton, new XYConstraints(303, 262, -1, -1));
    mainPanel.add(sendRemoveUpdateButton, new XYConstraints(395, 262, -1, -1));
    jScrollPane1.getViewport().add(msgResponseTextArea, null);
    buttonGroup2.add(pingAlwaysRadio);
    buttonGroup2.add(pingMessageRadio);
    buttonGroup2.add(pingNeverRadio);
    buttonGroup3.add(logDebugRadio);
    buttonGroup3.add(logInfoRadio);
    buttonGroup3.add(logWarningRadio);
    buttonGroup3.add(logErrorRadio);
    buttonGroup3.add(logVerboseDebugRadio);
    jMenuDebug.add(jMenuDebugDumpMessageXML);
    jMenuDebug.add(jMenuDebugDumpMessage);
    jMenuDebug.add(jMenuDebugServerDebug);
    jMenuDebug.add(jMenuDebugAsynchronousMessages);
    jMenuDebug.add(jMenuDebugSatellite);
    jMenuDebug.add(jMenuDebugDirList);
    jMenuData.add(jMenuDataProfiler);
    jMenuData.add(jMenuDataEnableUpdates);
    jMenuDataProfiler.add(jMenuDataProfilerSiteCode);
    jMenuDataProfiler.add(jMenuDataProfilerType);
    jMenuDataProfilerSiteCode.add(jMenuDataProfilerSiteCode_dpg_P1);
    jMenuDataProfilerSiteCode.add(jMenuDataProfilerSiteCode_dpg_P2);
    jMenuDataProfilerType.add(jMenuDataProfilerType_W);
    jMenuDataProfilerType.add(jMenuDataProfilerType_T);
    jMenuMeta.add(jMenuMetaProfiler);
    jMenuMeta.add(jMenuMetaSounding);
    jMenuMeta.add(jMenuMetaPseudoProfiler);
    jMenuMeta.add(jMenuMetaPseudoSurface);
  }
  /**File | Exit action performed*/
  public void jMenuFileExit_actionPerformed(ActionEvent e)
  {
    System.exit(0);
  }
  /**Help | About action performed*/
  public void jMenuHelpAbout_actionPerformed(ActionEvent e)
  {
    TestFIDOFrame_AboutBox dlg = new TestFIDOFrame_AboutBox(this);
    java.awt.Dimension dlgSize = dlg.getPreferredSize();
    java.awt.Dimension frmSize = getSize();
    Point loc = getLocation();
    dlg.setLocation((frmSize.width - dlgSize.width) / 2 + loc.x, (frmSize.height - dlgSize.height) / 2 + loc.y);
    dlg.setModal(true);
    dlg.show();
  }
  /**Overridden so we can exit when window is closed*/
  protected void processWindowEvent(WindowEvent e)
  {
    super.processWindowEvent(e);
    if (e.getID() == WindowEvent.WINDOW_CLOSING)
    {
      jMenuFileExit_actionPerformed(null);
    }
  }

  public boolean handleMsg( Msg response )
  {
    msgResponseTextArea.append( "Message Received: " + response + "\n" );
    mostRecentMsg = response;
    if( response.isa( FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER ) ||
        response.isa( FIDOMsgConst.COMMAND_NEW_DATA_NOTIFICATION ) )
    {
      return false;
    }
    return true;
  }

  public void fidoStateChanged( int newState )
  {
    setStatusBar( newState );
  }

  void setPingStrategy( int strategy )
  {
    proxy.setPingStrategy( strategy );
  }

  void setLogLevel( int logLevel )
  {
    Log.getInstance().setLogLevel( logLevel );
  }

  void setStatusBar( int fidoState )
  {
    statusBar.setText( "FIDO is " + ( ( fidoState == FIDOProxy.FIDO_STATE_AVAILABLE ) ? "Available" : "Unavailable" ) );
  }

  void clientButton_actionPerformed(ActionEvent e)
  {
    if( clientButton.getText().equals( START_CLIENT ) )
    {
      proxy.startClient( Integer.valueOf( portText.getText() ).intValue(), serverText.getText() );
      clientButton.setText( STOP_CLIENT );
      clientButton.setForeground( Color.red );
      clientButton.setToolTipText( "Stop the FIDO Client" );
    }
    else
    {
      proxy.stopClient();
      clientButton.setText( START_CLIENT );
      clientButton.setForeground( Color.green );
      clientButton.setToolTipText( "Start the FIDO Client" );
    }
  }

  void pingAlwaysRadio_actionPerformed(ActionEvent e)
  {
    proxy.setPingStrategy( FIDOProxy.PING_STRATEGY_ALWAYS );
  }

  void pingMessageRadio_actionPerformed(ActionEvent e)
  {
    proxy.setPingStrategy( FIDOProxy.PING_STRATEGY_MESSAGE );
  }

  void pingNeverRadio_actionPerformed(ActionEvent e)
  {
    proxy.setPingStrategy( FIDOProxy.PING_STRATEGY_NEVER );
  }

  void logVerboseDebugRadio_actionPerformed(ActionEvent e)
  {
    Log.getInstance().setLogLevel( Severity.VERBOSE_DEBUG );
  }

  void logDebugRadio_actionPerformed(ActionEvent e)
  {
    Log.getInstance().setLogLevel( Severity.DEBUG );
  }

  void logInfoRadio_actionPerformed(ActionEvent e)
  {
    Log.getInstance().setLogLevel( Severity.INFO );
  }

  void logWarningRadio_actionPerformed(ActionEvent e)
  {
    Log.getInstance().setLogLevel( Severity.WARNING );
  }

  void logErrorRadio_actionPerformed(ActionEvent e)
  {
    Log.getInstance().setLogLevel( Severity.ERROR );
  }

  void dataLightningRadio_actionPerformed(ActionEvent e)
  {
    dataType = FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING;
  }

  void dataSurfaceRadio_actionPerformed(ActionEvent e)
  {
    dataType = FIDOMsgConst.VALUE_DATA_TYPE_SURFACE;
  }

  void dataProfilerRadio_actionPerformed(ActionEvent e)
  {
    dataType = FIDOMsgConst.VALUE_DATA_TYPE_PROFILER;
  }

  void dataSoundingRadio_actionPerformed(ActionEvent e)
  {
    dataType = FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING;
  }

  void dataRangeSurfaceRadio_actionPerformed(ActionEvent e)
  {
    dataType = FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE;
  }

  void clearTextButton_actionPerformed(ActionEvent e)
  {
    msgResponseTextArea.setText( "" );
  }

  void sendPingButton_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_PING );
    proxy.sendMsg( m, this );
  }

  void sendGetDataButton_actionPerformed(ActionEvent e)
  {
    //CalendarWrapper maxTime = new CalendarWrapper();
    //CalendarWrapper minTime = new CalendarWrapper( maxTime );
    //minTime.add( Calendar.HOUR, -12 );
    Calendar minCal = (Calendar)startDatePopupField.getValue();
    Calendar maxCal = (Calendar)endDatePopupField.getValue();
    CalendarWrapper minTime = new CalendarWrapper( minCal.getTime() );
    CalendarWrapper maxTime = new CalendarWrapper( maxCal.getTime() );
    Constraints constraints = new Constraints();
    MinMaxConstraint mm = new MinMaxConstraint( IDBDataConst.DB_TIMESTAMP, minTime, maxTime );
    constraints.addConstraint( mm );
    OrderByConstraint order = new OrderByConstraint( IDBDataConst.DB_TIMESTAMP );
//    constraints.addConstraint( order );

    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_DATA );

    Log.debug( "Getting " + dataType + " data from " + minTime + " to " + maxTime );
    if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_SURFACE ) )
    {
      ValueConstraint sc = new ValueConstraint(IDBDataConst.DB_SITE_CODE, "DEN");
      constraints.addConstraint( sc );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SURFACE );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      // Test unit conversion and NaN replacement
      HashMap decorators = new HashMap();
      ArrayList unitConversions = new ArrayList();
      //unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE );
      //unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.KILOMETERS, StaticUnitConverter.MILES ) );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.CELSIUS, StaticUnitConverter.FAHRENHEIT ) );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.HECTOPASCALS, StaticUnitConverter.POUNDS_PER_SQUARE_INCH ) );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.MILLIMETERS, StaticUnitConverter.GOLF_BALLS ) );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.METERS_PER_SECOND, StaticUnitConverter.KNOTS ) );
      unitConversions.add( StaticUnitConverter.makeConverter( StaticUnitConverter.METERS, StaticUnitConverter.FEET ) );
      HashMap unitParams = new HashMap();
      unitParams.put( edu.ucar.rap.fido.decorator.IDataSetDecorator.PARAM_UNIT_CONVERTERS, unitConversions );


      //Vector dataConversions = new Vector();
      //dataConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION_BADVALUE_TO_NAN );
      decorators.put( edu.ucar.rap.fido.decorator.IDataSetDecorator.DECORATOR_UNIT_CONVERSION, unitParams );
      //decorators.put( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION, dataConversions );
      m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE ) )
    {
      ValueConstraint sc = new ValueConstraint(IDBDataConst.DB_SITE_CODE, "ypg_s1");
      constraints.addConstraint( sc );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      // Test unit conversion and NaN replacement
//      Hashtable decorators = new Hashtable();
//      Vector unitConversions = new Vector();
//      unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE );
//      unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
//      Vector dataConversions = new Vector();
//      dataConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION_BADVALUE_TO_NAN );
//      decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );
//      decorators.put( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION, dataConversions );
//      m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE ) )
    {
      ValueConstraint sc = new ValueConstraint(IDBDataConst.DB_SITE_CODE, "dpg_s1");
      constraints.addConstraint( sc );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_RANGESURFACE );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      //Hashtable decorators = new Hashtable();
      //Vector unitConversions = new Vector();
      //unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_KM_TO_MILE );
      //unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
      //decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );
      //m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING ) )
    {
      ValueConstraint amp = new ValueConstraint(IDBDataConst.DB_AMPLITUDE, new Integer(-14));
      constraints.addConstraint( amp );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_LIGHTNING );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      // Add a fake decorator just to see if decorators work...
      Hashtable decorators = new Hashtable();
      //Vector unitConversions = new Vector();
      //unitConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION_CELSIUS_TO_FAHRENHEIT );
//      unitConversions.addElement( VALUE_DECORATOR_UNIT_CONVERSION_METERS_PER_SECOND_TO_MILES_PER_HOUR );
      //decorators.put( FIDOMsgConst.VALUE_DECORATOR_UNIT_CONVERSION, unitConversions );
      //Vector dataConversions = new Vector();
      //dataConversions.addElement( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION_POPULATION_CONTROL );
      //decorators.put( FIDOMsgConst.VALUE_DECORATOR_DATA_CONVERSION, dataConversions );
      //m.put( FIDOMsgConst.KEY_DECORATOR, decorators );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_PROFILER ) )
    {
      ValueConstraint sc = new ValueConstraint( IDBDataConst.DB_SITE_CODE, profilerSiteCode );
      constraints.addConstraint( sc );
      ValueConstraint type = new ValueConstraint( IDBDataConst.DB_PROFILER_TYPE, profilerType );
      constraints.addConstraint( type );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PROFILER );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      Log.debug( "Getting profiler data for " + profilerSiteCode + " (" + profilerType + ") from " +
                 minTime + " to " + maxTime );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER ) )
    {
      String pseudoProfilerSiteCode = "-1";
      ValueConstraint sc = new ValueConstraint( IDBDataConst.DB_SITE_CODE, pseudoProfilerSiteCode );
      constraints.addConstraint( sc );
      ValueConstraint type = new ValueConstraint( IDBDataConst.DB_PROFILER_TYPE, profilerType );
      constraints.addConstraint( type );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      Log.debug( "Getting pseudo profiler data for " + pseudoProfilerSiteCode + " (" + profilerType + ") from " +
                 minTime + " to " + maxTime );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING ) )
    {
      String siteCode = "atc_atc";
      ValueConstraint sc = new ValueConstraint( IDBDataConst.DB_SITE_CODE, siteCode );
      constraints.addConstraint( sc );
      constraints.addConstraint( order );

      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      Log.debug( "Getting sounding data for " + siteCode +  " from " +
                 minTime + " to " + maxTime );

      proxy.sendMsg( m, this );
    }
    else if( dataType.equals( FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE ) )
    {
//      CalendarWrapper minTime = CalendarWrapper.valueOf( "2001-07-24 15:00:00" );
//      CalendarWrapper maxTime = CalendarWrapper.valueOf( "2001-07-24 15:30:00" );
//      Constraints constraints = new Constraints();
//      MinMaxConstraint mm = new MinMaxConstraint( IDataConst.FILE_TIMESTAMP, minTime, maxTime );
//      constraints.addConstraint( mm );


      //ValueConstraint dirConstraint = new ValueConstraint( IDataConst.FILE_DIRECTORY, "/WSMR/ext_obs/goesir" );
      //ValueConstraint typeConstraint = new ValueConstraint( IDataConst.FILE_TYPE, "IR" );

      //ValueConstraint dirConstraint = new ValueConstraint( IFileDataConst.FILE_DIRECTORY, "/WSMR/ext_obs/goeswv" );
      ValueConstraint dirConstraint = new ValueConstraint( ConstraintType.DIRECTORY, "/WSMR/ext_obs/goeswv" );
      ValueConstraint typeConstraint = new ValueConstraint( IFileDataConst.FILE_TYPE, "WV" );

      //ValueConstraint dirConstraint = new ValueConstraint( IDataConst.FILE_DIRECTORY, "/WSMR/ext_obs/goesvis" );
      //ValueConstraint typeConstraint = new ValueConstraint( IDataConst.FILE_TYPE, "VIS" );

      constraints.addConstraint( dirConstraint );
      constraints.addConstraint( typeConstraint );
      m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE );
      m.put( FIDOMsgConst.KEY_CONSTRAINTS, constraints );

      //  For remote messages, add the hostname
      // m.put( FIDOMsgConst.KEY_HOSTNAME, REMOTE_SATELLITE_HOST );

      proxy.sendMsg( m, this );
    }
  }

  void sendUpdateButton_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_REGISTER_DATA_OBSERVER );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, dataType );
    if( dataType == FIDOMsgConst.VALUE_DATA_TYPE_SATELLITE )
    {
      m.put( FIDOMsgConst.KEY_DIR_NAME, "/WSMR/ext_obs/goesir" );
      // No host name for data observers, since the Poll Meister will
      //  be running on the server.
      //m.put( FIDOMsgConst.KEY_HOSTNAME, REMOTE_SATELLITE_HOST );
    }
    proxy.sendMsg( m, this );
  }

  void sendRemoveUpdateButton_actionPerformed(ActionEvent e)
  {
    proxy.removeUpdates( dataType );
  }

  /**
   *  Dump the most recent message to console output.
   */
  void dumpMsgData()
  {
    //msgResponseTextArea.append( "Message: " + mostRecentMsg + "\n" );
    if( mostRecentMsg.isa( FIDOMsgConst.COMMAND_GET_META_DATA ) )
    {
      DataSet ds = (DataSet) mostRecentMsg.get( FIDOMsgConst.KEY_DATA );
      msgResponseTextArea.append( ds.toString() );
    }
    else if( mostRecentMsg.isa( FIDOMsgConst.COMMAND_GET_DATA ) )
    {
      String dataClass = (String) mostRecentMsg.get( FIDOMsgConst.KEY_DATA_CLASS );
      //msgResponseTextArea.append( "Data Class: " + dataClass + "\n" );
      if( dataClass != null )
      {
        if( dataClass.equals( FIDOMsgConst.VALUE_DATA_CLASS_DATASET ) )
        {
          DataSet ds = (DataSet) mostRecentMsg.get( FIDOMsgConst.KEY_DATA );
          msgResponseTextArea.append( ds.toString() );

          Iterator li = ds.getDataIterator();
          if( li != null )
          {
            while( li.hasNext() )
            {
              msgResponseTextArea.append( li.next() + "\n" );
            }
          }
        }
      }
      else
      {
        msgResponseTextArea.append( "Get Data Message has no data class: " + mostRecentMsg + "\n" );
      }

    }
    else if( mostRecentMsg.isa( FIDOMsgConst.COMMAND_NEW_DATA_NOTIFICATION ) )
    {

    }
    else if( mostRecentMsg.isa( FIDOMsgConst.COMMAND_DIR_LIST ) )
    {
      String [] fileList = (String [])mostRecentMsg.get( FIDOMsgConst.KEY_DIR_LIST );
      msgResponseTextArea.append( "Found " + fileList.length + " files:\n" );
      for (int i = 0; i < fileList.length; i++)
      {
        msgResponseTextArea.append( fileList[ i ] + "\n" );
      }
    }
  }

  private void setServerLogLevel( Integer logLevel )
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_SET_LOG_LEVEL );
    m.put( FIDOMsgConst.KEY_LOG_LEVEL, logLevel );
    FIDOProxy fp = FIDOProxy.getFIDO();
    fp.sendMsg( m, this );
  }

  void jMenuDebugDumpMessage_actionPerformed(ActionEvent e)
  {
    dumpMsgData();
  }

  void jMenuDebugServerDebug_actionPerformed(ActionEvent e)
  {
    serverDebug = jMenuDebugServerDebug.isSelected();
    if( serverDebug )
    {
      setServerLogLevel( Msg.VALUE_SEVERITY_DEBUG );
    }
    else
    {
      setServerLogLevel( Msg.VALUE_SEVERITY_INFO );
    }
  }

  void jMenuDebugAsynchronousMessages_actionPerformed(ActionEvent e)
  {
    boolean asyncMsg = jMenuDebugAsynchronousMessages.isSelected();
    proxy.setAsyncMsg( asyncMsg );
  }

  void startDatePopupField_actionPerformed(ActionEvent e)
  {

  }

  void jMenuDataProfilerSiteCode_dpg_P1_actionPerformed(ActionEvent e)
  {
    profilerSiteCode = "dpg_P1";
  }

  void jMenuDataProfilerSiteCode_dpg_P2_actionPerformed(ActionEvent e)
  {
    profilerSiteCode = "dpg_P2";
  }

  void jMenuDataProfilerType_W_actionPerformed(ActionEvent e)
  {
    profilerType = "W";
  }

  void jMenuDataProfilerType_T_actionPerformed(ActionEvent e)
  {
    profilerType = "T";
  }

  void jMenuDataEnableUpdates_actionPerformed(ActionEvent e)
  {
    boolean enabled = jMenuDataEnableUpdates.isSelected();
    proxy.enableUpdates( enabled );
  }

  void jMenuDebugSatellite_actionPerformed(ActionEvent e)
  {
  }

  void jMenuDebugDirList_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_DIR_LIST );
    m.put( FIDOMsgConst.KEY_DIR_NAME, "/WSMR/ext_obs/goesir" );
    String strFilenameFilter = ".cdf";
    m.put( FIDOMsgConst.KEY_FILENAME_FILTER, strFilenameFilter );
    proxy.sendMsg( m, this );
  }

  void jComboDataType_actionPerformed(ActionEvent e)
  {
    dataType = (String)jComboDataType.getSelectedItem();
    if( pseudoData )
    {
      dataType = "Pseudo" + dataType;
    }
  }

  void jCheckPseudoData_actionPerformed(ActionEvent e)
  {
    pseudoData = jCheckPseudoData.isSelected();
    jComboDataType_actionPerformed( null );
  }

  void jMenuMetaPseudoSurface_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_META_DATA );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_SURFACE );
    m.put( FIDOMsgConst.KEY_SITE_TYPE, "ypg" );
    m.put( FIDOMsgConst.KEY_DB_DATATYPE, "sams" );
    proxy.sendMsg( m, this );
  }

  void jMenuMetaSounding_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_META_DATA );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_SOUNDING );
    //m.put( FIDOMsgConst.KEY_SITE_TYPE, "ypg" );
    //m.put( FIDOMsgConst.KEY_DB_DATATYPE, "sams" );
    proxy.sendMsg( m, this );
  }

  void jMenuMetaProfiler_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_META_DATA );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PROFILER );
    proxy.sendMsg( m, this );
  }

  void jMenuMetaPseudoProfiler_actionPerformed(ActionEvent e)
  {
    Msg m = new Msg( edu.ucar.rap.msg.IdGenerator.getId(), FIDOMsgConst.COMMAND_GET_META_DATA );
    m.put( FIDOMsgConst.KEY_DATA_TYPE, FIDOMsgConst.VALUE_DATA_TYPE_PSEUDO_PROFILER );
    proxy.sendMsg( m, this );
  }

  void jMenuDebugDumpMessageXML_actionPerformed(ActionEvent e)
  {
    if( mostRecentMsg != null )
    {
      FIDOMsgXML msg = new FIDOMsgXML( mostRecentMsg );
      Element element = msg.toXML();
      org.jdom2.output.XMLOutputter outputter = new org.jdom2.output.XMLOutputter( Format.getPrettyFormat() );
      try
      {
        //outputter.output( element, System.out );
        String outputString = outputter.outputString( element );
        msgResponseTextArea.append( outputString );
      }
      catch( Throwable t )
      {
        System.err.println( "Error outputting XML: " + t );
      }
    }
  }

}


