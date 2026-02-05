/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ import org.apache.commons.lang.StringUtils;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidatePocketRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 21 */   private Logger logger = Logger.getLogger(ValidatePocketRule.class);
/*    */   protected String doIt(Context context) {
/* 23 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */     
/* 25 */     EntryMethodData entryMethodData = (EntryMethodData)context.get("entryMethod");
/*    */     
/* 27 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*    */     
/* 29 */     if (entryMethodData != null && !entryMethodData.is(EntryMethodData.SCNR)) {
/* 30 */       if (entryMethodData.is(EntryMethodData.KYD) && Util.isPrefixKeyedEWallet(context) && 
/* 31 */         Util.isStoreKeyedEWallet(context)) {
/* 32 */         if (ticketLiverpool.getType() != null && ticketLiverpool.getType().is(TransactionSubtypeLiverpool.SALE)) {
/* 33 */           throw BcBusinessExceptionFactory.create(11468);
/*    */         }
/* 35 */         context.put("cardPaymentCardType", "monedero");
/* 36 */         return null;
/*    */       } 
/*    */       
/* 39 */       throw BcBusinessExceptionFactory.create(11448);
/*    */     } 
/*    */     
/* 42 */     String account = context.getString("account");
/* 43 */     this.logger.debug("account" + account);
/* 44 */     if (account != null) {
/* 45 */       TransactionSubtype transactionSubtype = ticketLiverpool.getType();
/* 46 */       String ewalletSelected = (String)context.get("ewalletSelected");
/* 47 */       if (account.length() != 33 && account.length() != 36)
/* 48 */         throw BcBusinessExceptionFactory.create(11454); 
/* 49 */       if (!StringUtils.isNumeric(account))
/* 50 */         throw BcBusinessExceptionFactory.create(11448); 
/* 51 */       if (account.length() > 0 && transactionSubtype.is(TransactionSubtype.RETURN) && ewalletSelected != null && ewalletSelected
/* 52 */         .equals("0") && account.length() != slo.getAccountLengthCard()) {
/* 53 */         throw BcBusinessExceptionFactory.create(11454);
/*    */       }
/*    */       
/* 56 */       TransactionSubtypeLiverpool subtypeLiverpool = (TransactionSubtypeLiverpool)ticketLiverpool.getAdditionalSubType();
/* 57 */       if (account.length() == slo.getAccountLengthWallet() && ticketLiverpool != null && subtypeLiverpool != null && ticketLiverpool
/* 58 */         .getProfileAtgWallet() == null) {
/* 59 */         if (subtypeLiverpool.is(TransactionSubtypeLiverpool.SALE_MONEDERO) || subtypeLiverpool
/* 60 */           .is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS) || subtypeLiverpool
/* 61 */           .is(TransactionSubtypeLiverpool.SALE_VW)) {
/* 62 */           throw BcBusinessExceptionFactory.create(11466);
/*    */         }
/*    */         
/* 65 */         if (ticketLiverpool.isEmployeeTransaction()) {
/* 66 */           throw BcBusinessExceptionFactory.create(11467);
/*    */         }
/*    */       } 
/*    */       
/* 70 */       if (account != null && account.length() == slo.getAccountLengthWallet() && ticketLiverpool
/* 71 */         .getMonederoElectronicoEmision() != null && ticketLiverpool
/* 72 */         .getMonederoElectronicoEmision().length() == slo.getAccountLengthWallet()) {
/* 73 */         throw BcBusinessExceptionFactory.create(11466);
/*    */       }
/*    */       
/* 76 */       if (ticketLiverpool != null && ticketLiverpool.isEmployeeTransaction() && account
/* 77 */         .length() == slo.getAccountLengthWallet()) {
/* 78 */         throw BcBusinessExceptionFactory.create(51053);
/*    */       }
/*    */     } 
/*    */     
/* 82 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidatePocketRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */