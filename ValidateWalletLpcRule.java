/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.ValidatorUtilsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateWalletLpcRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 23 */     (new ContextAssertions(context)).mandatory("storeOptions", StoreLiverpoolOptions.class)
/* 24 */       .mandatory("cardPaymentCardType", String.class)
/* 25 */       .optional("entryMethod", EntryMethodData.class);
/*    */ 
/*    */     
/* 28 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/* 29 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */ 
/*    */     
/* 32 */     if (ValidatorUtilsLiverpool.validateCardWithoutData(context, storeOptions) && inputType != null)
/*    */     {
/*    */ 
/*    */       
/* 36 */       if (EntryMethodData.PPAD.is(inputType)) {
/*    */         
/* 38 */         String cardType = (String)context.get("cardPaymentCardType");
/*    */ 
/*    */         
/* 41 */         if (cardType != null && 
/* 42 */           !cardType.equals("bancariaPropia")) {
/* 43 */           throw BcBusinessExceptionFactory.create(11685);
/*    */         }
/*    */         
/* 46 */         InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 47 */         if (inputDTO != null) {
/*    */ 
/*    */           
/* 50 */           if (inputDTO.getRequestMessage().equals("C53") && 
/* 51 */             !inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.SMART_CHIP)) {
/* 52 */             throw BcBusinessExceptionFactory.create(11686);
/*    */           }
/*    */ 
/*    */           
/* 56 */           if (StringUtils.isNotEmpty(inputDTO.getAccount()) && storeOptions
/* 57 */             .getBinesDilisaNip() != null && storeOptions
/* 58 */             .getBinesDilisaNip().size() > 0 && 
/* 59 */             !Util.validateBinesDilisaNip(inputDTO.getAccount(), storeOptions.getBinesDilisaNip())) {
/* 60 */             throw BcBusinessExceptionFactory.create(11685);
/*    */           }
/*    */         } 
/*    */       } else {
/*    */         
/* 65 */         throw BcBusinessExceptionFactory.create(11686);
/*    */       } 
/*    */     }
/* 68 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ValidateWalletLpcRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */