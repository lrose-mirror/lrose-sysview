# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# ** Copyright UCAR (c) 1992 - 2012 
# ** University Corporation for Atmospheric Research(UCAR) 
# ** National Center for Atmospheric Research(NCAR) 
# ** Research Applications Laboratory(RAL) 
# ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
# ** 2012/9/5 16:16:38 
# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
###########################################################################
#
# Makefile for edu.ucar.rap.dsserver.dsfileio package
#
# Nancy Rehak, RAP, NCAR, Boulder, Co, USA, 80307
#
# Jan 1999
#
###########################################################################

include $(RAP_MAKE_INC_DIR)/rap_make_macros

MODULE_TYPE = java_package

LOC_JAVA_CLASSPATH = ../../../../../

JAVA_SUBDIR = edu/ucar/rap/dsserver/dsfileio

JAVA_SRCS = \
	DsFileException.java \
	DsFileNotYetImplementedException.java \
	DsFileCommunicationErrorException.java \
	DsFileIoMsg.java \
	FileStatus.java \
	FileInfo.java \
	FopenMsg.java \
	FcloseMsg.java \
	FwriteMsg.java \
	FreadMsg.java \
	FputsMsg.java \
	FgetsMsg.java \
	FseekMsg.java \
	FtellMsg.java \
	FstatMsg.java \
	ReturnMsg.java \
	DsFileCommunicator.java

#
# general targets
#

include $(RAP_MAKE_INC_DIR)/rap_make_java_targets

#
# local targets
#

depend: depend_generic

# DO NOT DELETE THIS LINE -- make depend depends on it.
