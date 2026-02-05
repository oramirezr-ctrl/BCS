/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import java.util.HashMap;
/*     */ import java.util.Map;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class SaveSerializedCardPaymentDataRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  18 */   private Logger logger = Logger.getLogger(SaveSerializedCardPaymentDataRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  22 */     OperatorSession session = (OperatorSession)context.get("session");
/*  23 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  24 */     boolean cancelingCard = context.getBool("eglobalCancelingCards", false);
/*     */ 
/*     */     
/*  27 */     if (ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/*  28 */       session.getSerializedOptions().set("eglobalPaymentsCanceledList", ticket
/*  29 */           .getPayments());
/*     */     }
/*     */ 
/*     */     
/*  33 */     if (cancelingCard) {
/*  34 */       return null;
/*     */     }
/*     */     
/*  37 */     Map cardPaymentData = new HashMap();
/*     */     
/*  39 */     cardPaymentData.put("cardPaymentResponseDto", context
/*  40 */         .get("cardPaymentResponseDto"));
/*     */     
/*  42 */     cardPaymentData.put("cardPrefix", context.get("cardPrefix"));
/*  43 */     cardPaymentData.put("tenderConfig", context.get("tenderConfig"));
/*  44 */     cardPaymentData.put("terminalTenderConfig", context.get("terminalTenderConfig"));
/*  45 */     cardPaymentData.put("cardPaymentResponseMap", context
/*  46 */         .get("cardPaymentResponseMap"));
/*  47 */     cardPaymentData.put("cardPaymentPlan", context
/*  48 */         .get("cardPaymentPlan"));
/*  49 */     cardPaymentData.put("forceKeys", context.get("forceKeys"));
/*  50 */     cardPaymentData.put("entryMethod", context.get("entryMethod"));
/*  51 */     cardPaymentData.put("totalAtPayment", context.get("totalAtPayment"));
/*  52 */     cardPaymentData.put("realAmount", context.get("realAmount"));
/*  53 */     cardPaymentData.put("paymentAmount", context.get("paymentAmount"));
/*  54 */     cardPaymentData.put("cardPaymentCardType", context
/*  55 */         .get("cardPaymentCardType"));
/*     */     
/*  57 */     if (context.get("paymentAmountPuntos") != null) {
/*  58 */       cardPaymentData.put("paymentAmountPuntos", context
/*  59 */           .get("paymentAmountPuntos"));
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  64 */     cardPaymentData.put("cardPaymentReverseMessage", context
/*  65 */         .get("cardPaymentReverseMessage"));
/*     */ 
/*     */     
/*  68 */     cardPaymentData.put("puntosBancomerDto", context
/*  69 */         .get("puntosBancomerDto"));
/*     */     
/*  71 */     cardPaymentData.put("puntosMasterCardDto", context
/*  72 */         .get("puntosMasterCardDto"));
/*     */ 
/*     */     
/*  75 */     cardPaymentData.put("cardPaymentNeedTelephonic", context
/*  76 */         .get("cardPaymentNeedTelephonic"));
/*     */ 
/*     */     
/*  79 */     cardPaymentData.put("cardPaymentNeedConfirm", context
/*  80 */         .get("cardPaymentNeedConfirm"));
/*     */     
/*  82 */     cardPaymentData.put("cardPaymentNeedPinBlock", context
/*  83 */         .get("cardPaymentNeedPinBlock"));
/*     */     
/*  85 */     if (context.get("crmStrings") != null) {
/*  86 */       cardPaymentData.put("crmStrings", context.get("crmStrings"));
/*     */     }
/*     */     
/*  89 */     this.logger.debug("context.get(ContextKeysLiverpool.PINPAD_SERIAL):" + context.get("pinpadSerial"));
/*  90 */     if (context.get("pinpadSerial") != null) {
/*  91 */       cardPaymentData.put("pinpadSerial", context.get("pinpadSerial"));
/*     */     }
/*     */     
/*  94 */     this.logger.debug("context.get(ContextKeysLiverpool.IS_NIP_SETED):" + context.get("isNipSeted"));
/*  95 */     if (context.get("isNipSeted") != null) {
/*  96 */       cardPaymentData.put("isNipSeted", context.get("isNipSeted"));
/*     */     }
/*     */     
/*  99 */     if (context.get("getInfoTransaction") != null) {
/* 100 */       cardPaymentData.put("getInfoTransaction", context.get("getInfoTransaction"));
/*     */     }
/*     */     
/* 103 */     String cardType = (String)context.get("cardPaymentCardType");
/*     */ 
/*     */     
/* 106 */     if (context.get("account") != null && cardType != null && (cardType
/*     */       
/* 108 */       .equals("bancariaPropia") || cardType
/* 109 */       .equals("dilisa"))) {
/* 110 */       cardPaymentData.put("account", context.get("account"));
/*     */     }
/*     */ 
/*     */     
/* 114 */     session.getSerializedOptions().set("cardPaymentData", cardPaymentData);
/*     */     
/* 116 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\SaveSerializedCardPaymentDataRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */