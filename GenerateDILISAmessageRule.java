/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.TrackUtil;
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
/*     */ public class GenerateDILISAmessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  38 */     (new ContextAssertions(context))
/*  39 */       .mandatory("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  40 */       .optional("cardPaymentNormalReverse", Boolean.class);
/*     */ 
/*     */     
/*  43 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  44 */     boolean esReverso = context.getBool("cardPaymentNormalReverse", false);
/*  45 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */     
/*  47 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  49 */     boolean isNipSeted = context.getBool("isNipSeted", false);
/*  50 */     this.logger.debug("isNipSeted:" + isNipSeted);
/*     */     
/*  52 */     if (esReverso) {
/*  53 */       vtolStoreMessage.setTipo_mensaje("4");
/*  54 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*  55 */     } else if (isNipSeted) {
/*  56 */       vtolStoreMessage.setTipo_mensaje("1");
/*     */     } else {
/*  58 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  61 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  62 */     String cardType = (String)context.get("cardPaymentCardType");
/*     */     
/*  64 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.RETURN)) {
/*  65 */       vtolStoreMessage.setCodigo_trasaccion("38");
/*     */     } else {
/*  67 */       vtolStoreMessage.setCodigo_trasaccion("8");
/*     */     } 
/*     */     
/*  70 */     boolean isDilisaLVP = (cardType != null && cardType.equals("dilisa"));
/*     */     
/*  72 */     vtolStoreMessage.setMonto_regular(amount.toString());
/*  73 */     vtolStoreMessage.setReferencia_ACC(populateReferencia(context, inputDTO, ticket, isDilisaLVP));
/*     */     
/*  75 */     Integer plan = new Integer(0);
/*  76 */     if (inputDTO.getPlan() != null) {
/*  77 */       plan = Integer.valueOf(inputDTO.getPlan());
/*     */     }
/*  79 */     Integer installments = new Integer(0);
/*  80 */     if (inputDTO.getInstallments() != null) {
/*  81 */       installments = inputDTO.getInstallments();
/*     */     }
/*     */     
/*  84 */     if (inputDTO.getTrack1() != null && inputDTO.getTrack2() != null) {
/*     */       
/*     */       try {
/*  87 */         TrackUtil trackutil = new TrackUtil(new String(inputDTO.getTrack1(), "ISO-8859-1"), new String(inputDTO.getTrack2(), "ISO-8859-1"));
/*  88 */         inputDTO.setNombre(trackutil.getUser());
/*  89 */         context.put("cardPaymentResponseDto", inputDTO);
/*  90 */       } catch (UnsupportedEncodingException e) {
/*  91 */         this.logger.error("Error: " + e, e);
/*     */       } 
/*     */     }
/*     */     
/*  95 */     String planAndInstallments = determinePlanInstallmentLPCDilisa(inputDTO.getLogo(), plan, installments);
/*     */     
/*  97 */     String info_gral_terminos = null;
/*     */     
/*  99 */     boolean isEWallet = (context.getBool("isEWallet", false) && storeOptions.isElectronicWallet());
/*     */     
/* 101 */     if (context.get("entryMethod") != null) {
/* 102 */       EntryMethodData entryMethodData = (EntryMethodData)context.get("entryMethod");
/* 103 */       if (entryMethodData.is(EntryMethodData.KYD))
/*     */       {
/* 105 */         if (inputDTO.isNewDilisa() || (cardType != null && cardType.equals("dilisaSuburbia"))) {
/* 106 */           String inputMode = "0";
/* 107 */           if (context.getBool("trustedClient", false)) {
/* 108 */             inputMode = "7";
/*     */           }
/* 110 */           String expirationDate = "1298";
/* 111 */           info_gral_terminos = StringUtils.rightPad(planAndInstallments, 10, "0") + inputMode + expirationDate.trim();
/*     */         } 
/*     */       }
/* 114 */       if (entryMethodData.is(EntryMethodLiverpoolData.FINGERPRINT))
/*     */       {
/* 116 */         if ((cardType != null && cardType.equals("dilisaSuburbia")) || cardType.equals("dilisa")) {
/* 117 */           String inputMode = "B";
/* 118 */           String expirationDate = "0000";
/* 119 */           info_gral_terminos = StringUtils.rightPad(planAndInstallments, 10, "0") + inputMode + expirationDate.trim();
/*     */         } 
/*     */       }
/*     */     } 
/*     */     
/* 124 */     if (info_gral_terminos == null && isEWallet) {
/* 125 */       String inputMode = "8";
/* 126 */       String expirationDate = "0000";
/* 127 */       info_gral_terminos = StringUtils.rightPad(planAndInstallments, 10, "0") + inputMode + expirationDate.trim();
/*     */     } 
/*     */ 
/*     */     
/* 131 */     if (info_gral_terminos == null) {
/* 132 */       String mode = "0";
/* 133 */       this.logger.debug("context.get(ContextKeysLiverpool.PIN_BLOCK):" + context.get("pinBlock"));
/* 134 */       if (context.get("pinBlock") != null) {
/* 135 */         mode = "4";
/*     */       }
/* 137 */       info_gral_terminos = StringUtils.rightPad(planAndInstallments + "00000" + mode + "0000", 10, "0");
/*     */     } 
/*     */     
/* 140 */     this.logger.debug("info_gral_terminos:" + info_gral_terminos);
/* 141 */     vtolStoreMessage.setInfo_gral_terminos(info_gral_terminos);
/*     */     
/* 143 */     if (esReverso) {
/*     */ 
/*     */       
/* 146 */       String autCode = "";
/* 147 */       if (!ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/* 148 */         autCode = (String)context.get("authorizationCode", "");
/*     */       }
/*     */       
/*     */       try {
/* 152 */         vtolStoreMessage.setInfo_gral_t2(PackUtil.getPackedValue(StringUtils.rightPad(autCode, 76, "0"), 38, false));
/* 153 */       } catch (Exception e) {
/* 154 */         this.logger.error("Error: " + e, e);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/* 159 */       vtolStoreMessage.setInfo_gral_t2(populateInfoGralT2(inputDTO));
/*     */     } 
/*     */ 
/*     */     
/*     */     try {
/* 164 */       if (isEWallet) {
/* 165 */         vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3eWallet(context, StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0")));
/*     */       } else {
/* 167 */         vtolStoreMessage.setInfo_gral_t3(populateInfoGralT3(context, esReverso, inputDTO, ticket));
/*     */       }
/*     */     
/* 170 */     } catch (Exception e) {
/* 171 */       this.logger.error("Error: " + e, e);
/*     */     } 
/*     */     
/* 174 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 176 */     if (storeOptions != null && storeOptions.isSobregiroTarjetasPropias()) {
/* 177 */       String deptoSobregiro = evaluateDeptoSobregiro(ticket);
/* 178 */       if (deptoSobregiro != null) {
/* 179 */         vtolStoreMessage.setAdditionalInfo("&" + deptoSobregiro);
/*     */       } else {
/* 181 */         vtolStoreMessage.setAdditionalInfo("&000000");
/*     */       } 
/*     */     } 
/*     */     
/* 185 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 187 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] populateInfoGralT3(Context context, boolean esReverso, InputMessageLiverpoolDTO inputDTO, TicketLiverpool ticket) throws Exception {
/* 192 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/*     */ 
/*     */     
/* 195 */     if (esReverso) {
/*     */       
/* 197 */       String character = CharUtils.toString('ÿ');
/* 198 */       result.write(StringUtils.repeat(character, 88).getBytes("ISO-8859-1"));
/*     */     } else {
/*     */       
/* 201 */       String character1 = CharUtils.toString('ÿ');
/* 202 */       String pinBlock = "";
/* 203 */       if (context.get("pinBlock") != null) {
/* 204 */         pinBlock = (String)context.get("pinBlock");
/*     */         
/* 206 */         if (Util.isMobileTerminal(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class)) || 
/* 207 */           Util.isKioskoTerminal(context, (ITerminalDAO)DaoFactory.create(ITerminalDAO.class))) {
/* 208 */           this.logger.debug("Soy terminalMobile o kiosko, decodifico el pinblock");
/* 209 */           pinBlock = new String(Base64.decode(pinBlock));
/*     */         } else {
/* 211 */           this.logger.debug("Traigo pinblock pero no soy terminal mobile ni kiosko...");
/*     */         } 
/*     */         
/* 214 */         boolean isNipSeted = context.getBool("isNipSeted", false);
/* 215 */         if (!isNipSeted) {
/* 216 */           inputDTO.setNip(true);
/*     */         }
/*     */         
/* 219 */         context.put("cardPaymentResponseDto", inputDTO);
/*     */       } else {
/*     */         
/* 222 */         pinBlock = StringUtils.rightPad(pinBlock, 16, false);
/*     */       } 
/*     */       
/* 225 */       IMacAddressDAO macAddressDAO = (IMacAddressDAO)DaoFactory.create(IMacAddressDAO.class);
/*     */       
/* 227 */       String macAddress = Util.getMacAddress(context, macAddressDAO);
/*     */       
/* 229 */       String serie = "";
/* 230 */       if (context.get("pinpadSerial") != null) {
/* 231 */         serie = (String)context.get("pinpadSerial");
/* 232 */         serie = StringUtils.leftPad(serie, 20, " ");
/* 233 */       } else if (ticket.getSeriePinpad() != null) {
/* 234 */         serie = StringUtils.leftPad(ticket.getSeriePinpad(), 20, " ");
/*     */       } 
/*     */       
/* 237 */       this.logger.debug("pinBlockEnVtol:" + pinBlock + "macAddress:" + macAddress + "serie:" + serie);
/*     */       
/* 239 */       String track1 = StringUtils.rightPad(pinBlock + macAddress + serie, 96, character1);
/* 240 */       byte[] track1Array = StringUtils.rightPad(track1, 96, 'ÿ').getBytes("ISO-8859-1");
/*     */       
/* 242 */       result.write(track1Array);
/*     */     } 
/*     */     
/* 245 */     if (esReverso) {
/*     */ 
/*     */       
/* 248 */       String autCode = (String)context.get("authorizationCode", "0");
/*     */       
/* 250 */       byte[] authorizationCode = PackUtil.getPackedValue(autCode, 4, true);
/* 251 */       result.write(authorizationCode);
/*     */ 
/*     */       
/* 254 */       int longitud = 15 - authorizationCode.length;
/* 255 */       String character = CharUtils.toString('ÿ');
/* 256 */       result.write(StringUtils.repeat(character, longitud).getBytes("ISO-8859-1"));
/*     */     } else {
/* 258 */       String character1 = CharUtils.toString('ÿ');
/* 259 */       if (inputDTO.isNewDilisa() || inputDTO.isDilisaVoucher()) {
/* 260 */         result.write(StringUtils.repeat(character1, 5).getBytes("ISO-8859-1"));
/*     */ 
/*     */         
/* 263 */         String cvv2 = inputDTO.getCvv2();
/* 264 */         if (inputDTO.isNewDilisa() || inputDTO.isDilisaVoucher()) {
/* 265 */           if (cvv2 == null || cvv2.length() == 0) {
/* 266 */             result.write(32);
/* 267 */             result.write(32);
/*     */           } else {
/* 269 */             result.write(PackUtil.getPackedValue(cvv2, 2, true));
/*     */           } 
/*     */         } else {
/* 272 */           result.write(StringUtils.repeat(character1, 2).getBytes("ISO-8859-1"));
/*     */         } 
/* 274 */       } else if (inputDTO.getCvv2() != null) {
/* 275 */         result.write(StringUtils.repeat(character1, 5).getBytes("ISO-8859-1"));
/* 276 */         result.write(PackUtil.getPackedValue(inputDTO.getCvv2(), 2, true));
/*     */       } else {
/* 278 */         result.write(StringUtils.repeat(character1, 7).getBytes("ISO-8859-1"));
/*     */       } 
/*     */     } 
/* 281 */     return result.toByteArray();
/*     */   }
/*     */   
/*     */   private byte[] populateInfoGralT2(InputMessageLiverpoolDTO inputDTO) {
/* 285 */     byte[] infoT2 = null;
/* 286 */     byte[] track2byte = inputDTO.getTrack2BinExcepcion();
/*     */     
/*     */     try {
/* 289 */       if (inputDTO.getTrack2() != null) {
/* 290 */         String track2 = new String(inputDTO.getTrack2(), "ISO-8859-1");
/* 291 */         int ind = track2.indexOf("=");
/* 292 */         if (ind > 0) {
/* 293 */           track2byte = inputDTO.getTrack2();
/*     */         }
/*     */         
/* 296 */         if (track2byte != null) {
/* 297 */           infoT2 = parseTrack2(track2byte);
/*     */         }
/*     */       } 
/* 300 */     } catch (UnsupportedEncodingException e) {
/* 301 */       this.logger.error(e);
/*     */     } 
/*     */     
/* 304 */     return infoT2;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateDILISAmessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */