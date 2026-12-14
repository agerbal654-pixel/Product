// Decompiled by DJ v3.7.7.81 Copyright 2004 Atanas Neshkov  Date: 19/11/2012 17:31:41
// Home Page : http://members.fortunecity.com/neshkov/dj.html  - Check often for new version!
// Decompiler options: packimports(3)
// Source File Name:   GenerateDataMatrix.java

package sapphire.custom.danoneworld.datamatrix;

import java.awt.image.BufferedImage;

import java.io.File;
import org.apache.avalon.framework.configuration.DefaultConfigurationBuilder;
import org.krysalis.barcode4j.BarcodeGenerator;
import org.krysalis.barcode4j.BarcodeUtil;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;

public class GenerateDataMatrix
{

    public GenerateDataMatrix()
    {
    }

    public static BufferedImage gerenateDataMatrix(String sBarCode)
    {
        try{
        	BufferedImage barcodeImage;
            DefaultConfigurationBuilder builder = new DefaultConfigurationBuilder();
            org.apache.avalon.framework.configuration.Configuration cfg = builder.buildFromFile(new File("/opt/share_bamboo/Temp/barcode.xml"));
            BarcodeGenerator gen = BarcodeUtil.getInstance().createBarcodeGenerator(cfg);
            BitmapCanvasProvider provider = new BitmapCanvasProvider(300, 10, true, 0);
            gen.generateBarcode(provider, sBarCode);
            provider.finish();
            barcodeImage = provider.getBufferedImage();
            return barcodeImage;
        }
        catch(Exception e){
            System.out.println((new StringBuilder("Exception: ")).append(e.getMessage()).toString());
            return null;
        }
    }
}