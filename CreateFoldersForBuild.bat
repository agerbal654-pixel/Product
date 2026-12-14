rem ----  This script creates a folder structure inside C:\Implementations  -----
rem ----  Usage: CreateFoldersForBuild <cvs module name for project>        -----
echo off
if "%1"=="" GOTO ERRORCASE1

echo Creation of Implementations folder
C:
cd C:\
mkdir Implementations

rem ---- create build Project Folder

echo Creation of C:\Implementations\%1 folder
cd C:\Implementations
mkdir %1

rem ---- create build folder
echo Creation of C:\Implementations\%1\build folder
cd C:\Implementations\%1
mkdir build

rem ---- create Source & folder
echo Creation of C:\Implementations\%1\build\... folders
cd C:\Implementations\%1\build
mkdir Dependentjarforcompilation configuration Installer Packaging\applicationinstaller  Packaging\documentation Packaging\java Packaging\jar_optional Source Target Distribution

echo SUCCESS

:ERRORCASE1
if "%1"=="" echo Project Name not specified. Did not do anything.