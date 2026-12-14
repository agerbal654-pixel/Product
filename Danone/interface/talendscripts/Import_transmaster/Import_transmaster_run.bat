cd %~dp0
java -Xms256M -Xmx1024M -cp classpath.jar; danoneworld.import_transmaster_0_1.Import_transmaster --context=Default %* 