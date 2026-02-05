/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.ValidatorUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.session.OperatorSessionLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateValeMonederoPaymentMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  33 */     (new ContextAssertions(context)).mandatory("account", String.class)
/*  34 */       .optional("paymentAmount", DecimalNumber.class)
/*  35 */       .optional("userName", String.class);
/*     */ 
/*     */     
/*  38 */     if (Util.isSuburbiaCardWithoutWallet(context)) {
/*  39 */       context.put("printWalletBalance", Boolean.FALSE);
/*  40 */       return null;
/*     */     } 
/*     */     
/*  43 */     context.put("printWalletBalance", Boolean.TRUE);
/*     */ 
/*     */     
/*  46 */     vtolStoreMessage.setTipo_mensaje("0");
/*     */     
/*  48 */     if (context.getBool("reversePayment", false)) {
/*  49 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */     }
/*     */ 
/*     */     
/*  53 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  55 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  57 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  59 */     boolean isEWallet = (context.getBool("isEWallet", false) && storeOptions.isElectronicWallet());
/*     */     
/*  61 */     if (inputDTO == null && ticket != null && ticket.getInputDTO() != null) {
/*  62 */       inputDTO = ticket.getInputDTO();
/*     */     }
/*     */ 
/*     */     
/*  66 */     boolean isConsulting = context.getBool("consulting", false);
/*     */     
/*  68 */     String account = (String)context.get("account");
/*     */     
/*  70 */     Integer accountTypeMonedero = (Integer)context.get("accountTypeMonedero");
/*     */     
/*  72 */     boolean isMonederoRobustecido = Util.isNewFunctionMonedero(storeOptions.isEnabledMonederoRobustecido(), accountTypeMonedero);
/*     */ 
/*     */ 
/*     */     
/*  76 */     if (isConsulting || (ticket != null && (ticket.getType().is(TransactionSubtypeLiverpool.SALE) || ticket
/*  77 */       .getType().is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT)))) {
/*     */       
/*  79 */       if (ticket != null && ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO)) {
/*     */         
/*  81 */         if (isMonederoRobustecido) {
/*  82 */           if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/*  83 */             .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/*  84 */             vtolStoreMessage.setCodigo_trasaccion("34");
/*     */           } else {
/*  86 */             vtolStoreMessage.setCodigo_trasaccion("24");
/*     */           } 
/*     */           try {
/*  89 */             vtolStoreMessage.setTrack2(populateTrack2(inputDTO));
/*  90 */             String cvv2 = (String)context.get("cardPaymentinputCvv");
/*     */             
/*  92 */             if (cvv2 == null) {
/*  93 */               cvv2 = "0000";
/*  94 */               if (inputDTO != null && inputDTO.getCvv2() != null) {
/*  95 */                 cvv2 = inputDTO.getCvv2();
/*     */               }
/*     */             } 
/*  98 */             vtolStoreMessage.setCvv2(cvv2);
/*     */ 
/*     */             
/* 101 */             applyCardWithoutData(vtolStoreMessage, context, storeOptions);
/*     */           }
/* 103 */           catch (Exception e) {
/* 104 */             this.logger.error("Error:: " + e, e);
/*     */           } 
/*     */         } else {
/* 107 */           vtolStoreMessage.setCodigo_trasaccion("22");
/*     */         
/*     */         }
/*     */       
/*     */       }
/* 112 */       else if (isMonederoRobustecido) {
/* 113 */         EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/* 114 */         if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/* 115 */           .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/* 116 */           if (inputType.is(EntryMethodData.KYD) || inputType.is(EntryMethodData.SCNR)) {
/* 117 */             vtolStoreMessage.setCodigo_trasaccion("2");
/*     */           } else {
/* 119 */             vtolStoreMessage.setCodigo_trasaccion("33");
/*     */           } 
/*     */         } else {
/* 122 */           vtolStoreMessage.setCodigo_trasaccion("23");
/*     */         } 
/*     */         try {
/* 125 */           if (inputDTO != null) {
/* 126 */             vtolStoreMessage.setTrack2(inputDTO.getTrack2());
/* 127 */             vtolStoreMessage.setInfo_gral_t3(parseTrack1(inputDTO));
/* 128 */             vtolStoreMessage.setCvv2(inputDTO.getCvv2());
/* 129 */             vtolStoreMessage.setInfo_gral_t3(inputDTO.getTrack1());
/*     */ 
/*     */             
/* 132 */             applyCardWithoutData(vtolStoreMessage, context, storeOptions);
/*     */           } 
/* 134 */         } catch (Exception e) {
/* 135 */           this.logger.error("Error:: " + e, e);
/*     */         } 
/*     */       } else {
/* 138 */         vtolStoreMessage.setCodigo_trasaccion("2");
/*     */       
/*     */       }
/*     */ 
/*     */     
/*     */     }
/* 144 */     else if (isMonederoRobustecido) {
/* 145 */       if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/* 146 */         .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/* 147 */         vtolStoreMessage.setCodigo_trasaccion("36");
/*     */       } else {
/* 149 */         vtolStoreMessage.setCodigo_trasaccion("26");
/*     */       } 
/*     */       try {
/* 152 */         vtolStoreMessage.setTrack2(PackUtil.getPackedValue(StringUtils.leftPad("", 76, "0"), 38, true));
/* 153 */       } catch (Exception e) {
/* 154 */         this.logger.error("Error:: " + e, e);
/*     */       } 
/*     */     } else {
/* 157 */       vtolStoreMessage.setCodigo_trasaccion("32");
/*     */     } 
/*     */ 
/*     */     
/* 161 */     if (ticket != null && (ticket.getType().is(TransactionSubtypeLiverpool.SALE) || ticket
/* 162 */       .getType().is(TransactionSubtypeLiverpool.PAYMENT_ON_ACCOUNT))) {
/*     */ 
/*     */       
/* 165 */       DecimalNumber total = ticket.getTotalBalance();
/* 166 */       this.logger.debug("ticket.getTotalBalance: " + ticket.getTotalBalance());
/* 167 */       if (storeOptions.getMaxAmountMonederoAllowed() != null && 
/* 168 */         total.doubleValue() > storeOptions.getMaxAmountMonederoAllowed().doubleValue()) {
/* 169 */         total = new DecimalNumber(storeOptions.getMaxAmountMonederoAllowed().doubleValue());
/*     */       }
/*     */       
/* 172 */       total = total.newScale();
/* 173 */       this.logger.debug("Monto Monedero:" + total);
/*     */       
/* 175 */       if (!context.getBool("reversePayment", false)) {
/* 176 */         context.put("paymentAmount", total);
/*     */       }
/*     */       
/* 179 */       vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/* 180 */       this.logger.debug("vtolStoreMessage.setMonto_regular: " + total.toString().replaceAll("[.|,]", ""));
/* 181 */     } else if (ticket != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 182 */       DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */ 
/*     */ 
/*     */       
/* 186 */       if (amount == null) {
/* 187 */         amount = new DecimalNumber(0);
/*     */       } else {
/* 189 */         amount = amount.abs();
/*     */       } 
/*     */       
/* 192 */       vtolStoreMessage.setMonto_regular(amount.toString().replaceAll("[.|,]", ""));
/* 193 */     } else if (isConsulting) {
/* 194 */       DecimalNumber amount = new DecimalNumber(0);
/* 195 */       vtolStoreMessage.setMonto_regular(amount.toString().replaceAll("[.|,]", ""));
/*     */     } 
/*     */     
/* 198 */     if (account != null && ticket != null && ticket.getType() != null && ticket
/* 199 */       .getType().is(TransactionSubtypeLiverpool.RETURN) && ticket.isEmployeeTransaction()) {
/* 200 */       if (account.length() == 14) {
/* 201 */         account = StringUtils.left(account, 13);
/* 202 */       } else if (ticket.getValeData() != null && ticket.getValeData().getValeTlog() != null) {
/* 203 */         account = ticket.getValeData().getValeTlog();
/*     */       } 
/*     */     }
/*     */     
/* 207 */     if (isEWallet) {
/*     */       
/* 209 */       vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("00000000008", 15, "0"));
/*     */     } else {
/* 211 */       vtolStoreMessage.setReferencia_ACC(account);
/*     */     } 
/*     */     
/* 214 */     EntryMethodData entryMethodData = (EntryMethodData)context.get("entryMethod");
/*     */     
/* 216 */     if (entryMethodData != null && entryMethodData.is(EntryMethodLiverpoolData.FINGERPRINT)) {
/* 217 */       vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("0000000000B", 15, "0"));
/*     */     }
/*     */ 
/*     */     
/*     */     try {
/* 222 */       vtolStoreMessage.setInfo_gral_t2(PackUtil.getPackedValue(
/* 223 */             getCampoDe38(context, ticket, accountTypeMonedero, isConsulting, isMonederoRobustecido), 38, true));
/*     */ 
/*     */       
/* 226 */       if (isMonederoRobustecido && inputDTO != null) {
/* 227 */         if (inputDTO.getTrack2() != null) {
/*     */           
/* 229 */           String track2 = new String(inputDTO.getTrack2());
/*     */           
/* 231 */           ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
/*     */ 
/*     */           
/* 234 */           outputStream.write(Util.getByteLenghtByTrack(track2));
/*     */ 
/*     */           
/* 237 */           byte[] track2Str = StringUtils.rightPad(Util.parseTrackBCD(track2), 37, 'ÿ').getBytes("ISO-8859-1");
/*     */           
/* 239 */           outputStream.write(track2Str);
/*     */           
/* 241 */           vtolStoreMessage.setTrack2(outputStream.toByteArray());
/*     */         } 
/*     */         
/* 244 */         if (inputDTO.getTrack1() != null) {
/* 245 */           vtolStoreMessage.setInfo_gral_t3(parseTrack1(inputDTO));
/*     */         }
/*     */       } 
/*     */       
/* 249 */       this.logger.debug("isEWallet:" + isEWallet);
/* 250 */       if (isEWallet)
/*     */       {
/* 252 */         vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3eWallet(context, StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0")));
/*     */       }
/*     */     }
/* 255 */     catch (Exception e) {
/* 256 */       this.logger.error(e, e);
/*     */     } 
/*     */     
/* 259 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 261 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 263 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String getCampoDe38(Context context, TicketLiverpool ticket, Integer accountTypeMonedero, boolean isConsulting, boolean isEnabledMonederoRobustecido) {
/* 270 */     String campoDe38 = "";
/*     */     
/* 272 */     String userName = "";
/*     */ 
/*     */     
/* 275 */     if (!isConsulting) {
/* 276 */       if (context.get("userName") != null) {
/* 277 */         userName = (String)context.get("userName");
/*     */       }
/*     */       
/* 280 */       if (userName == null) {
/* 281 */         OperatorSessionLiverpool session = (OperatorSessionLiverpool)context.get("session");
/*     */         
/* 283 */         if (session != null && session.getUser() != null && session.getUser().getName() != null) {
/* 284 */           userName = session.getUser().getName();
/*     */         }
/*     */       } 
/*     */       
/* 288 */       if (ticket != null && ticket.getAdditionalSubType() != null && ticket
/* 289 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) && 
/* 290 */         !ticket.isEmployeeTransaction() && ticket
/* 291 */         .getRestaurantData() != null && ticket.getRestaurantData().getMesero() != null)
/*     */       {
/* 293 */         userName = ticket.getRestaurantData().getMesero();
/*     */       }
/*     */     } 
/*     */ 
/*     */     
/* 298 */     userName = StringUtils.leftPad(userName, 8, "0");
/*     */     
/* 300 */     campoDe38 = campoDe38 + userName;
/*     */     
/* 302 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */     
/* 304 */     String posEntryMode = (accountTypeMonedero != null) ? StringUtils.leftPad(Util.getEntryModByInputType(inputType), 2, '0') : "00";
/*     */ 
/*     */     
/* 307 */     String tipoMonedero = (accountTypeMonedero != null) ? StringUtils.leftPad(accountTypeMonedero + "", 2, '0') : "00";
/*     */ 
/*     */     
/* 310 */     if (!isConsulting) {
/*     */ 
/*     */       
/* 313 */       String ticketNumber = "";
/* 314 */       if (ticket != null && ticket.getTransactionID() != null && ticket
/* 315 */         .getTransactionID().getTransactionNumber() != null) {
/* 316 */         ticketNumber = ticket.getTransactionID().getTransactionNumber().toString();
/*     */       }
/* 318 */       ticketNumber = StringUtils.leftPad(ticketNumber, 4, '0');
/* 319 */       campoDe38 = campoDe38 + ticketNumber;
/*     */       
/* 321 */       String importe = "00000000";
/* 322 */       String secc = "0000";
/* 323 */       String planMonedero = "99";
/*     */       
/* 325 */       if (ticket != null && ticket.getItems() != null && ticket.getItems().size() > 0) {
/*     */         
/* 327 */         ItemTicket itemTicket = ticket.getItems().get(ticket.getItems().size() - 1);
/*     */         
/* 329 */         if (ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/*     */           
/* 331 */           DecimalNumber valeMonto = (DecimalNumber)context.get("valeMonto");
/* 332 */           String mascaraVale = context.getString("mascaraVale");
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */           
/* 338 */           if (valeMonto != null && mascaraVale != null) {
/* 339 */             String monto = valeMonto.toString();
/* 340 */             String cleanImport = monto.replaceAll("[.|,]", "");
/* 341 */             importe = StringUtils.leftPad(cleanImport, 8, "0");
/*     */           } 
/*     */ 
/*     */ 
/*     */           
/* 346 */           if (itemTicket.getMerchandiseHierarchy() != null) {
/* 347 */             secc = StringUtils.leftPad(itemTicket.getMerchandiseHierarchy(), 4, "0");
/*     */           }
/* 349 */         } else if (ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/*     */           
/* 351 */           if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_GIFTS_PLAN)) {
/* 352 */             planMonedero = "90";
/*     */           }
/*     */ 
/*     */ 
/*     */           
/* 357 */           if (itemTicket.getMerchandiseHierarchy() != null) {
/* 358 */             secc = StringUtils.leftPad(itemTicket.getMerchandiseHierarchy(), 4, "0");
/*     */           }
/*     */           
/* 361 */           DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */ 
/*     */           
/* 364 */           if (amount != null && amount.doubleValue() > 0.0D) {
/* 365 */             String cleanImport = amount.toString().replaceAll("[.|,]", "");
/* 366 */             importe = StringUtils.leftPad(cleanImport, 8, "0");
/*     */           } 
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 372 */       if (ticket != null && ticket.getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.RETURN)) {
/* 373 */         campoDe38 = campoDe38 + planMonedero;
/* 374 */         campoDe38 = campoDe38 + StringUtils.right(secc, 4);
/* 375 */         campoDe38 = campoDe38 + importe;
/*     */       } else {
/*     */         
/* 378 */         campoDe38 = campoDe38 + importe;
/* 379 */         campoDe38 = campoDe38 + StringUtils.right(secc, 4);
/*     */       } 
/*     */       
/* 382 */       if (ticket != null && ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_AGENCIA_VIAJES)) {
/* 383 */         posEntryMode = "00";
/*     */       }
/*     */       
/* 386 */       campoDe38 = campoDe38 + posEntryMode;
/*     */       
/* 388 */       campoDe38 = campoDe38 + tipoMonedero;
/*     */ 
/*     */     
/*     */     }
/* 392 */     else if (isEnabledMonederoRobustecido) {
/* 393 */       campoDe38 = campoDe38 + StringUtils.repeat("0", 16);
/* 394 */       campoDe38 = campoDe38 + posEntryMode;
/* 395 */       campoDe38 = campoDe38 + tipoMonedero;
/*     */     } 
/*     */ 
/*     */     
/* 399 */     campoDe38 = StringUtils.rightPad(campoDe38, 76, '0');
/*     */     
/* 401 */     return campoDe38;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void applyCardWithoutData(VtolStoreMessage vtolStoreMessage, Context context, StoreLiverpoolOptions storeOptions) {
/* 411 */     if (ValidatorUtilsLiverpool.validateCardWithoutData(context, storeOptions)) {
/* 412 */       vtolStoreMessage.setInfo_gral_terminos("A0000");
/* 413 */       vtolStoreMessage.setCvv2("0000");
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateValeMonederoPaymentMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */