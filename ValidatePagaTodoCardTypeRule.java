/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*    */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*    */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddCardPaymentLiverpoolOperation;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidatePagaTodoCardTypeRule
/*    */   extends BusinessAbstractRule
/*    */ {
/*    */   protected String doIt(Context context) {
/* 24 */     (new ContextAssertions(context)).optional("storeOptions", StoreOptions.class)
/* 25 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*    */     
/* 27 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*    */     
/* 29 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/* 30 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*    */ 
/*    */     
/* 33 */     boolean isAddcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()));
/* 34 */     boolean isKioscoSbb = false;
/* 35 */     boolean validTransacion = false;
/* 36 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 37 */     if (Util.isSuburbiaTerminal(context, terminalDao) && (Util.isKioskoTerminal(context, terminalDao) || Util.isTCPIPTerminal(context, terminalDao))) {
/* 38 */       isKioscoSbb = true;
/*    */     }
/* 40 */     if ((ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MARKETPLACE_TRANSACTION) || ticket
/* 41 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_MARKETPLACE_TRANSACTION)) && ticket
/* 42 */       .getStoreKiosco() != null && Util.isLiverpoolTerminal(context, terminalDao)) {
/* 43 */       validTransacion = true;
/*    */     }
/*    */     
/* 46 */     Boolean cardTypeDefault = context.getBoolean("cardTypeSettedDefault", Boolean.FALSE);
/*    */     
/* 48 */     if (storeOptions != null && inputDto != null && isAddcardoperation && cardTypeDefault.booleanValue() && (isKioscoSbb || validTransacion)) {
/*    */ 
/*    */       
/* 51 */       String account = "";
/* 52 */       if (inputDto.getAccount() != null) {
/* 53 */         account = inputDto.getAccount();
/*    */       }
/*    */       
/* 56 */       if (account.length() == 16 && 
/* 57 */         storeOptions.getBinesPagaTodo() != null) {
/* 58 */         String[] binesPagaTodo = storeOptions.getBinesPagaTodo().split(",");
/* 59 */         for (int i = 0; i < binesPagaTodo.length; i++) {
/* 60 */           if (account.startsWith(binesPagaTodo[i].trim())) {
/* 61 */             throw BcBusinessExceptionFactory.create(11602);
/*    */           }
/*    */         } 
/*    */       } 
/*    */     } 
/*    */ 
/*    */     
/* 68 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidatePagaTodoCardTypeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */