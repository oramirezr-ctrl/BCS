/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SaveEJLinesRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 16 */     if (context.get("paymentEjLines") == null) {
/* 17 */       return null;
/*    */     }
/*    */     
/* 20 */     OperatorSession session = (OperatorSession)context.get("session");
/*    */ 
/*    */     
/* 23 */     List ejLines = (List)session.getSerializedOptions().get("paymentEjLines");
/*    */     
/* 25 */     if (ejLines == null) {
/* 26 */       ejLines = (List)context.get("paymentEjLines");
/*    */     } else {
/* 28 */       ejLines.addAll((List)context.get("paymentEjLines"));
/*    */     } 
/* 30 */     session.getSerializedOptions().set("paymentEjLines", ejLines);
/*    */     
/* 32 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\SaveEJLinesRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */