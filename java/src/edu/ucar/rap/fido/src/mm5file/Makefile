# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# ** Copyright UCAR (c) 1992 - 2012 
# ** University Corporation for Atmospheric Research(UCAR) 
# ** National Center for Atmospheric Research(NCAR) 
# ** Research Applications Laboratory(RAL) 
# ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
# ** 2012/9/5 16:38:36 
# *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
# 
#  Makefile for the mm5file package.
#
#  $Id: Makefile,v 1.2 2012/09/05 22:56:12 gaydos Exp $
#

DEBUG = -g
INCLUDE = -I.
CC = gcc
CFLAGS = ${DEBUG} ${INCLUDE} -Wall
TARGET = mm5test
LIBNAME = libmm5file.a
LIBSONAME = libmm5file.so


OBJS = \
	mm5bigheader.o \
	mm5byteswap.o \
	mm5close.o \
	mm5field.o \
	mm5field1d.o \
	mm5field2d.o \
	mm5field3d.o \
	mm5file.o \
	mm5open.o \
	mm5print.o \
	mm5read.o \
	mm5readtp.o \
	mm5readtpf.o \
	mm5skiptp.o \
	mm5stat.o \
	mm5subheader.o 

${TARGET}: ${OBJS} mm5test.o
	${CC} ${CFLAGS} -o ${TARGET} ${OBJS} mm5test.o ${LIBS}

MM5File.o: MM5File.c
	${CC} -c -I/home/local/java/include -I/home/local/java/include/linux MM5File.c

lib: ${OBJS} MM5File.o
	${AR} -r  ${LIBNAME} ${OBJS} 
	${CC} ${CFLAGS} -o ${LIBSONAME} -shared ${OBJS} MM5File.o

clean:
	${RM} ${OBJS} ${TARGET}

tar: 
	tar cvfz mm5file.tar.gz Makefile *.c *.h







