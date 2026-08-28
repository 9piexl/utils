package local.p9x.Util;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.write.merge.AbstractMergeStrategy;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;

import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.usermodel.*;
import org.apache.wicket.core.util.lang.PropertyResolver;
import org.apache.wicket.request.resource.ResourceStreamResource;
import org.apache.wicket.util.resource.AbstractResourceStream;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeansException;
import org.springframework.beans.PropertyAccessorFactory;
import uk.org.okapibarcode.backend.Code128;
import uk.org.okapibarcode.backend.HumanReadableLocation;
import uk.org.okapibarcode.output.Java2DRenderer;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.List;
import java.util.Map;

public class ExcelUtil implements Serializable {

    public static String ToPercent(Double value) {
        if (value == null) {
            return "-";
        }
        return String.format("%.2f%%", value*100);
    }
    public static double getDouble(Map m, String property) {
        Object value = m;
        String[] keys = StringUtils.split(property, ".");
        for (String key : keys) {
            value = ((Map) value).get(key);
            if (value == null) return 0;
        }
        return (double) value;
    }

    public static <T> T get(Map map, String property) {
        Object value = map;
        String[] keys = StringUtils.split(property, ".");
        for (String key : keys) {
            value = ((Map) value).get(key);
            if (value == null) return null;
        }
        return (T) value;
    }

    public static <S> S get(Object object, String property) {
        try {
            return (S) PropertyResolver.getValue(property, object);
        } catch (Exception e) {
            return null;
        }
    }

    public  static BeanWrapper set(Object object, String property, Object value) {
        BeanWrapper b = PropertyAccessorFactory.forBeanPropertyAccess(object);
        try {
            if (StringUtils.isNotBlank(property)) b.setPropertyValue(property, value);
        } catch (BeansException e) {
        }
        return b;
    }


    public static byte[] getByteArrayFromImage(BufferedImage image, Dimension dimension, byte[] data, String type) {
        try {
            Graphics g = image.getGraphics();
            g.setColor(Color.red);
            g.setFont(new Font("Serif", Font.BOLD, 40));
            String s = "CHANGED";
            FontMetrics fm = g.getFontMetrics();
            int x = image.getWidth() / 2 - fm.stringWidth(s) / 2;
            int y = image.getHeight() / 2 + fm.getHeight() / 2;
            g.drawString(s, x, y);
            g.dispose();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, type, baos);
            data = baos.toByteArray();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return data;
    }
    public static  void replacePictureData(XSSFPictureData source, byte[] data) {
        try (ByteArrayInputStream in = new ByteArrayInputStream(data);
             OutputStream out = source.getPackagePart().getOutputStream();
        ) {
            byte[] buffer = new byte[2048];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static ByteArrayOutputStream genBarcode128(String barcodeStr) {
        Code128 barcode = new Code128();
        barcode.setFontName("SansSerif");
        barcode.setFontSize(30);
        barcode.setModuleWidth(2);
        barcode.setBarHeight(60);
        barcode.setHumanReadableLocation(HumanReadableLocation.BOTTOM);
        barcode.setContent(barcodeStr);

        int width = barcode.getWidth();
        int height = barcode.getHeight();

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d = image.createGraphics();
        Java2DRenderer renderer = new Java2DRenderer(g2d, 1,
                uk.org.okapibarcode.graphics.Color.WHITE, uk.org.okapibarcode.graphics.Color.BLACK);
        renderer.render(barcode);
        //String imageFile = System.getProperty("java.io.tmpdir") + File.separator + barcodeStr + ".png";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            //ImageIO.write(image, "png", new File(imageFile));
            ImageIO.write(image, "png", baos);
            //return new FileInputStream(imageFile);
            return baos;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public  static  void  findAndReplaceImage(XSSFDrawing drawing1, String pictureName, byte[] dataArgs ){
       // String barcodeImageName="Picture 2";
        List<XSSFShape> shapes = drawing1.getShapes();
        for (XSSFShape shape : shapes) {
            if (shape instanceof XSSFPicture) {
                if (pictureName.equals(shape.getShapeName())) { //the barcode image name "Picture 2"
                    ExcelUtil.replacePictureData(((XSSFPicture) shape).getPictureData(), dataArgs);
                    //  System.out.println("图片插入成功！");
                    break;
                }
            }
        }
    }
    public static AbstractMergeStrategy copyUpperCellStyleMergeStrategy() {
        return new AbstractMergeStrategy() {
            @Override
            protected void merge(Sheet sheet, Cell cell, Head head, Integer integer) {
                if (integer == null || integer == 0) {
                    return;
                }
                int rowIndex = cell.getRowIndex();
                int colIndex = cell.getColumnIndex();
                sheet = cell.getSheet();
                Row preRow = sheet.getRow(rowIndex - 1);
                Cell preCell = preRow.getCell(colIndex);//获取上一行的该格
                List<CellRangeAddress> list = sheet.getMergedRegions();
                CellStyle cs = cell.getCellStyle();
                cell.setCellStyle(cs);
                for (int i = 0; i < list.size(); i++) {
                    CellRangeAddress cellRangeAddress = list.get(i);
                    if (cellRangeAddress.containsRow(preCell.getRowIndex()) && cellRangeAddress.containsColumn(preCell.getColumnIndex())) {
                        int lastColIndex = cellRangeAddress.getLastColumn();
                        int firstColIndex = cellRangeAddress.getFirstColumn();
                        CellRangeAddress cra = new CellRangeAddress(cell.getRowIndex(), cell.getRowIndex(), firstColIndex, lastColIndex);
                        sheet.addMergedRegion(cra);
                        RegionUtil.setBorderBottom(BorderStyle.THIN, cra, sheet);
                        RegionUtil.setBorderLeft(BorderStyle.THIN, cra, sheet);
                        RegionUtil.setBorderRight(BorderStyle.THIN, cra, sheet);
                        RegionUtil.setBorderTop(BorderStyle.THIN, cra, sheet);
                        return;
                    }
                }
            }
        };
    }

    // draw cell line



     /**
      * Draw a line in the specified range of the given sheet.
      *
      * @param sheet the sheet to draw on
      * @param startCol the start column
      * @param startRow the start row
      * @param endCol the end column
      * @param endRow the end row
      * @param slashType the type of slash, either "LEFT_TOP" or "RIGHT_BOTTOM"
      */
     public static void drawLine(XSSFSheet sheet,int startCol,int startRow,int endCol,int endRow,String slashType) {
//        int cellWidth = (int) (PERCENT_WIDTH * PXTOPT * width);
//        short cellHeight = (short) (PERCENT_HEIGHT * PXTOPT * height);
        XSSFDrawing xssfDrawing = sheet.createDrawingPatriarch();
        XSSFClientAnchor xssfClientAnchor = new XSSFClientAnchor(
                0, 0, 1023, 1024,
                startCol, startRow, endCol, endRow);
        XSSFSimpleShape shape = xssfDrawing.createSimpleShape(xssfClientAnchor);
        if (slashType == "LEFT_TOP" || slashType == "RIGHT_BOTTOM") {
            //斜线类型为左上，右下的时候，使用斜线
            shape.setShapeType(ShapeTypes.LINE);
        } else {
            //斜线类型为左下，右上的时候，使用反斜线
            shape.setShapeType(ShapeTypes.LINE_INV);
        }
        // 设置线宽
        shape.setLineWidth(0.5);
        // 设置线的风格
        shape.setLineStyle(0);
        // 设置线的颜色
        shape.setLineStyleColor(0, 0, 0);
    }

    public static AbstractResourceStream getResourceStream(ByteArrayOutputStream os){
         return new AbstractResourceStream() {
            @Override
            public InputStream getInputStream(){ return new ByteArrayInputStream(os.toByteArray());}
            @Override
            public void close(){}
        };
    }

    public static ResourceStreamResource getResourceStreamResource(ByteArrayOutputStream os){
        ResourceStreamResource rr = new ResourceStreamResource(getResourceStream(os));
        return rr;
    }
    public static ResourceStreamResource getResourceStreamResource(byte[] bytes){
        ResourceStreamResource rr = new ResourceStreamResource(new AbstractResourceStream() {
            @Override
            public InputStream getInputStream(){ return new ByteArrayInputStream(bytes);}
            @Override
            public void close(){}
        });
        return rr;
    }







}
