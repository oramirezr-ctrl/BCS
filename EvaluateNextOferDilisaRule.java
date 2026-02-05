/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.coupon;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.promo.Event;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class EvaluateNextOferDilisaRule
/*    */   extends BusinessAbstractRule
/*    */   implements Rule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 20 */     String[] crmStrings = (String[])context.get("crmStrings");
/* 21 */     if (crmStrings == null) {
/* 22 */       return null;
/*    */     }
/*    */     
/* 25 */     (new ContextAssertions(context)).mandatory("storeOptions", StoreLiverpoolOptions.class)
/* 26 */       .mandatory("transaction", TicketLiverpool.class);
/*    */     
/* 28 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 29 */     if (!storeOptions.isCrmEnabled()) {
/* 30 */       return null;
/*    */     }
/*    */     
/* 33 */     String ids = null;
/* 34 */     for (int i = 0; i < crmStrings.length; i++) {
/* 35 */       String id = crmStrings[i];
/* 36 */       if (id.trim().length() > 0) {
/* 37 */         id = StringUtils.leftPad(id, 3, "0");
/* 38 */         if (ids == null) {
/* 39 */           ids = id;
/*    */         } else {
/* 41 */           ids = ids + "," + id;
/*    */         } 
/*    */       } 
/*    */     } 
/*    */     
/* 46 */     if (ids != null) {
/* 47 */       Event event = new Event();
/* 48 */       event.setId(ids);
/* 49 */       event.setType("NEXTOFFER-DILISA");
/* 50 */       context.put("event", event);
/*    */     } 
/*    */     
/* 53 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\coupon\EvaluateNextOferDilisaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */