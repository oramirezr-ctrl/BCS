/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.ArrayList;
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
/*    */ public class ValidateRejectPaymentRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 27 */     (new ContextAssertions(context)).mandatory("session", OperatorSession.class)
/* 28 */       .optional("cicsRejectPayment", Boolean.class)
/* 29 */       .optional("cardPaymentResponseMap", Map.class);
/*    */     
/* 31 */     if (context.getBool("cicsRejectPayment", false)) {
/* 32 */       Map responseMap = (Map)context.get("cardPaymentResponseMap");
/*    */       
/* 34 */       if (responseMap != null && !responseMap.isEmpty()) {
/* 35 */         ArrayList resp = new ArrayList();
/* 36 */         String responseMessage = Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE");
/* 37 */         if (responseMap.get("responseMessage") != null && 
/* 38 */           !((String)responseMap.get("responseMessage")).equals("")) {
/* 39 */           responseMessage = (String)responseMap.get("responseMessage");
/*    */         }
/* 41 */         resp.add(responseMessage);
/*    */ 
/*    */         
/* 44 */         OperatorSession session = (OperatorSession)context.get("session");
/* 45 */         Util.cleanSerialized(session, false, false);
/* 46 */         throw BcBusinessExceptionFactory.create(51038, resp.toArray());
/*    */       } 
/*    */     } 
/* 49 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateRejectPaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */