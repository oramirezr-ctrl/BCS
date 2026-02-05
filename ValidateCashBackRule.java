/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.StoreCashBack;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ public class ValidateCashBackRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 18 */     validateCashBack(context);
/* 19 */     return null;
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   private void validateCashBack(Context context) {
/* 27 */     StoreLiverpoolOptions options = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */     
/* 29 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 32 */     if (options.getStoreTypeCashBack() == null || options.getListStoreCashBack() == null || options
/* 33 */       .getUseCaskBackTransactions() == null || ticketLiverpool == null) {
/*    */       return;
/*    */     }
/*    */     
/* 37 */     if (ticketLiverpool.getAdditionalSubType() != null && 
/* 38 */       Util.isValid(options.getUseCaskBackTransactions(), ((TransactionSubtypeLiverpool)ticketLiverpool
/* 39 */         .getAdditionalSubType()).getCode())) {
/*    */ 
/*    */       
/* 42 */       boolean isStoreTypeDevEfec = false;
/*    */       
/* 44 */       String storeType = "";
/* 45 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 46 */       TerminalLiverpool terminalLiverpool = Util.getTerminal(context, terminalDao);
/* 47 */       if (terminalLiverpool != null && terminalLiverpool.getNvram() != null && terminalLiverpool
/* 48 */         .getNvram().getStoreType() != null) {
/* 49 */         storeType = terminalLiverpool.getNvram().getStoreType().toString();
/*    */       }
/*    */       
/* 52 */       String[] storeTypeArr = options.getStoreTypeCashBack().split(",");
/* 53 */       for (int i = 0; i < storeTypeArr.length; i++) {
/* 54 */         String enabledStoreType = storeTypeArr[i];
/* 55 */         if (enabledStoreType.equals("*") || enabledStoreType.equals(storeType)) {
/* 56 */           isStoreTypeDevEfec = true;
/*    */           
/*    */           break;
/*    */         } 
/*    */       } 
/* 61 */       if (isStoreTypeDevEfec) {
/* 62 */         boolean isTerminalDevEfec = false;
/*    */ 
/*    */         
/* 65 */         String storeCode = (String)context.get("storeCode");
/* 66 */         storeCode = storeCode.replaceFirst("^0*", "");
/*    */ 
/*    */         
/* 69 */         String terminalCode = (String)context.get("terminalCode");
/* 70 */         terminalCode = terminalCode.replaceFirst("^0*", "");
/*    */         
/* 72 */         for (int aux = 0; aux < options.getListStoreCashBack().size(); aux++) {
/* 73 */           StoreCashBack storeCashBack = options.getListStoreCashBack().get(aux);
/*    */           
/* 75 */           String tienda = storeCashBack.getTienda();
/*    */           
/* 77 */           String terminal = storeCashBack.getTerminal();
/*    */           
/* 79 */           if (tienda != null && terminal != null)
/*    */           {
/* 81 */             if (tienda.equals("*") || storeCode.equals(tienda.replaceFirst("^0*", ""))) {
/* 82 */               String[] terminalArr = terminal.split(",");
/* 83 */               for (int j = 0; j < terminalArr.length; j++) {
/* 84 */                 String enabledTerminal = terminalArr[j];
/* 85 */                 enabledTerminal = enabledTerminal.replaceFirst("^0*", "");
/* 86 */                 if (enabledTerminal.equals("*") || enabledTerminal.equals(terminalCode)) {
/* 87 */                   isTerminalDevEfec = true;
/*    */                   
/*    */                   break;
/*    */                 } 
/*    */               } 
/*    */             } 
/*    */           }
/*    */         } 
/*    */         
/* 96 */         ticketLiverpool.setCashBack(isTerminalDevEfec);
/*    */       } 
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCashBackRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */