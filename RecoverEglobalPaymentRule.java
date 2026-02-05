/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.core.helpers.ContextAssertions;
/*    */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.PaymentTransactionLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*    */ import java.util.Map;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RecoverEglobalPaymentRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 19 */     (new ContextAssertions(context)).mandatory("newPayment", PaymentTransactionLiverpool.class);
/*    */     
/* 21 */     PaymentTransactionLiverpool payment = (PaymentTransactionLiverpool)context.get("newPayment");
/*    */     
/* 23 */     TerminalTenderConfigLiverpool tender = (TerminalTenderConfigLiverpool)payment.getTender();
/*    */     
/* 25 */     if (tender != null && tender.getGsaId().equals(ConstantsLiverpoolModel.TenderConstants.CARD_TENDER_GSA) && payment
/* 26 */       .getAdditionalData() != null) {
/*    */       
/* 28 */       Map mapaPayment = payment.getAdditionalData();
/* 29 */       if (mapaPayment.get("account") != null) {
/*    */ 
/*    */         
/* 32 */         InputMessageLiverpoolDTO inputDto = new InputMessageLiverpoolDTO();
/* 33 */         inputDto.setAccount((String)mapaPayment.get("account"));
/* 34 */         payment.putAdditionalData("ad_InputDto", inputDto);
/* 35 */         context.put("cardPaymentResponseDto", inputDto);
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 40 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\RecoverEglobalPaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */