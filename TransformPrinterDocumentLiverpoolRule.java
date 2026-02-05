/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.printer.TransformPrinterDocumentRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.StarSMT300LiverpoolPrinterCommandParser;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.ImageTicketUtil;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import com.synthesis.fwk.util.encode.Base64;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class TransformPrinterDocumentLiverpoolRule
/*    */   extends TransformPrinterDocumentRule
/*    */ {
/* 22 */   private Logger logger = Logger.getLogger(getClass());
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   protected String encode(String xml, Context context) {
/* 31 */     Integer stationType = (Integer)context.get("printerStationType");
/*    */     
/* 33 */     if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_IMAGE.intValue()) {
/* 34 */       return Base64.encodeBytes((new ImageTicketUtil()).generateImages(xml, context));
/*    */     }
/*    */     
/* 37 */     if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_4610.intValue()) {
/* 38 */       String encodeReturn = Base64.encodeBytes(xml.getBytes(), 2);
/* 39 */       this.logger.debug(encodeReturn);
/* 40 */       return encodeReturn;
/* 41 */     }  if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SMT_650.intValue() || stationType
/* 42 */       .intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SUNMI.intValue()) {
/* 43 */       return Base64.encodeBytes(Util.encodeISO8859(xml.getBytes()), 2);
/*    */     }
/*    */     
/* 46 */     if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_IMAGE.intValue() && context
/* 47 */       .get("ImageBytes") != null) {
/* 48 */       return Base64.encodeBytes((byte[])context.get("ImageBytes"), 2);
/*    */     }
/*    */     
/* 51 */     this.logger.debug("Base64 xml.getBytes() :" + xml.getBytes());
/* 52 */     return Base64.encodeBytes(xml.getBytes(), 2);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   protected String[] getValueSplit(Context context, String xml) {
/* 61 */     Integer stationType = (Integer)context.get("printerStationType");
/* 62 */     if (stationType.intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SMT_300.intValue() || stationType
/* 63 */       .intValue() == ConstantsLiverpoolModel.PrintsStationsType.PRINTER_STATION_TYPE_SUNMI.intValue()) {
/* 64 */       this.logger.debug("SUNMI: " + xml);
/* 65 */       String[] resultXML = xml.split(StarSMT300LiverpoolPrinterCommandParser.getValueCutPaper());
/*    */       
/* 67 */       String[] result = new String[resultXML.length];
/*    */       
/* 69 */       int numbersTicket = (resultXML.length >= 2) ? (resultXML.length - 1) : resultXML.length;
/*    */       
/* 71 */       for (int aux = 0; aux < numbersTicket; aux++)
/*    */       {
/* 73 */         result[aux] = Util.replaceSpecialCharacters(resultXML[aux], true) + "\n \n \n \n";
/*    */       }
/* 75 */       return result;
/*    */     } 
/* 77 */     return super.getValueSplit(context, xml);
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\TransformPrinterDocumentLiverpoolRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */