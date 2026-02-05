/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*    */ 
/*    */ import ar.com.retailsolutions.promo.client.IContext;
/*    */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*    */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Coupon;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AddCouponPromoRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 23 */   private static final Logger logger = Logger.getLogger(AddCouponPromoRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 27 */     (new ContextAssertions(context)).optional("coupon", Coupon.class);
/*    */     
/* 29 */     if (context.get("coupon") == null) {
/* 30 */       return null;
/*    */     }
/*    */     
/* 33 */     if (context.get("crmRequestSiebelRedencion") != null || context
/* 34 */       .get("crmRequestLoyaltyRedencion") != null) {
/* 35 */       return null;
/*    */     }
/*    */     
/* 38 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 41 */     if (session.getPromoContext() != null) {
/*    */       
/* 43 */       Coupon coupon = (Coupon)context.get("coupon");
/*    */       try {
/* 45 */         IContext promoContext = session.getPromoContext();
/*    */         
/* 47 */         IRequestLine line = PromoUtilLiverpool.addPromoCoupon(promoContext, coupon.getId());
/*    */ 
/*    */ 
/*    */         
/* 51 */         if (coupon.getPromoSequence() > 0) {
/* 52 */           promoContext.removeLine(coupon.getPromoSequence());
/*    */         }
/*    */         
/* 55 */         int iSeq = promoContext.addLine(line, null);
/* 56 */         coupon.setPromoSequence(iSeq);
/* 57 */         context.put("forceReloadPage", Boolean.TRUE);
/* 58 */       } catch (PromoClientException e) {
/* 59 */         logger.error(e);
/*    */       } 
/*    */     } 
/*    */     
/* 63 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddCouponPromoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */