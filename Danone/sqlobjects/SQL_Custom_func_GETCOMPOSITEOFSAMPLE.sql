


/****** Object:  UserDefinedFunction [dbo].[GETCOMPOSITEOFSAMPLE]    Script Date: 14/02/2022 15:33:31 ******/
SET ANSI_NULLS ON
GO

SET QUOTED_IDENTIFIER ON
GO

create or alter FUNCTION [dbo].[GETCOMPOSITEOFSAMPLE] (@sampleid_input VARCHAR(40)) RETURNS VARCHAR(max) 
AS
BEGIN
DECLARE c_emp CURSOR FOR select compositelink.compositeid from u_samplelinked compositelink where compositelink.sampleid=@sampleid_input group by compositelink.compositeid order by compositelink.compositeid ASC;
DECLARE @er nvarchar;
DECLARE @composite VARCHAR(MAX);
DECLARE @composites VARCHAR(MAX);
DECLARE @n int

  
  open c_emp

	FETCH NEXT FROM c_emp INTO @er
    SET @n=0
	SET @composite=' '

	WHILE @@FETCH_STATUS=0  
	BEGIN
		IF (@composite != ' ') 
			SET @composite = @composite + '<BR>' + @composite
		ELSE 
		SET @composite = @composite
	  
		SET @n=0
		FETCH NEXT FROM c_emp INTO @er
	END
	close c_emp
	deallocate c_emp
	IF @n=0
		SET @composite=''
	ELSE 
		SET @composite=ltrim(substring(@composite, 5, len(@composite)))

	RETURN @composite
END
 
 
 
 
 
GO


