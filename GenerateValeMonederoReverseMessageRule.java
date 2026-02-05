/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateValeMonederoReverseMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  33 */     (new ContextAssertions(context)).optional("paymentAmount", DecimalNumber.class)
/*  34 */       .optional("reversePayment", Boolean.class);
/*     */     
/*  36 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  37 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  39 */     if (ticket.getType().is(TransactionSubtypeLiverpool.SALE) || ticket
/*  40 */       .getType().is(TransactionSubtypeLiverpool.RETURN) || ticket
/*  41 */       .getType().is(TransactionSubtype.PAYMENT_ON_ACCOUNT)) {
/*  42 */       PaymentTransaction paymentTransaction = (PaymentTransaction)context.get("paymentTransaction");
/*     */       
/*  44 */       if (paymentTransaction == null) {
/*  45 */         List payments = ticket.getPayments();
/*  46 */         Iterator iPayments = payments.iterator();
/*  47 */         while (iPayments.hasNext()) {
/*  48 */           PaymentTransaction paymentTransactionAux = iPayments.next();
/*  49 */           TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)paymentTransactionAux.getTender();
/*  50 */           if (tender.getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA.intValue()) {
/*  51 */             paymentTransaction = paymentTransactionAux;
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/*  56 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */       
/*  58 */       Integer accountTypeMonedero = (Integer)context.get("accountTypeMonedero");
/*  59 */       if (accountTypeMonedero == null) {
/*  60 */         accountTypeMonedero = ticket.getMonederoAccountType();
/*     */       }
/*  62 */       if (accountTypeMonedero == null) {
/*  63 */         accountTypeMonedero = ticket.getAccountType();
/*     */       }
/*     */       
/*  66 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */       
/*  68 */       String account = (String)context.get("account");
/*     */       
/*  70 */       Boolean isEwallet = (Boolean)paymentTransaction.getAdditionalData("ad_isEWallet");
/*     */       
/*  72 */       if (isEwallet != null && isEwallet.booleanValue()) {
/*  73 */         account = (String)paymentTransaction.getAdditionalData("account");
/*     */       }
/*     */       
/*  76 */       if (ticket.getType().is(TransactionSubtypeLiverpool.SALE)) {
/*  77 */         if (storeOptions.isEnabledMonederoRobustecido() && accountTypeMonedero != null && 
/*  78 */           !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO)) {
/*  79 */           if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/*  80 */             .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/*  81 */             vtolStoreMessage.setCodigo_trasaccion("33");
/*     */           } else {
/*  83 */             vtolStoreMessage.setCodigo_trasaccion("23");
/*     */           } 
/*     */           
/*  86 */           if (inputDTO == null && paymentTransaction.getAdditionalData("ad_InputDto") != null) {
/*  87 */             inputDTO = (InputMessageLiverpoolDTO)paymentTransaction.getAdditionalData("ad_InputDto");
/*     */           }
/*     */           
/*  90 */           if (inputDTO != null) {
/*  91 */             if (inputDTO.getTrack2() != null) {
/*  92 */               vtolStoreMessage.setTrack2(inputDTO.getTrack2());
/*     */             }
/*     */             
/*  95 */             if (inputDTO.getTrack1() != null) {
/*  96 */               vtolStoreMessage.setInfo_gral_t3(inputDTO.getTrack1());
/*     */             }
/*     */             
/*  99 */             if (inputDTO.getCvv2() != null) {
/* 100 */               vtolStoreMessage.setCvv2(inputDTO.getCvv2());
/*     */             }
/*     */           } 
/*     */         } else {
/* 104 */           vtolStoreMessage.setCodigo_trasaccion("2");
/*     */         }
/*     */       
/* 107 */       } else if (Util.isNewFunctionMonedero(storeOptions.isEnabledMonederoRobustecido(), accountTypeMonedero)) {
/* 108 */         vtolStoreMessage.setTrack2(populateTrack2(inputDTO));
/* 109 */         if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/* 110 */           .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/* 111 */           vtolStoreMessage.setCodigo_trasaccion("36");
/*     */         } else {
/* 113 */           vtolStoreMessage.setCodigo_trasaccion("26");
/*     */         } 
/*     */       } else {
/* 116 */         vtolStoreMessage.setCodigo_trasaccion("32");
/*     */       } 
/*     */       
/* 119 */       vtolStoreMessage.setReferencia_ACC(account);
/* 120 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */ 
/*     */ 
/*     */ 
/*     */       
/* 125 */       DecimalNumber total = ticket.getTotal();
/* 126 */       vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/*     */       
/* 128 */       String userName = (String)context.get("userName");
/*     */       
/* 130 */       if (context.get("userName") != null) {
/* 131 */         userName = (String)context.get("userName");
/*     */       }
/* 133 */       userName = StringUtils.leftPad(userName, 8, '0');
/*     */       
/* 135 */       if (!ticket.isEmployeeTransaction() && (ticket
/* 136 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_RESTAURANTE) || ((ticket
/* 137 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DELIVERY) || ticket
/* 138 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_DELIVERY)) && ticket
/* 139 */         .getDeliverySelectedFood() != null && ticket
/* 140 */         .getDeliverySelectedFood().booleanValue())))
/*     */       {
/* 142 */         if (ticket.getRestaurantData() != null && ticket.getRestaurantData().getMesero() != null) {
/* 143 */           userName = StringUtils.leftPad(ticket.getRestaurantData().getMesero() + "", 8, "0");
/*     */         }
/*     */       }
/*     */       
/* 147 */       String ticketNumber = ticket.getTransactionID().getTransactionNumber().toString();
/*     */       
/* 149 */       String campoDe38 = userName;
/*     */ 
/*     */       
/* 152 */       ticketNumber = StringUtils.leftPad(ticketNumber, 4, '0');
/*     */       
/* 154 */       campoDe38 = campoDe38 + ticketNumber;
/*     */       
/* 156 */       if (ticket.getItems() != null && ticket.getItems().size() > 0) {
/* 157 */         campoDe38 = campoDe38 + StringUtils.repeat("0", 8);
/* 158 */         campoDe38 = campoDe38 + "0000";
/*     */       } 
/*     */ 
/*     */       
/* 162 */       campoDe38 = StringUtils.rightPad(campoDe38, 76, '0');
/*     */       
/*     */       try {
/* 165 */         vtolStoreMessage.setInfo_gral_t2(PackUtil.getPackedValue(campoDe38, 38, true));
/* 166 */       } catch (Exception e) {
/* 167 */         this.logger.error("error: " + e, e);
/*     */       } 
/*     */       
/* 170 */       vtolStoreMessage.setConsecutivo_debito("1");
/*     */       
/* 172 */       super.doItMessage(context, vtolStoreMessage);
/*     */       
/* 174 */       return null;
/*     */     } 
/*     */     
/* 177 */     context.put("vtolStoreMessage", null);
/* 178 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateValeMonederoReverseMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */