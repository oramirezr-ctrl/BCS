/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.transactions.helper;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.QRConfiguration;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.io.File;
/*     */ import java.io.FileOutputStream;
/*     */ import java.io.IOException;
/*     */ import org.apache.log4j.Logger;
/*     */ import org.json.simple.JSONObject;
/*     */ import org.json.simple.parser.JSONParser;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateQRHelper
/*     */ {
/*  24 */   private static final Logger logger = Logger.getLogger(GenerateQRHelper.class);
/*     */   
/*     */   private static final String CODIGO_RESPUESTA_ERROR = "<CODIGO>03</CODIGO>";
/*     */   private static final String ERROR_DE_CONEXION = "ERROR DE CONEXION";
/*     */   private static final String ERROR_SISTEMA = "ERROR DE SISTEMA";
/*     */   
/*     */   public static void processAgentQR(Context context) {
/*  31 */     logger.debug("Codigo Qr por agente");
/*  32 */     byte[] response = (byte[])context.get("eicResponseMessage");
/*  33 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  34 */     QRConfiguration qrConfig = ticketLiverpool.getQrConfiguration();
/*     */ 
/*     */     
/*  37 */     if (response != null && qrConfig != null) {
/*  38 */       String eicQRResponse = new String(response);
/*  39 */       if (!eicQRResponse.trim().equals("<CODIGO>03</CODIGO>") && 
/*  40 */         !eicQRResponse.trim().equals("ERROR DE SISTEMA") && 
/*  41 */         !eicQRResponse.trim().equals("ERROR DE CONEXION")) {
/*     */         
/*  43 */         byte[] imgQRDecode = processQRCodeMsg(eicQRResponse);
/*  44 */         if (imgQRDecode != null) {
/*  45 */           logger.debug("Guardando imagen obtenida del agente");
/*  46 */           qrConfig.setImgQRDecode(imgQRDecode);
/*  47 */           saveQRFile(context, qrConfig);
/*     */         } else {
/*  49 */           logger.debug("No se obtuvo codigo qr por parte del servicio");
/*     */         } 
/*  51 */         context.remove("eicResponseMessage");
/*     */       } else {
/*  53 */         throw BcBusinessExceptionFactory.create(11449);
/*     */       } 
/*     */     } else {
/*  56 */       logger.debug("No se obtuvo respuesta del response");
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public static byte[] processQRCodeMsg(String response) {
/*     */     try {
/*  63 */       JSONParser parser = new JSONParser();
/*  64 */       JSONObject jsonObject = (JSONObject)parser.parse(response);
/*  65 */       String codiQRCode = (String)jsonObject.get("codiQRCode");
/*  66 */       return Base64.decode(codiQRCode);
/*  67 */     } catch (Exception e) {
/*  68 */       logger.error("error: " + e, e);
/*     */       
/*  70 */       return null;
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void saveQRFile(Context context, QRConfiguration qrConf) {
/*  75 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  76 */     FileOutputStream fileOuputStream = null;
/*     */     try {
/*  78 */       File imgQR = getFileQR(qrConf, context, terminalDao);
/*  79 */       fileOuputStream = new FileOutputStream(imgQR);
/*  80 */       fileOuputStream.write(qrConf.getImgQRDecode());
/*     */       
/*  82 */       context.put("codiQRCodeImgName", imgQR.getName());
/*  83 */       context.put("codiQRCodeImgPath", imgQR.getParent() + "/");
/*  84 */       logger.debug("qr_img: " + context.get("codiQRCodeImgPath"));
/*     */       
/*  86 */       TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  87 */       String pathQr = imgQR.getAbsolutePath();
/*  88 */       pathQr = pathQr.replace('\\', '/');
/*  89 */       ticketLiverpool.setBitmapQR(pathQr);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 101 */       logger.debug("absolutQR: " + ticketLiverpool.getBitmapQR());
/* 102 */       ticketLiverpool.setValueQR(qrConf.getUrl());
/* 103 */       ticketLiverpool.setLegendQR(qrConf.getLegend());
/*     */       
/* 105 */       ticketLiverpool.setQrType(qrConf.getQrType());
/*     */     }
/* 107 */     catch (Exception e) {
/* 108 */       logger.error("Error al generar codigo QR del agente", e);
/* 109 */       throw BcBusinessExceptionFactory.create(11449);
/*     */     } finally {
/* 111 */       logger.debug("Qr generado con exito");
/* 112 */       if (fileOuputStream != null) {
/*     */         try {
/* 114 */           fileOuputStream.close();
/* 115 */         } catch (IOException e) {
/* 116 */           logger.error(e);
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private static File getFileQR(QRConfiguration conf, Context context, ITerminalDAO terminalDao) {
/* 125 */     String path = conf.getPath();
/* 126 */     if (Util.IS_JAVAFX) {
/* 127 */       path = conf.getPathFx();
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 134 */     logger.debug("path:" + path);
/*     */     
/* 136 */     if (!Util.isMobileTerminal(context, terminalDao) && !Util.isWebTerminal(context, terminalDao)) {
/* 137 */       path = path + "/";
/*     */     }
/*     */     
/* 140 */     File directory = new File(path);
/* 141 */     if (!directory.exists()) {
/* 142 */       directory.mkdirs();
/*     */     }
/*     */     
/* 145 */     String nombreQRImg = conf.getFileName() + ".png";
/*     */     
/* 147 */     String pathImgQr = path + nombreQRImg;
/* 148 */     File imgQR = new File(pathImgQr);
/* 149 */     logger.debug("pathImgQr:" + pathImgQr);
/* 150 */     logger.debug("Path QR final-->" + pathImgQr);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/* 156 */     if (imgQR.exists()) {
/* 157 */       imgQR.delete();
/*     */     }
/*     */     
/* 160 */     File imgQRAlterno = new File(pathImgQr);
/* 161 */     logger.debug("imgQRAlterno.exists():" + imgQRAlterno.exists());
/*     */     
/* 163 */     return imgQR;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\transactions\helper\GenerateQRHelper.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */