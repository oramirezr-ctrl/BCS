/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import java.io.File;
/*    */ import java.io.FileWriter;
/*    */ import java.text.SimpleDateFormat;
/*    */ import java.util.Date;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SavePrintRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 20 */   private static final Logger logger = Logger.getLogger(SavePrintRule.class);
/*    */ 
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     String tienda = StringUtils.leftPad((String)context.get("storeCode"), 4, '0');
/* 26 */     logger.debug("savePrint tienda: " + tienda);
/* 27 */     String terminal = StringUtils.leftPad((String)context.get("terminalCode"), 4, '0');
/* 28 */     logger.debug("savePrint terminal: " + terminal);
/* 29 */     String identificador = "";
/* 30 */     if (context.get("identificador") != null) {
/* 31 */       identificador = (String)context.get("identificador");
/*    */     }
/* 33 */     logger.debug("savePrint identificador: " + identificador);
/* 34 */     String cadenaImpresion = (String)context.get("cadenaImpresion");
/* 35 */     logger.debug("savePrint cadenaImpresion: " + StringUtils.isNotEmpty(cadenaImpresion));
/*    */     
/* 37 */     if (StringUtils.isEmpty(cadenaImpresion)) {
/* 38 */       throw BcBusinessExceptionFactory.create(11675);
/*    */     }
/*    */     
/* 41 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 42 */     if (StringUtils.isEmpty(slo.getSavePrintServiceDirectory())) {
/* 43 */       throw BcBusinessExceptionFactory.create(11676);
/*    */     }
/*    */     
/* 46 */     File directoryPath = new File(slo.getSavePrintServiceDirectory());
/* 47 */     if (!directoryPath.exists() && 
/* 48 */       !directoryPath.mkdir()) {
/* 49 */       throw BcBusinessExceptionFactory.create(11680);
/*    */     }
/*    */ 
/*    */     
/* 53 */     SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
/* 54 */     String fecha = sdf.format(new Date()).toString();
/* 55 */     Boolean fileCreated = Boolean.FALSE;
/* 56 */     String fileName = tienda + terminal + identificador + fecha + ".txt";
/*    */     
/*    */     try {
/* 59 */       File file = new File(slo.getSavePrintServiceDirectory() + fileName);
/* 60 */       FileWriter fileWriter = new FileWriter(file, true);
/* 61 */       fileWriter.write(cadenaImpresion);
/* 62 */       fileWriter.close();
/*    */       
/* 64 */       fileCreated = Boolean.TRUE;
/*    */     }
/* 66 */     catch (Exception e) {
/* 67 */       context.put("created", fileCreated);
/* 68 */       context.put("docName", "");
/* 69 */       context.put("message", "Error al crear el archivo");
/* 70 */       throw BcBusinessExceptionFactory.create(11677);
/*    */     } 
/*    */     
/* 73 */     logger.debug("savePrint fileCreated: " + fileCreated);
/*    */     
/* 75 */     context.put("created", fileCreated);
/* 76 */     context.put("docName", fileName);
/* 77 */     context.put("message", "Creado exitosamente");
/*    */     
/* 79 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\SavePrintRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */