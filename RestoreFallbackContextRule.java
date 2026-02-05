/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RestoreFallbackContextRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 13 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 16 */     context.put("fallbackAttempts", session
/* 17 */         .getSerializedOptions().get("fallbackAttempts"));
/*    */     
/* 19 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\RestoreFallbackContextRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */