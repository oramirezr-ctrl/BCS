/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*    */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.commons.lang.StringUtils;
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
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateWebCardPaymentRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 34 */     (new ContextAssertions(context)).optional("storeOptions", StoreOptions.class)
/* 35 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/* 36 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*    */     
/*    */     try {
/* 39 */       (new ContextAssertions(context)).mandatory("entryMethod", EntryMethodData.class);
/* 40 */     } catch (Exception e) {
/* 41 */       OperatorSession session = (OperatorSession)context.get("session");
/* 42 */       if (session != null) {
/* 43 */         session.addFieldRequest(new FieldRequest("entryMethod", "dataType"));
/* 44 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 49 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 51 */     if (inputDto != null && inputDto.getAccount() != null) {
/* 52 */       String account = inputDto.getAccount();
/*    */       
/* 54 */       if (StringUtils.isEmpty(account) || StringUtils.isBlank(account)) {
/* 55 */         throw BcBusinessExceptionFactory.create(11278);
/*    */       }
/*    */       
/* 58 */       if (!context.getBool("isWebCardCie_Bmer") && 
/* 59 */         !Util.validarDigitoVerificador(account)) {
/* 60 */         throw BcBusinessExceptionFactory.create(11278);
/*    */       }
/*    */     } 
/*    */     
/* 64 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateWebCardPaymentRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */