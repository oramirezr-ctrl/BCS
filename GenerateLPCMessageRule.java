/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IMacAddressDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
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
/*     */ public class GenerateLPCMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  42 */     (new ContextAssertions(context))
/*  43 */       .mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  44 */       .optional("cardPaymentNormalReverse", Boolean.class);
/*     */ 
/*     */     
/*  47 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  48 */     boolean esReverso = context.getBool("cardPaymentNormalReverse", false);
/*  49 */     boolean esReverseForty = context.getBool("cardPaymentPinpadReverseForty", false);
/*  50 */     boolean esReverseTelephonic = context.getBool("cardPaymentNeedTelephonic", false);
/*  51 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*  52 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  53 */     if (esReverso) {
/*  54 */       vtolStoreMessage.setTipo_mensaje("4");
/*  55 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*  56 */     } else if (context.get("pinBlock") != null) {
/*  57 */       vtolStoreMessage.setTipo_mensaje("1");
/*     */     } else {
/*  59 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  62 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  64 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN)) {
/*  65 */       vtolStoreMessage.setCodigo_trasaccion("39");
/*     */     } else {
/*  67 */       vtolStoreMessage.setCodigo_trasaccion("11");
/*     */     } 
/*     */     
/*  70 */     vtolStoreMessage.setMonto_regular(amount.toString());
/*  71 */     vtolStoreMessage.setReferencia_ACC(populateReferencia(context, inputDTO, ticket, false));
/*     */ 
/*     */     
/*  74 */     Integer plan = new Integer(0);
/*  75 */     if (inputDTO.getPlan() != null) {
/*  76 */       plan = Integer.valueOf(inputDTO.getPlan());
/*     */     }
/*  78 */     Integer installments = new Integer(0);
/*  79 */     if (inputDTO.getInstallments() != null) {
/*  80 */       installments = inputDTO.getInstallments();
/*     */     }
/*  82 */     String planAndInstallments = determinePlanInstallmentLPCDilisa(inputDTO.getLogo(), plan, installments);
/*  83 */     planAndInstallments = StringUtils.rightPad(planAndInstallments, 10, "0");
/*  84 */     boolean isEWallet = (context.getBool("isEWallet", false) && storeOptions.isElectronicWallet());
/*  85 */     if (ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/*     */       
/*  87 */       vtolStoreMessage.setInfo_gral_terminos("");
/*  88 */     } else if (esReverso && !esReverseForty && !esReverseTelephonic) {
/*  89 */       vtolStoreMessage.setInfo_gral_terminos(planAndInstallments + "00000");
/*     */     } else {
/*     */       
/*  92 */       String inputMode = "0";
/*  93 */       boolean isChipNIP = (inputDTO.isNip() || inputDTO.isAutografa() || context.get("pinBlock") != null);
/*  94 */       boolean isSeteoCanalesLPC = context.getBool("isLpcSeteoCanales", false);
/*  95 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  96 */       boolean isterminalWeb = Util.isWebTerminal(context, terminalDao);
/*     */       
/*  98 */       this.logger.debug("inputDTO.isNip():" + inputDTO.isNip() + " - inputDTO.isAutografa():" + inputDTO.isAutografa() + " - inputDTO.isSinFirma():" + inputDTO
/*  99 */           .isSinFirma() + " - context.get(ContextKeysLiverpool.PIN_BLOCK):" + context
/* 100 */           .get("pinBlock") + " - isSeteoCanalesLPC:" + isSeteoCanalesLPC + " - storeOptions.isDilisaNip():" + storeOptions
/* 101 */           .isDilisaNip() + " - TRUSTED_CLIENT:" + context
/* 102 */           .getBool("trustedClient", false) + " - isterminalWeb:" + isterminalWeb);
/*     */ 
/*     */ 
/*     */       
/* 106 */       if (storeOptions != null && !storeOptions.isDilisaNip()) {
/* 107 */         inputMode = "1";
/* 108 */         if (inputDTO != null && inputDTO.getInputMode() != null) {
/* 109 */           if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.PINPAD_MANUAL)) {
/* 110 */             inputMode = "0";
/* 111 */           } else if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/*     */             
/* 113 */             inputMode = "5";
/*     */           }
/*     */         
/*     */         }
/* 117 */       } else if (context.getBool("trustedClient", false)) {
/* 118 */         inputMode = "7";
/* 119 */       } else if (inputDTO.getInputMode() != null) {
/* 120 */         if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.FALLBACK_BAND))
/* 121 */           throw BcBusinessExceptionFactory.create(11482); 
/* 122 */         if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.PINPAD_MANUAL)) {
/*     */ 
/*     */ 
/*     */           
/* 126 */           inputMode = "0";
/* 127 */         } else if (inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS)) {
/*     */           
/* 129 */           inputMode = "5";
/* 130 */         } else if (isSeteoCanalesLPC || (isChipNIP && !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN))) {
/* 131 */           inputMode = "4";
/* 132 */           if (inputDTO != null && inputDTO.isAutografa() && !inputDTO.isSinFirma() && 
/* 133 */             Util.isMobileTerminal(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class))) {
/* 134 */             inputMode = "1";
/*     */           }
/*     */         } else {
/* 137 */           inputMode = "1";
/* 138 */           if (inputDTO != null && inputDTO.isSinFirma() && !inputDTO.isAutografa() && 
/* 139 */             Util.isMobileTerminal(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class)) && 
/* 140 */             !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 141 */             inputMode = "4";
/*     */           }
/*     */         } 
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 148 */       if (isterminalWeb) {
/* 149 */         if (context.getBool("trustedClient", false)) {
/* 150 */           inputMode = "7";
/*     */         } else {
/* 152 */           inputMode = "0";
/*     */         } 
/*     */       }
/*     */ 
/*     */       
/* 157 */       String expirationDate = "0000";
/*     */       
/* 159 */       if (StringUtils.isNotBlank(inputDTO.getExpiredDate())) {
/* 160 */         expirationDate = inputDTO.getExpiredDate();
/* 161 */       } else if (inputDTO.getExpirationDate() != null) {
/*     */         try {
/* 163 */           expirationDate = new String(inputDTO.getExpirationDate(), "ISO-8859-1");
/* 164 */         } catch (UnsupportedEncodingException e1) {
/* 165 */           this.logger.error("Error: " + e1, e1);
/*     */         } 
/*     */       } 
/* 168 */       EntryMethodData entryMethodData = (EntryMethodData)context.get("entryMethod");
/*     */       
/* 170 */       if (entryMethodData != null && entryMethodData.is(EntryMethodLiverpoolData.FINGERPRINT)) {
/* 171 */         inputMode = "B";
/*     */       }
/*     */       
/* 174 */       if (isEWallet) {
/* 175 */         inputMode = "8";
/* 176 */         expirationDate = "0000";
/* 177 */         vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad(planAndInstallments, 10, "0") + inputMode + expirationDate.trim());
/*     */       } else {
/* 179 */         vtolStoreMessage.setInfo_gral_terminos(planAndInstallments + inputMode + StringUtils.leftPad(expirationDate.trim(), 4, "0"));
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 185 */     if (esReverso) {
/*     */       
/* 187 */       String autCode = "";
/* 188 */       if (!ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 189 */         autCode = (String)context.get("authorizationCode", "");
/*     */       }
/*     */       
/*     */       try {
/* 193 */         vtolStoreMessage
/* 194 */           .setInfo_gral_t2(PackUtil.getPackedValue(StringUtils.rightPad(autCode, 76, "0"), 38, false));
/* 195 */       } catch (Exception e) {
/* 196 */         this.logger.error("Error: " + e, e);
/*     */       } 
/*     */     } else {
/* 199 */       vtolStoreMessage.setInfo_gral_t2(populateInfoGralT2(inputDTO));
/*     */     } 
/*     */     
/*     */     try {
/* 203 */       if (isEWallet) {
/* 204 */         vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3eWallet(context, StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0")));
/*     */       } else {
/* 206 */         vtolStoreMessage.setInfo_gral_t3(populateInfoGralT3(context, esReverso, inputDTO, ticket));
/*     */       }
/*     */     
/* 209 */     } catch (Exception e) {
/* 210 */       this.logger.error("Error: " + e, e);
/*     */     } 
/*     */     
/* 213 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 215 */     if (storeOptions != null && storeOptions.isSobregiroTarjetasPropias()) {
/* 216 */       String deptoSobregiro = evaluateDeptoSobregiro(ticket);
/* 217 */       if (deptoSobregiro != null) {
/* 218 */         vtolStoreMessage.setAdditionalInfo("&" + deptoSobregiro);
/*     */       } else {
/* 220 */         vtolStoreMessage.setAdditionalInfo("&000000");
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/* 227 */       setTagsEMVLPC_remove9F6E_CZ(inputDTO, context);
/* 228 */     } catch (UnsupportedEncodingException e) {
/* 229 */       this.logger.error("Error al obtener getTagsEMVLPC");
/* 230 */       vtolStoreMessage.setTagsEMVLPC(null);
/*     */     } 
/*     */     
/* 233 */     if (inputDTO != null && inputDTO.getTagsEMVLPC() != null) {
/*     */       try {
/* 235 */         String chipTokensFormateado = StringUtils.rightPad(inputDTO.getTagsEMVLPC(), 255, ' ');
/* 236 */         this.logger.debug("Antes del mensaje chipTokensFormateado: " + chipTokensFormateado);
/* 237 */         vtolStoreMessage.setTagsEMVLPC(chipTokensFormateado.getBytes("ISO-8859-1"));
/* 238 */       } catch (Exception e) {
/* 239 */         this.logger.error("Error al obtener getTagsEMVLPC");
/* 240 */         vtolStoreMessage.setTagsEMVLPC(null);
/*     */       } 
/*     */     } else {
/* 243 */       this.logger.debug("No hay TagsEMVLPC");
/*     */     } 
/*     */     
/* 246 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 248 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] populateInfoGralT3(Context context, boolean esReverso, InputMessageLiverpoolDTO inputDTO, TicketLiverpool ticket) throws Exception {
/* 253 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/* 254 */     boolean isSeteoCanalesLPC = context.getBool("isLpcSeteoCanales", false);
/*     */ 
/*     */     
/* 257 */     if (esReverso) {
/*     */       
/* 259 */       String character = CharUtils.toString('ÿ');
/* 260 */       result.write(StringUtils.repeat(character, 88).getBytes("ISO-8859-1"));
/*     */     } else {
/* 262 */       String character1 = CharUtils.toString('ÿ');
/* 263 */       String track1 = "";
/* 264 */       if (inputDTO.getTrack1() != null && !InputMessageLiverpoolDTO.SMART_CHIP.equals(inputDTO.getInputMode())) {
/* 265 */         track1 = new String(inputDTO.getTrack1());
/*     */       }
/*     */ 
/*     */       
/* 269 */       this.logger.debug("Before Parsing: " + track1);
/*     */       
/* 271 */       String pinBlock = "";
/* 272 */       String serie = "";
/* 273 */       String macAddress = "";
/* 274 */       byte[] track1Array = null;
/* 275 */       if (context.get("pinBlock") != null || isSeteoCanalesLPC) {
/* 276 */         pinBlock = (String)context.get("pinBlock");
/*     */         
/* 278 */         if (Util.isMobileTerminal(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class))) {
/* 279 */           this.logger.debug("Soy terminalMobile, decodifico el pinblock");
/* 280 */           pinBlock = new String(Base64.decode(pinBlock));
/*     */         } 
/*     */         
/* 283 */         if (pinBlock == null) {
/* 284 */           pinBlock = StringUtils.leftPad(" ", 16, " ");
/*     */         }
/* 286 */         this.logger.debug("pinBlock:" + pinBlock + "-len:" + pinBlock.length());
/*     */         
/* 288 */         IMacAddressDAO macAddressDAO = (IMacAddressDAO)DaoFactory.create(IMacAddressDAO.class);
/*     */         
/* 290 */         macAddress = Util.getMacAddress(context, macAddressDAO);
/*     */         
/* 292 */         this.logger.debug("macAddress:" + macAddress);
/*     */         
/* 294 */         if (context.get("pinpadSerial") != null) {
/* 295 */           serie = (String)context.get("pinpadSerial");
/* 296 */           serie = StringUtils.leftPad(serie, 20, " ");
/* 297 */         } else if (ticket.getSeriePinpad() != null) {
/* 298 */           serie = StringUtils.leftPad(ticket.getSeriePinpad(), 20, " ");
/*     */         } 
/*     */         
/* 301 */         this.logger.debug("serie:" + serie);
/*     */         
/* 303 */         track1 = StringUtils.rightPad(pinBlock + macAddress + serie, 96, character1);
/*     */         
/* 305 */         track1Array = StringUtils.rightPad(track1, 96, 'ÿ').getBytes("ISO-8859-1");
/*     */       } else {
/*     */         
/* 308 */         track1Array = parseTrack1(StringUtils.rightPad(track1, 96, 'ÿ'), track1.length());
/*     */       } 
/*     */       
/* 311 */       result.write(track1Array);
/*     */     } 
/*     */ 
/*     */     
/* 315 */     if (esReverso) {
/*     */       
/* 317 */       String autCode = (String)context.get("authorizationCode", "0");
/*     */       
/* 319 */       byte[] authorizationCode = PackUtil.getPackedValue(autCode, 4, true);
/* 320 */       result.write(authorizationCode);
/*     */ 
/*     */       
/* 323 */       int longitud = 15 - authorizationCode.length;
/* 324 */       String character = CharUtils.toString('ÿ');
/* 325 */       result.write(StringUtils.repeat(character, longitud).getBytes("ISO-8859-1"));
/*     */     }
/*     */     else {
/*     */       
/* 329 */       String character1 = CharUtils.toString('ÿ');
/*     */       
/* 331 */       result.write(StringUtils.repeat(character1, 5).getBytes("ISO-8859-1"));
/*     */ 
/*     */       
/* 334 */       String cvv2 = inputDTO.getCvv2();
/* 335 */       if (!cvv2.equalsIgnoreCase("")) {
/*     */         
/* 337 */         if (cvv2.length() == 0) {
/* 338 */           result.write(32);
/* 339 */           result.write(32);
/*     */         } else {
/* 341 */           result.write(PackUtil.getPackedValue(cvv2, 2, true));
/*     */         } 
/*     */       } else {
/* 344 */         result.write(StringUtils.repeat(character1, 2).getBytes("ISO-8859-1"));
/*     */       } 
/*     */     } 
/*     */     try {
/* 348 */       this.logger.debug("::DR:: populateInfoGralT3 result: " + new String(result.toByteArray(), "ISO-8859-1"));
/* 349 */     } catch (UnsupportedEncodingException e) {
/* 350 */       this.logger.error("ErrorEncoding", e);
/*     */     } 
/*     */     
/* 353 */     return result.toByteArray();
/*     */   }
/*     */   
/*     */   private byte[] populateInfoGralT2(InputMessageLiverpoolDTO inputDTO) {
/* 357 */     byte[] infoT2 = "".getBytes();
/* 358 */     infoT2 = parseTrack2(inputDTO.getTrack2BinExcepcion());
/*     */     try {
/* 360 */       this.logger.debug("::DR:: populateInfoGralT2 result: " + new String(infoT2, "ISO-8859-1"));
/* 361 */     } catch (UnsupportedEncodingException e) {
/* 362 */       this.logger.error("ErorEncoding:", e);
/*     */     } 
/* 364 */     return infoT2;
/*     */   }
/*     */   
/*     */   private byte[] parseTrack1(String track1, int originalLength) throws Exception {
/* 368 */     if (track1 != null && track1.length() > 0) {
/* 369 */       byte[] arreglo = track1.getBytes("ISO-8859-1");
/* 370 */       for (int i = 0; i < originalLength; i++) {
/* 371 */         arreglo[i] = (byte)(arreglo[i] - 32);
/*     */       }
/* 373 */       return arreglo;
/*     */     } 
/* 375 */     return StringUtils.rightPad(track1, 96, 'ÿ').getBytes("ISO-8859-1");
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void setTagsEMVLPC_remove9F6E_CZ(InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/* 387 */     if (pinpadDTO.getOrigResponse() != null) {
/* 388 */       this.logger.debug("EST-1599 LPC se examina PinpadUtil.remove9F6E_CZ() ");
/*     */       
/* 390 */       String response = PinpadUtil.remove9F6E_CZ(context, pinpadDTO.getOrigResponse().getBytes("ISO-8859-1"));
/*     */ 
/*     */       
/* 393 */       if (response != null)
/* 394 */         PinpadUtil.setTagsEMVLPC(pinpadDTO, response); 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateLPCMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */