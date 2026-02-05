/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessAuthorizationPaymentCheckRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 15 */     String cardAuthCode = (String)context.get("cardAuthorizationCode");
/*    */     
/* 17 */     if (!StringUtils.isNumeric(cardAuthCode) && cardAuthCode.length() > 8) {
/* 18 */       throw BcBusinessExceptionFactory.create(10474);
/*    */     }
/*    */     
/* 21 */     context.put("checkAuthorizationCode", StringUtils.leftPad(cardAuthCode, 8, "0"));
/* 22 */     context.put("authorizationType", "APROBACION TELEFONICA");
/* 23 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ProcessAuthorizationPaymentCheckRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */