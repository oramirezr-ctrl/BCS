/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalTenderConfigLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Employee;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import java.util.Iterator;
/*    */ import org.apache.log4j.Logger;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class ValidateSendEmployeeMessageRule
/*    */   extends BusinessAbstractRule
/*    */ {
/* 22 */   private static final Logger logger = Logger.getLogger(ValidateSendEmployeeMessageRule.class);
/*    */   
/*    */   protected String doIt(Context context) {
/* 25 */     Object transaction = context.get("transaction");
/* 26 */     context.put("sendEmployeeMessage", Boolean.FALSE);
/*    */     
/* 28 */     if (transaction instanceof TicketLiverpool) {
/* 29 */       TicketLiverpool ticket = (TicketLiverpool)transaction;
/* 30 */       if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_DESAYUNO_EMPLEADO) || ticket
/* 31 */         .getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) || ticket
/* 32 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_SEGMENT_CARD) || ticket
/* 33 */         .getAdditionalSubType().is(TransactionSubtypeLiverpool.PROMASS_PAYMENT_TOTAL_CARD)) {
/* 34 */         return null;
/*    */       }
/*    */       
/* 37 */       Employee employee = ticket.getEmployee();
/*    */       
/* 39 */       if (employee != null) {
/* 40 */         logger.debug("getAccount: " + FormatUtilsLiverpool.maskAccount(employee.getAccount()));
/* 41 */         logger.debug("getAccountType: " + employee.getAccountType());
/* 42 */         logger.debug("getInputType: " + employee.getInputType());
/* 43 */         logger.debug("getType: " + employee.getType());
/*    */       } 
/*    */ 
/*    */ 
/*    */       
/* 48 */       if (ticket.getPayments() != null && employee != null && employee.getInputType() != null && !employee.getInputType().equals("Keyed") && !employee.getInputType().equals("Scanned")) {
/* 49 */         logger.debug("Si se va a enviar el mensaje 15 :)");
/* 50 */         Iterator iterator = ticket.getPayments().iterator();
/* 51 */         while (iterator.hasNext()) {
/*    */           
/* 53 */           PaymentTransaction paymentTransaction = iterator.next();
/* 54 */           int gsaId = ((TerminalTenderConfigLiverpool)paymentTransaction.getTender()).getGsaId().intValue();
/*    */           
/* 56 */           logger.debug("gsaId: " + gsaId);
/*    */           
/* 58 */           if (gsaId == ConstantsLiverpoolModel.TenderConstants.CASH_TENDER_GSA.intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.CHEQUE_GSA
/* 59 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.CARD_TENDER_GSA
/* 60 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.COUPON_GSA
/* 61 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.DOLARES_TENDER
/* 62 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.DOLAR_TENDER_GSA
/* 63 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.DOLAR_BELICEÑO_GSA
/* 64 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.EUROS_GSA
/* 65 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.DOLAR_CANADIENSE_GSA
/* 66 */             .intValue() || gsaId == ConstantsLiverpoolModel.TenderConstants.QUETZALES_GSA
/* 67 */             .intValue()) {
/* 68 */             context.put("sendEmployeeMessage", Boolean.TRUE); continue;
/* 69 */           }  if (ticket.getType().is(TransactionSubtype.RETURN) && ticket.isEmployeeTransaction() && gsaId == ConstantsLiverpoolModel.TenderConstants.VALE_MONEDERO_GSA
/* 70 */             .intValue()) {
/* 71 */             String account = employee.getAccount();
/*    */             
/* 73 */             if (account.length() >= 16) {
/* 74 */               context.put("sendEmployeeMessage", Boolean.TRUE);
/*    */             }
/*    */           } 
/*    */         } 
/*    */ 
/*    */         
/* 80 */         if (ticket.get("employeeResponseCode") != null && ((Integer)ticket
/* 81 */           .get("employeeResponseCode")).intValue() == 1) {
/* 82 */           context.put("sendEmployeeMessage", Boolean.FALSE);
/*    */         }
/*    */       } else {
/* 85 */         logger.debug("No se va a enviar el mensaje 15 :(");
/*    */       } 
/*    */     } 
/* 88 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\vtolstore\ValidateSendEmployeeMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */