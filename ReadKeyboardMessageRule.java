/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ReadKeyboardMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 28 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*    */     
/* 30 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 32 */     OperatorSession session = (OperatorSession)context.get("session");
/* 33 */     InputMessageLiverpoolDTO keyboardDTO = new InputMessageLiverpoolDTO();
/* 34 */     keyboardDTO.setInputDescriptor("T");
/*    */     
/* 36 */     if (inputType != null && 
/* 37 */       inputType.is(EntryMethodData.KYD)) {
/*    */       try {
/* 39 */         (new ContextAssertions(context)).mandatory("account", String.class);
/* 40 */         String inputCode = (String)context.get("account");
/* 41 */         keyboardDTO.setAccount(inputCode);
/* 42 */       } catch (Exception e) {
/* 43 */         if (session != null) {
/* 44 */           session.addFieldRequest(new FieldRequest("account", "alphanumeric"));
/*    */           
/* 46 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*    */         } 
/* 48 */         List fieldRequests = new ArrayList();
/* 49 */         fieldRequests
/* 50 */           .add(new FieldRequest("account", "alphanumeric"));
/* 51 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*    */       } 
/*    */ 
/*    */       
/* 55 */       if (!context.getBool("isWebCardCie_Bmer", false) && 
/* 56 */         !StringUtils.isNumeric(keyboardDTO.getAccount())) {
/* 57 */         throw BcBusinessExceptionFactory.create(11054);
/*    */       }
/*    */ 
/*    */       
/* 61 */       keyboardDTO.setCvv2(null);
/* 62 */       if (context.get("cardPaymentinputCvv") != null) {
/* 63 */         String inputCvv = (String)context.get("cardPaymentinputCvv");
/* 64 */         keyboardDTO.setCvv2(inputCvv);
/*    */       } 
/*    */       
/* 67 */       if (context.get("cardPaymentExpirationDate") != null) {
/* 68 */         String expiredDate = (String)context.get("cardPaymentExpirationDate");
/* 69 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 70 */         if (!Util.isWebTerminal(context, terminalDao))
/*    */         {
/* 72 */           expiredDate = StringUtils.right(expiredDate, 2) + StringUtils.left(expiredDate, 2);
/*    */         }
/*    */         
/* 75 */         keyboardDTO.setExpiredDate(expiredDate);
/*    */       } 
/*    */       
/* 78 */       context.put("cardPaymentResponseDto", keyboardDTO);
/*    */     } 
/*    */     
/* 81 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadKeyboardMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */