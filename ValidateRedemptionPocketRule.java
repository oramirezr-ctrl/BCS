/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateRedemptionPocketRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 17 */   private Logger logger = Logger.getLogger(ValidateRedemptionPocketRule.class);
/*    */   
/*    */   protected String doIt(Context context) {
/* 20 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 21 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 23 */     if (inputType != null && inputType.is(EntryMethodData.SCNR)) {
/* 24 */       String account = (String)context.get("account");
/* 25 */       if (account != null) {
/* 26 */         this.logger.debug("TP-150 Account scanned: " + account);
/* 27 */         if (slo != null && account.length() == slo.getAccountLengthWallet()) {
/* 28 */           String walletAccount = account.substring(12, 25);
/* 29 */           context.put("account", walletAccount);
/* 30 */           if (Util.isPrefixKeyedEWallet(context)) {
/* 31 */             this.logger.debug("Pocket 33 digitos encontrado");
/* 32 */             throw BcBusinessExceptionFactory.create(51055);
/*    */           } 
/* 34 */         } else if (slo != null && account.length() == slo.getAccountLengthCard()) {
/*    */           
/* 36 */           String walletTokenizado = account.substring(12, 25);
/*    */ 
/*    */           
/* 39 */           context.put("isEWallet", Boolean.TRUE);
/* 40 */           if (Util.isEwalletLpc(context, walletTokenizado) || Util.isCardBinesList(slo.getBinesLpcNip(), walletTokenizado)) {
/* 41 */             this.logger.debug("Pocket 36 digitos encontrado");
/* 42 */             throw BcBusinessExceptionFactory.create(51055);
/*    */           } 
/* 44 */           context.remove("isEWallet");
/*    */         } 
/* 46 */         context.put("account", account);
/*    */       } 
/*    */     } 
/* 49 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ValidateRedemptionPocketRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */