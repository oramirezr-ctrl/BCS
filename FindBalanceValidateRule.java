/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.transactions.ContactEICModuleRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class FindBalanceValidateRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 19 */   private static final Logger logger = Logger.getLogger(ContactEICModuleRule.class);
/*    */ 
/*    */ 
/*    */   
/*    */   protected String doIt(Context context) {
/* 24 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*    */     
/* 26 */     String account = inputDTO.getAccount();
/* 27 */     EntryMethodData entryMethod = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 29 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */ 
/*    */     
/* 32 */     String cardType = context.getString("cardPaymentCardType");
/* 33 */     if (cardType != null && cardType.equals("VALE_SUBURBIA")) {
/* 34 */       logger.debug("contexto " + context);
/* 35 */       return null;
/*    */     } 
/*    */     
/* 38 */     if (account.length() == 30 || account.length() == 26) {
/* 39 */       throw BcBusinessExceptionFactory.create(11320);
/*    */     }
/*    */     
/* 42 */     if (account.length() == 24 || account.length() == 27) {
/* 43 */       throw BcBusinessExceptionFactory.create(51051);
/*    */     }
/*    */     
/* 46 */     if (account.length() > 16) {
/* 47 */       throw BcBusinessExceptionFactory.create(11128);
/*    */     }
/*    */     
/* 50 */     if (account.length() >= 13 && account.length() < 16 && entryMethod.is(EntryMethodData.KYD) && !Util.isStoreKeyedEWallet(context)) {
/* 51 */       throw BcBusinessExceptionFactory.create(11131);
/*    */     }
/*    */     
/* 54 */     if (account.length() == 13 && context
/* 55 */       .getBool("consulting", false) && entryMethod != null && entryMethod
/* 56 */       .is(EntryMethodData.KYD) && 
/* 57 */       Util.isStoreKeyedEWallet(context)) {
/* 58 */       throw BcBusinessExceptionFactory.create(51050);
/*    */     }
/*    */     
/* 61 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\FindBalanceValidateRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */