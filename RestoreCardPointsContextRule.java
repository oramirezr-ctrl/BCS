/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class RestoreCardPointsContextRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 13 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 16 */     context.put("searchPuntosBancomer", session
/* 17 */         .getSerializedOptions().get("searchPuntosBancomer"));
/*    */ 
/*    */     
/* 20 */     context.put("puntosBancomerDto", session
/* 21 */         .getSerializedOptions().get("puntosBancomerDto"));
/*    */ 
/*    */     
/* 24 */     context.put("searchPuntosMasterCard", session
/* 25 */         .getSerializedOptions().get("searchPuntosMasterCard"));
/*    */ 
/*    */     
/* 28 */     context.put("puntosMasterCardDto", session
/* 29 */         .getSerializedOptions().get("puntosMasterCardDto"));
/*    */     
/* 31 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\RestoreCardPointsContextRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */