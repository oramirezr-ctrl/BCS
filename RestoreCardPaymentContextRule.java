/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class RestoreCardPaymentContextRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  21 */   private Logger logger = Logger.getLogger(RestoreCardPaymentContextRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  25 */     OperatorSession session = (OperatorSession)context.get("session");
/*  26 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  28 */     Map cardPaymentData = (Map)session.getSerializedOptions().get("cardPaymentData");
/*     */     
/*  30 */     if (ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION))
/*     */     {
/*  32 */       restoreCancelEglobalContext(ticket, session);
/*     */     }
/*     */ 
/*     */     
/*  36 */     if (cardPaymentData == null) {
/*  37 */       if (ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION)) {
/*  38 */         return null;
/*     */       }
/*  40 */       throw BcBusinessExceptionFactory.create(51240);
/*     */     } 
/*     */     
/*  43 */     String step = context.getString("cardPaymentStep");
/*  44 */     Boolean telephonic = (Boolean)cardPaymentData.get("cardPaymentNeedTelephonic");
/*  45 */     boolean isTelephonic = (telephonic != null && telephonic.booleanValue());
/*  46 */     Boolean confirm = (Boolean)cardPaymentData.get("cardPaymentNeedConfirm");
/*  47 */     boolean isConfirm = (confirm != null && confirm.booleanValue());
/*  48 */     boolean isCancelTrx = ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION);
/*  49 */     Boolean pinBlock = (Boolean)cardPaymentData.get("cardPaymentNeedPinBlock");
/*  50 */     boolean isPinBlock = (pinBlock != null && pinBlock.booleanValue());
/*     */ 
/*     */     
/*  53 */     boolean incorretStep = true;
/*  54 */     if ((step.equals("cardPaymentConfirm") && isConfirm) || (step
/*  55 */       .equals("cardPaymentTelephonic") && isTelephonic) || (step
/*  56 */       .equals("cardPaymentPinBlock") && isPinBlock) || (step
/*  57 */       .equals("cardPaymentCancelEglobal") && isCancelTrx)) {
/*  58 */       incorretStep = false;
/*     */     }
/*  60 */     if (incorretStep) {
/*  61 */       throw BcBusinessExceptionFactory.create(51240);
/*     */     }
/*     */     
/*  64 */     session.getSerializedOptions().set("cardPaymentData", null);
/*     */     
/*  66 */     context.put("cardPaymentResponseDto", cardPaymentData
/*  67 */         .get("cardPaymentResponseDto"));
/*  68 */     context.put("tenderConfig", cardPaymentData.get("tenderConfig"));
/*  69 */     context.put("terminalTenderConfig", cardPaymentData.get("terminalTenderConfig"));
/*  70 */     context.put("cardPaymentResponseMap", cardPaymentData
/*  71 */         .get("cardPaymentResponseMap"));
/*  72 */     context.put("cardPaymentPlan", cardPaymentData
/*  73 */         .get("cardPaymentPlan"));
/*  74 */     context.put("forceKeys", cardPaymentData.get("forceKeys"));
/*  75 */     context.put("entryMethod", cardPaymentData.get("entryMethod"));
/*  76 */     context.put("cardPrefix", cardPaymentData.get("cardPrefix"));
/*  77 */     context.put("totalAtPayment", cardPaymentData.get("totalAtPayment"));
/*  78 */     context.put("realAmount", cardPaymentData.get("realAmount"));
/*  79 */     context.put("paymentAmount", cardPaymentData.get("paymentAmount"));
/*  80 */     if (cardPaymentData.get("paymentAmountPuntos") != null) {
/*  81 */       context.put("paymentAmountPuntos", cardPaymentData
/*  82 */           .get("paymentAmountPuntos"));
/*     */     }
/*     */     
/*  85 */     context.put("cardPaymentCardType", cardPaymentData
/*  86 */         .get("cardPaymentCardType"));
/*     */ 
/*     */     
/*  89 */     context.put("puntosBancomerDto", cardPaymentData
/*  90 */         .get("puntosBancomerDto"));
/*     */     
/*  92 */     context.put("puntosMasterCardDto", cardPaymentData
/*  93 */         .get("puntosMasterCardDto"));
/*     */ 
/*     */     
/*  96 */     context.put("cardPaymentNeedTelephonic", cardPaymentData
/*  97 */         .get("cardPaymentNeedTelephonic"));
/*     */ 
/*     */     
/* 100 */     context.put("cardPaymentNeedConfirm", cardPaymentData
/* 101 */         .get("cardPaymentNeedConfirm"));
/*     */ 
/*     */     
/* 104 */     if (cardPaymentData.get("crmStrings") != null) {
/* 105 */       context.put("crmStrings", cardPaymentData.get("crmStrings"));
/*     */     }
/*     */ 
/*     */     
/* 109 */     this.logger.debug("cardPaymentData.get(ContextKeysLiverpool.PINPAD_SERIAL):" + cardPaymentData.get("pinpadSerial"));
/* 110 */     if (cardPaymentData.get("pinpadSerial") != null) {
/* 111 */       context.put("pinpadSerial", cardPaymentData.get("pinpadSerial"));
/*     */     }
/*     */     
/* 114 */     this.logger.debug("cardPaymentData.get(ContextKeysLiverpool.IS_NIP_SETED):" + cardPaymentData.get("isNipSeted"));
/* 115 */     if (cardPaymentData.get("isNipSeted") != null) {
/* 116 */       context.put("isNipSeted", cardPaymentData.get("isNipSeted"));
/*     */     }
/*     */     
/* 119 */     if (cardPaymentData.get("getInfoTransaction") != null) {
/* 120 */       context.put("getInfoTransaction", cardPaymentData.get("getInfoTransaction"));
/*     */     }
/*     */     
/* 123 */     if (cardPaymentData.get("account") != null) {
/* 124 */       context.put("account", cardPaymentData.get("account"));
/*     */     }
/*     */     
/* 127 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private void restoreCancelEglobalContext(TicketLiverpool ticket, OperatorSession session) {
/* 133 */     List eglobalPaymentsCanceledList = (List)session.getSerializedOptions().get("eglobalPaymentsCanceledList");
/* 134 */     if (eglobalPaymentsCanceledList != null) {
/* 135 */       ticket.setPayments(eglobalPaymentsCanceledList);
/*     */     }
/*     */     
/* 138 */     session.getSerializedOptions().set("eglobalPaymentsCanceledList", null);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\RestoreCardPaymentContextRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */