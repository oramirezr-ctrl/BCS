/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.printer;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.io.File;
/*     */ import java.io.FileInputStream;
/*     */ import java.io.IOException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Arrays;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.BooleanUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class RecoverFilesPrintRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  26 */   public static Logger logger = Logger.getLogger(RecoverFilesPrintRule.class);
/*     */   
/*     */   private static byte[] getBytes(File file) {
/*  29 */     FileInputStream fileInputStream = null;
/*  30 */     byte[] bFile = new byte[(int)file.length()];
/*     */     try {
/*  32 */       fileInputStream = new FileInputStream(file);
/*  33 */       fileInputStream.read(bFile);
/*  34 */     } catch (Exception e) {
/*  35 */       logger.error("Error:" + e, e);
/*     */     } finally {
/*  37 */       if (fileInputStream != null) {
/*     */         try {
/*  39 */           fileInputStream.close();
/*  40 */         } catch (IOException e) {
/*  41 */           logger.error("Error:" + e, e);
/*     */         } 
/*     */       }
/*     */     } 
/*  45 */     return bFile;
/*     */   }
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  50 */     List req = getFilesName(context);
/*     */     
/*  52 */     if (context.get("FilePrintSelect") instanceof String) {
/*  53 */       context.put("FilePrintSelect", new Integer(context.getString("FilePrintSelect")));
/*     */     }
/*     */ 
/*     */     
/*  57 */     boolean isListFiles = BooleanUtils.toBoolean(context.getString("isListFiles"));
/*  58 */     if (isListFiles) {
/*  59 */       context.put("filesToPrint", req);
/*  60 */       return null;
/*     */     } 
/*     */ 
/*     */     
/*  64 */     String fileNameSelect = "";
/*  65 */     if (req != null) {
/*  66 */       fileNameSelect = req.get(context.getInt("FilePrintSelect", 0));
/*     */     }
/*     */ 
/*     */     
/*     */     try {
/*  71 */       getFileCont(context, fileNameSelect);
/*  72 */     } catch (IOException e) {
/*  73 */       throw new RuntimeException(e);
/*     */     } 
/*     */     
/*  76 */     return null;
/*     */   }
/*     */   
/*     */   private File[] getFiles(Context context) {
/*  80 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*  81 */     if (StringUtils.isEmpty(slo.getSavePrintServiceDirectory())) {
/*  82 */       throw BcBusinessExceptionFactory.create(11676);
/*     */     }
/*  84 */     File file = new File(slo.getSavePrintServiceDirectory());
/*  85 */     if (!file.exists()) {
/*  86 */       file.mkdir();
/*     */     }
/*  88 */     return file.listFiles();
/*     */   }
/*     */   
/*     */   private List getFilesName(Context context) {
/*  92 */     List filesNames = null;
/*  93 */     File[] ficheros = getFiles(context);
/*  94 */     if (ficheros != null) {
/*  95 */       Arrays.sort((Object[])ficheros);
/*  96 */       filesNames = new ArrayList();
/*  97 */       for (int i = 0; i < ficheros.length; i++) {
/*  98 */         String name = ficheros[i].getName();
/*  99 */         if (ficheros[i].isFile()) {
/* 100 */           String nombreArchivo = name;
/* 101 */           if (name.lastIndexOf(".") >= 0) {
/* 102 */             nombreArchivo = name.substring(0, name.lastIndexOf("."));
/*     */           }
/* 104 */           if (nombreArchivo.length() > 15) {
/* 105 */             String storeCode = name.substring(0, 4);
/* 106 */             String terminalCode = name.substring(4, 8);
/* 107 */             filesNames.add("Tda: " + storeCode + " - Ter: " + terminalCode + " - " + nombreArchivo);
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 112 */     return filesNames;
/*     */   }
/*     */   
/*     */   private String getFileCont(Context context, String fileName) throws IOException {
/* 116 */     File[] ficheros = getFiles(context);
/* 117 */     String contFile = null;
/* 118 */     if (ficheros != null) {
/* 119 */       Arrays.sort((Object[])ficheros);
/* 120 */       fileName = fileName.substring(24);
/* 121 */       for (int i = 0; i < ficheros.length; i++) {
/* 122 */         String name = ficheros[i].getName();
/* 123 */         if (ficheros[i].isFile()) {
/* 124 */           String nombreArchivo = name.substring(0, name.lastIndexOf("."));
/* 125 */           if (nombreArchivo.equals(fileName)) {
/* 126 */             context.put("contFilePrint", Base64.encodeBytes(getBytes(ficheros[i])));
/*     */             break;
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/* 132 */     return contFile;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\printer\RecoverFilesPrintRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */