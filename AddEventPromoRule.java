/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.promo;
/*    */ 
/*    */ import ar.com.retailsolutions.promo.client.IContext;
/*    */ import ar.com.retailsolutions.promo.client.IRequestLine;
/*    */ import ar.com.retailsolutions.promo.client.util.PromoClientException;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Event;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.PromoUtilLiverpool;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AddEventPromoRule
/*    */   extends BusinessAbstractRule
/*    */   implements Rule
/*    */ {
/* 24 */   static final Logger logger = Logger.getLogger(AddEventPromoRule.class);
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 28 */     (new ContextAssertions(context)).optional("event", Event.class);
/*    */     
/* 30 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 33 */     if (context.get("event") != null && session.getPromoContext() != null) {
/*    */       try {
/* 35 */         Event event = (Event)context.get("event");
/*    */         
/* 37 */         IContext promoContext = session.getPromoContext();
/*    */         
/* 39 */         IRequestLine line = PromoUtilLiverpool.addPromoEvent(promoContext, event);
/*    */ 
/*    */ 
/*    */         
/* 43 */         if (event.getPromoSequence() > 0) {
/* 44 */           promoContext.removeLine(event.getPromoSequence());
/*    */         } else {
/*    */           
/* 47 */           int iSeq = promoContext.addLine(line, null);
/* 48 */           event.setPromoSequence(iSeq);
/*    */         } 
/* 50 */       } catch (PromoClientException e) {
/* 51 */         logger.error(e);
/*    */       } finally {
/* 53 */         context.remove("event");
/*    */       } 
/*    */     }
/*    */     
/* 57 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\promo\AddEventPromoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */