/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ReadBiometricMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 19 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*    */     
/* 21 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 23 */     OperatorSession session = (OperatorSession)context.get("session");
/* 24 */     InputMessageLiverpoolDTO biometricDTO = new InputMessageLiverpoolDTO();
/* 25 */     biometricDTO.setInputDescriptor("B");
/* 26 */     if (inputType == null || 
/* 27 */       !inputType.is(EntryMethodLiverpoolData.FINGERPRINT));
/*    */ 
/*    */ 
/*    */ 
/*    */     
/* 32 */     List cardsList = (List)context.get("listCard");
/* 33 */     Integer selectedCard = Integer.valueOf((String)context.get("paymentBiometricCard"));
/* 34 */     if (selectedCard.intValue() <= cardsList.size()) {
/* 35 */       String card = getCard(cardsList.get(selectedCard.intValue()));
/* 36 */       biometricDTO.setAccount(card);
/*    */     } else {
/* 38 */       throw BcBusinessExceptionFactory.create(11756);
/*    */     } 
/*    */     
/* 41 */     context.put("cardPaymentResponseDto", biometricDTO);
/* 42 */     context.put("account", biometricDTO.getAccount());
/*    */     
/* 44 */     return null;
/*    */   }
/*    */ 
/*    */   
/*    */   private String getCard(String cardSelected) {
/* 49 */     if (cardSelected != null) {
/* 50 */       int index = cardSelected.indexOf("-");
/* 51 */       if (index != -1) {
/* 52 */         cardSelected = cardSelected.substring(0, index);
/*    */       }
/*    */     } 
/*    */     
/* 56 */     return cardSelected;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadBiometricMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */