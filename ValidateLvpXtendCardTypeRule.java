/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.validations.impl.LvpXtendAccountValidation;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.validations.impl.LvpXtendPaymentTypeValidation;
/*    */ 
/*    */ public class ValidateLvpXtendCardTypeRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 12 */     LvpXtendPaymentTypeValidation.create()
/* 13 */       .context(context)
/* 14 */       .execute();
/*    */     
/* 16 */     LvpXtendAccountValidation.create()
/* 17 */       .context(context)
/* 18 */       .execute();
/*    */     
/* 20 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateLvpXtendCardTypeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */