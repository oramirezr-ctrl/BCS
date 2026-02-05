/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IMacAddressDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateCargaLlavesMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  21 */     String tipoMensaje = "";
/*  22 */     Boolean cargaLlaveSesion = context.getBoolean("isLoadingSessionKeys", Boolean.FALSE);
/*  23 */     if (cargaLlaveSesion.booleanValue()) {
/*  24 */       tipoMensaje = "0";
/*     */     } else {
/*  26 */       tipoMensaje = "1";
/*     */     } 
/*     */     
/*  29 */     vtolStoreMessage.setTipo_mensaje(tipoMensaje);
/*     */     
/*  31 */     vtolStoreMessage.setCodigo_trasaccion("19");
/*     */     
/*  33 */     IMacAddressDAO macAddressDAO = (IMacAddressDAO)DaoFactory.create(IMacAddressDAO.class);
/*     */     
/*  35 */     String macAddress = Util.getMacAddress(context, macAddressDAO);
/*     */     
/*  37 */     this.logger.debug("macAddress:" + macAddress);
/*     */     
/*  39 */     vtolStoreMessage.setReferencia_ACC(macAddress);
/*     */ 
/*     */     
/*  42 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  44 */     if (inputDto != null) {
/*     */       
/*  46 */       cargaDatosPPAD(context, inputDto);
/*  47 */       cargaTokenEW(context, tipoMensaje, inputDto);
/*  48 */       cargaTokenES(context, inputDto);
/*     */       
/*  50 */       super.doItMessage(context, vtolStoreMessage);
/*     */     } 
/*  52 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void cargaDatosPPAD(Context context, InputMessageLiverpoolDTO inputDto) {
/*  58 */     context.put("idDatosPinpad", inputDto.getRequestMessage());
/*  59 */     this.logger.debug("DatosPipad: " + inputDto.getRequestMessage());
/*  60 */     context.put("longParamsPinPad", inputDto.getLongitudMsg());
/*  61 */     this.logger.debug("longParamsPinpad: " + inputDto.getLongitudMsg());
/*     */   }
/*     */ 
/*     */   
/*     */   private void cargaTokenEW(Context context, String tipoMensaje, InputMessageLiverpoolDTO inputDto) {
/*  66 */     String llaveAleatoria = "";
/*  67 */     String checkValue = "";
/*  68 */     String version = "";
/*  69 */     String crc32 = "";
/*     */     
/*  71 */     if (tipoMensaje.equals("1") && inputDto != null) {
/*  72 */       llaveAleatoria = inputDto.getLlaveAleatoriaRSA();
/*  73 */       checkValue = inputDto.getCheckValueRSA();
/*  74 */       version = inputDto.getVersionRSA();
/*  75 */       crc32 = inputDto.getCrc32RSA();
/*     */     } 
/*     */     
/*  78 */     this.logger.debug("Llave aleatoria: " + llaveAleatoria);
/*  79 */     this.logger.debug("checkValue: " + checkValue);
/*  80 */     this.logger.debug("version: " + version);
/*  81 */     this.logger.debug("crc32: " + crc32);
/*     */ 
/*     */     
/*     */     try {
/*  85 */       this.logger.debug("Agregamos header de token ew...");
/*  86 */       ByteArrayOutputStream message = new ByteArrayOutputStream();
/*  87 */       message.write("!".getBytes());
/*  88 */       message.write(32);
/*  89 */       message.write("EW".getBytes());
/*  90 */       message.write("00538".getBytes());
/*  91 */       message.write(32);
/*     */       
/*  93 */       message.write(StringUtils.rightPad(llaveAleatoria, 512, CharUtils.toString(' ')).getBytes("ISO-8859-1"));
/*  94 */       message.write(StringUtils.rightPad(checkValue, 6, CharUtils.toString(' ')).getBytes("ISO-8859-1"));
/*  95 */       if (!version.equals("")) {
/*  96 */         message.write(Util.getHexToAsc(version));
/*     */       } else {
/*  98 */         message.write(StringUtils.rightPad(version, 10, CharUtils.toString(' ')).getBytes("ISO-8859-1"));
/*     */       } 
/* 100 */       message.write(32);
/* 101 */       message.write(32);
/* 102 */       message.write(StringUtils.rightPad(crc32, 8, CharUtils.toString(' ')).getBytes("ISO-8859-1"));
/*     */       
/* 104 */       context.put("tokenEW", message);
/*     */     }
/* 106 */     catch (Exception e) {
/* 107 */       this.logger.error("Error message: ", e);
/*     */     } 
/*     */   }
/*     */   
/*     */   private void cargaTokenES(Context context, InputMessageLiverpoolDTO inputDto) {
/* 112 */     if (inputDto != null && inputDto.getTokens() != null)
/* 113 */       context.put("tokenEs", new String(inputDto.getTokens())); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateCargaLlavesMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */