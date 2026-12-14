SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

CREATE or ALTER  FUNCTION [dbo].[GETLABORATORYOFSAMPLE2] 
(
	@sampleid as VARCHAR(40)
)
RETURNS VARCHAR(max)
AS
BEGIN
	DECLARE c_emp CURSOR  FOR select sd.u_departmentid from sdidata sd where sd.keyid1=@sampleid and sd.sdcid='Sample' group by sd.u_departmentid
	DECLARE @depart VARCHAR(40)
	DECLARE @departs VARCHAR(max)
	DECLARE @n INT

	open c_emp

	FETCH NEXT FROM c_emp INTO @depart
	SET @n=0
	SET @departs=' '

	WHILE @@FETCH_STATUS=0
	BEGIN
		fetch c_emp into @depart;
		IF (@departs !=' ')
			SET @departs = @departs + ';' + @depart
		ELSE 
			SET @departs = @depart
		SET @n=@n+1
		FETCH NEXT FROM c_emp INTO @depart
	END
	IF @n=0
		SET @departs=''
	ELSE 
		SET @departs=ltrim(@departs)

	RETURN @departs

END
GO