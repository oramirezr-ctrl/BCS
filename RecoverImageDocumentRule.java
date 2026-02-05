/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.fwk.util.encode.Base64;
/*    */ import java.io.File;
/*    */ import java.io.FileInputStream;
/*    */ import java.io.IOException;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RecoverImageDocumentRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 18 */   public static Logger logger = Logger.getLogger(RecoverImageDocumentRule.class);
/*    */   
/*    */   private static byte[] getBytes(File file) {
/* 21 */     FileInputStream fileInputStream = null;
/* 22 */     byte[] bFile = new byte[(int)file.length()];
/*    */     try {
/* 24 */       fileInputStream = new FileInputStream(file);
/* 25 */       fileInputStream.read(bFile);
/* 26 */     } catch (Exception e) {
/* 27 */       logger.error("Error:" + e, e);
/*    */     } finally {
/* 29 */       if (fileInputStream != null) {
/*    */         try {
/* 31 */           fileInputStream.close();
/* 32 */         } catch (IOException e) {
/* 33 */           logger.error("Error:" + e, e);
/*    */         } 
/*    */       }
/*    */     } 
/* 37 */     return bFile;
/*    */   }
/*    */   
/*    */   protected String doIt(Context context) {
/* 41 */     List list = new ArrayList();
/* 42 */     int i = 1;
/*    */     
/* 44 */     String storeCode = (String)context.get("storeCode");
/* 45 */     storeCode = storeCode.replaceFirst("^0*", "");
/* 46 */     logger.debug("RecoverImageDocumentRule storeCode:" + storeCode);
/*    */     
/* 48 */     String terminalCode = (String)context.get("terminalCode");
/* 49 */     terminalCode = terminalCode.replaceFirst("^0*", "");
/* 50 */     logger.debug("RecoverImageDocumentRule terminalCode:" + terminalCode);
/*    */     
/* 52 */     String trxNumber = (String)context.get("trxNumber");
/* 53 */     trxNumber = trxNumber.replaceFirst("^0*", "");
/* 54 */     logger.debug("RecoverImageDocumentRule trxNumber:" + trxNumber);
/*    */     
/* 56 */     String fileImgStr = trxNumber + "-" + storeCode + "-" + terminalCode + "-" + i + ".png";
/* 57 */     logger.debug("RecoverImageDocumentRule fileImgStr:" + fileImgStr);
/* 58 */     File file = new File(fileImgStr);
/*    */     
/* 60 */     while (file.exists()) {
/* 61 */       list.add(Base64.encodeBytes(getBytes(file), 0));
/* 62 */       file.delete();
/* 63 */       i++;
/* 64 */       fileImgStr = trxNumber + "-" + storeCode + "-" + terminalCode + "-" + i + ".png";
/* 65 */       logger.debug("RecoverImageDocumentRule fileImgStr:" + fileImgStr);
/* 66 */       file = new File(fileImgStr);
/*    */     } 
/*    */     
/* 69 */     context.put("listImagesBase64", list);
/* 70 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\RecoverImageDocumentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */