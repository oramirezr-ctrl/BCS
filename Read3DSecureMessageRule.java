/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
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
/*    */ 
/*    */ public class Read3DSecureMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 35 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*    */     
/* 37 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 39 */     OperatorSession session = (OperatorSession)context.get("session");
/* 40 */     InputMessageLiverpoolDTO securedDTO = new InputMessageLiverpoolDTO();
/* 41 */     if (inputType != null && 
/* 42 */       inputType.is(EntryMethodLiverpoolData.SECURE)) {
/*    */       try {
/* 44 */         (new ContextAssertions(context)).mandatory("account", String.class);
/* 45 */         String inputCode = (String)context.get("account");
/* 46 */         securedDTO.setAccount(inputCode);
/* 47 */       } catch (Exception e) {
/* 48 */         if (session != null) {
/* 49 */           session.addFieldRequest(new FieldRequest("account", "alphanumeric"));
/*    */           
/* 51 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*    */         } 
/* 53 */         List fieldRequests = new ArrayList();
/* 54 */         fieldRequests
/* 55 */           .add(new FieldRequest("account", "alphanumeric"));
/* 56 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*    */       } 
/*    */ 
/*    */       
/* 60 */       if (!StringUtils.isNumeric(securedDTO.getAccount())) {
/* 61 */         throw BcBusinessExceptionFactory.create(11054);
/*    */       }
/*    */       
/* 64 */       if (context.get("cardPaymentinputCvv") != null) {
/* 65 */         String inputCvv = (String)context.get("cardPaymentinputCvv");
/* 66 */         securedDTO.setCvv2(inputCvv);
/*    */       } 
/*    */       
/* 69 */       if (context.get("cardPaymentExpirationDate") != null) {
/* 70 */         String expiredDate = (String)context.get("cardPaymentExpirationDate");
/* 71 */         securedDTO.setExpiredDate(expiredDate);
/*    */       } 
/*    */       
/* 74 */       context.put("cardPaymentResponseDto", securedDTO);
/*    */     } 
/*    */     
/* 77 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\Read3DSecureMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */