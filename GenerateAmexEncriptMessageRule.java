/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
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
/*     */ 
/*     */ public class GenerateAmexEncriptMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */   implements Rule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  32 */     vtolStoreMessage.setMessage(new ByteArrayOutputStream(442));
/*     */     
/*  34 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  35 */     Boolean esReverso = context.getBoolean("cardPaymentNormalReverse", Boolean.FALSE);
/*  36 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*  37 */     boolean isRev40 = context.getBool("cardPaymentPinpadReverseForty", false);
/*     */     
/*  39 */     if (isRev40 || esReverso.booleanValue()) {
/*  40 */       vtolStoreMessage.setTipo_mensaje("4");
/*  41 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */     } else {
/*  43 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  46 */     vtolStoreMessage.setCodigo_trasaccion("14");
/*     */     
/*  48 */     vtolStoreMessage.setStatusC(populateStatusC(context));
/*  49 */     vtolStoreMessage.setMonto_regular(amount.toString());
/*  50 */     vtolStoreMessage.setReferencia_ACC(inputDTO.getAccount());
/*     */     
/*     */     try {
/*  53 */       vtolStoreMessage.setInfo_gral_terminos(populateInfoGral(esReverso, inputDTO));
/*  54 */       vtolStoreMessage.setInfo_gral_t2(populateInfoGralT2(inputDTO));
/*  55 */       vtolStoreMessage.setInfo_gral_t3(populateInfoGralT3(inputDTO));
/*  56 */     } catch (Exception e) {
/*  57 */       this.logger.error(e);
/*     */     } 
/*     */     
/*  60 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/*  62 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/*  64 */     return null;
/*     */   }
/*     */   
/*     */   private byte[] populateInfoGralT3(InputMessageLiverpoolDTO inputDTO) throws Exception {
/*  68 */     String infoT3 = "";
/*     */     
/*  70 */     infoT3 = infoT3 + new String(parseTrack1(), "ISO-8859-1");
/*     */ 
/*     */     
/*  73 */     String plan = determinePlan(Integer.valueOf(inputDTO.getPlan()));
/*  74 */     if (plan.equals("00") && inputDTO.getInstallments().intValue() > 0) {
/*  75 */       plan = "05";
/*     */     }
/*  77 */     infoT3 = infoT3 + new String(PackUtil.getPackedValue(plan, 1, false), "ISO-8859-1");
/*     */     
/*  79 */     if (inputDTO.getCvv2() != null) {
/*  80 */       infoT3 = infoT3 + new String(PackUtil.getPackedValue(inputDTO.getCvv2(), 2, true), "ISO-8859-1");
/*     */     } else {
/*     */       
/*  83 */       infoT3 = infoT3 + new String(PackUtil.getPackedValue("", 2, true), "ISO-8859-1");
/*     */     } 
/*     */     
/*  86 */     return infoT3.getBytes("ISO-8859-1");
/*     */   }
/*     */   
/*     */   private byte[] parseTrack1() throws Exception {
/*  90 */     byte[] returnArray = null;
/*  91 */     String returnTrack1 = "";
/*  92 */     String character1 = CharUtils.toString('ÿ');
/*  93 */     returnTrack1 = StringUtils.rightPad(returnTrack1, 96, character1);
/*  94 */     String character2 = CharUtils.toString(false);
/*  95 */     returnTrack1 = StringUtils.rightPad(returnTrack1, 100, character2);
/*  96 */     returnArray = StringUtils.rightPad(returnTrack1, 96, 'ÿ').getBytes("ISO-8859-1");
/*  97 */     return returnArray;
/*     */   }
/*     */   
/*     */   private byte[] populateInfoGralT2(InputMessageLiverpoolDTO inputDTO) throws Exception {
/* 101 */     byte[] track2byte = null;
/* 102 */     String track2 = "";
/* 103 */     track2 = new String(inputDTO.getTrack2(), "ISO-8859-1");
/* 104 */     int ind = track2.indexOf("=");
/* 105 */     if (ind > 0) {
/* 106 */       track2byte = inputDTO.getTrack2();
/*     */     } else {
/* 108 */       track2byte = inputDTO.getTrack2BinExcepcion();
/*     */     } 
/* 110 */     return parseTrack2(track2byte);
/*     */   }
/*     */ 
/*     */   
/*     */   private String populateInfoGral(Boolean esReverso, InputMessageLiverpoolDTO inputDTO) throws UnsupportedEncodingException {
/* 115 */     String infoGral = "";
/* 116 */     String inputMode = "2";
/*     */     
/* 118 */     if (inputDTO != null) {
/* 119 */       if (inputDTO.getInputMode() != null) {
/* 120 */         if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/* 121 */           inputMode = "5";
/*     */         } else {
/* 123 */           inputMode = String.valueOf(inputDTO.getInputMode());
/*     */         } 
/*     */       }
/* 126 */       this.logger.debug("Tarjeta amex:" + inputDTO.getInputMode());
/*     */ 
/*     */ 
/*     */       
/* 130 */       String planId = inputDTO.getPlan();
/*     */ 
/*     */       
/* 133 */       String installments = inputDTO.getInstallments().toString();
/*     */ 
/*     */       
/* 136 */       String plan = determinePlan(Integer.valueOf(planId));
/*     */       
/* 138 */       if (plan.equals("00") && Integer.valueOf(planId).intValue() > 0) {
/* 139 */         plan = "05";
/*     */       }
/*     */       
/* 142 */       String expiredDate = "";
/*     */ 
/*     */ 
/*     */       
/* 146 */       if (!esReverso.booleanValue()) {
/*     */         
/* 148 */         infoGral = infoGral + StringUtils.leftPad(String.valueOf(installments), 10, '0');
/*     */         
/* 150 */         infoGral = infoGral + inputMode;
/*     */         
/* 152 */         infoGral = infoGral + StringUtils.leftPad(expiredDate, 4, '0');
/*     */       
/*     */       }
/*     */       else {
/*     */ 
/*     */         
/* 158 */         infoGral = infoGral + "0000000000";
/* 159 */         infoGral = infoGral + inputMode;
/* 160 */         infoGral = infoGral + "0000";
/*     */       } 
/*     */     } 
/* 163 */     return infoGral;
/*     */   }
/*     */   
/*     */   private String populateStatusC(Context context) {
/* 167 */     String statusC = "00";
/* 168 */     boolean isRev40 = context.getBool("cardPaymentPinpadReverseForty", false);
/* 169 */     if (isRev40) {
/* 170 */       statusC = "20";
/*     */     }
/* 172 */     return statusC;
/*     */   }
/*     */   
/*     */   private String determinePlan(Integer planId) {
/* 176 */     String plan = "00";
/* 177 */     if (planId == null)
/* 178 */       return plan; 
/* 179 */     switch (planId.intValue()) {
/*     */       case 0:
/* 181 */         plan = "00";
/*     */         break;
/*     */       case 400:
/* 184 */         plan = "03";
/*     */         break;
/*     */       case 500:
/* 187 */         plan = "05";
/*     */         break;
/*     */       case 700:
/* 190 */         plan = "07";
/*     */         break;
/*     */     } 
/* 193 */     return plan;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateAmexEncriptMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */