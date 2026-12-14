cd %~dp0
java -Xms256M -Xmx1024M -cp classpath.jar; danoneworld.import_workitem_0_1.Import_workitem --context=Default %* 