/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.CrmCouponDilisa;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Coupon;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SaveCouponRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 23 */     (new ContextAssertions(context)).optional("crmCouponDilisa", CrmCouponDilisa.class)
/* 24 */       .optional("coupon", Coupon.class)
/* 25 */       .optional("transaction", TicketLiverpool.class);
/*    */     
/* 27 */     if (context.get("crmCouponDilisa") == null) {
/* 28 */       return null;
/*    */     }
/*    */     
/* 31 */     CrmCouponDilisa crmCouponDilisa = (CrmCouponDilisa)context.get("crmCouponDilisa");
/* 32 */     Coupon coupon = (Coupon)context.get("coupon");
/* 33 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 36 */     crmCouponDilisa.setPromoSequence(coupon.getPromoSequence());
/*    */ 
/*    */     
/* 39 */     ticket.addCrmRenditionCoupons(crmCouponDilisa);
/*    */     
/* 41 */     List warningListTmp = new ArrayList();
/* 42 */     if (context.get("warningList") != null) {
/* 43 */       warningListTmp = (List)context.get("warningList");
/*    */     }
/*    */ 
/*    */     
/* 47 */     Warning warning = new Warning();
/* 48 */     warning.setMessage(Messages.get("liverpool.crm.cupon.correcto.ingresado"));
/*    */     
/* 50 */     warningListTmp.add(warning);
/* 51 */     context.put("warningList", warningListTmp);
/*    */     
/* 53 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\SaveCouponRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */