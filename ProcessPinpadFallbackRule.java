/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ProcessPinpadFallbackRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 14 */     if (context.getBool("isFallbackError", false)) {
/*    */ 
/*    */       
/* 17 */       InputMessageLiverpoolDTO pinpadDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 18 */       throw BcBusinessExceptionFactory.create(51196)
/* 19 */         .arg(pinpadDTO.getErrorMessage());
/*    */     } 
/*    */ 
/*    */     
/* 23 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ProcessPinpadFallbackRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */