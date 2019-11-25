# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# ** Copyright UCAR (c) 1992 - 2012 
# ** University Corporation for Atmospheric Research(UCAR) 
# ** National Center for Atmospheric Research(NCAR) 
# ** Research Applications Laboratory(RAL) 
# ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
# ** 2012/9/24 15:4:9 
# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
###########################################################################
#
# Makefile for edu.ucar.rap.util118 package
#
# Nancy Rehak, RAP, NCAR, Boulder, Co, USA, 80307
#
# July 1998
#
###########################################################################

include $(RAP_MAKE_INC_DIR)/rap_make_macros

MODULE_TYPE = java_package

LOC_JAVA_FLAGS = -g

LOC_JAVA_CLASSPATH = ../../../../

JAVA_SUBDIR = edu/ucar/rap/util118

JAVA_SRCS = \
	DataInconsistentException.java \
	DateProvider.java \
	ByteDump.java \
	CSerializable.java \
	CSerializableInputStream.java \
	CSerializableOutputStream.java \
	Convert.java \
	DateFormater.java \
	EmailMessage.java \
	EmailSender.java \
	GeoConstants.java \
	GMTDateFormat.java \
	LatLonBoundingBox.java \
	LonLatPoint.java \
	Procmap.java \
	ProcmapInfo.java \
	ProcmapInfoList.java \
	ProcmapReply.java \
	ProcmapRequest.java \
	Servmap.java \
	ServmapInfo.java \
	ServmapInfoList.java \
	ServmapReply.java \
	ServmapRequest.java \
	SkuHeader.java \
	SMTPClient.java \
	Sleep.java \
	UDate.java \
	UnixDate.java \
	Unicode.java

JAVA_ARCHIVE_DEPS = \
	edu/ucar/rap/didss \
	edu/ucar/rap/dsserver
#
# general targets
#

include $(RAP_MAKE_INC_DIR)/rap_make_java_targets

#
# local targets
#

depend: depend_generic

# DO NOT DELETE THIS LINE -- make depend depends on it.
