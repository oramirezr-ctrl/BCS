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
/*    */ public class ReadWebMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 31 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*    */     
/* 33 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 35 */     OperatorSession session = (OperatorSession)context.get("session");
/* 36 */     InputMessageLiverpoolDTO webDTO = new InputMessageLiverpoolDTO();
/* 37 */     if (inputType != null && 
/* 38 */       inputType.is(EntryMethodLiverpoolData.WEB)) {
/*    */       try {
/* 40 */         (new ContextAssertions(context)).mandatory("account", String.class);
/* 41 */         String account = (String)context.get("account");
/* 42 */         webDTO.setAccount(account);
/* 43 */       } catch (Exception e) {
/* 44 */         if (session != null) {
/* 45 */           session.addFieldRequest(new FieldRequest("account", "alphanumeric"));
/*    */           
/* 47 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*    */         } 
/* 49 */         List fieldRequests = new ArrayList();
/* 50 */         fieldRequests
/* 51 */           .add(new FieldRequest("account", "alphanumeric"));
/* 52 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*    */       } 
/*    */ 
/*    */       
/* 56 */       if (StringUtils.isEmpty(webDTO.getAccount()) || !StringUtils.isNumeric(webDTO.getAccount())) {
/* 57 */         throw BcBusinessExceptionFactory.create(11408);
/*    */       }
/*    */       
/* 60 */       if (webDTO.getAccount().length() != 13 && webDTO.getAccount().length() != 16) {
/* 61 */         throw BcBusinessExceptionFactory.create(11407);
/*    */       }
/*    */       
/* 64 */       context.put("cardPaymentResponseDto", webDTO);
/*    */     } 
/*    */     
/* 67 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadWebMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */