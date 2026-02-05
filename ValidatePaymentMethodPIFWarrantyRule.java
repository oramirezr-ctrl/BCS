/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentTransactionLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ 
/*    */ public class ValidatePaymentMethodPIFWarrantyRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 16 */     (new ContextAssertions(context))
/* 17 */       .mandatory("storeOptions", StoreLiverpoolOptions.class)
/* 18 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 20 */     if (Util.isPIFCustomerWarrantyEnabled(context)) {
/* 21 */       TicketLiverpool trx = (TicketLiverpool)context.get("transaction");
/* 22 */       if (trx.isPaymentWithLiverpoolCard() != null && trx
/* 23 */         .isPaymentWithLiverpoolCard().booleanValue() && trx.accountHasPIF() && trx
/* 24 */         .getPayments() != null && !trx.getPayments().isEmpty()) {
/*    */         
/* 26 */         PaymentTransactionLiverpool payment = trx.getPayments().get(trx.getPayments().size() - 1);
/* 27 */         String cardType = payment.getAdditionalData().get("adCardPaymentCardType").toString();
/*    */         
/* 29 */         if (cardType.equalsIgnoreCase("bancariaPropia") || cardType
/* 30 */           .equalsIgnoreCase("dilisa")) {
/* 31 */           trx.addLiverpoolCardTotalAmount(payment.getAmount());
/*    */         }
/*    */       } 
/*    */     } 
/*    */     
/* 36 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidatePaymentMethodPIFWarrantyRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */