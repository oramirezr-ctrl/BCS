/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.DilisaCoupon;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public abstract class AbstractBuildCrmCouponRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   public DilisaCoupon getDilisaCoupon(TicketLiverpool ticket, StoreLiverpoolOptions so) {
/* 20 */     DilisaCoupon dilisaCoupon = new DilisaCoupon();
/* 21 */     if (ticket.getPayments() != null && ticket.getPayments().size() > 0)
/*    */     {
/* 23 */       for (int j = 0; j < ticket.getPayments().size(); j++) {
/*    */         
/* 25 */         PaymentTransaction paymentTransaction = ticket.getPayments().get(j);
/* 26 */         if (paymentTransaction.getTender() != null && paymentTransaction.getTender().getTender() != null && (paymentTransaction
/* 27 */           .getTender().getTender().getId().equals(so.getDilisaTender()) || paymentTransaction
/* 28 */           .getTender().getTender().getId().equals(so.getLpcTender()))) {
/*    */ 
/*    */ 
/*    */ 
/*    */           
/* 33 */           dilisaCoupon.setDilisaAccount((String)paymentTransaction.getAdditionalData()
/* 34 */               .get("account"));
/*    */           
/* 36 */           InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)paymentTransaction.getAdditionalData("ad_InputDto");
/* 37 */           if (inputDto != null && inputDto.getNombre() != null) {
/* 38 */             dilisaCoupon.setName(inputDto.getNombre());
/*    */           }
/*    */           
/*    */           break;
/*    */         } 
/*    */       } 
/*    */     }
/* 45 */     return dilisaCoupon;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\AbstractBuildCrmCouponRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */