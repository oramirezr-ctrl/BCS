/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GeneratePagosLiverpoolMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  27 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  28 */       .optional("reverseMessage", Boolean.class)
/*  29 */       .optional("txVoidFlag", Boolean.class);
/*     */     
/*  31 */     boolean reverse = context.getBool("reverseMessage", false);
/*  32 */     Boolean voidTrx = (Boolean)context.get("txVoidFlag");
/*  33 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  34 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */     
/*  37 */     if (reverse) {
/*  38 */       if (!voidTrx.booleanValue()) {
/*  39 */         vtolStoreMessage.setTipo_mensaje("4");
/*     */       } else {
/*  41 */         vtolStoreMessage.setTipo_mensaje("5");
/*     */       } 
/*     */       
/*  44 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */     } else {
/*  46 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */ 
/*     */     
/*  50 */     String cardType = null;
/*     */     
/*  52 */     if (ticket != null && ticket.getAccountPayment() != null) {
/*  53 */       cardType = ticket.getAccountPayment().getCardType();
/*     */     }
/*     */     
/*  56 */     if (cardType == null && context.get("cardPaymentCardType") != null) {
/*  57 */       cardType = (String)context.get("cardPaymentCardType");
/*     */     }
/*     */     
/*  60 */     if (cardType != null && (cardType.equals("bancariaPropia") || cardType
/*  61 */       .equals("bancariaPropiaSuburbia"))) {
/*  62 */       vtolStoreMessage.setCodigo_trasaccion("29");
/*     */     } else {
/*  64 */       vtolStoreMessage.setCodigo_trasaccion("28");
/*     */     } 
/*     */ 
/*     */     
/*  68 */     DecimalNumber amount = new DecimalNumber(0, 2);
/*     */     
/*  70 */     if (ticket != null && ticket.getAccountPayment() != null) {
/*  71 */       amount = ticket.getAccountPayment().getAmount().newScale(2);
/*     */     }
/*     */     
/*  74 */     vtolStoreMessage.setMonto_regular(amount.toString().replaceAll("[.|,]", ""));
/*     */     
/*  76 */     if (storeOptions.isElectronicWallet() && ticket != null && ticket.getProfileAtgWallet() != null) {
/*     */       
/*  78 */       String acc = "000000000000";
/*  79 */       vtolStoreMessage.setReferencia_ACC(acc);
/*     */       
/*  81 */       String options = StringUtils.leftPad("8", 11, "0");
/*  82 */       String infoTermino = StringUtils.rightPad(options, 15, "0");
/*  83 */       vtolStoreMessage.setInfo_gral_terminos(StringUtils.leftPad(infoTermino, 10, "0"));
/*     */ 
/*     */       
/*     */       try {
/*  87 */         context.put("profileAtgEWallet", ticket.getProfileAtgWallet());
/*  88 */         context.put("idTokenEWallet", ticket.getIdTokenEwallet());
/*  89 */         context.put("optEWallet", ticket.getOptWallet());
/*  90 */         context.put("isEWallet", Boolean.TRUE);
/*  91 */         vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3eWallet(context, 
/*  92 */               StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0")));
/*  93 */       } catch (Exception ex) {
/*  94 */         this.logger.error("Error: " + ex, ex);
/*     */       }
/*     */     
/*     */     } else {
/*     */       
/*  99 */       String account = "";
/*     */       
/* 101 */       if (ticket != null && ticket.getAccountPayment() != null) {
/* 102 */         account = ticket.getAccountPayment().getAccount();
/*     */       }
/*     */ 
/*     */       
/* 106 */       if (cardType.equals("VALE_SUBURBIA") && account.length() == 22) {
/* 107 */         account = account.substring(6);
/*     */       }
/* 109 */       vtolStoreMessage.setReferencia_ACC(account);
/*     */       
/* 111 */       if (ticket != null) {
/*     */         try {
/* 113 */           vtolStoreMessage.setInfo_gral_t2(populateInfoGralT2(ticket.getPayments()));
/* 114 */         } catch (Exception e) {
/* 115 */           this.logger.error("Error: " + e, e);
/*     */         } 
/*     */       }
/*     */ 
/*     */       
/* 120 */       if ((voidTrx.booleanValue() || reverse) && cardType != null && !cardType.equals("bancariaPropia") && 
/* 121 */         !cardType.equals("bancariaPropiaSuburbia")) {
/*     */         
/* 123 */         String authorizationCode = null;
/* 124 */         if (ticket != null && ticket.getAccountPayment() != null) {
/* 125 */           authorizationCode = ticket.getAccountPayment().getAuthorizationCode();
/*     */         }
/* 127 */         if (authorizationCode != null) {
/*     */           try {
/* 129 */             vtolStoreMessage.setInfo_gral_t3(populateInfoGralT3(authorizationCode));
/* 130 */           } catch (Exception e) {
/* 131 */             this.logger.error("Error: " + e, e);
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 137 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 139 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 141 */     return null;
/*     */   }
/*     */   
/*     */   private byte[] populateInfoGralT3(String authorizationCode) throws Exception {
/* 145 */     ByteArrayOutputStream result = new ByteArrayOutputStream();
/* 146 */     String character1 = CharUtils.toString('ÿ');
/* 147 */     result.write(StringUtils.repeat(character1, 88).getBytes("ISO-8859-1"));
/* 148 */     String track = StringUtils.rightPad(authorizationCode, 8, "0");
/* 149 */     result.write(PackUtil.getPackedValue(track, 4, false));
/* 150 */     result.write(StringUtils.repeat(character1, 11).getBytes("ISO-8859-1"));
/* 151 */     return result.toByteArray();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] populateInfoGralT2(List payments) throws Exception {
/* 159 */     ByteArrayOutputStream message = new ByteArrayOutputStream();
/* 160 */     int contadorCheques = 0;
/* 161 */     DecimalNumber montoCheques = DecimalNumber.ZERO;
/* 162 */     if (payments != null) {
/* 163 */       Iterator iPayments = payments.iterator();
/* 164 */       while (iPayments.hasNext()) {
/*     */         
/* 166 */         PaymentTransaction paymentTransaction = iPayments.next();
/* 167 */         TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)paymentTransaction.getTender();
/*     */         
/* 169 */         if (tender.getGsaId().intValue() == ConstantsLiverpoolModel.TenderConstants.CHEQUE_GSA.intValue()) {
/* 170 */           contadorCheques++;
/* 171 */           montoCheques = montoCheques.add(paymentTransaction.getAmount());
/*     */         } 
/*     */       } 
/*     */     } 
/* 175 */     if (montoCheques.greater(DecimalNumber.ZERO) && contadorCheques > 0) {
/* 176 */       message.write(PackUtil.getPackedValue(contadorCheques, 1, true));
/* 177 */       message.write(PackUtil.getPackedValue(montoCheques.toString().replaceAll("[.|,]", ""), 4, true));
/* 178 */       message.write(PackUtil.getPackedValue("0", 33, true));
/*     */     } else {
/* 180 */       message.write(PackUtil.getPackedValue("0", 38, true));
/*     */     } 
/* 182 */     return message.toByteArray();
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GeneratePagosLiverpoolMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */