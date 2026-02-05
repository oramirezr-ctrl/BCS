/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.Discount;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.promo.EvaluateCombos;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.FirstDayPromotion;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolPaymentPlan;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import java.util.Map;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ApplyFirstDayDiscountRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 36 */     LiverpoolPaymentPlan selectedPaymentPlan = (LiverpoolPaymentPlan)context.get("cardPaymentPlan");
/* 37 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 38 */     FirstDayPromotion fdp = (FirstDayPromotion)context.get("firstDayPromotion");
/*    */ 
/*    */     
/* 41 */     if (fdp != null && ticket != null) {
/*    */ 
/*    */       
/* 44 */       ticket.setFirstPurchaseDay(true);
/* 45 */       ticket.addFirstDaydiscounts(fdp);
/*    */       
/* 47 */       Discount discount = (Discount)context.get("firstDayDiscount");
/* 48 */       ticket.addDiscount(discount);
/*    */ 
/*    */       
/* 51 */       Map map = null;
/* 52 */       if (selectedPaymentPlan != null && selectedPaymentPlan.getPaymentPlanToShowDTO() != null) {
/* 53 */         map = selectedPaymentPlan.getPaymentPlanToShowDTO().getAppliedMap();
/*    */       }
/*    */ 
/*    */       
/* 57 */       ticket.proratedTotalFirstDayDiscount(discount.getDiscount(), map, false);
/*    */       
/* 59 */       EvaluateCombos combos = new EvaluateCombos();
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */       
/* 73 */       ticket.proratedTotalFirstDay(discount.getDiscount());
/*    */ 
/*    */       
/* 76 */       ticket.setOpeningDiscountDescriptor(discount.getReasonText());
/*    */       
/* 78 */       System.out.println("hola,hola, hola:" + discount.getReasonText());
/*    */     } 
/*    */     
/* 81 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ApplyFirstDayDiscountRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */