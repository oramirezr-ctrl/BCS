/*    */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*    */ 
/*    */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*    */ import com.synthesis.bridge.bcore.core.Context;
/*    */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*    */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*    */ import com.synthesis.bridge.bcore.i18n.Messages;
/*    */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*    */ import com.synthesis.bridge.liverpool.bcore.business.rules.security.ApproveOperationsLiverpoolRule;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*    */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*    */ import com.synthesis.fwk.security.User;
/*    */ import java.util.ArrayList;
/*    */ import java.util.List;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class AntiMoneyLaunderingMonederoRule
/*    */   extends ApproveOperationsLiverpoolRule
/*    */ {
/*    */   public String doIt(Context context) {
/* 24 */     (new ContextAssertions(context)).optional("storeOptions", StoreLiverpoolOptions.class)
/* 25 */       .optional("transactionSubtype", TransactionSubtype.class)
/* 26 */       .optional("amount", DecimalNumber.class)
/* 27 */       .optional("session", OperatorSession.class);
/*    */     
/* 29 */     TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*    */     
/* 31 */     DecimalNumber amount = (DecimalNumber)context.get("amount");
/*    */     
/* 33 */     if (subtype != null && (subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO) || subtype
/* 34 */       .is(TransactionSubtypeLiverpool.SALE_VW) || subtype
/* 35 */       .is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL) || subtype
/* 36 */       .is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS))) {
/* 37 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 38 */       OperatorSession session = (OperatorSession)context.get("session");
/* 39 */       DecimalNumber maxAmountAllowed = storeOptions.getMaxVentaMonederoAntiLavado();
/* 40 */       if (maxAmountAllowed != null && maxAmountAllowed.greater(DecimalNumber.ZERO) && amount != null && amount
/* 41 */         .greaterOrEqual(maxAmountAllowed)) {
/*    */         
/* 43 */         if (context.get("supervisorName") == null) {
/* 44 */           List warningList = (List)context.get("warningList");
/* 45 */           Warning warning = new Warning();
/* 46 */           if (warningList == null) {
/* 47 */             warningList = new ArrayList();
/*    */           }
/* 49 */           warning.setMessage(Messages.get("warning.antimoneylaundry.items.section"));
/* 50 */           warning.setLarge(Boolean.TRUE);
/* 51 */           warningList.add(warning);
/* 52 */           context.put("warningList", warningList);
/*    */         } 
/*    */         
/* 55 */         context.put("isAntilavado", Boolean.TRUE);
/* 56 */         User supervisor = getSupervisor(context, session);
/* 57 */         context.put("supervisorUserName", supervisor.getUserName());
/* 58 */         context.put("supervisor", supervisor);
/*    */       } 
/*    */     } 
/*    */     
/* 62 */     return null;
/*    */   }
/*    */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\AntiMoneyLaunderingMonederoRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */