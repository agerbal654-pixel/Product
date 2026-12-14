rem ----  This script creates a folder structure inside C:\Implementations  -----
rem ----  Usage: CreateFoldersForCVS <cvs module name for project> <lower case project short name> <UPPER case project short name>
echo off
if "%1"=="" GOTO ERRORCASE1
if "%2"=="" GOTO ERRORCASE2
if "%3"=="" GOTO ERRORCASE3
C:
cd C:\Implementations
mkdir %1
cd %1

rem ---- create top level
mkdir java labels library reports sqlobjects web

rem ---- create java
cd C:\Implementations\%1\java
mkdir com\labvantage\pso\%2
cd C:\Implementations\%1\java\com\labvantage\pso\%2
mkdir actions ajax rules util

rem ---- create labels
cd C:\Implementations\%1\labels
mkdir PSO
echo ##DO NOT REMOVE THE FILE##>> PSO/readme.txt

rem ---- create reports
cd C:\Implementations\%1\reports
mkdir PSO\images
echo ##DO NOT REMOVE THE FILE##>> PSO/readme.txt

rem ---- create web
cd C:\Implementations\%1\web
mkdir applicationlogon\xml PSO\WEB-%3
cd C:\Implementations\%1\web\PSO\WEB-%3
mkdir images pagetypes scripts wizards

cd c:\Implementations
tree c:\Implementations\%1

REM echo --------
REM echo Convert the last folder in c:\Implementations\%1\java\com\labvantage\%1 to all lowercase
REM echo Convert the last folder in c:\Implementations\%1\web\WEB-%1 to all uppercase
REM echo --------

:ERRORCASE1
if "%1"=="" echo Project Name not specified. Did not do anything..
echo Example Usage: createcvsfolders MyXYZProject_xxxyy  myxyzproject MYXYZPROJECT
:ERRORCASE2
if "%2"=="" echo Project Short Name in lowercase is not specified. Did not do anything..
echo Example Usage: createcvsfolders MyXYZProject_xxxyy  myxyzproject MYXYZPROJECT
:ERRORCASE3
if "%3"=="" echo Project Short Name in uppercase is not specified. Did not do anything..
echo Example Usage: createcvsfolders MyXYZProject_xxxyy  myxyzproject MYXYZPROJECT
