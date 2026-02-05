/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ 
/*    */ 
/*    */ public class SaveFallbackContextRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 12 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */     
/* 14 */     session.getSerializedOptions().set("fallbackAttempts", context
/* 15 */         .get("fallbackAttempts"));
/*    */     
/* 17 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\SaveFallbackContextRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */