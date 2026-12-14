cd %~dp0
java -Xms256M -Xmx1024M -cp classpath.jar; danoneworld.export_translanguage_0_1.Export_translanguage --context=Default %* 