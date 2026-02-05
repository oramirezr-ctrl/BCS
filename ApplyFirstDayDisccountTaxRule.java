/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.Discount;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.FirstDayPromotion;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolPaymentPlan;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.Map;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ApplyFirstDayDisccountTaxRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 19 */     LiverpoolPaymentPlan selectedPaymentPlan = (LiverpoolPaymentPlan)context.get("cardPaymentPlan");
/*    */     
/* 21 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 24 */     FirstDayPromotion fdp = (FirstDayPromotion)context.get("firstDayPromotion");
/*    */     
/* 26 */     if (fdp != null && ticket != null) {
/* 27 */       ticket.setFirstPurchaseDay(true);
/* 28 */       ticket.addFirstDaydiscounts(fdp);
/* 29 */       Map map = null;
/* 30 */       Discount discount = (Discount)context.get("firstDayDiscount");
/*    */       
/* 32 */       if (selectedPaymentPlan != null && selectedPaymentPlan.getPaymentPlanToShowDTO() != null) {
/* 33 */         map = selectedPaymentPlan.getPaymentPlanToShowDTO().getAppliedMap();
/*    */       }
/*    */       
/* 36 */       ticket.proratedTotalFirstDayDiscount(discount.getDiscount(), map, true);
/*    */     } 
/*    */     
/* 39 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ApplyFirstDayDisccountTaxRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */